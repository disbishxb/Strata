package dev.cluvex.strata.core.share

import android.content.Context
import dev.cluvex.strata.feature.share.DeviceName
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.*
import java.net.*
import java.util.UUID
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class QuickTransfer(context: Context, private var directory: File) : Closeable {
    data class Offer(val host: String, val name: String, val files: List<String>, val size: Long)

    data class Receipt(val incoming: Boolean, val host: String, val name: String, val size: Long, val text: String?)

    private val recent = MutableStateFlow<List<Receipt>>(emptyList())
    val history = recent.asStateFlow()

    @Synchronized
    fun changeDirectory(folder: File): Boolean {
        if (active != null || pool.isShutdown) return false
        directory = folder
        return true
    }

    @Synchronized
    fun clearHistory() {
        recent.value = emptyList()
    }

    @Synchronized
    private fun record(item: Receipt) {
        recent.value = listOf(item) + recent.value.take(19)
    }

    private val port = 45328
    private val app = context.applicationContext
    private val name get() = DeviceName.current(app)
    private val id = UUID.randomUUID().toString()
    private val pool = Executors.newFixedThreadPool(3)
    private val devices = MutableStateFlow<Map<String, String>>(emptyMap())
    private val offer = MutableStateFlow<Offer?>(null)
    private val state = MutableStateFlow("idle")
    private val fraction = MutableStateFlow(0f)
    val peers = devices.asStateFlow()
    val incoming = offer.asStateFlow()
    val status = state.asStateFlow()
    val progress = fraction.asStateFlow()
    private val decision = ArrayBlockingQueue<Boolean>(1)
    private val server = ServerSocket()
    @Volatile private var beacon: DatagramSocket? = null
    @Volatile private var active: Socket? = null

    fun start() {
        pool.execute {
            try {
                server.reuseAddress = true
                server.bind(InetSocketAddress(port))
                state.compareAndSet("idle", "ready")
                while (!server.isClosed) {
                    val socket = server.accept()
                    transact(socket) { receive(socket) }
                }
            } catch (_: IOException) {
                if (!server.isClosed) state.value = "error"
            }
        }
        pool.execute { runCatching { discover() } }
    }

    private fun discover() {
        val prefix = "Strata1 "
        val seen = mutableMapOf<String, Long>()
        DatagramSocket(port).use { udp ->
            beacon = udp
            udp.broadcast = true
            udp.soTimeout = 1000
            val buffer = ByteArray(512)
            var next = 0L
            while (!pool.isShutdown) {
                val now = SystemClock.elapsedRealtime()
                if (now >= next) {
                    next = now + 2500
                    val bytes = "$prefix$id $name".toByteArray()
                    seen.entries.removeAll { now - it.value > 9000 }
                    devices.value = devices.value.filterKeys { it in seen }
                    NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
                        .flatMap { it.interfaceAddresses }.mapNotNull { it.broadcast }.distinct()
                        .forEach { runCatching { udp.send(DatagramPacket(bytes, bytes.size, it, port)) } }
                }
                val packet = DatagramPacket(buffer, buffer.size)
                try {
                    udp.receive(packet)
                } catch (_: SocketTimeoutException) {
                    continue
                }
                val message = String(buffer, 0, packet.length, Charsets.UTF_8)
                val host = packet.address.hostAddress ?: continue
                if (!message.startsWith(prefix) || message.startsWith("$prefix$id ")) continue
                if (!packet.address.isSiteLocalAddress || seen.size >= 128 && host !in seen) continue
                seen[host] = now
                devices.value += host to label(message.removePrefix(prefix).substringAfter(' '))
            }
        }
    }

    private fun label(value: String) = value.filter { !it.isISOControl() && it.category != CharCategory.FORMAT }.take(80)

    fun answer(accept: Boolean) {
        if (offer.value != null) decision.offer(accept)
    }

    @Synchronized
    private fun transact(socket: Socket, work: () -> Unit) {
        if (active != null || pool.isShutdown) {
            socket.close()
            return
        }
        active = socket
        decision.clear()
        fraction.value = 0f
        state.value = "waiting"
        pool.execute {
            val result = try {
                socket.soTimeout = 15000
                work()
                fraction.value = 1f
                "done"
            } catch (_: Exception) {
                if (socket.isClosed) "cancelled" else "error"
            } finally {
                runCatching { socket.close() }
            }
            synchronized(this) {
                offer.value = null
                active = null
                state.value = result
            }
        }
    }

    fun send(host: String, files: List<File>) {
        val socket = Socket()
        val batch = files.toList()
        transact(socket) {
            require(host.split('.').let { parts ->
                parts.size == 4 && parts.all { it.length in 1..3 && (it.toIntOrNull() ?: -1) in 0..255 }
            })
            val address = InetAddress.getByName(host)
            require(address.isSiteLocalAddress)
            require(batch.size in 1..1000 && batch.all { it.isFile && it.canRead() })
            val sizes = batch.map { it.length() }
            val total = sizes.fold(0L, Math::addExact)
            socket.connect(InetSocketAddress(address, port), 6000)
            val output = DataOutputStream(socket.getOutputStream().buffered())
            val input = socket.getInputStream()
            output.writeUTF("Strata1")
            output.writeUTF(name)
            output.writeInt(batch.size)
            batch.forEachIndexed { i, file ->
                output.writeUTF(file.name)
                output.writeLong(sizes[i])
            }
            output.flush()
            socket.soTimeout = 75000
            if (input.read() != 1) {
                socket.close()
                throw IOException()
            }
            state.value = "sending"
            var done = 0L
            val receipts = mutableListOf<Receipt>()
            batch.forEachIndexed { i, file ->
                val text = file.inputStream().use { copy(it, output, sizes[i], done, total, file.name) }
                if (i >= batch.size - 20) receipts.add(Receipt(false, host, file.name, sizes[i], text))
                done += sizes[i]
            }
            output.flush()
            check(input.read() == 1)
            receipts.forEach(::record)
        }
    }

    private fun receive(socket: Socket) {
        require(socket.inetAddress.isSiteLocalAddress)
        val input = DataInputStream(socket.getInputStream().buffered())
        val output = socket.getOutputStream()
        require(input.readUTF() == "Strata1")
        val sender = label(input.readUTF())
        val count = input.readInt()
        require(count in 1..1000)
        var total = 0L
        val batch = List(count) {
            val filename = input.readUTF()
            require(filename.isNotBlank() && filename !in listOf(".", "..") && filename.length <= 255)
            require(filename.none { it == '/' || it == '\\' || it.isISOControl() || it.category == CharCategory.FORMAT })
            val size = input.readLong()
            require(size >= 0)
            total = Math.addExact(total, size)
            filename to size
        }
        check(!socket.isClosed)
        offer.value = Offer(requireNotNull(socket.inetAddress.hostAddress), sender, batch.map { it.first }, total)
        if (decision.poll(60, TimeUnit.SECONDS) != true) {
            output.write(0)
            socket.close()
            throw IOException()
        }
        offer.value = null
        directory.mkdirs()
        check(directory.isDirectory && directory.usableSpace >= total)
        state.value = "receiving"
        output.write(1)
        var done = 0L
        for ((filename, size) in batch) {
            var target = File(directory, filename)
            var index = 1
            while (!target.createNewFile()) {
                require(index <= 10000)
                target = File(directory, "(${index++}) $filename")
            }
            try {
                val text = target.outputStream().use { copy(input, it, size, done, total, filename) }
                record(Receipt(true, socket.inetAddress.hostAddress.orEmpty(), target.name, size, text))
            } catch (e: Exception) {
                target.delete()
                throw e
            }
            done += size
        }
        output.write(1)
    }

    private fun copy(input: InputStream, output: OutputStream, size: Long, offset: Long, total: Long, name: String): String? {
        if (size in 1..65536 && name.endsWith(".txt", ignoreCase = true)) {
            val bytes = ByteArray(size.toInt())
            DataInputStream(input).readFully(bytes)
            output.write(bytes)
            fraction.value = (offset + size).toFloat() / total
            return bytes.decodeToString()
        }
        val buffer = ByteArray(65536)
        var copied = 0L
        while (copied < size) {
            val n = input.read(buffer, 0, minOf(buffer.size.toLong(), size - copied).toInt())
            if (n < 0) throw EOFException()
            output.write(buffer, 0, n)
            copied += n
            fraction.value = (offset + copied).toFloat() / total
        }
        return null
    }

    @Synchronized
    fun cancel() {
        active?.close()
        decision.offer(false)
    }

    @Synchronized
    override fun close() {
        server.close()
        beacon?.close()
        cancel()
        pool.shutdownNow()
    }
}

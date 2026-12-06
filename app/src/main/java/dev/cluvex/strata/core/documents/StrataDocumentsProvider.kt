package dev.cluvex.strata.core.documents

import android.database.Cursor
import android.database.MatrixCursor
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract.Document
import android.provider.DocumentsContract.Root
import android.provider.DocumentsProvider
import android.webkit.MimeTypeMap
import dev.cluvex.strata.R
import java.io.File
import java.io.FileNotFoundException

class StrataDocumentsProvider : DocumentsProvider() {

    companion object {
        private const val ROOT_ID = "primary"
        private val DEFAULT_ROOT_PROJECTION = arrayOf(
            Root.COLUMN_ROOT_ID,
            Root.COLUMN_DOCUMENT_ID,
            Root.COLUMN_TITLE,
            Root.COLUMN_SUMMARY,
            Root.COLUMN_FLAGS,
            Root.COLUMN_ICON,
            Root.COLUMN_AVAILABLE_BYTES,
            Root.COLUMN_CAPACITY_BYTES,
            Root.COLUMN_MIME_TYPES,
        )
        private val DEFAULT_DOCUMENT_PROJECTION = arrayOf(
            Document.COLUMN_DOCUMENT_ID,
            Document.COLUMN_DISPLAY_NAME,
            Document.COLUMN_MIME_TYPE,
            Document.COLUMN_SIZE,
            Document.COLUMN_LAST_MODIFIED,
            Document.COLUMN_FLAGS,
        )
    }

    private val root: File
        get() = Environment.getExternalStorageDirectory() ?: File("/storage/emulated/0")

    override fun onCreate(): Boolean = true

    override fun queryRoots(projection: Array<out String>?): Cursor {
        val columns = projection ?: DEFAULT_ROOT_PROJECTION
        val cursor = MatrixCursor(columns)
        val base = root
        val row = cursor.newRow()
        for (column in columns) {
            when (column) {
                Root.COLUMN_ROOT_ID -> row.add(ROOT_ID)
                Root.COLUMN_DOCUMENT_ID -> row.add(base.absolutePath)
                Root.COLUMN_TITLE -> row.add(context?.getString(R.string.explorer_internal_storage).orEmpty())
                Root.COLUMN_SUMMARY -> row.add(base.absolutePath)
                Root.COLUMN_FLAGS -> row.add(
                    Root.FLAG_LOCAL_ONLY or Root.FLAG_SUPPORTS_CREATE or Root.FLAG_SUPPORTS_IS_CHILD,
                )
                Root.COLUMN_ICON -> row.add(R.mipmap.ic_launcher)
                Root.COLUMN_AVAILABLE_BYTES -> row.add(base.usableSpace)
                Root.COLUMN_CAPACITY_BYTES -> row.add(base.totalSpace)
                Root.COLUMN_MIME_TYPES -> row.add("*/*")
                else -> row.add(null)
            }
        }
        return cursor
    }

    override fun queryDocument(documentId: String, projection: Array<out String>?): Cursor {
        val file = fileFor(documentId)
        val columns = projection ?: DEFAULT_DOCUMENT_PROJECTION
        val cursor = MatrixCursor(columns)
        addDocumentRow(cursor, file)
        return cursor
    }

    override fun queryChildDocuments(
        parentDocumentId: String,
        projection: Array<out String>?,
        sortOrder: String?,
    ): Cursor {
        val parent = fileFor(parentDocumentId)
        if (!parent.isDirectory) throw FileNotFoundException(parent.absolutePath)
        val columns = projection ?: DEFAULT_DOCUMENT_PROJECTION
        val cursor = MatrixCursor(columns)
        parent.listFiles()
            ?.asSequence()
            ?.sortedWith(compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase() })
            ?.forEach { addDocumentRow(cursor, it) }
        return cursor
    }

    override fun querySearchDocuments(
        rootId: String,
        query: String,
        projection: Array<out String>?,
    ): Cursor {
        val columns = projection ?: DEFAULT_DOCUMENT_PROJECTION
        val cursor = MatrixCursor(columns)
        if (query.isBlank()) return cursor
        val needle = query.lowercase()
        root.walkTopDown()
            .onEnter { it == root || !it.isHidden }
            .filter { it.name.lowercase().contains(needle) }
            .take(80)
            .forEach { addDocumentRow(cursor, it) }
        return cursor
    }

    override fun openDocument(
        documentId: String,
        mode: String,
        signal: CancellationSignal?,
    ): ParcelFileDescriptor {
        val file = fileFor(documentId)
        if (file.isDirectory) throw FileNotFoundException(documentId)
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.parseMode(mode))
    }

    override fun createDocument(parentDocumentId: String, mimeType: String, displayName: String): String {
        val parent = fileFor(parentDocumentId)
        if (!parent.isDirectory) throw FileNotFoundException(parentDocumentId)
        val name = displayName.trim()
        if (name.isEmpty() || '/' in name || '\\' in name || name == "." || name == "..") {
            throw IllegalArgumentException("Invalid file name")
        }
        val file = File(parent, name)
        if (file.exists()) throw FileNotFoundException("Already exists")
        if (!file.createNewFile()) throw FileNotFoundException("Could not create $name")
        return file.absolutePath
    }

    override fun deleteDocument(documentId: String) {
        val file = fileFor(documentId)
        if (!file.delete()) throw FileNotFoundException(documentId)
    }

    override fun renameDocument(documentId: String, displayName: String): String {
        val old = fileFor(documentId)
        val parent = old.parentFile ?: throw FileNotFoundException(documentId)
        val name = displayName.trim()
        if (name.isEmpty() || '/' in name || '\\' in name || name == "." || name == "..") {
            throw IllegalArgumentException("Invalid file name")
        }
        val target = File(parent, name)
        if (target.exists()) throw FileNotFoundException("Already exists")
        if (!old.renameTo(target)) throw FileNotFoundException(documentId)
        return target.absolutePath
    }

    override fun isChildDocument(parentDocumentId: String, documentId: String): Boolean = runCatching {
        val parent = fileFor(parentDocumentId).canonicalFile
        val child = fileFor(documentId).canonicalFile
        child == parent || child.path.startsWith(parent.path + File.separator)
    }.getOrDefault(false)

    override fun getDocumentType(documentId: String): String = mimeOf(fileFor(documentId))

    private fun fileFor(documentId: String): File {
        val base = root.canonicalFile
        val file = File(documentId).canonicalFile
        if (file != base && !file.path.startsWith(base.path + File.separator)) {
            throw FileNotFoundException(documentId)
        }
        if (!file.exists()) throw FileNotFoundException(documentId)
        return file
    }

    private fun addDocumentRow(cursor: MatrixCursor, file: File) {
        val row = cursor.newRow()
        for (column in cursor.columnNames) {
            row.add(
                when (column) {
                    Document.COLUMN_DOCUMENT_ID -> file.absolutePath
                    Document.COLUMN_DISPLAY_NAME -> file.name
                    Document.COLUMN_MIME_TYPE -> mimeOf(file)
                    Document.COLUMN_SIZE -> if (file.isDirectory) 0L else file.length()
                    Document.COLUMN_LAST_MODIFIED -> file.lastModified()
                    Document.COLUMN_FLAGS -> flagsOf(file)
                    else -> null
                },
            )
        }
    }

    private fun flagsOf(file: File): Int {
        var flags = 0
        if (file.isDirectory) flags = flags or Document.FLAG_DIR_SUPPORTS_CREATE
        if (file.canWrite()) flags = flags or Document.FLAG_SUPPORTS_WRITE
        if (file.canWrite()) flags = flags or Document.FLAG_SUPPORTS_DELETE
        if (file.parentFile?.canWrite() == true) flags = flags or Document.FLAG_SUPPORTS_RENAME
        return flags
    }

    private fun mimeOf(file: File): String {
        if (file.isDirectory) return Document.MIME_TYPE_DIR
        val ext = file.extension.lowercase()
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
    }
}

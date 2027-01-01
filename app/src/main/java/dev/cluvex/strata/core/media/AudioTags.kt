package dev.cluvex.strata.core.media

import org.jaudiotagger.audio.AudioFile
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey
import org.jaudiotagger.tag.Tag
import org.jaudiotagger.tag.TagOptionSingleton
import org.jaudiotagger.tag.images.ArtworkFactory
import java.io.File
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Reads and writes common audio tags (ID3, Vorbis comments, iTunes metadata
 * and the other containers jaudiotagger understands). The helper works on a
 * file this process can read and write; callers are responsible for
 * materializing restricted files through [MediaFiles.readable] and copying
 * changes back.
 */
object AudioTags {

    data class Data(
        val format: String = "",
        val title: String = "",
        val artist: String = "",
        val album: String = "",
        val albumArtist: String = "",
        val composer: String = "",
        val genre: String = "",
        val year: String = "",
        val track: String = "",
        val disc: String = "",
        val comment: String = "",
        val lyrics: String = "",
        val artwork: ByteArray? = null,
        val artworkMime: String? = null,
        val audioLengthMs: Long = 0L,
        val bitRate: Int = 0,
        val channels: Int = 0,
        val sampleRate: Int = 0,
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Data) return false
            return format == other.format && title == other.title && artist == other.artist &&
                album == other.album && albumArtist == other.albumArtist && composer == other.composer &&
                genre == other.genre && year == other.year && track == other.track && disc == other.disc &&
                comment == other.comment && lyrics == other.lyrics &&
                (artwork contentEquals other.artwork) && artworkMime == other.artworkMime
        }

        override fun hashCode(): Int {
            var result = format.hashCode()
            result = 31 * result + title.hashCode()
            result = 31 * result + artist.hashCode()
            result = 31 * result + album.hashCode()
            result = 31 * result + albumArtist.hashCode()
            result = 31 * result + composer.hashCode()
            result = 31 * result + genre.hashCode()
            result = 31 * result + year.hashCode()
            result = 31 * result + track.hashCode()
            result = 31 * result + disc.hashCode()
            result = 31 * result + comment.hashCode()
            result = 31 * result + lyrics.hashCode()
            result = 31 * result + (artwork?.contentHashCode() ?: 0)
            result = 31 * result + (artworkMime?.hashCode() ?: 0)
            return result
        }
    }

    private val loggers = listOf(
        "org.jaudiotagger",
        "org.jaudiotagger.audio",
        "org.jaudiotagger.tag",
    )

    init {
        loggers.forEach { runCatching { Logger.getLogger(it).level = Level.OFF } }
        runCatching { TagOptionSingleton.getInstance().isAndroid = true }
    }

    fun read(file: File): Data {
        val audio: AudioFile = AudioFileIO.read(file)
        val tag: Tag? = audio.tag
        val header = audio.audioHeader
        val p = file.extension.lowercase()
        fun first(key: FieldKey): String = runCatching { tag?.getFirst(key) ?: "" }.getOrDefault("")
        val artwork = runCatching { tag?.firstArtwork }.getOrNull()?.let { art ->
            art.binaryData?.takeIf { it.isNotEmpty() } to art.mimeType
        }
        return Data(
            format = p.uppercase(),
            title = first(FieldKey.TITLE),
            artist = first(FieldKey.ARTIST),
            album = first(FieldKey.ALBUM),
            albumArtist = first(FieldKey.ALBUM_ARTIST),
            composer = first(FieldKey.COMPOSER),
            genre = first(FieldKey.GENRE),
            year = first(FieldKey.YEAR),
            track = first(FieldKey.TRACK),
            disc = first(FieldKey.DISC_NO),
            comment = first(FieldKey.COMMENT),
            lyrics = first(FieldKey.LYRICS),
            artwork = artwork?.first,
            artworkMime = artwork?.second,
            audioLengthMs = runCatching { header.trackLength.toLong() * 1000L }.getOrDefault(0L),
            bitRate = runCatching { header.bitRate.toInt() }.getOrDefault(0),
            channels = runCatching { header.channels.toInt() }.getOrDefault(0),
            sampleRate = runCatching { header.sampleRate.toInt() }.getOrDefault(0),
        )
    }

    /** Returns true when [file] uses a container this helper can edit. */
    fun supports(name: String): Boolean {
        val ext = name.substringAfterLast('.', "").lowercase()
        return ext in setOf("mp3", "flac", "m4a", "mp4", "aac", "ogg", "oga", "opus", "wav", "aiff", "aif", "wma", "dsf")
    }

    fun write(file: File, data: Data, artwork: ByteArray? = data.artwork, artworkMime: String? = data.artworkMime) {
        val audio = AudioFileIO.read(file)
        val tag = audio.getTagOrCreateAndSetDefault()
        if (tag != null) {
            setField(tag, FieldKey.TITLE, data.title)
            setField(tag, FieldKey.ARTIST, data.artist)
            setField(tag, FieldKey.ALBUM, data.album)
            setField(tag, FieldKey.ALBUM_ARTIST, data.albumArtist)
            setField(tag, FieldKey.COMPOSER, data.composer)
            setField(tag, FieldKey.GENRE, data.genre)
            setField(tag, FieldKey.YEAR, data.year)
            setField(tag, FieldKey.TRACK, data.track)
            setField(tag, FieldKey.DISC_NO, data.disc)
            setField(tag, FieldKey.COMMENT, data.comment)
            setField(tag, FieldKey.LYRICS, data.lyrics)
            if (artwork == null || artwork.isEmpty()) {
                runCatching { tag.deleteArtworkField() }
            } else {
                runCatching {
                    val art = ArtworkFactory.getNew()
                    art.binaryData = artwork
                    art.mimeType = artworkMime ?: sniffMime(artwork)
                    art.description = ""
                    art.pictureType = 3
                    runCatching { art.setImageFromData() }
                    tag.deleteArtworkField()
                    tag.setField(art)
                }
            }
            audio.setTag(tag)
        }
        AudioFileIO.write(audio)
    }

    private fun setField(tag: Tag, key: FieldKey, value: String) {
        runCatching {
            if (value.isBlank()) tag.deleteField(key)
            else tag.setField(key, value)
        }
    }

    fun sniffMime(bytes: ByteArray): String {
        if (bytes.size >= 8 && bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte()) return "image/png"
        if (bytes.size >= 3 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte()) return "image/jpeg"
        if (bytes.size >= 12 && bytes[0] == 'R'.code.toByte() && bytes[8] == 'W'.code.toByte()) return "image/webp"
        if (bytes.size >= 6 && bytes[0] == 'G'.code.toByte() && bytes[1] == 'I'.code.toByte()) return "image/gif"
        return "image/jpeg"
    }
}

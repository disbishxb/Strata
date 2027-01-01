package dev.cluvex.strata.feature.media

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.cluvex.strata.R
import dev.cluvex.strata.core.i18n.tr
import dev.cluvex.strata.core.media.AudioTags
import dev.cluvex.strata.core.media.MediaFiles
import dev.cluvex.strata.core.model.FileItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class AudioTagsUiState(
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val readOnly: Boolean = false,
    val data: AudioTags.Data? = null,
    val message: String? = null,
)

class AudioTagsViewModel(app: Application) : AndroidViewModel(app) {

    private val _state = MutableStateFlow(AudioTagsUiState())
    val state: StateFlow<AudioTagsUiState> = _state.asStateFlow()

    private var item: FileItem? = null
    private var local: File? = null
    private var direct = false

    fun load(item: FileItem, rootEnabled: Boolean) {
        this.item = item
        _state.value = AudioTagsUiState()
        viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val original = File(item.path)
                    val cacheDir = File(getApplication<Application>().cacheDir, "audio_tags").apply { mkdirs() }
                    val readable = MediaFiles.readable(original, item.access, cacheDir)
                    val writable = runCatching { item.access.file(item.path).canWrite() }.getOrDefault(false)
                    val isDirect = readable == original && writable
                    val source = if (isDirect) original else {
                        val copy = File(cacheDir, "${original.name.hashCode()}-${original.name}").apply { parentFile?.mkdirs() }
                        readable.inputStream().use { input -> copy.outputStream().use { out -> input.copyTo(out, 128 * 1024) } }
                        copy
                    }
                    Triple(AudioTags.read(source), source, isDirect to writable)
                }
            }
            result.onSuccess { (data, source, flags) ->
                local = source
                direct = flags.first
                _state.update {
                    it.copy(
                        loading = false,
                        readOnly = !flags.second,
                        data = data,
                    )
                }
            }.onFailure { error ->
                _state.update { it.copy(loading = false, error = error.message ?: tr(R.string.audio_tags_read_failed)) }
            }
        }
    }

    fun save(data: AudioTags.Data) {
        val i = item ?: return
        val file = local ?: return
        if (_state.value.saving) return
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val work = if (direct) file else {
                        val copy = File(getApplication<Application>().cacheDir, "audio_tags/${file.name.hashCode()}-work-${file.name}").apply { parentFile?.mkdirs() }
                        file.inputStream().use { input -> copy.outputStream().use { out -> input.copyTo(out, 128 * 1024) } }
                        copy
                    }
                    AudioTags.write(work, data, data.artwork, data.artworkMime)
                    if (!direct) {
                        i.access.openOutput(i.access.file(i.path)).use { out ->
                            work.inputStream().use { input -> input.copyTo(out, 128 * 1024) }
                        }
                    }
                    val refreshed = AudioTags.read(work)
                    if (!direct) runCatching { work.delete() }
                    refreshed
                }
            }
            result.onSuccess { refreshed ->
                _state.update { it.copy(saving = false, readOnly = false, data = refreshed, message = tr(R.string.audio_tags_saved)) }
            }.onFailure { error ->
                _state.update { it.copy(saving = false, error = error.message ?: tr(R.string.audio_tags_write_failed)) }
            }
        }
    }

    fun consumeMessage() = _state.update { it.copy(message = null) }
}

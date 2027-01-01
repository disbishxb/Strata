package dev.cluvex.strata.feature.editor

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Keeps text editor sessions alive across screens so files can be minimized,
 * kept in the open-files list and switched between without losing unsaved
 * edits. The workspace is process-wide; sessions are removed explicitly from
 * the editor's files panel or when the editor is left with no reason to keep
 * them.
 */
object EditorWorkspace {

    class Session(val path: String, val vm: TextEditorViewModel) {
        var minimized by mutableStateOf(false)
        var keep by mutableStateOf(false)
        var text: String? by mutableStateOf(null)
    }

    val sessions = mutableStateListOf<Session>()

    fun open(app: Application, path: String): Session {
        sessions.firstOrNull { it.path == path }?.let {
            it.minimized = false
            return it
        }
        val session = Session(path, TextEditorViewModel(app))
        sessions.add(session)
        return session
    }

    fun close(session: Session) {
        sessions.remove(session)
        session.vm.release()
    }

    fun transient(session: Session): Boolean =
        !session.minimized && !session.keep && !session.vm.state.value.dirty

    fun cleanupTransient() {
        sessions.toList().forEach { if (transient(it)) close(it) }
    }
}

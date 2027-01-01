package dev.cluvex.strata.feature.hex

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Keeps hexadecimal editor documents open across screens. Each session owns
 * its [HexEditorViewModel], so edits, undo history and selection survive when
 * a file is minimized and restored from the open-files panel.
 */
object HexWorkspace {

    class Session(val path: String, val vm: HexEditorViewModel) {
        var minimized by mutableStateOf(false)
        var keep by mutableStateOf(false)
    }

    val sessions = mutableStateListOf<Session>()

    fun open(path: String): Session {
        sessions.firstOrNull { it.path == path }?.let {
            it.minimized = false
            return it
        }
        val session = Session(path, HexEditorViewModel())
        sessions.add(session)
        return session
    }

    fun close(session: Session) {
        sessions.remove(session)
        session.vm.release()
    }

    fun cleanupTransient() {
        sessions.toList().forEach { s ->
            if (!s.minimized && !s.keep && !s.vm.state.value.dirty) close(s)
        }
    }
}

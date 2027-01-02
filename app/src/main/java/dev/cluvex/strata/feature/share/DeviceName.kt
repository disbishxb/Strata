package dev.cluvex.strata.feature.share

import android.content.Context
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import dev.cluvex.strata.R
import dev.cluvex.strata.ui.expressive.ExpressiveDialog

object DeviceName {
    private fun prefs(context: Context) = context.getSharedPreferences("lan_identity", Context.MODE_PRIVATE)
    fun current(context: Context): String = prefs(context).getString("alias", null)
        ?.takeIf { it.isNotBlank() } ?: (Build.MODEL ?: "Strata")

    fun save(context: Context, value: String) {
        val alias = value.filterNot { it.isISOControl() || it.category == CharCategory.FORMAT }.trim().take(48)
        prefs(context).edit().putString("alias", alias.ifEmpty { null }).apply()
    }
}

@Composable
fun DeviceNameEditor(enabled: Boolean = true) {
    val context = LocalContext.current
    var current by remember { mutableStateOf(DeviceName.current(context)) }
    var draft by remember { mutableStateOf<String?>(null) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.quick_transfer_this_device, current), Modifier.weight(1f),
            maxLines = 2, overflow = TextOverflow.Ellipsis)
        TextButton(enabled = enabled, onClick = { draft = current }) { Text(stringResource(R.string.common_edit)) }
    }
    draft?.let { value ->
        fun commit(name: String) {
            DeviceName.save(context, name)
            current = DeviceName.current(context)
            draft = null
        }
        ExpressiveDialog(
            onDismissRequest = { draft = null },
            title = stringResource(R.string.qt_device),
            text = {
                Column {
                    OutlinedTextField(value, { if (it.length <= 48) draft = it }, singleLine = true)
                    TextButton(onClick = { commit("") }) { Text(stringResource(R.string.qt_reset)) }
                }
            },
            confirmButton = {
                Button(enabled = value.isNotBlank() && enabled, onClick = { commit(value) }) {
                    Text(stringResource(R.string.common_save))
                }
            },
            dismissButton = { TextButton(onClick = { draft = null }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
}

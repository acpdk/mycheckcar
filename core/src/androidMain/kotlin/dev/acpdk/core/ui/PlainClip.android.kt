package dev.acpdk.core.ui

import android.content.ClipData
import android.content.ClipDescription
import android.os.PersistableBundle
import androidx.compose.ui.platform.ClipEntry

public actual fun plainClip(text: String, sensitive: Boolean): ClipEntry {
    val data = ClipData.newPlainText("", text)
    if (sensitive) {
        data.description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) }
    }
    return ClipEntry(data)
}

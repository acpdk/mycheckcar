package com.acpdk.mycheckcar

import android.app.Activity
import android.content.Context
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.acpdk.mycheckcar.backup.FilePicker
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AndroidFiles(context: Context, private val activity: () -> Activity?) : FilePicker {
    private val app = context.applicationContext

    override suspend fun open(mimeTypes: List<String>): ByteArray? {
        val uri = (activity() as? ComponentActivity)?.let { pick(it, mimeTypes) } ?: return null
        return withContext(Dispatchers.IO) { app.contentResolver.openInputStream(uri)?.use { it.readBytes() } }
    }

    private suspend fun pick(host: ComponentActivity, mimeTypes: List<String>): Uri? {
        val picked = CompletableDeferred<Uri?>()
        val launcher = host.activityResultRegistry.register(KEY, ActivityResultContracts.OpenDocument()) { picked.complete(it) }
        return try {
            launcher.launch(mimeTypes.toTypedArray())
            picked.await()
        } finally {
            launcher.unregister()
        }
    }

    private companion object {
        const val KEY = "open-document"
    }
}

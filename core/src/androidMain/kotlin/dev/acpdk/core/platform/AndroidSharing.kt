package dev.acpdk.core.platform

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

public class AndroidSharing(context: Context, private val activity: () -> Activity?) : Sharing {
    private val app = context.applicationContext
    private val directory = File(app.cacheDir, DIRECTORY)

    override suspend fun share(fileName: String, mimeType: String, bytes: ByteArray) {
        val file =
            withContext(Dispatchers.IO) {
                directory.deleteRecursively()
                directory.mkdirs()
                File(directory, fileName).apply { writeBytes(bytes) }
            }
        val uri = FileProvider.getUriForFile(app, "${app.packageName}$AUTHORITY", file)
        val send =
            Intent(Intent.ACTION_SEND)
                .setType(mimeType)
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val host = activity() ?: error("No activity to share from")
        host.startActivity(Intent.createChooser(send, null))
    }

    private companion object {
        const val DIRECTORY = "shared"
        const val AUTHORITY = ".shared"
    }
}

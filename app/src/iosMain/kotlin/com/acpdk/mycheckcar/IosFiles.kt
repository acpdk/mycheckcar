package com.acpdk.mycheckcar

import com.acpdk.mycheckcar.backup.FilePicker
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfURL
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIViewController
import platform.UniformTypeIdentifiers.UTTypeCommaSeparatedText
import platform.UniformTypeIdentifiers.UTTypePlainText
import platform.darwin.NSObject
import kotlin.coroutines.resume

internal class IosFiles : FilePicker {
    private var delegate: Picked? = null

    override suspend fun open(mimeTypes: List<String>): ByteArray? =
        suspendCancellableCoroutine { continuation ->
            val host = top() ?: return@suspendCancellableCoroutine continuation.resume(null)
            val picker = UIDocumentPickerViewController(forOpeningContentTypes = listOf(UTTypeCommaSeparatedText, UTTypePlainText))
            val picked =
                Picked { url ->
                    delegate = null
                    continuation.resume(url?.let(::read))
                }
            delegate = picked
            picker.delegate = picked
            host.presentViewController(picker, animated = true, completion = null)
        }

    private fun top(): UIViewController? {
        var controller = UIApplication.sharedApplication.keyWindow?.rootViewController
        while (controller?.presentedViewController != null) controller = controller.presentedViewController
        return controller
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun read(url: NSURL): ByteArray? {
        val scoped = url.startAccessingSecurityScopedResource()
        try {
            val data: NSData = NSData.dataWithContentsOfURL(url) ?: return null
            val bytes = ByteArray(data.length.toInt())
            if (bytes.isNotEmpty()) bytes.usePinned { platform.posix.memcpy(it.addressOf(0), data.bytes, data.length) }
            return bytes
        } finally {
            if (scoped) url.stopAccessingSecurityScopedResource()
        }
    }

    private class Picked(private val done: (NSURL?) -> Unit) : NSObject(), UIDocumentPickerDelegateProtocol {
        override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
            done(didPickDocumentsAtURLs.firstOrNull() as? NSURL)
        }

        override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
            done(null)
        }
    }
}

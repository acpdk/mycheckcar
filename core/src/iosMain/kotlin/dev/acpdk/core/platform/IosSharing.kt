package dev.acpdk.core.platform

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.Foundation.writeToURL
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
public class IosSharing : Sharing {
    override suspend fun share(fileName: String, mimeType: String, bytes: ByteArray) {
        val url = NSURL.fileURLWithPath(NSTemporaryDirectory() + fileName)
        val data = if (bytes.isEmpty()) NSData() else bytes.usePinned { NSData.create(it.addressOf(0), bytes.size.toULong()) }
        check(data.writeToURL(url, atomically = true)) { "Could not write $fileName" }
        val sheet = UIActivityViewController(activityItems = listOf(url), applicationActivities = null)
        topController()?.presentViewController(sheet, animated = true, completion = null)
    }

    private fun topController(): UIViewController? {
        var controller = UIApplication.sharedApplication.keyWindow?.rootViewController
        while (controller?.presentedViewController != null) controller = controller.presentedViewController
        return controller
    }
}

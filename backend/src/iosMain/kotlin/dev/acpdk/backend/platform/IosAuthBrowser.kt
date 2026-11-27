package dev.acpdk.backend.platform

import dev.acpdk.net.Problem
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.AuthenticationServices.ASPresentationAnchor
import platform.AuthenticationServices.ASWebAuthenticationPresentationContextProvidingProtocol
import platform.AuthenticationServices.ASWebAuthenticationSession
import platform.AuthenticationServices.ASWebAuthenticationSessionCallback
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIWindow
import platform.darwin.NSObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

public class IosAuthBrowser : AuthBrowser {
    override suspend fun open(url: String, callbackHost: String, callbackPath: String): String? =
        suspendCancellableCoroutine { continuation ->
            val target = NSURL.URLWithString(url)
            if (target == null) {
                continuation.resumeWithException(refused("Invalid URL"))
                return@suspendCancellableCoroutine
            }
            val callback = ASWebAuthenticationSessionCallback.callbackWithHTTPSHost(callbackHost, callbackPath)
            val session =
                ASWebAuthenticationSession(uRL = target, callback = callback) { result, error ->
                    retained -= anchor
                    when {
                        result != null -> continuation.resume(result.absoluteString)
                        else -> continuation.resumeWithException(refused(error?.localizedDescription ?: "Sign-in was cancelled"))
                    }
                }
            session.presentationContextProvider = anchor
            session.prefersEphemeralWebBrowserSession = true
            retained += anchor
            continuation.invokeOnCancellation { session.cancel() }
            session.start()
        }

    private fun refused(message: String) = Problem("/problems/provider-refused", 0, message)

    private object anchor : NSObject(), ASWebAuthenticationPresentationContextProvidingProtocol {
        override fun presentationAnchorForWebAuthenticationSession(session: ASWebAuthenticationSession): ASPresentationAnchor =
            UIApplication.sharedApplication.keyWindow ?: UIWindow()
    }

    private companion object {
        val retained = mutableSetOf<Any>()
    }
}

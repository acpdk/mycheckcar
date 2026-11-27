package dev.acpdk.backend.platform

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import dev.acpdk.kit.DkTheme
import dev.acpdk.backend.session.Ceremonies
import dev.acpdk.net.Problem
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCAction
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.AuthenticationServices.ASAuthorization
import platform.AuthenticationServices.ASAuthorizationAppleIDButton
import platform.AuthenticationServices.ASAuthorizationAppleIDButtonStyle
import platform.AuthenticationServices.ASAuthorizationAppleIDButtonTypeContinue
import platform.AuthenticationServices.ASAuthorizationAppleIDCredential
import platform.AuthenticationServices.ASAuthorizationAppleIDProvider
import platform.AuthenticationServices.ASAuthorizationController
import platform.AuthenticationServices.ASAuthorizationControllerDelegateProtocol
import platform.AuthenticationServices.ASAuthorizationControllerPresentationContextProvidingProtocol
import platform.AuthenticationServices.ASAuthorizationScopeEmail
import platform.AuthenticationServices.ASAuthorizationScopeFullName
import platform.AuthenticationServices.ASPresentationAnchor
import platform.Foundation.NSError
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.UIKit.UIApplication
import platform.UIKit.UIControlEventTouchUpInside
import platform.UIKit.UIWindow
import platform.darwin.NSObject
import platform.darwin.sel_registerName
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

public class IosAppleSignIn : AppleSignIn {
    override suspend fun authorize(nonce: String): AppleCredential =
        suspendCancellableCoroutine { continuation ->
            val request = ASAuthorizationAppleIDProvider().createRequest()
            request.requestedScopes = listOf(ASAuthorizationScopeFullName, ASAuthorizationScopeEmail)
            request.nonce = nonce
            val delegate = Delegate { result -> result.fold(continuation::resume, continuation::resumeWithException) }
            val controller = ASAuthorizationController(authorizationRequests = listOf(request))
            controller.delegate = delegate
            controller.presentationContextProvider = delegate
            continuation.invokeOnCancellation { controller.cancel() }
            retained += delegate
            controller.performRequests()
        }

    @OptIn(ExperimentalForeignApi::class)
    @Composable
    override fun Button(onClick: () -> Unit, modifier: Modifier) {
        val style =
            if (DkTheme.colors.dark) {
                ASAuthorizationAppleIDButtonStyle.ASAuthorizationAppleIDButtonStyleWhite
            } else {
                ASAuthorizationAppleIDButtonStyle.ASAuthorizationAppleIDButtonStyleBlack
            }
        val tap = remember { Tap() }
        tap.onClick = onClick
        UIKitView(
            factory = {
                ASAuthorizationAppleIDButton(ASAuthorizationAppleIDButtonTypeContinue, style).apply {
                    addTarget(tap, sel_registerName("tap"), UIControlEventTouchUpInside)
                }
            },
            modifier = modifier.height(HEIGHT.dp),
        )
    }

    private class Tap : NSObject() {
        var onClick: () -> Unit = {}

        @OptIn(BetaInteropApi::class)
        @ObjCAction
        fun tap() {
            onClick()
        }
    }

    private class Delegate(private val done: (Result<AppleCredential>) -> Unit) :
        NSObject(),
        ASAuthorizationControllerDelegateProtocol,
        ASAuthorizationControllerPresentationContextProvidingProtocol {
        @OptIn(BetaInteropApi::class)
        override fun authorizationController(controller: ASAuthorizationController, didCompleteWithAuthorization: ASAuthorization) {
            retained -= this
            val credential = didCompleteWithAuthorization.credential as? ASAuthorizationAppleIDCredential
            val code = credential?.authorizationCode?.let { NSString.create(it, NSUTF8StringEncoding)?.toString() }
            val name = credential?.fullName?.let { listOfNotNull(it.givenName, it.familyName).joinToString(" ").ifBlank { null } }
            done(code?.let { Result.success(AppleCredential(it, name)) } ?: Result.failure(refused("No authorization code")))
        }

        override fun authorizationController(controller: ASAuthorizationController, didCompleteWithError: NSError) {
            retained -= this
            done(Result.failure(refused(didCompleteWithError.localizedDescription)))
        }

        override fun presentationAnchorForAuthorizationController(controller: ASAuthorizationController): ASPresentationAnchor =
            UIApplication.sharedApplication.keyWindow ?: UIWindow()
    }

    private companion object {
        const val HEIGHT = 48
        val retained = mutableSetOf<Any>()

        fun refused(message: String) = Problem(Ceremonies.PROVIDER_REFUSED, 0, message)
    }
}

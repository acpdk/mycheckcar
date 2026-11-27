package dev.acpdk.backend.platform

import dev.acpdk.net.Problem
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import platform.AuthenticationServices.ASAuthorization
import platform.AuthenticationServices.ASAuthorizationController
import platform.AuthenticationServices.ASAuthorizationControllerDelegateProtocol
import platform.AuthenticationServices.ASAuthorizationControllerPresentationContextProvidingProtocol
import platform.AuthenticationServices.ASAuthorizationPlatformPublicKeyCredentialAssertion
import platform.AuthenticationServices.ASAuthorizationPlatformPublicKeyCredentialDescriptor
import platform.AuthenticationServices.ASAuthorizationPlatformPublicKeyCredentialProvider
import platform.AuthenticationServices.ASAuthorizationPlatformPublicKeyCredentialRegistration
import platform.AuthenticationServices.ASAuthorizationRequest
import platform.AuthenticationServices.ASPresentationAnchor
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.UIKit.UIApplication
import platform.UIKit.UIWindow
import platform.darwin.NSObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

public class IosPasskeys : Passkeys {
    override val available: Boolean = true

    override suspend fun create(options: String): String {
        val json = Json.parseToJsonElement(options).jsonObject
        val provider = ASAuthorizationPlatformPublicKeyCredentialProvider(relyingPartyIdentifier = required(json, "rp", "id"))
        val request =
            provider.createCredentialRegistrationRequestWithChallenge(
                challenge = WebAuthnJson.decode(required(json, "challenge")).toNSData(),
                name = required(json, "user", "name"),
                userID = WebAuthnJson.decode(required(json, "user", "id")).toNSData(),
            )
        val credential = perform(request) as? ASAuthorizationPlatformPublicKeyCredentialRegistration ?: throw malformed()
        return WebAuthnJson.registration(
            credential.credentialID.toByteArray(),
            credential.rawClientDataJSON.toByteArray(),
            credential.rawAttestationObject.required(),
        )
    }

    override suspend fun get(options: String): String {
        val json = Json.parseToJsonElement(options).jsonObject
        val provider = ASAuthorizationPlatformPublicKeyCredentialProvider(relyingPartyIdentifier = required(json, "rpId"))
        val request = provider.createCredentialAssertionRequestWithChallenge(WebAuthnJson.decode(required(json, "challenge")).toNSData())
        val allowed = WebAuthnJson.credentialIds(json, "allowCredentials")
        if (allowed.isNotEmpty()) {
            request.allowedCredentials = allowed.map { ASAuthorizationPlatformPublicKeyCredentialDescriptor(credentialID = it.toNSData()) }
        }
        val credential = perform(request) as? ASAuthorizationPlatformPublicKeyCredentialAssertion ?: throw malformed()
        return WebAuthnJson.assertion(
            credential.credentialID.toByteArray(),
            credential.rawClientDataJSON.toByteArray(),
            credential.rawAuthenticatorData.required(),
            credential.signature.required(),
            credential.userID?.toByteArray(),
        )
    }

    private fun required(json: JsonObject, vararg path: String): String = WebAuthnJson.text(json, *path) ?: throw malformed()

    private fun NSData?.required(): ByteArray = this?.toByteArray() ?: throw malformed()

    private suspend fun perform(request: ASAuthorizationRequest): Any? =
        suspendCancellableCoroutine { continuation ->
            val delegate = Delegate { result -> result.fold(continuation::resume, continuation::resumeWithException) }
            val controller = ASAuthorizationController(authorizationRequests = listOf(request))
            controller.delegate = delegate
            controller.presentationContextProvider = delegate
            continuation.invokeOnCancellation { controller.cancel() }
            retained += delegate
            controller.performRequests()
        }

    private class Delegate(private val done: (Result<Any?>) -> Unit) :
        NSObject(),
        ASAuthorizationControllerDelegateProtocol,
        ASAuthorizationControllerPresentationContextProvidingProtocol {
        override fun authorizationController(controller: ASAuthorizationController, didCompleteWithAuthorization: ASAuthorization) {
            retained -= this
            done(Result.success(didCompleteWithAuthorization.credential))
        }

        override fun authorizationController(controller: ASAuthorizationController, didCompleteWithError: NSError) {
            retained -= this
            done(Result.failure(Problem(PASSKEY_FAILED, 0, didCompleteWithError.localizedDescription)))
        }

        override fun presentationAnchorForAuthorizationController(controller: ASAuthorizationController): ASPresentationAnchor =
            UIApplication.sharedApplication.keyWindow ?: UIWindow()
    }

    private fun malformed() = Problem(Problem.MALFORMED, 0, "Unexpected passkey options or credential")

    private companion object {
        val retained = mutableSetOf<Any>()
    }
}

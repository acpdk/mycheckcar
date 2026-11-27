package dev.acpdk.backend.platform

import android.app.Activity
import androidx.credentials.CreatePublicKeyCredentialRequest
import androidx.credentials.CreatePublicKeyCredentialResponse
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPublicKeyCredentialOption
import androidx.credentials.PublicKeyCredential
import androidx.credentials.exceptions.CreateCredentialException
import androidx.credentials.exceptions.GetCredentialException
import dev.acpdk.net.Problem

public class AndroidPasskeys(private val activity: () -> Activity?) : Passkeys {
    override val available: Boolean = true

    override suspend fun create(options: String): String {
        val host = activity() ?: throw unavailable()
        val response = creating { CredentialManager.create(host).createCredential(host, CreatePublicKeyCredentialRequest(options)) }
        return (response as? CreatePublicKeyCredentialResponse)?.registrationResponseJson ?: throw unavailable()
    }

    override suspend fun get(options: String): String {
        val host = activity() ?: throw unavailable()
        val request = GetCredentialRequest(listOf(GetPublicKeyCredentialOption(options)))
        val response = getting { CredentialManager.create(host).getCredential(host, request) }
        return (response.credential as? PublicKeyCredential)?.authenticationResponseJson ?: throw unavailable()
    }

    private inline fun <T> creating(block: () -> T): T =
        try {
            block()
        } catch (failure: CreateCredentialException) {
            throw Problem(PASSKEY_FAILED, 0, failure.type, cause = failure)
        }

    private inline fun <T> getting(block: () -> T): T =
        try {
            block()
        } catch (failure: GetCredentialException) {
            throw Problem(PASSKEY_FAILED, 0, failure.type, cause = failure)
        }

    private fun unavailable() = Problem(PASSKEY_FAILED, 0, "No passkey available")
}

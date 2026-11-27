package dev.acpdk.backend.platform

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.CoreCrypto.CC_SHA256
import platform.CoreCrypto.CC_SHA256_DIGEST_LENGTH
import platform.DeviceCheck.DCAppAttestService
import kotlin.coroutines.resume

public class IosAttestation : DeviceAttestation {
    private val service = DCAppAttestService.sharedService
    override val platform: String = "apple"

    override suspend fun prove(challenge: String): String? {
        val key = if (service.isSupported()) newKey() else null
        val attestation = key?.let { attest(it, sha256(challenge.encodeToByteArray())) }
        return attestation?.let { WebAuthnJson.encode(it.toByteArray()) }
    }

    private suspend fun newKey(): String? =
        suspendCancellableCoroutine { continuation ->
            service.generateKeyWithCompletionHandler { key, _ -> continuation.resume(key) }
        }

    private suspend fun attest(key: String, hash: ByteArray) =
        suspendCancellableCoroutine { continuation ->
            service.attestKey(key, hash.toNSData()) { attestation, _ -> continuation.resume(attestation) }
        }
}

@OptIn(ExperimentalForeignApi::class)
private fun sha256(bytes: ByteArray): ByteArray {
    val digest = ByteArray(CC_SHA256_DIGEST_LENGTH)
    bytes.usePinned { input ->
        digest.usePinned { output -> CC_SHA256(input.addressOf(0), bytes.size.convert(), output.addressOf(0).reinterpret()) }
    }
    return digest
}

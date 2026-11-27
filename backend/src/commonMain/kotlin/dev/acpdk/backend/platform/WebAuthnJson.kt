package dev.acpdk.backend.platform

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlin.io.encoding.Base64

internal object WebAuthnJson {
    private val base64 = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)

    fun decode(text: String): ByteArray = base64.decode(text)

    fun encode(bytes: ByteArray): String = base64.encode(bytes).trimEnd('=')

    fun text(json: JsonObject, vararg path: String): String? {
        var node: JsonObject = json
        path.dropLast(1).forEach { node = node[it]?.jsonObject ?: return null }
        return (node[path.last()] as? JsonPrimitive)?.contentOrNull
    }

    fun credentialIds(json: JsonObject, field: String): List<ByteArray> =
        json[field]?.jsonArray?.mapNotNull { (it.jsonObject["id"] as? JsonPrimitive)?.contentOrNull?.let(::decode) }.orEmpty()

    fun registration(id: ByteArray, clientData: ByteArray, attestation: ByteArray): String =
        buildJsonObject {
            put("id", encode(id))
            put("rawId", encode(id))
            put("type", "public-key")
            put("response", buildJsonObject {
                put("clientDataJSON", encode(clientData))
                put("attestationObject", encode(attestation))
            })
            put("extensions", buildJsonObject {})
        }.toString()

    fun assertion(
        id: ByteArray,
        clientData: ByteArray,
        authenticatorData: ByteArray,
        signature: ByteArray,
        userHandle: ByteArray?,
    ): String =
        buildJsonObject {
            put("id", encode(id))
            put("rawId", encode(id))
            put("type", "public-key")
            put("response", buildJsonObject {
                put("clientDataJSON", encode(clientData))
                put("authenticatorData", encode(authenticatorData))
                put("signature", encode(signature))
                userHandle?.let { put("userHandle", encode(it)) }
            })
            put("extensions", buildJsonObject {})
        }.toString()
}

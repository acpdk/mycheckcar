package dev.acpdk.net

import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.json.JsonElement

public interface ApiTransport {
    public suspend fun <T> send(
        method: String,
        path: String,
        pathParameters: Map<String, String>,
        query: Map<String, String?>,
        body: JsonElement?,
        response: DeserializationStrategy<T>,
    ): T

    public fun <T> encode(serializer: SerializationStrategy<T>, value: T): JsonElement
}

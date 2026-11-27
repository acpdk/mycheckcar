package dev.acpdk.net

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.URLBuilder
import io.ktor.http.appendPathSegments
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject

public class Http(
    engine: HttpClientEngine,
    private val origin: String,
    private val userAgent: String,
    private val headers: suspend () -> Map<String, String> = { emptyMap() },
    private val onProblem: suspend (Problem) -> Unit = {},
    private val recover: suspend (Problem) -> Boolean = { false },
) : ApiTransport {
    private val client =
        HttpClient(engine) {
            expectSuccess = false
            followRedirects = false
            install(HttpTimeout) {
                connectTimeoutMillis = CONNECT_TIMEOUT
                requestTimeoutMillis = REQUEST_TIMEOUT
            }
        }

    override suspend fun <T> send(
        method: String,
        path: String,
        pathParameters: Map<String, String>,
        query: Map<String, String?>,
        body: JsonElement?,
        response: DeserializationStrategy<T>,
    ): T =
        try {
            attempt(method, path, pathParameters, query, body, response)
        } catch (problem: Problem) {
            if (problem.status == 0 || !recover(problem)) throw problem
            attempt(method, path, pathParameters, query, body, response)
        }

    private suspend fun <T> attempt(
        method: String,
        path: String,
        pathParameters: Map<String, String>,
        query: Map<String, String?>,
        body: JsonElement?,
        response: DeserializationStrategy<T>,
    ): T {
        val url = url(path, pathParameters, query)
        val extra = headers()
        val reply =
            try {
                client.request(url) {
                    this.method = HttpMethod.parse(method)
                    header(HttpHeaders.UserAgent, userAgent)
                    header(HttpHeaders.Accept, "application/json")
                    extra.forEach { (name, value) -> header(name, value) }
                    if (body != null) {
                        contentType(ContentType.Application.Json)
                        setBody(JSON.encodeToString(JsonElement.serializer(), body))
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: IOException) {
                throw Problem(Problem.NETWORK, 0, failure.message ?: "Network error", cause = failure)
            }
        return read(reply, response)
    }

    override fun <T> encode(serializer: SerializationStrategy<T>, value: T): JsonElement = JSON.encodeToJsonElement(serializer, value)

    private suspend fun <T> read(reply: HttpResponse, response: DeserializationStrategy<T>): T {
        val text = reply.bodyAsText()
        if (!reply.status.isSuccess()) {
            val problem = problem(reply, text)
            onProblem(problem)
            throw problem
        }
        return decode(response, text.ifBlank { "{}" }, reply.status.value)
    }

    private fun <T> decode(response: DeserializationStrategy<T>, text: String, status: Int): T =
        try {
            JSON.decodeFromString(response, text)
        } catch (malformed: SerializationException) {
            throw Problem(Problem.MALFORMED, status, malformed.message ?: "Malformed response", cause = malformed)
        } catch (malformed: IllegalArgumentException) {
            throw Problem(Problem.MALFORMED, status, malformed.message ?: "Malformed response", cause = malformed)
        }

    private fun problem(reply: HttpResponse, text: String): Problem {
        val fields = runCatching { JSON.parseToJsonElement(text).jsonObject }.getOrNull()
        fun field(name: String) = (fields?.get(name) as? JsonPrimitive)?.contentOrNull
        return Problem(
            type = field("type") ?: "about:blank",
            status = (fields?.get("status") as? JsonPrimitive)?.intOrNull ?: reply.status.value,
            title = field("title") ?: reply.status.description,
            detail = field("detail"),
            retryAfterSeconds = reply.headers[HttpHeaders.RetryAfter]?.toLongOrNull(),
            requestId = reply.headers[REQUEST_ID],
        )
    }

    private fun url(path: String, pathParameters: Map<String, String>, query: Map<String, String?>): String {
        val builder = URLBuilder(origin)
        path.trim('/').split('/').forEach { segment ->
            val name = segment.removeSurrounding("{", "}")
            val value = if (name != segment) pathParameters[name] ?: error("Missing path parameter $name") else segment
            builder.appendPathSegments(value)
        }
        query.forEach { (name, value) -> if (value != null) builder.parameters.append(name, value) }
        return builder.buildString()
    }

    private companion object {
        const val CONNECT_TIMEOUT = 5_000L
        const val REQUEST_TIMEOUT = 15_000L
        const val REQUEST_ID = "x-request-id"
        val JSON = Json { ignoreUnknownKeys = true }
    }
}

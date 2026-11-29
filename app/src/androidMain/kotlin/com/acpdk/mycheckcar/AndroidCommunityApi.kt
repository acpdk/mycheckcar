package com.acpdk.mycheckcar

import com.acpdk.mycheckcar.community.CommunityApi
import com.acpdk.mycheckcar.community.Fetched
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

internal class AndroidCommunityApi(private val origin: String) : CommunityApi {
    override suspend fun report(json: String): Int =
        call(CommunityApi.REPORTS) { connection ->
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.outputStream.use { it.write(json.encodeToByteArray()) }
            connection.responseCode
        }

    override suspend fun knowledge(etag: String?): Fetched =
        call(CommunityApi.KNOWLEDGE) { connection ->
            etag?.let { connection.setRequestProperty("If-None-Match", it) }
            val status = connection.responseCode
            val body = if (status == CommunityApi.OK) connection.inputStream.use { it.readBytes().decodeToString() } else null
            Fetched(status, connection.getHeaderField("ETag"), body)
        }

    private suspend fun <T> call(path: String, block: (HttpURLConnection) -> T): T =
        withContext(Dispatchers.IO) {
            val connection = URL(origin + path).openConnection() as HttpURLConnection
            connection.connectTimeout = TIMEOUT
            connection.readTimeout = TIMEOUT
            connection.useCaches = false
            connection.setRequestProperty("Accept", "application/json")
            try {
                block(connection)
            } finally {
                connection.disconnect()
            }
        }

    private companion object {
        const val TIMEOUT = 15_000
    }
}

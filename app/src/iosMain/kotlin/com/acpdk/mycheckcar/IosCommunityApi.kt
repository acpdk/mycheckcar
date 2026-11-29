package com.acpdk.mycheckcar

import com.acpdk.mycheckcar.community.CommunityApi
import com.acpdk.mycheckcar.community.Fetched
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSData
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSMutableURLRequest
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequestReloadIgnoringLocalCacheData
import platform.Foundation.NSURLSession
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataTaskWithRequest
import platform.Foundation.dataUsingEncoding
import platform.Foundation.setHTTPBody
import platform.Foundation.setHTTPMethod
import platform.Foundation.setValue
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal class IosCommunityApi(private val origin: String) : CommunityApi {
    override suspend fun report(json: String): Int {
        val request = request(CommunityApi.REPORTS)
        request.setHTTPMethod("POST")
        request.setValue("application/json", forHTTPHeaderField = "Content-Type")
        request.setHTTPBody(utf8(json))
        return send(request).first
    }

    override suspend fun knowledge(etag: String?): Fetched {
        val request = request(CommunityApi.KNOWLEDGE)
        etag?.let { request.setValue(it, forHTTPHeaderField = "If-None-Match") }
        val (status, response, data) = send(request)
        val body = if (status == CommunityApi.OK) data?.let(::text) else null
        return Fetched(status, response?.allHeaderFields?.get("Etag") as? String, body)
    }

    private fun request(path: String): NSMutableURLRequest {
        val url = requireNotNull(NSURL.URLWithString(origin + path))
        return NSMutableURLRequest(uRL = url, cachePolicy = NSURLRequestReloadIgnoringLocalCacheData, timeoutInterval = TIMEOUT).apply {
            setValue("application/json", forHTTPHeaderField = "Accept")
        }
    }

    private suspend fun send(request: NSMutableURLRequest): Triple<Int, NSHTTPURLResponse?, NSData?> =
        suspendCancellableCoroutine { continuation ->
            val task =
                NSURLSession.sharedSession.dataTaskWithRequest(request) { data, response, error ->
                    if (error != null) {
                        continuation.resumeWithException(IllegalStateException(error.localizedDescription))
                    } else {
                        val http = response as? NSHTTPURLResponse
                        continuation.resume(Triple(http?.statusCode?.toInt() ?: 0, http, data))
                    }
                }
            continuation.invokeOnCancellation { task.cancel() }
            task.resume()
        }

    @OptIn(BetaInteropApi::class)
    private fun utf8(text: String): NSData? = NSString.create(string = text).dataUsingEncoding(NSUTF8StringEncoding)

    @OptIn(ExperimentalForeignApi::class)
    private fun text(data: NSData): String {
        val bytes = ByteArray(data.length.toInt())
        if (bytes.isNotEmpty()) bytes.usePinned { platform.posix.memcpy(it.addressOf(0), data.bytes, data.length) }
        return bytes.decodeToString()
    }

    private companion object {
        const val TIMEOUT = 15.0
    }
}

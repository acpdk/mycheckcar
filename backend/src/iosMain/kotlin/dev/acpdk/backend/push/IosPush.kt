package dev.acpdk.backend.push

import dev.acpdk.backend.platform.toByteArray
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import platform.Foundation.NSData
import platform.UIKit.UIApplication
import platform.UIKit.registerForRemoteNotifications
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform

public class IosPush : PushPlatform {
    private val center = UNUserNotificationCenter.currentNotificationCenter()
    private val tokens = MutableSharedFlow<String>(replay = 1)
    override val platform: String = "apns"

    @OptIn(ExperimentalNativeApi::class)
    override val sandbox: Boolean = Platform.isDebugBinary
    override val refreshed: Flow<String> = tokens.asSharedFlow()

    public fun received(token: NSData) {
        tokens.tryEmit(token.toByteArray().joinToString("") { (it.toInt() and BYTE).toString(HEX).padStart(2, '0') })
    }

    override suspend fun allowed(): Boolean =
        suspendCancellableCoroutine { continuation ->
            center.getNotificationSettingsWithCompletionHandler { settings ->
                continuation.resume(settings?.authorizationStatus in GRANTED)
            }
        }

    override suspend fun ask(): Boolean =
        suspendCancellableCoroutine { continuation ->
            val options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge
            center.requestAuthorizationWithOptions(options) { granted, _ -> continuation.resume(granted) }
        }

    override suspend fun token(): String? {
        withContext(Dispatchers.Main) { UIApplication.sharedApplication.registerForRemoteNotifications() }
        return withTimeoutOrNull(WAIT) { tokens.first() }
    }

    private companion object {
        const val BYTE = 0xff
        const val HEX = 16
        const val WAIT = 10_000L
        val GRANTED = setOf(UNAuthorizationStatusAuthorized, UNAuthorizationStatusProvisional, UNAuthorizationStatusEphemeral)
    }
}

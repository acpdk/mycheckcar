package com.acpdk.mycheckcar

import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.reminders.Notice
import com.acpdk.mycheckcar.reminders.Notifier
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationPresentationOptionBanner
import platform.UserNotifications.UNNotificationPresentationOptionList
import platform.UserNotifications.UNNotificationPresentationOptions
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationResponse
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.UserNotifications.UNUserNotificationCenterDelegateProtocol
import platform.darwin.NSObject
import kotlin.coroutines.resume

internal class IosNotifier : Notifier {
    private val center get() = UNUserNotificationCenter.currentNotificationCenter()

    override suspend fun allowed(): Boolean =
        suspendCancellableCoroutine { continuation ->
            center.getNotificationSettingsWithCompletionHandler { settings ->
                val status = settings?.authorizationStatus
                continuation.resume(status == UNAuthorizationStatusAuthorized || status == UNAuthorizationStatusProvisional)
            }
        }

    override suspend fun allow(): Boolean =
        suspendCancellableCoroutine { continuation ->
            center.requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { granted, _ ->
                continuation.resume(granted)
            }
        }

    override fun schedule(channel: String, notices: List<Notice>) {
        center.removeAllPendingNotificationRequests()
        notices.forEach { notice ->
            val content =
                UNMutableNotificationContent().apply {
                    setTitle(notice.title)
                    setBody(notice.body)
                    setSound(UNNotificationSound.defaultSound)
                    setUserInfo(mapOf<Any?, Any?>(LINK to Notifier.LINK))
                }
            val day = Day(notice.epochDay)
            val date =
                NSDateComponents().apply {
                    setYear(day.year.toLong())
                    setMonth(day.month.toLong())
                    setDay(day.dayOfMonth.toLong())
                    setHour(Notifier.HOUR.toLong())
                }
            val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(date, repeats = false)
            center.addNotificationRequest(UNNotificationRequest.requestWithIdentifier(notice.key, content, trigger), null)
        }
    }

    internal companion object {
        const val LINK = "link"
    }
}

internal class NotificationTaps(private val open: (String) -> Boolean) : NSObject(), UNUserNotificationCenterDelegateProtocol {
    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        didReceiveNotificationResponse: UNNotificationResponse,
        withCompletionHandler: () -> Unit,
    ) {
        (didReceiveNotificationResponse.notification.request.content.userInfo[IosNotifier.LINK] as? String)?.let(open)
        withCompletionHandler()
    }

    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        willPresentNotification: UNNotification,
        withCompletionHandler: (UNNotificationPresentationOptions) -> Unit,
    ) {
        withCompletionHandler(UNNotificationPresentationOptionBanner or UNNotificationPresentationOptionList)
    }
}

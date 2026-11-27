package dev.acpdk.backend.push

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dev.acpdk.backend.i18n.backendMessagesFor
import dev.acpdk.core.i18n.Language
import dev.acpdk.core.i18n.LanguageChoice
import java.util.Locale

internal object Notifications {
    private const val CHANNEL = "updates"

    fun channel(context: Context) {
        val messages = backendMessagesFor(language())
        val channel =
            NotificationChannelCompat
                .Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(messages.notificationChannel)
                .build()
        NotificationManagerCompat.from(context).createNotificationChannel(channel)
    }

    fun show(context: Context, kind: String, linksHost: String) {
        val manager = NotificationManagerCompat.from(context)
        val text = backendMessagesFor(language()).notifications[kind]
        val permitted =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (text == null || !permitted || !manager.areNotificationsEnabled()) return
        channel(context)
        val open =
            context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
                action = Intent.ACTION_VIEW
                data = Push.link(linksHost, kind)?.let(Uri::parse)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        val tap = open?.let { PendingIntent.getActivity(context, kind.hashCode(), it, PendingIntent.FLAG_IMMUTABLE) }
        val notification =
            NotificationCompat
                .Builder(context, CHANNEL)
                .setSmallIcon(context.applicationInfo.icon)
                .setContentTitle(context.applicationInfo.loadLabel(context.packageManager))
                .setContentText(text)
                .setContentIntent(tap)
                .setAutoCancel(true)
                .build()
        manager.notify(kind.hashCode(), notification)
    }

    private fun language(): Language = Language.of(LanguageChoice.System, Locale.getDefault().language)
}

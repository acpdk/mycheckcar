package com.acpdk.mycheckcar.android

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.acpdk.mycheckcar.reminders.Notice
import com.acpdk.mycheckcar.reminders.Notifier
import kotlinx.coroutines.CompletableDeferred
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class AndroidNotifier(context: Context, private val activity: () -> Activity?) : Notifier {
    private val app = context.applicationContext
    private val notifications = app.getSystemService(NotificationManager::class.java)

    override suspend fun allowed(): Boolean = permitted() && notifications.areNotificationsEnabled()

    override suspend fun allow(): Boolean {
        if (allowed()) return true
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || permitted()) return false
        val host = activity() as? ComponentActivity ?: return false
        val answer = CompletableDeferred<Boolean>()
        val launcher =
            host.activityResultRegistry.register(REQUEST, ActivityResultContracts.RequestPermission()) { granted ->
                answer.complete(granted)
            }
        return try {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            answer.await() && allowed()
        } finally {
            launcher.unregister()
        }
    }

    override fun schedule(channel: String, notices: List<Notice>) {
        notifications.createNotificationChannel(NotificationChannel(CHANNEL, channel, NotificationManager.IMPORTANCE_DEFAULT))
        val stored = Alarms.load(app)
        stored.forEach { Alarms.cancel(app, it) }
        Alarms.save(app, notices)
        notices.forEach { Alarms.set(app, it) }
    }

    private fun permitted() =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    companion object {
        const val CHANNEL = "reminders"
        private const val REQUEST = "notifications"
    }
}

internal object Alarms {
    private const val FILE = "reminder_alarms"
    private const val KEY = "notices"
    const val EXTRA_KEY = "key"
    const val EXTRA_TITLE = "title"
    const val EXTRA_BODY = "body"

    fun load(context: Context): List<Notice> {
        val text = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null) ?: return emptyList()
        val array = runCatching { JSONArray(text) }.getOrNull() ?: return emptyList()
        return (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            Notice(item.getString("key"), item.getLong("day"), item.getString("title"), item.getString("body"))
        }
    }

    fun save(context: Context, notices: List<Notice>) {
        val array = JSONArray()
        notices.forEach { array.put(JSONObject().put("key", it.key).put("day", it.epochDay).put("title", it.title).put("body", it.body)) }
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply()
    }

    fun set(context: Context, notice: Notice) {
        val at = LocalDate.ofEpochDay(notice.epochDay).atTime(LocalTime.of(Notifier.HOUR, 0)).atZone(ZoneId.systemDefault())
        val millis = at.toInstant().toEpochMilli()
        if (millis <= System.currentTimeMillis()) return
        context.getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, intent(context, notice))
    }

    fun cancel(context: Context, notice: Notice) {
        context.getSystemService(AlarmManager::class.java).cancel(intent(context, notice))
    }

    private fun intent(context: Context, notice: Notice): PendingIntent {
        val intent =
            Intent(context, ReminderAlarmReceiver::class.java)
                .setAction(notice.key)
                .putExtra(EXTRA_KEY, notice.key)
                .putExtra(EXTRA_TITLE, notice.title)
                .putExtra(EXTRA_BODY, notice.body)
        return PendingIntent.getBroadcast(context, notice.key.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }
}

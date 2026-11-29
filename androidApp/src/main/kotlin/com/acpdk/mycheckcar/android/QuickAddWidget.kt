package com.acpdk.mycheckcar.android

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.net.Uri
import android.widget.RemoteViews
import com.acpdk.mycheckcar.AppGraph
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Entry
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.Stats
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.log.QuickAdd
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class QuickAddWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val app = context.applicationContext as MainApplication
        val pending = goAsync()
        app.scope.launch {
            try {
                Launchers(app).refresh(app.graph.store.current.first(), app.graph.store.currentEntries.first())
            } finally {
                pending.finish()
            }
        }
    }
}

internal class Launchers(private val context: Context) {
    fun follow(graph: AppGraph, scope: CoroutineScope) {
        scope.launch {
            combine(graph.store.current, graph.store.currentEntries) { vehicle, entries -> vehicle to entries }
                .collect { (vehicle, entries) -> refresh(vehicle, entries) }
        }
    }

    fun refresh(vehicle: Vehicle?, entries: List<Entry>) {
        widgets(vehicle, entries)
        shortcut(vehicle)
    }

    private fun widgets(vehicle: Vehicle?, entries: List<Entry>) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, QuickAddWidget::class.java))
        if (ids.isEmpty()) return
        val electric = vehicle?.fuel?.electric == true
        val views = RemoteViews(context.packageName, R.layout.widget_refuel)
        views.setTextViewText(R.id.widget_vehicle, vehicle?.name ?: context.getString(R.string.widget_empty))
        views.setTextViewText(R.id.widget_detail, vehicle?.let { detail(it, entries) }.orEmpty())
        views.setTextViewText(R.id.widget_add, context.getString(if (electric) R.string.widget_charge else R.string.widget_refuel))
        views.setOnClickPendingIntent(R.id.widget_root, open(null, OPEN))
        views.setOnClickPendingIntent(R.id.widget_add, open(vehicle?.let { QuickAdd.refuel(electric) }, ADD))
        manager.updateAppWidget(ids, views)
    }

    private fun detail(vehicle: Vehicle, entries: List<Entry>): String {
        val summary = Stats.summary(entries, Day(LocalDate.now().toEpochDay()))
        val electric = vehicle.fuel.electric
        val consumption = (if (electric) summary.charging else summary.consumption)?.per100?.let { vehicle.units.economy(it, electric) }
        val unit = vehicle.units.economyLabel(electric)
        val last = entries.filter { it.kind == EntryKind.Refuel }.maxByOrNull { it.day }?.day
        val parts =
            listOfNotNull(
                consumption?.let { String.format(Locale.getDefault(), "%.1f %s", it, unit) }
                    ?: context.getString(R.string.widget_no_consumption),
                last?.let { context.getString(R.string.widget_last, LocalDate.ofEpochDay(it.epochDay).format(DAY)) },
            )
        return parts.joinToString(" · ")
    }

    private fun shortcut(vehicle: Vehicle?) {
        val shortcuts = context.getSystemService(ShortcutManager::class.java) ?: return
        if (vehicle == null) {
            shortcuts.removeAllDynamicShortcuts()
            return
        }
        val electric = vehicle.fuel.electric
        val label = context.getString(if (electric) R.string.shortcut_charge else R.string.shortcut_refuel)
        val shortcut =
            ShortcutInfo.Builder(context, SHORTCUT)
                .setShortLabel(label)
                .setLongLabel(label)
                .setIcon(Icon.createWithResource(context, R.drawable.ic_shortcut_add))
                .setIntent(intent(QuickAdd.refuel(electric)))
                .build()
        shortcuts.dynamicShortcuts = listOf(shortcut)
    }

    private fun open(link: String?, request: Int): PendingIntent =
        PendingIntent.getActivity(context, request, intent(link), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun intent(link: String?): Intent =
        Intent(context, MainActivity::class.java)
            .setAction(if (link != null) Intent.ACTION_VIEW else Intent.ACTION_MAIN)
            .apply { link?.let { data = Uri.parse(it) } }
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)

    private companion object {
        const val OPEN = 1
        const val ADD = 2
        const val SHORTCUT = "quick-add"
        val DAY: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM")
    }
}

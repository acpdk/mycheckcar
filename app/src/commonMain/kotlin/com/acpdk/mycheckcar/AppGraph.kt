package com.acpdk.mycheckcar

import app.cash.sqldelight.db.SqlDriver
import com.acpdk.mycheckcar.backup.BackupFeature
import com.acpdk.mycheckcar.backup.FilePicker
import androidx.compose.ui.text.intl.Locale
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.community.Community
import com.acpdk.mycheckcar.community.CommunityApi
import com.acpdk.mycheckcar.community.CommunityFeature
import com.acpdk.mycheckcar.garage.GarageFeature
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.log.LogFeature
import com.acpdk.mycheckcar.reminders.Notifier
import com.acpdk.mycheckcar.reminders.RemindersFeature
import com.acpdk.mycheckcar.stats.StatsFeature
import com.acpdk.mycheckcar.support.SupportFeature
import dev.acpdk.core.AppInfo
import dev.acpdk.core.Product
import dev.acpdk.core.links.Links
import dev.acpdk.core.platform.Sharing
import dev.acpdk.core.shell.ShellPreferences
import dev.acpdk.core.storage.Preferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlin.time.Clock

public class AppGraph(
    driver: SqlDriver,
    public val preferences: Preferences,
    public val info: AppInfo,
    sharing: Sharing,
    files: FilePicker,
    notifier: Notifier,
    communityApi: CommunityApi?,
    today: () -> Long,
) {
    public val links: Links = Links()
    private val brand = ProductConfig.brand
    private val database = AppDatabase(driver)
    public val store: GarageStore =
        GarageStore(database, preferences, Dispatchers.IO, { Clock.System.now().toEpochMilliseconds() }) { Day(today()) }
    public val community: Community? =
        communityApi?.let { api ->
            Community(
                database,
                store,
                preferences,
                api,
                Dispatchers.IO,
                country = { Locale.current.region.takeIf { it.length == 2 } },
                app = info.version,
            )
        }

    private val reminders = RemindersFeature(store, preferences, notifier)

    public val product: Product =
        Product(
            brand,
            listOf(
                LogFeature(store),
                StatsFeature(store, community),
                reminders,
                GarageFeature(store),
            ) + listOfNotNull(community?.let { CommunityFeature(it, store, ProductConfig.legal.privacyPolicy, ProductConfig.CONTACT) }) +
                listOf(
                SupportFeature(),
                BackupFeature(store, sharing, files, ::deleteAll),
            ),
            ProductConfig.legal,
            LICENCES,
        )

    public fun openLink(uri: String): Boolean = links.open(uri)

    public suspend fun deleteAll() {
        store.deleteAll()
        community?.deleteAll()
        reminders.reset()
        preferences.set(ShellPreferences.theme, ShellPreferences.theme.default)
        preferences.set(ShellPreferences.language, ShellPreferences.language.default)
    }
}

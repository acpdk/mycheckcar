package com.example.app

import app.cash.sqldelight.db.SqlDriver
import com.example.app.notes.NotesFeature
import com.example.app.notes.NotesStore
import dev.acpdk.backend.BackendConnection
import dev.acpdk.backend.BackendFeature
import dev.acpdk.core.AppInfo
import dev.acpdk.core.Product
import dev.acpdk.core.links.Links
import dev.acpdk.core.storage.Preferences
import dev.acpdk.kit.DkApp
import dev.acpdk.kit.DkBrand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlin.time.Clock

public class AppGraph(
    driver: SqlDriver,
    public val preferences: Preferences,
    public val info: AppInfo,
    connection: BackendConnection?,
) {
    public val links: Links = Links()
    private val brand = DkBrand("Notes", "No", DkApp.Notes.claro, DkApp.Notes.oscuro, family = null)
    private val database = AppDatabase(driver)
    private val notes = NotesStore(database.noteQueries, Dispatchers.IO) { Clock.System.now().toEpochMilliseconds() }
    private val backend =
        connection?.let { BackendFeature.create(it, preferences, info, brand.name, PRIVACY_POLICY_VERSION) }

    public val product: Product = Product(brand, listOfNotNull(NotesFeature(notes), backend))

    public fun openLink(uri: String): Boolean = links.open(uri)
}

private const val PRIVACY_POLICY_VERSION = "2026-11-25"

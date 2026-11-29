package com.acpdk.mycheckcar

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import dev.acpdk.core.AppInfo
import dev.acpdk.core.platform.Sharing
import dev.acpdk.core.storage.Preferences
import java.nio.file.Files

fun memoryDriver(): JdbcSqliteDriver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { AppDatabase.Schema.create(it) }

fun memoryPreferences(): Preferences = Preferences.at(Files.createTempDirectory("app").resolve("app.preferences_pb").toString())

class SharedFiles : Sharing {
    val files = mutableMapOf<String, ByteArray>()

    override suspend fun share(fileName: String, mimeType: String, bytes: ByteArray) {
        files[fileName] = bytes
    }
}

const val TODAY = 20_786L

fun testGraph(driver: SqlDriver = memoryDriver(), sharing: Sharing = SharedFiles()): AppGraph =
    AppGraph(driver, memoryPreferences(), AppInfo("com.acpdk.mycheckcar", "0.1.0", "Test"), sharing) { TODAY }

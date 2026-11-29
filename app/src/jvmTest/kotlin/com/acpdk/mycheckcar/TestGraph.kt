package com.acpdk.mycheckcar

import app.cash.sqldelight.db.SqlDriver
import dev.acpdk.backend.BackendConnection
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import dev.acpdk.core.AppInfo
import dev.acpdk.core.storage.Preferences
import java.nio.file.Files

fun memoryDriver(): JdbcSqliteDriver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY).also { AppDatabase.Schema.create(it) }

fun testGraph(driver: SqlDriver = memoryDriver(), connection: BackendConnection? = null): AppGraph =
    AppGraph(
        driver,
        Preferences.at(Files.createTempDirectory("app").resolve("app.preferences_pb").toString()),
        AppInfo("com.acpdk.mycheckcar", "0.1.0", "Test"),
        connection,
    )

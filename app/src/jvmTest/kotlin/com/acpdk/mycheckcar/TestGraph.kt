package com.acpdk.mycheckcar

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.acpdk.mycheckcar.backup.FilePicker
import com.acpdk.mycheckcar.community.CommunityApi
import com.acpdk.mycheckcar.reminders.Notice
import com.acpdk.mycheckcar.reminders.Notifier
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

class PickedFile(var bytes: ByteArray? = null) : FilePicker {
    override suspend fun open(mimeTypes: List<String>): ByteArray? = bytes
}

class ScheduledNotices(var allowed: Boolean = true) : Notifier {
    var notices: List<Notice> = emptyList()
    var channel: String = ""

    override suspend fun allowed(): Boolean = allowed

    var asked = 0

    override suspend fun allow(): Boolean {
        asked++
        return allowed
    }

    override fun schedule(channel: String, notices: List<Notice>) {
        this.channel = channel
        this.notices = notices
    }
}

fun testGraph(
    driver: SqlDriver = memoryDriver(),
    sharing: Sharing = SharedFiles(),
    notifier: Notifier = ScheduledNotices(),
    community: CommunityApi? = null,
    files: FilePicker = PickedFile(),
): AppGraph =
    AppGraph(driver, memoryPreferences(), AppInfo("com.acpdk.mycheckcar", "0.1.0", "Test"), sharing, files, notifier, community) { TODAY }

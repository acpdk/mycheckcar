package com.acpdk.mycheckcar.reminders

public data class Notice(val key: String, val epochDay: Long, val title: String, val body: String)

public interface Notifier {
    public suspend fun allowed(): Boolean

    public suspend fun allow(): Boolean

    public fun schedule(channel: String, notices: List<Notice>)

    public companion object {
        public const val HOUR: Int = 9
        public const val LINK: String = "https://mycheckcar.app/reminders"
    }
}

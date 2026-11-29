package com.acpdk.mycheckcar.community

public data class Fetched(val status: Int, val etag: String?, val body: String?)

public interface CommunityApi {
    public suspend fun report(json: String): Int

    public suspend fun knowledge(etag: String?): Fetched

    public companion object {
        public const val REPORTS: String = "/v1/reports"
        public const val KNOWLEDGE: String = "/v1/knowledge"
        public const val ACCEPTED: Int = 202
        public const val OK: Int = 200
        public const val NOT_MODIFIED: Int = 304
        public const val NOTHING_YET: Int = 204
    }
}

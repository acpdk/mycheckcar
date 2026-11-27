package dev.acpdk.net

public class Problem(
    public val type: String,
    public val status: Int,
    public val title: String,
    public val detail: String? = null,
    public val retryAfterSeconds: Long? = null,
    public val requestId: String? = null,
    cause: Throwable? = null,
) : Exception("$status $type${detail?.let { ": $it" }.orEmpty()}", cause) {
    public fun isType(name: String): Boolean = type == "/problems/$name"

    public companion object {
        public const val NETWORK: String = "/problems/network"
        public const val MALFORMED: String = "/problems/malformed-response"
    }
}

package dev.acpdk.core.links

public class Link private constructor(
    public val host: String,
    public val path: String,
    public val query: Map<String, String>,
    public val fragment: Map<String, String>,
) {
    override fun toString(): String = "https://$host$path"

    public companion object {
        private val URI = Regex("^https://([A-Za-z0-9.-]+)(?::\\d+)?(/[^?#]*)?(?:\\?([^#]*))?(?:#(.*))?$")

        public fun parse(uri: String): Link? {
            val match = URI.matchEntire(uri.trim()) ?: return null
            val groups = match.groupValues
            return Link(groups[HOST].lowercase(), groups[PATH].ifEmpty { "/" }, parameters(groups[QUERY]), parameters(groups[FRAGMENT]))
        }

        private fun parameters(text: String): Map<String, String> =
            text
                .split('&')
                .filter { it.isNotEmpty() }
                .associate { pair ->
                    val name = pair.substringBefore('=')
                    decode(name) to decode(pair.substringAfter('=', ""))
                }

        private fun decode(text: String): String {
            val out = StringBuilder()
            val bytes = mutableListOf<Byte>()
            fun flush() {
                if (bytes.isNotEmpty()) out.append(bytes.toByteArray().decodeToString())
                bytes.clear()
            }
            var index = 0
            while (index < text.length) {
                val char = text[index]
                val escapable = char == '%' && index + 2 <= text.lastIndex
                val escaped = if (escapable) text.substring(index + 1, index + ESCAPE).toIntOrNull(HEX) else null
                if (escaped != null) {
                    bytes += escaped.toByte()
                    index += ESCAPE
                } else {
                    flush()
                    out.append(if (char == '+') ' ' else char)
                    index++
                }
            }
            flush()
            return out.toString()
        }

        private const val HEX = 16
        private const val ESCAPE = 3
        private const val HOST = 1
        private const val PATH = 2
        private const val QUERY = 3
        private const val FRAGMENT = 4
    }
}

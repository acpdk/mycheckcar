package com.acpdk.mycheckcar.community

public sealed interface Json {
    public data class Obj(val fields: Map<String, Json>) : Json {
        public operator fun get(name: String): Json? = fields[name]

        public fun string(name: String): String? = (fields[name] as? Str)?.value

        public fun number(name: String): Double? = (fields[name] as? Num)?.value

        public fun long(name: String): Long? = number(name)?.toLong()

        public fun bool(name: String): Boolean? = (fields[name] as? Bool)?.value

        public fun list(name: String): List<Json> = (fields[name] as? Arr)?.items.orEmpty()

        public fun obj(name: String): Obj? = fields[name] as? Obj
    }

    public data class Arr(val items: List<Json>) : Json

    public data class Str(val value: String) : Json

    public data class Num(val value: Double) : Json

    public data class Bool(val value: Boolean) : Json

    public data object Null : Json

    public companion object {
        public fun parse(text: String): Json = Reader(text).document()

        public fun obj(vararg fields: Pair<String, Any?>): String =
            fields.filter { it.second != null }.joinToString(",", "{", "}") { (name, value) -> "${quote(name)}:${encode(value)}" }

        private fun encode(value: Any?): String =
            when (value) {
                is Raw -> value.text
                is String -> quote(value)
                is Boolean, is Int, is Long -> value.toString()
                else -> throw IllegalArgumentException("Cannot encode $value")
            }

        public fun quote(text: String): String =
            buildString {
                append('"')
                text.forEach { char ->
                    when {
                        char == '"' -> append("\\\"")
                        char == '\\' -> append("\\\\")
                        char == '\n' -> append("\\n")
                        char == '\r' -> append("\\r")
                        char == '\t' -> append("\\t")
                        char < ' ' -> append("\\u").append(char.code.toString(HEX).padStart(UNICODE, '0'))
                        else -> append(char)
                    }
                }
                append('"')
            }

        private const val HEX = 16
        private const val UNICODE = 4
    }

    public class Raw(public val text: String)
}

private class Reader(private val text: String) {
    private var at = 0

    fun document(): Json {
        val value = value()
        space()
        require(at == text.length) { "Trailing characters at $at" }
        return value
    }

    private fun value(): Json {
        space()
        require(at < text.length) { "Unexpected end" }
        return when (val char = text[at]) {
            '{' -> obj()
            '[' -> arr()
            '"' -> Json.Str(string())
            't' -> word("true", Json.Bool(true))
            'f' -> word("false", Json.Bool(false))
            'n' -> word("null", Json.Null)
            else -> if (char == '-' || char.isDigit()) number() else throw IllegalArgumentException("Unexpected $char at $at")
        }
    }

    private fun obj(): Json.Obj {
        at++
        val fields = linkedMapOf<String, Json>()
        space()
        if (peek('}')) return Json.Obj(fields)
        do {
            space()
            val name = string()
            space()
            expect(':')
            fields[name] = value()
            space()
        } while (next(','))
        expect('}')
        return Json.Obj(fields)
    }

    private fun arr(): Json.Arr {
        at++
        val items = mutableListOf<Json>()
        space()
        if (peek(']')) return Json.Arr(items)
        do {
            items += value()
            space()
        } while (next(','))
        expect(']')
        return Json.Arr(items)
    }

    private fun string(): String {
        expect('"')
        val out = StringBuilder()
        while (true) {
            require(at < text.length) { "Unterminated string" }
            val char = text[at++]
            when (char) {
                '"' -> return out.toString()
                '\\' -> out.append(escape())
                else -> out.append(char)
            }
        }
    }

    private fun escape(): Char =
        when (val char = text[at++]) {
            'n' -> '\n'
            'r' -> '\r'
            't' -> '\t'
            'b' -> '\b'
            'f' -> '\u000C'
            'u' -> text.substring(at, at + UNICODE).toInt(HEX).toChar().also { at += UNICODE }
            else -> char
        }

    private fun number(): Json.Num {
        val start = at
        while (at < text.length && (text[at].isDigit() || text[at] in NUMBER)) at++
        return Json.Num(text.substring(start, at).toDouble())
    }

    private fun word(word: String, value: Json): Json {
        require(text.startsWith(word, at)) { "Expected $word at $at" }
        at += word.length
        return value
    }

    private fun space() {
        while (at < text.length && text[at].isWhitespace()) at++
    }

    private fun peek(char: Char): Boolean = next(char)

    private fun next(char: Char): Boolean {
        if (at < text.length && text[at] == char) {
            at++
            return true
        }
        return false
    }

    private fun expect(char: Char) = require(next(char)) { "Expected $char at $at" }

    private companion object {
        const val HEX = 16
        const val UNICODE = 4
        val NUMBER = setOf('-', '+', '.', 'e', 'E')
    }
}

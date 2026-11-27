package dev.acpdk.rules

import dev.detekt.api.Config
import dev.detekt.test.lint
import kotlin.test.Test
import kotlin.test.assertEquals

class NoCommentsTest {
    private val rule = NoComments(Config.empty)

    @Test
    fun reportsLineBlockAndDocComments() {
        val code = "/** doc */\nval a = 1 // line\n/* block */\nval b = 2\n"
        assertEquals(3, rule.lint(code).size)
    }

    @Test
    fun ignoresCommentMarkersInsideStrings() {
        val code = "val url = \"https://example.com\"\nval marker = \"/* not a comment */\"\n"
        assertEquals(0, rule.lint(code).size)
    }
}

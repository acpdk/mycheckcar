package dev.acpdk.core.links

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LinkTest {
    @Test
    fun readsPathQueryAndFragment() {
        val link = Link.parse("https://App.Example.com/auth/callback/google?code=a%2Fb&state=s1#token=t+1&x")
        requireNotNull(link)
        assertEquals("app.example.com", link.host)
        assertEquals("/auth/callback/google", link.path)
        assertEquals(mapOf("code" to "a/b", "state" to "s1"), link.query)
        assertEquals(mapOf("token" to "t 1", "x" to ""), link.fragment)
    }

    @Test
    fun decodesUtf8() {
        assertEquals("añ", Link.parse("https://a.example/x?q=a%C3%B1")?.query?.get("q"))
    }

    @Test
    fun keepsMalformedEscapesAsText() {
        assertEquals("%zz", Link.parse("https://a.example/x?q=%zz")?.query?.get("q"))
        assertEquals("%", Link.parse("https://a.example/x?q=%")?.query?.get("q"))
    }

    @Test
    fun refusesAnythingButHttps() {
        assertNull(Link.parse("http://app.example.com/verify-email#token=x"))
        assertNull(Link.parse("notes://verify-email"))
        assertNull(Link.parse("javascript:alert(1)"))
    }

    @Test
    fun rootPathWhenMissing() {
        assertEquals("/", Link.parse("https://app.example.com")?.path)
    }
}

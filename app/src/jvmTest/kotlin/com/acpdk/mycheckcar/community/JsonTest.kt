package com.acpdk.mycheckcar.community

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class JsonTest {
    @Test
    fun writesAndReadsBack() {
        val text = Json.obj("name" to "Lé\"on\n", "year" to 2016, "done" to false, "skip" to null, "raw" to Json.Raw("[1,2.5,-3e2]"))
        assertEquals("{\"name\":\"Lé\\\"on\\n\",\"year\":2016,\"done\":false,\"raw\":[1,2.5,-3e2]}", text)
        val read = Json.parse(text) as Json.Obj
        assertEquals("Lé\"on\n", read.string("name"))
        assertEquals(2016L, read.long("year"))
        assertEquals(false, read.bool("done"))
        assertEquals(listOf(1.0, 2.5, -300.0), read.list("raw").map { (it as Json.Num).value })
    }

    @Test
    fun readsEscapesAndNestedValues() {
        val read = Json.parse(""" { "a" : [ {"b": null}, "é\t" ], "c": {} } """) as Json.Obj
        assertEquals(Json.Null, (read.list("a")[0] as Json.Obj)["b"])
        assertEquals("é\t", (read.list("a")[1] as Json.Str).value)
        assertEquals(emptyMap(), read.obj("c")?.fields)
    }

    @Test
    fun rejectsBrokenDocuments() {
        listOf("{", "[1,]", "{\"a\" 1}", "tru", "{} x").forEach { assertFailsWith<IllegalArgumentException>(it) { Json.parse(it) } }
    }
}

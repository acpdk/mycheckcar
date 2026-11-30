package com.acpdk.mycheckcar.community

import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.EntryId
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.Entry
import com.acpdk.mycheckcar.car.ServiceType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReportsTest {
    private val today = Day.of(2026, 11, 29)

    private fun build(vararg entries: Entry, vehicle: com.acpdk.mycheckcar.car.Vehicle = leon) =
        Reports.build(listOf(vehicle), entries.toList().map { it.copy(vehicle = vehicle.id) }, today, "ES")

    private fun body(draft: Draft) = (Json.parse(draft.payload) as Json.Obj).obj("body")!!

    @Test
    fun fuelAddsTheFullTankSegmentsOfEachClosedMonth() {
        val drafts =
            build(
                fill(1, Day.of(2026, 9, 28), 10_000, 40, 6000),
                fill(2, Day.of(2026, 10, 10), 10_700, 38, 5700),
                fill(3, Day.of(2026, 10, 20), 11_000, 10, 1500, full = false),
                fill(4, Day.of(2026, 10, 25), 11_400, 22, 3300),
                fill(5, Day.of(2026, 11, 5), 12_000, 33, 4900),
            ).filter { it.key.startsWith("fuel/") }
        assertEquals(1, drafts.size)
        val october = body(drafts.single())
        assertEquals(10L, october.long("month"))
        assertEquals(1_400L, october.long("km"))
        assertEquals(70_000L, october.long("volume"))
        assertEquals(10_500L, october.long("cents"))
    }

    @Test
    fun aMissedFillUpBreaksTheSegment() {
        val drafts =
            build(
                fill(1, Day.of(2026, 10, 1), 10_000, 40, 6000),
                fill(2, Day.of(2026, 10, 15), 10_900, 50, 7000, missed = true),
                fill(3, Day.of(2026, 10, 30), 11_500, 36, 5000),
            ).filter { it.key.startsWith("fuel/") }
        assertEquals(600L, body(drafts.single()).long("km"))
    }

    @Test
    fun aServiceSendsItsPriceAndARoundedOdometer() {
        val draft = build(service(7, Day.of(2026, 3, 2), 87_654, 12_000)).first { it.key == "service/7" }
        val report = Json.parse(draft.payload) as Json.Obj
        assertEquals("service", report.string("kind"))
        assertEquals("EUR", report.string("currency"))
        assertEquals("ES", report.string("country"))
        assertEquals(80_000L, body(draft).long("odometer"))
        assertEquals("oil_change", body(draft).string("service"))
    }

    @Test
    fun intervalsCloseWhenTheNextServiceIsDoneAndStayOpenUntilThen() {
        val drafts =
            build(
                service(1, Day.of(2025, 1, 10), 60_000, 10_000),
                service(2, Day.of(2026, 1, 20), 75_000, 11_000),
                fill(3, Day.of(2026, 11, 20), 82_000, 40, 6000),
            ).filter { it.key.startsWith("interval/") }.associateBy { it.key }
        val done = body(drafts.getValue("interval/1/engine_oil"))
        assertEquals(15_000L, done.long("km"))
        assertEquals(12L, done.long("months"))
        assertEquals(true, done.bool("done"))
        val open = drafts.getValue("interval/2/engine_oil")
        assertTrue(open.open)
        assertEquals(7_000L, body(open).long("km"))
        assertEquals(10L, body(open).long("months"))
        assertEquals(false, body(open).bool("done"))
    }

    @Test
    fun aClosedYearReportsItsDistanceAndEveryCost() {
        val insurance = Entry(EntryId(9), leon.id, EntryKind.Expense, Day.of(2025, 6, 1), null, 40_000, "insurance", "", null, true, false)
        val drafts =
            build(
                fill(1, Day.of(2024, 12, 20), 40_000, 40, 6000),
                fill(2, Day.of(2025, 3, 1), 45_000, 40, 6000),
                insurance,
                fill(3, Day.of(2025, 12, 1), 55_000, 40, 6000),
            ).filter { it.key.startsWith("cost/") }
        assertEquals(listOf("cost/1/2025"), drafts.map { it.key })
        assertEquals(15_000L, body(drafts.single()).long("km"))
        assertEquals(52_000L, body(drafts.single()).long("cents"))
    }

    @Test
    fun nothingPersonalLeavesTheDevice() {
        val drafts = build(fill(1, Day.of(2026, 9, 1), 10_000, 40, 6000), fill(2, Day.of(2026, 9, 20), 10_600, 36, 5400))
        drafts.forEach { draft ->
            assertFalse("1234" in draft.payload)
            assertFalse("secret" in draft.payload)
            assertFalse("El León" in draft.payload)
            assertFalse("2026-09" in draft.payload)
        }
        val vehicle = (Json.parse(drafts.first().payload) as Json.Obj).obj("vehicle")!!
        assertEquals(listOf("make", "model", "year", "fuel"), vehicle.fields.keys.toList())
    }

    @Test
    fun anIncompleteVehicleIsLeftOutOfTheReport() {
        val draft = build(service(7, Day.of(2026, 3, 2), null, 12_000, ServiceType.Tyres), vehicle = leon.copy(year = null)).single()
        assertNull((Json.parse(draft.payload) as Json.Obj)["vehicle"])
        assertNull(body(draft)["odometer"])
    }

    @Test
    fun aBatchLeavesOutAnAppVersionThatCouldCarryMore() {
        val batch = Json.parse(Reports.batch(emptyList(), "0.2.0 (Pixel 8)", 2)) as Json.Obj
        assertEquals(listOf("consent"), batch.obj("client")!!.fields.keys.toList())
    }

    @Test
    fun aBatchPutsTheIdFirst() {
        val batch = Json.parse(Reports.batch(listOf("abc" to "{\"kind\":\"cost\"}"), "0.2.0", 2)) as Json.Obj
        assertEquals(2L, batch.long("schema"))
        assertEquals(listOf("schema", "client", "reports"), batch.fields.keys.toList())
        assertEquals(2L, batch.obj("client")!!.long("consent"))
        assertEquals("0.2.0", batch.obj("client")!!.string("app"))
        assertEquals(listOf("id", "kind"), (batch.list("reports").single() as Json.Obj).fields.keys.toList())
    }
}

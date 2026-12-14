package com.acpdk.mycheckcar.car

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlPreparedStatement
import com.acpdk.mycheckcar.garage.GarageStore
import com.acpdk.mycheckcar.memoryDriver
import com.acpdk.mycheckcar.testGraph
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** An import that fails halfway, as when the process dies or the disk fills up, must leave the phone's data as it was. */
class CsvImportAtomicTest {
    private val leon = Vehicle(VehicleId(1), "León", "Seat", "Leon", 2016, "1234ABC", Fuel.Diesel, "EUR", false)
    private val golf = leon.copy(name = "Golf", make = "VW", model = "Golf", plate = "9999XYZ")

    @Test
    fun aFailureHalfwayAddsNothingAndKeepsWhatWasThere() =
        runBlocking {
            val driver = FailingDriver(memoryDriver())
            val graph = testGraph(driver)
            val mine = graph.store.save(leon.copy(id = VehicleId(GarageStore.NEW)))
            graph.store.save(sample(GarageStore.NEW, 500, 30_000).copy(vehicle = mine))
            val before = graph.store.allEntries.first()

            val rows =
                Csv.import(
                    Csv.export(
                        listOf(golf.copy(id = VehicleId(2))),
                        listOf(
                            sample(1, 1000, 40_000).copy(vehicle = VehicleId(2)),
                            sample(2, 1200, null, kind = EntryKind.Expense, category = Csv.CUSTOM + "Club").copy(vehicle = VehicleId(2)),
                            sample(3, 1600, 38_500).copy(vehicle = VehicleId(2)),
                        ),
                    ),
                )
            driver.failOnEntryInsert = 3
            assertFailsWith<IllegalStateException> { graph.store.import(rows) }

            assertEquals(listOf(mine), graph.store.allVehicles.first().map { it.id })
            assertEquals(before, graph.store.allEntries.first())
            assertEquals(emptyList(), graph.store.categories.first())

            driver.failOnEntryInsert = 0
            assertEquals(3, graph.store.import(rows))
            assertEquals(2, graph.store.allVehicles.first().size)
            assertEquals(1, graph.store.categories.first().size)
        }

    private class FailingDriver(private val inner: SqlDriver) : SqlDriver by inner {
        var failOnEntryInsert = 0
        private var inserts = 0

        override fun execute(
            identifier: Int?,
            sql: String,
            parameters: Int,
            binders: (SqlPreparedStatement.() -> Unit)?,
        ): QueryResult<Long> {
            if (failOnEntryInsert > 0 && sql.trimStart().startsWith("INSERT INTO entry")) {
                inserts++
                check(inserts < failOnEntryInsert) { "disk full" }
            }
            return inner.execute(identifier, sql, parameters, binders)
        }
    }
}

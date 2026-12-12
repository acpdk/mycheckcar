package com.acpdk.mycheckcar.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.MonthTotal
import com.acpdk.mycheckcar.car.Point
import com.acpdk.mycheckcar.car.Stats
import com.acpdk.mycheckcar.car.Summary
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.garage.GarageStore
import dev.acpdk.core.Load
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal enum class Range(val months: Int) { Half(6), Year(12), Two(24) }

internal data class Trends(val range: Range, val months: List<MonthTotal>, val consumption: List<Point>, val prices: List<Point>)

internal data class StatsState(
    val vehicles: List<Vehicle>,
    val current: Vehicle?,
    val summary: Summary,
    val entries: Int,
    val trends: Trends? = null,
)

internal class StatsModel(private val store: GarageStore) : ViewModel() {
    private val range = MutableStateFlow(Range.Half)

    val state: StateFlow<Load<StatsState>> =
        combine(
            store.allVehicles,
            store.current,
            store.currentEntries,
            range,
        ) { vehicles, current, entries, range ->
            val today = store.today()
            val from = Day.ofMonthIndex(today.monthIndex - range.months + 1)
            val months = Stats.monthly(entries, today, range.months)
            val electric = current?.fuel?.electric == true
            val trends =
                Trends(range, months, Stats.consumptionTrend(entries, from, electric), Stats.priceTrend(entries, from, electric))
            Load.Ready(StatsState(vehicles, current, Stats.summary(entries, today), entries.size, trends))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), Load.Loading)

    fun range(value: Range) {
        range.value = value
    }

    fun select(id: VehicleId) {
        viewModelScope.launch { store.select(id) }
    }

    private companion object {
        const val STOP_TIMEOUT = 5_000L
    }
}

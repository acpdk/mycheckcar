package com.acpdk.mycheckcar.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acpdk.mycheckcar.car.Stats
import com.acpdk.mycheckcar.car.Summary
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.garage.GarageStore
import dev.acpdk.core.Load
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class StatsState(val vehicles: List<Vehicle>, val current: Vehicle?, val summary: Summary, val entries: Int)

internal class StatsModel(private val store: GarageStore) : ViewModel() {
    val state: StateFlow<Load<StatsState>> =
        combine(store.allVehicles, store.current, store.currentEntries) { vehicles, current, entries ->
            Load.Ready(StatsState(vehicles, current, Stats.summary(entries, store.today()), entries.size))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), Load.Loading)

    fun select(id: VehicleId) {
        viewModelScope.launch { store.select(id) }
    }

    private companion object {
        const val STOP_TIMEOUT = 5_000L
    }
}

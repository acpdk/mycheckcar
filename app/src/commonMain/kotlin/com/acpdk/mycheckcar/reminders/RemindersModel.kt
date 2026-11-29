package com.acpdk.mycheckcar.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acpdk.mycheckcar.car.Due
import com.acpdk.mycheckcar.car.DueReminder
import com.acpdk.mycheckcar.car.Stats
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.garage.GarageStore
import dev.acpdk.core.Load
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class RemindersState(
    val vehicles: List<Vehicle>,
    val current: Vehicle?,
    val reminders: List<DueReminder>,
    val odometer: Long?,
)

internal class RemindersModel(private val store: GarageStore) : ViewModel() {
    val state: StateFlow<Load<RemindersState>> =
        combine(store.allVehicles, store.current, store.currentEntries, store.currentReminders) { vehicles, current, entries, reminders ->
            val odometer = Stats.odometer(entries)
            Load.Ready(RemindersState(vehicles, current, Due.sorted(reminders, store.today(), odometer), odometer))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), Load.Loading)

    fun select(id: VehicleId) {
        viewModelScope.launch { store.select(id) }
    }

    private companion object {
        const val STOP_TIMEOUT = 5_000L
    }
}

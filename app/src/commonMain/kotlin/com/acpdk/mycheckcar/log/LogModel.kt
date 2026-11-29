package com.acpdk.mycheckcar.log

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Due
import com.acpdk.mycheckcar.car.DueReminder
import com.acpdk.mycheckcar.car.Entry
import com.acpdk.mycheckcar.car.Stats
import com.acpdk.mycheckcar.car.Urgency
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.garage.GarageStore
import dev.acpdk.core.Load
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal data class LogState(
    val vehicles: List<Vehicle>,
    val current: Vehicle?,
    val entries: List<Entry>,
    val due: List<DueReminder>,
    val today: Day,
)

internal class LogModel(private val store: GarageStore) : ViewModel() {
    val state: StateFlow<Load<LogState>> =
        combine(store.allVehicles, store.current, store.currentEntries, store.currentReminders) { vehicles, current, entries, reminders ->
            val today = store.today()
            val due = Due.sorted(reminders, today, Stats.odometer(entries)).filter { it.urgency != Urgency.Later }
            Load.Ready(LogState(vehicles, current, entries, due, today))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), Load.Loading)

    fun select(id: VehicleId) {
        viewModelScope.launch { store.select(id) }
    }

    private companion object {
        const val STOP_TIMEOUT = 5_000L
    }
}

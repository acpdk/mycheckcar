package com.acpdk.mycheckcar.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acpdk.mycheckcar.car.Due
import com.acpdk.mycheckcar.car.DueGroup
import com.acpdk.mycheckcar.car.Groups
import com.acpdk.mycheckcar.car.Maintenance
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
    val service: DueGroup? = null,
)

internal class RemindersModel(private val store: GarageStore) : ViewModel() {
    val state: StateFlow<Load<RemindersState>> =
        combine(
            store.allVehicles,
            store.current,
            store.currentEntries,
            store.currentReminders,
            store.currentMaintenance,
        ) { vehicles, current, entries, reminders, parts ->
            val odometer = Stats.odometer(entries)
            val today = store.today()
            val service = current?.let { Groups.of(Maintenance.reminders(it, parts), today, odometer) }
            Load.Ready(RemindersState(vehicles, current, Due.sorted(reminders, today, odometer), odometer, service))
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), Load.Loading)

    fun select(id: VehicleId) {
        viewModelScope.launch { store.select(id) }
    }

    private companion object {
        const val STOP_TIMEOUT = 5_000L
    }
}

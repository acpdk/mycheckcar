package com.acpdk.mycheckcar.garage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acpdk.mycheckcar.car.Vehicle
import dev.acpdk.core.Load
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

internal data class VehiclesState(val vehicles: List<Vehicle>, val current: Vehicle?)

internal class VehiclesModel(store: GarageStore) : ViewModel() {
    val state: StateFlow<Load<VehiclesState>> =
        combine(store.allVehicles, store.current) { vehicles, current -> Load.Ready(VehiclesState(vehicles, current)) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT), Load.Loading)

    private companion object {
        const val STOP_TIMEOUT = 5_000L
    }
}

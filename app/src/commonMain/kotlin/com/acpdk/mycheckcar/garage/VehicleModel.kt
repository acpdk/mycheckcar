package com.acpdk.mycheckcar.garage

import androidx.compose.ui.text.intl.Locale
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acpdk.mycheckcar.car.Currencies
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.Regions
import com.acpdk.mycheckcar.car.Units
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.car.VehicleId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal enum class VehicleProblem { Name, Year }

internal data class VehicleForm(
    val id: VehicleId?,
    val name: String = "",
    val make: String = "",
    val model: String = "",
    val year: String = "",
    val plate: String = "",
    val fuel: Fuel = Fuel.Petrol,
    val currency: String = Regions.currency(region()),
    val archived: Boolean = false,
    val work: Boolean = false,
    val units: Units = Regions.units(region()),
    val loading: Boolean = false,
    val problems: Set<VehicleProblem> = emptySet(),
    val saving: Boolean = false,
) {
    companion object {
        val CURRENCIES: List<String> = Currencies.all

        fun region(): String = Locale.current.region
    }
}

internal class VehicleModel(private val store: GarageStore, id: VehicleId?) : ViewModel() {
    private val current = MutableStateFlow(VehicleForm(id, loading = id != null))
    val state: StateFlow<VehicleForm> = current.asStateFlow()

    init {
        if (id != null) {
            viewModelScope.launch {
                val vehicle = store.vehicle(id).first()
                current.value =
                    if (vehicle == null) {
                        VehicleForm(null)
                    } else {
                        VehicleForm(
                            vehicle.id,
                            vehicle.name,
                            vehicle.make,
                            vehicle.model,
                            vehicle.year?.toString().orEmpty(),
                            vehicle.plate,
                            vehicle.fuel,
                            vehicle.currency,
                            vehicle.archived,
                            vehicle.work,
                            vehicle.units,
                        )
                    }
            }
        }
    }

    fun edit(change: (VehicleForm) -> VehicleForm) = current.update { change(it).copy(problems = emptySet()) }

    fun save(then: () -> Unit) {
        val form = current.value
        val year = form.year.trim().takeIf { it.isNotEmpty() }?.toIntOrNull()
        val problems =
            buildSet {
                if (form.name.isBlank() && form.make.isBlank() && form.model.isBlank()) add(VehicleProblem.Name)
                if (form.year.isNotBlank() && (year == null || year !in YEARS)) add(VehicleProblem.Year)
            }
        if (problems.isNotEmpty() || form.saving) {
            current.update { it.copy(problems = problems) }
            return
        }
        current.update { it.copy(saving = true) }
        viewModelScope.launch {
            val name = form.name.trim().ifEmpty { listOf(form.make, form.model).joinToString(" ") { it.trim() }.trim() }
            val vehicle =
                Vehicle(
                    form.id ?: VehicleId(GarageStore.NEW),
                    name,
                    form.make.trim(),
                    form.model.trim(),
                    year,
                    form.plate.trim().uppercase(),
                    form.fuel,
                    form.currency,
                    form.archived,
                    form.work,
                    form.units,
                )
            val id = store.save(vehicle)
            if (form.id == null) store.select(id)
            then()
        }
    }

    fun delete(then: () -> Unit) {
        val id = current.value.id ?: return then()
        viewModelScope.launch {
            store.deleteVehicle(id)
            then()
        }
    }

    private companion object {
        val YEARS = 1900..2100
    }
}

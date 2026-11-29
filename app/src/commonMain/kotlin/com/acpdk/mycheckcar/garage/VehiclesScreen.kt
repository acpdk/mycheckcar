package com.acpdk.mycheckcar.garage

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.Load
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalBrand
import dev.acpdk.core.shell.PrimaryAction
import dev.acpdk.core.shell.ViewFrame
import dev.acpdk.kit.Badge
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.DkSpace
import dev.acpdk.kit.Empty
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Panel
import dev.acpdk.kit.RowItem
import dev.acpdk.kit.Tone

@Composable
internal fun VehiclesScreen(model: VehiclesModel, navigator: Navigator) {
    val m = productMessages()
    val state by model.state.collectAsState()
    ViewFrame(VehiclesRoute, primary = PrimaryAction(m.vehicleNew, DkIcons.Plus) { navigator.open(VehicleRoute()) }) {
        when (val load = state) {
            Load.Loading -> Loading(modifier = Modifier.padding(DkSpace.s5))
            is Load.Failed -> throw load.error
            is Load.Ready ->
                if (load.value.vehicles.isEmpty()) {
                    Empty(
                        m.vehiclesEmptyTitle,
                        m.vehiclesEmptyText,
                        brand = LocalBrand.current,
                        action = m.vehicleNew,
                        onAction = { navigator.open(VehicleRoute()) },
                    )
                } else {
                    VehicleList(load.value.vehicles, load.value.current) { navigator.open(VehicleRoute(it.id.value)) }
                }
        }
    }
}

@Composable
private fun VehicleList(vehicles: List<Vehicle>, current: Vehicle?, onOpen: (Vehicle) -> Unit) {
    val m = productMessages()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(DkSpace.s4, DkSpace.s4, DkSpace.s4, LIST_BOTTOM)) {
        items(vehicles, key = { it.id.value }) { vehicle ->
            Panel(Modifier.padding(bottom = DkSpace.s2)) {
                RowItem(
                    vehicle.name,
                    sub = describe(vehicle),
                    meta = m.fuel(vehicle.fuel),
                    trailing = {
                        when {
                            vehicle.archived -> Badge(m.vehicleArchived, tone = Tone.Plain)
                            vehicle.id == current?.id -> Badge(m.vehicleCurrent)
                        }
                    },
                    onClick = { onOpen(vehicle) },
                )
            }
        }
    }
}

internal fun describe(vehicle: Vehicle): String =
    listOf(vehicle.make, vehicle.model, vehicle.year?.toString().orEmpty(), vehicle.plate).filter { it.isNotBlank() }.joinToString(" · ")

private val LIST_BOTTOM = 96.dp

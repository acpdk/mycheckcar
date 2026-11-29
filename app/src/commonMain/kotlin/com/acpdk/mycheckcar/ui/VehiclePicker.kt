package com.acpdk.mycheckcar.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.car.VehicleId
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.kit.ChipGroup
import dev.acpdk.kit.ChipOption

@Composable
internal fun VehiclePicker(vehicles: List<Vehicle>, current: Vehicle?, onSelect: (VehicleId) -> Unit, modifier: Modifier = Modifier) {
    val active = vehicles.filter { !it.archived || it.id == current?.id }
    if (active.size < 2) return
    ChipGroup(
        active.map { ChipOption(it.id, it.name) },
        setOfNotNull(current?.id),
        { chosen -> chosen.firstOrNull()?.let(onSelect) },
        modifier,
        scroll = true,
        label = productMessages().vehiclePick,
    )
}

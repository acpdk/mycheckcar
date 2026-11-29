package com.acpdk.mycheckcar.garage

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import com.acpdk.mycheckcar.car.DistanceUnit
import com.acpdk.mycheckcar.car.Economy
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.VolumeUnit
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.ConfirmSheet
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.Field
import dev.acpdk.kit.Group
import dev.acpdk.kit.IconBtn
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Page
import dev.acpdk.kit.selectRow
import dev.acpdk.kit.switchRow

@Composable
internal fun VehicleScreen(model: VehicleModel, navigator: Navigator) {
    val m = productMessages()
    val form by model.state.collectAsState()
    var confirming by remember { mutableStateOf(false) }
    Page(
        if (form.id == null) m.vehicleNew else m.vehicle,
        navigator::back,
        actions = { if (form.id != null) IconBtn(DkIcons.Trash, m.vehicleDelete, { confirming = true }) },
    ) {
        if (form.loading) {
            Loading()
        } else {
            val nameError = if (VehicleProblem.Name in form.problems) m.vehicleNameMissing else null
            Field(
                m.vehicleName,
                form.name,
                { value -> model.edit { it.copy(name = value) } },
                placeholder = m.vehicleNameHint,
                error = nameError,
            )
            Field(m.vehicleMake, form.make, { value -> model.edit { it.copy(make = value) } })
            Field(m.vehicleModel, form.model, { value -> model.edit { it.copy(model = value) } })
            Field(
                m.vehicleYear,
                form.year,
                { value -> model.edit { it.copy(year = value) } },
                error = if (VehicleProblem.Year in form.problems) m.vehicleYearInvalid else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            Field(m.vehiclePlate, form.plate, { value -> model.edit { it.copy(plate = value) } }, hint = m.vehiclePlateHint)
            Group {
                selectRow(
                    m.vehicleFuel,
                    Fuel.entries.map { it to m.fuel(it) },
                    form.fuel,
                    { value -> model.edit { it.copy(fuel = value) } },
                )
                selectRow(
                    m.vehicleDistance,
                    DistanceUnit.entries.map { it to m.distanceUnit(it) },
                    form.units.distance,
                    { value -> model.edit { it.copy(units = it.units.copy(distance = value)) } },
                )
                selectRow(
                    m.vehicleVolume,
                    VolumeUnit.entries.map { it to m.volumeUnit(it) },
                    form.units.volume,
                    { value -> model.edit { it.copy(units = it.units.copy(volume = value)) } },
                )
                selectRow(
                    m.vehicleEconomy,
                    Economy.entries.map { it to m.economy(it) },
                    form.units.economy,
                    { value -> model.edit { it.copy(units = it.units.copy(economy = value)) } },
                )
                selectRow(
                    m.vehicleCurrency,
                    VehicleForm.CURRENCIES.map { it to it },
                    form.currency,
                    { value -> model.edit { it.copy(currency = value) } },
                )
                switchRow(m.vehicleWork, form.work, { value -> model.edit { it.copy(work = value) } }, small = m.vehicleWorkHint)
                if (form.id != null) {
                    switchRow(
                        m.vehicleArchive,
                        form.archived,
                        { value -> model.edit { it.copy(archived = value) } },
                        small = m.vehicleArchiveHint,
                    )
                }
            }
            DkButton(m.save, { model.save(navigator::back) }, loading = form.saving, block = true)
        }
    }
    if (confirming) {
        ConfirmSheet(
            m.vehicleDeleteTitle,
            m.vehicleDeleteText,
            m.vehicleDelete,
            onConfirm = { model.delete(navigator::back) },
            onDismiss = { confirming = false },
            danger = true,
        )
    }
}

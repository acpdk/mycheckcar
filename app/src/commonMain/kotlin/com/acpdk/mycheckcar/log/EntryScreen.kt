package com.acpdk.mycheckcar.log

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.acpdk.mycheckcar.car.Entry
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.ExpenseType
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.IncomeType
import com.acpdk.mycheckcar.car.ServiceType
import com.acpdk.mycheckcar.messages.productMessages
import com.acpdk.mycheckcar.ui.Formats
import dev.acpdk.core.i18n.coreMessages
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalAppScope
import dev.acpdk.core.shell.LocalToast
import dev.acpdk.kit.CheckRow
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.Field
import dev.acpdk.kit.Group
import dev.acpdk.kit.IconBtn
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Page
import dev.acpdk.kit.Seg
import dev.acpdk.kit.selectRow
import kotlinx.coroutines.launch

@Composable
internal fun EntryScreen(model: EntryModel, restore: suspend (Entry) -> Unit, navigator: Navigator) {
    val m = productMessages()
    val f = Formats(m)
    val undo = coreMessages().undo
    val toast = LocalToast.current
    val scope = LocalAppScope.current
    val form by model.state.collectAsState()
    val title =
        when (form.kind) {
            EntryKind.Refuel -> if (form.electric) m.entryCharge else m.entryRefuel
            EntryKind.Service -> m.entryService
            EntryKind.Expense -> m.entryExpense
            EntryKind.Income -> m.entryIncome
        }
    Page(
        title,
        navigator::back,
        actions = {
            if (form.id != null) {
                IconBtn(DkIcons.Trash, m.entryDelete, {
                    model.delete { deleted ->
                        navigator.back()
                        if (deleted != null) toast.show(m.entryDeleted, action = undo) { scope.launch { restore(deleted) } }
                    }
                })
            }
        },
    ) {
        if (form.loading) {
            Loading()
        } else {
            val numbers = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            Field(
                m.entryDate,
                form.date,
                { value -> model.edit { it.copy(date = value) } },
                hint = m.entryDateHint,
                error = if (EntryProblem.Date in form.problems) m.entryDateInvalid else null,
            )
            Field(
                m.entryOdometer,
                form.odometer,
                { value -> model.edit { it.copy(odometer = value) } },
                hint = form.lastOdometer?.let { m.entryOdometerLast(f.km(it)) },
                error = if (EntryProblem.Odometer in form.problems) m.entryOdometerInvalid else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            KindField(model, form, numbers)
            Field(
                m.entryAmount(form.currency),
                form.amount,
                { value -> model.edit { it.copy(amount = value) } },
                error = if (EntryProblem.Amount in form.problems) m.entryAmountInvalid else null,
                keyboardOptions = numbers,
            )
            if (form.kind == EntryKind.Refuel) RefuelChecks(model, form)
            Field(m.entryNote, form.note, { value -> model.edit { it.copy(note = value) } }, singleLine = false)
            DkButton(m.save, { model.save(navigator::back) }, loading = form.saving, block = true)
        }
    }
}

@Composable
private fun KindField(model: EntryModel, form: EntryForm, numbers: KeyboardOptions) {
    val m = productMessages()
    val f = Formats(m)
    when (form.kind) {
        EntryKind.Refuel -> {
            if (form.fuel == Fuel.PlugInHybrid) {
                Seg(
                    listOf(false to m.entryEnergyFuel, true to m.entryEnergyElectric),
                    form.electric,
                    { value -> model.edit { it.copy(electric = value) } },
                    Modifier.fillMaxWidth(),
                )
            }
            Field(
                m.entryVolume(f.unit(form.electric)),
                form.volume,
                { value -> model.edit { it.copy(volume = value) } },
                error = if (EntryProblem.Volume in form.problems) m.entryVolumeInvalid else null,
                keyboardOptions = numbers,
            )
        }
        EntryKind.Service ->
            Group {
                selectRow(
                    m.entryServiceType,
                    ServiceType.entries.map { it to m.service(it) },
                    form.service,
                    { value -> model.edit { it.copy(service = value) } },
                )
            }
        EntryKind.Expense ->
            Group {
                selectRow(
                    m.entryExpenseType,
                    ExpenseType.entries.map { it to m.expense(it) },
                    form.expense,
                    { value -> model.edit { it.copy(expense = value) } },
                )
            }
        EntryKind.Income ->
            Group {
                selectRow(
                    m.entryIncomeType,
                    IncomeType.entries.map { it to m.income(it) },
                    form.income,
                    { value -> model.edit { it.copy(income = value) } },
                )
            }
    }
}

@Composable
private fun RefuelChecks(model: EntryModel, form: EntryForm) {
    val m = productMessages()
    CheckRow(
        if (form.electric) m.entryFullCharge else m.entryFullTank,
        form.fullTank,
        { value -> model.edit { it.copy(fullTank = value) } },
        small = if (form.electric) m.entryFullChargeHint else m.entryFullTankHint,
    )
    CheckRow(
        if (form.electric) m.entryMissedCharge else m.entryMissed,
        form.missedPrevious,
        { value -> model.edit { it.copy(missedPrevious = value) } },
        small = m.entryMissedHint,
    )
}

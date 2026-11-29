package com.acpdk.mycheckcar.log

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.acpdk.mycheckcar.car.Category
import com.acpdk.mycheckcar.car.Entry
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.ExpenseType
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.IncomeType
import com.acpdk.mycheckcar.car.ServiceType
import com.acpdk.mycheckcar.car.Package
import com.acpdk.mycheckcar.car.Maintenance
import com.acpdk.mycheckcar.car.Item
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
import dev.acpdk.kit.PromptSheet
import dev.acpdk.kit.Seg
import dev.acpdk.kit.selectRow
import dev.acpdk.kit.switchRow
import dev.acpdk.kit.BtnSize
import dev.acpdk.kit.BtnKind
import kotlinx.coroutines.launch

@Composable
internal fun EntryScreen(model: EntryModel, restore: suspend (Entry) -> Unit, navigator: Navigator) {
    val m = productMessages()
    val form by model.state.collectAsState()
    val f = Formats(m, form.units)
    val undo = coreMessages().undo
    val toast = LocalToast.current
    val scope = LocalAppScope.current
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
                "${m.entryOdometer} (${f.distanceUnit()})",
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
    val f = Formats(m, form.units)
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
        EntryKind.Service -> {
            val packages = Package.entries.filter { it.fits(form.fuel) }
            val loose = ServiceType.entries.filter { service -> packages.none { it.id == service.id } }
            CategoryPicker(
                model,
                m.entryServiceType,
                packages.map { it.id to m.pkg(it) } + loose.map { it.id to m.service(it) },
                form.custom ?: form.pkg?.id ?: form.service.id,
                model::choose,
            )
            Checklist(model, form)
        }
        EntryKind.Expense ->
            CategoryPicker(
                model,
                m.entryExpenseType,
                ExpenseType.entries.map { it.id to m.expense(it) },
                form.custom ?: form.expense.id,
            ) { id ->
                model.edit { it.copy(expense = ExpenseType.of(id) ?: it.expense, custom = null) }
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

@Composable
private fun CategoryPicker(
    model: EntryModel,
    label: String,
    builtIn: List<Pair<String, String>>,
    selected: String,
    onBuiltIn: (String) -> Unit,
) {
    val m = productMessages()
    val form by model.state.collectAsState()
    val categories by model.categories.collectAsState(emptyList())
    var naming by remember { mutableStateOf(false) }
    val own = categories.filter { it.kind == form.kind }.map { it.key to it.name }
    Group {
        selectRow(
            label,
            builtIn + own + (NEW to m.categoryNew),
            selected,
            { key ->
                when {
                    key == NEW -> naming = true
                    Category.idOf(key) != null -> model.edit { it.copy(custom = key) }
                    else -> onBuiltIn(key)
                }
            },
        )
    }
    if (naming) PromptSheet(m.categoryNew, m.categoryName, m.save, model::addCategory, { naming = false })
}

private const val NEW = "new"

@Composable
private fun Checklist(model: EntryModel, form: EntryForm) {
    val m = productMessages()
    val pkg = form.pkg
    val applicable = Maintenance.defaults(form.fuel).keys
    val listed = (pkg?.required.orEmpty() + pkg?.optional(form.fuel).orEmpty().map { it.first } + form.items).distinct()
    Group(m.serviceDone, hint = m.serviceDoneHint) {
        listed.forEach { item ->
            val fixed = pkg != null && item in pkg.required
            switchRow(
                m.item(item),
                item in form.items || fixed,
                { on -> if (!fixed) model.toggle(item, on) },
                small = if (fixed) m.serviceAlways else null,
            )
        }
        val others = applicable.filterNot { it in listed }
        if (others.isNotEmpty()) {
            selectRow(
                m.serviceAdd,
                listOf<Pair<Item?, String>>(null to "—") + others.map { it to m.item(it) },
                null,
                { item -> item?.let { model.toggle(it, true) } },
            )
        }
    }
    if (pkg != null && pkg.optional.isNotEmpty()) {
        DkButton(m.serviceStandard, model::saveStandard, kind = BtnKind.Ghost, size = BtnSize.Sm)
    }
}

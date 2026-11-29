package com.acpdk.mycheckcar.reminders

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.KeyboardType
import com.acpdk.mycheckcar.car.ExpenseType
import com.acpdk.mycheckcar.car.ServiceType
import com.acpdk.mycheckcar.car.Templates
import com.acpdk.mycheckcar.messages.productMessages
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.kit.Banner
import dev.acpdk.kit.DkButton
import dev.acpdk.kit.DkIcons
import dev.acpdk.kit.Field
import dev.acpdk.kit.Group
import dev.acpdk.kit.IconBtn
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Page
import dev.acpdk.kit.Tone
import dev.acpdk.kit.selectRow

@Composable
internal fun ReminderScreen(model: ReminderModel, navigator: Navigator) {
    val m = productMessages()
    val form by model.state.collectAsState()
    Page(
        if (form.id == null) m.reminderNew else m.reminder,
        navigator::back,
        actions = { if (form.id != null) IconBtn(DkIcons.Trash, m.reminderDelete, { model.delete(navigator::back) }) },
    ) {
        if (form.loading) {
            Loading()
        } else {
            val number = KeyboardOptions(keyboardType = KeyboardType.Number)
            Group {
                val topics =
                    listOf<Pair<Any?, String>>(null to m.reminderServiceNone) +
                        Templates.expenses.keys.map { it to m.expense(it) } +
                        listOfNotNull(form.service?.let { it to m.service(it) })
                selectRow(
                    m.reminderService,
                    topics,
                    form.service ?: form.expense,
                    { value ->
                        val label = topics.first { it.first == value }.second
                        model.pick(value as? ServiceType, value as? ExpenseType, if (value == null) "" else label)
                    },
                    small = m.reminderServiceHint,
                )
            }
            Field(
                m.reminderTitle,
                form.title,
                { value -> model.edit { it.copy(title = value) } },
                error = if (ReminderProblem.Title in form.problems) m.reminderTitleMissing else null,
            )
            if (ReminderProblem.Due in form.problems) Banner(m.reminderDueMissing, tone = Tone.Danger)
            Field(
                m.reminderDate,
                form.dueDate,
                { value -> model.edit { it.copy(dueDate = value) } },
                hint = m.entryDateHint,
                error = if (ReminderProblem.Date in form.problems) m.entryDateInvalid else null,
            )
            Field(
                m.reminderOdometer(form.units.distance.label),
                form.dueOdometer,
                { value -> model.edit { it.copy(dueOdometer = value) } },
                error = if (ReminderProblem.Odometer in form.problems) m.entryOdometerInvalid else null,
                keyboardOptions = number,
            )
            Field(
                m.reminderEveryMonths,
                form.everyMonths,
                { value -> model.edit { it.copy(everyMonths = value) } },
                hint = m.reminderRepeatHint,
                error = if (ReminderProblem.EveryMonths in form.problems) m.reminderNumberInvalid else null,
                keyboardOptions = number,
            )
            Field(
                m.reminderEveryDistance(form.units.distance.label),
                form.everyKm,
                { value -> model.edit { it.copy(everyKm = value) } },
                error = if (ReminderProblem.EveryKm in form.problems) m.reminderNumberInvalid else null,
                keyboardOptions = number,
            )
            DkButton(m.save, { model.save(navigator::back) }, loading = form.saving, block = true)
        }
    }
}

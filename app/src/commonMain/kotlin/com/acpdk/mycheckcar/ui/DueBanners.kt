package com.acpdk.mycheckcar.ui

import com.acpdk.mycheckcar.car.DueReminder
import com.acpdk.mycheckcar.car.Urgency
import com.acpdk.mycheckcar.messages.ProductMessages

internal fun dueText(due: DueReminder, m: ProductMessages, f: Formats): String = dueText(due.daysLeft, due.kmLeft, m, f)

internal fun dueText(daysLeft: Long?, kmLeft: Long?, m: ProductMessages, f: Formats): String =
    listOfNotNull(
        daysLeft?.let { days -> if (days < 0) m.daysLate(-days) else m.daysLeft(days) },
        kmLeft?.let { km -> if (km < 0) m.kmLate(f.km(-km)) else m.kmLeft(f.km(km)) },
    ).joinToString(" · ")

internal fun urgencyLabel(urgency: Urgency, m: ProductMessages): String =
    when (urgency) {
        Urgency.Overdue -> m.reminderOverdue
        Urgency.Soon -> m.reminderSoon
        Urgency.Later -> m.reminderLater
    }

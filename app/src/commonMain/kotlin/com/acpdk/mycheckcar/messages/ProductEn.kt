package com.acpdk.mycheckcar.messages

import com.acpdk.mycheckcar.car.AlertKind
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.ExpenseType
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.ServiceType

@Suppress("TooManyFunctions")
internal object ProductEn : ProductMessages {
    override val decimal = '.'
    override val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    override val save = "Save"

    override val log = "Log"
    override val stats = "Statistics"
    override val reminders = "Reminders"
    override val vehicles = "Vehicles"

    override val vehiclePick = "Vehicle"
    override val vehicleNew = "Add vehicle"
    override val vehicle = "Vehicle"
    override val vehiclesEmptyTitle = "No vehicles yet"
    override val vehiclesEmptyText = "Add your car or motorbike to start tracking what it costs."
    override val vehicleCurrent = "In use"
    override val vehicleArchived = "Archived"
    override val vehicleName = "Name"
    override val vehicleNameHint = "For example, The Golf"
    override val vehicleNameMissing = "Enter a name, a make or a model."
    override val vehicleMake = "Make"
    override val vehicleModel = "Model"
    override val vehicleYear = "Year"
    override val vehicleYearInvalid = "Enter a year such as 2016."
    override val vehiclePlate = "Number plate"
    override val vehiclePlateHint = "It stays on this device."
    override val vehicleFuel = "Fuel"
    override val vehicleCurrency = "Currency"
    override val vehicleArchive = "Archive"
    override val vehicleArchiveHint = "Hides it from the picker and keeps its history."
    override val vehicleDelete = "Delete vehicle"
    override val vehicleDeleteTitle = "Delete this vehicle?"
    override val vehicleDeleteText = "All its entries and reminders are deleted too. This can't be undone."

    override val logNoVehicleTitle = "Start with your vehicle"
    override val logNoVehicleText = "Add a vehicle, then log fill-ups, services and other costs."
    override val logEmptyTitle = "No entries yet"
    override val logEmptyText = "Log your next fill-up with a full tank to work out your real fuel use."

    override val entryNew = "Add"
    override val entryRefuel = "Fill-up"
    override val entryService = "Service"
    override val entryExpense = "Expense"
    override val entryDelete = "Delete entry"
    override val entryDeleted = "Entry deleted"
    override val entryDate = "Date"
    override val entryDateHint = "YYYY-MM-DD"
    override val entryDateInvalid = "Enter a date such as 2026-11-29."
    override val entryOdometer = "Odometer"
    override val entryOdometerInvalid = "Enter the kilometres the car shows."
    override val entryVolumeInvalid = "Enter how much you filled."
    override val entryServiceType = "Type"
    override val entryExpenseType = "Type"
    override val entryAmountInvalid = "Enter the amount, for example 45.30."
    override val entryFullTank = "Full tank"
    override val entryFullTankHint = "Fuel use is worked out between two full-tank fill-ups."
    override val entryMissed = "I missed a fill-up before this one"
    override val entryMissedHint = "So this stretch doesn't count towards fuel use."
    override val entryNote = "Note"

    override val reminder = "Reminder"
    override val reminderNew = "New reminder"
    override val reminderDelete = "Delete reminder"
    override val reminderOpen = "View"
    override val reminderOverdue = "Overdue"
    override val reminderSoon = "Soon"
    override val reminderLater = "Later"
    override val reminderService = "Service"
    override val reminderServiceHint = "When you log this service, the reminder moves on by itself."
    override val reminderServiceNone = "None"
    override val reminderTitle = "Title"
    override val reminderTitleMissing = "Enter a title."
    override val reminderDueMissing = "Set a date, a mileage or both."
    override val reminderDate = "Date"
    override val reminderOdometer = "At kilometres"
    override val reminderEveryMonths = "Repeat every (months)"
    override val reminderEveryKm = "Repeat every (km)"
    override val reminderRepeatHint = "Leave it empty if it doesn't repeat."
    override val reminderNumberInvalid = "Enter a whole number."
    override val remindersEmptyTitle = "No reminders"
    override val remindersEmptyText = "Add the inspection, the insurance or the oil change and they show up here when due."
    override val notifyTitle = "Notifications"
    override val notifyReminders = "Reminder notifications"
    override val notifyHint =
        "A week before the date and on the day, at 9:00." +
            " Distance reminders show in the log when you record the odometer."
    override val notifyBlocked = "Notifications are blocked for MyCheckCar. Allow them in the system settings."
    override val communityTitle = "Community"
    override val communityShare = "Share anonymous data"
    override val communityHint =
        "Compare your car with others like it. Off by default;" +
            " never the plate, notes or exact dates."
    override val communityConfirmTitle = "Share anonymous data?"
    override val communityConfirmText =
        "MyCheckCar will send, with no account or identifier, the make, model, year and fuel of your vehicles," +
            " monthly consumption, service prices and intervals and yearly costs," +
            " with your country and currency." +
            " In return you see how your car compares. You can turn it off at any time."
    override val communityConfirm = "Share"
    override val statsCommunity = "Drivers like you"
    override val statsCommunityConsumption = "Usual consumption"
    override val statsCommunityCost = "Usual cost per km"
    override val statsCommunityFuel = "Fuel price"
    override val statsCommunityEmpty = "Not enough data from cars like yours yet."

    override val statsEmptyTitle = "No data yet"
    override val statsEmptyText = "Once you log fill-ups and costs, your fuel use and cost per kilometre show up here."
    override val statsConsumption = "Average fuel use"
    override val statsConsumptionHint = "Needs two full-tank fill-ups"
    override val statsCostPerKm = "Cost per km"
    override val statsSpent = "Total spent"
    override val statsDistance = "Distance"
    override val statsMonthly = "Spending over the last 6 months"
    override val statsByKind = "By type"
    override val statsNone = "—"

    override val dataTitle = "Your data"
    override val dataHint = "Everything stays on this device and in the system backup, encrypted by Android or iCloud."
    override val dataExport = "Export to CSV"
    override val dataExportHint = "Every vehicle and entry, for a spreadsheet."
    override val dataExportFailed = "Couldn't export. Try again."

    override val supportTitle = "Support MyCheckCar"
    override val supporters = "Supporters"
    override val supportersRow = "The people who keep this app free"
    override val supportersTitle = "Free, no catch"
    override val supportersIntro =
        "Every app I make and publish is completely free: no ads, no payments, no accounts and no selling data. " +
            "If MyCheckCar helps you, you can back it on Patreon and your name shows up here with every update."
    override val supportPatreon = "Back it on Patreon"
    override val supportersNames = "Supporters"
    override val supportersHint = "New names are added with every update."
    override val supportersEmpty = "No names yet. Yours could be the first."

    override fun fuel(fuel: Fuel) =
        when (fuel) {
            Fuel.Petrol -> "Petrol"
            Fuel.Diesel -> "Diesel"
            Fuel.Hybrid -> "Hybrid"
            Fuel.PlugInHybrid -> "Plug-in hybrid"
            Fuel.Electric -> "Electric"
            Fuel.Lpg -> "LPG"
            Fuel.Cng -> "CNG"
        }

    override fun kind(kind: EntryKind) =
        when (kind) {
            EntryKind.Refuel -> "Fuel"
            EntryKind.Service -> "Servicing"
            EntryKind.Expense -> "Other costs"
        }

    @Suppress("CyclomaticComplexMethod")
    override fun service(type: ServiceType) =
        when (type) {
            ServiceType.OilChange -> "Oil change"
            ServiceType.AirFilter -> "Air filter"
            ServiceType.CabinFilter -> "Cabin filter"
            ServiceType.FuelFilter -> "Fuel filter"
            ServiceType.SparkPlugs -> "Spark plugs"
            ServiceType.BrakePads -> "Brake pads"
            ServiceType.BrakeDiscs -> "Brake discs"
            ServiceType.BrakeFluid -> "Brake fluid"
            ServiceType.Coolant -> "Coolant"
            ServiceType.TimingBelt -> "Timing belt"
            ServiceType.Battery -> "Battery"
            ServiceType.Tyres -> "Tyres"
            ServiceType.Alignment -> "Wheel alignment"
            ServiceType.Clutch -> "Clutch"
            ServiceType.Suspension -> "Suspension"
            ServiceType.AirConditioning -> "Air conditioning"
            ServiceType.Inspection -> "Roadworthiness test"
            ServiceType.General -> "General service"
        }

    override fun expense(type: ExpenseType) =
        when (type) {
            ExpenseType.Insurance -> "Insurance"
            ExpenseType.Tax -> "Road tax"
            ExpenseType.Parking -> "Parking"
            ExpenseType.Tolls -> "Tolls"
            ExpenseType.Washing -> "Washing"
            ExpenseType.Fine -> "Fine"
            ExpenseType.Financing -> "Financing"
            ExpenseType.Accessories -> "Accessories"
            ExpenseType.Other -> "Other"
        }

    override fun entryOdometerLast(km: String) = "The last entry showed $km."

    override fun entryVolume(unit: String) = if (unit == "kWh") "Energy (kWh)" else "Litres"

    override fun entryAmount(currency: String) = "Amount ($currency)"

    override fun daysLeft(days: Long) =
        when (days) {
            0L -> "today"
            1L -> "tomorrow"
            else -> "in $days days"
        }

    override fun daysLate(days: Long) = if (days == 1L) "1 day ago" else "$days days ago"

    override fun kmLeft(km: String) = "$km to go"

    override fun kmLate(km: String) = "$km over"

    override fun statsLast(value: String) = "Last stretch: $value"

    override fun statsFuelPerKm(value: String) = "Fuel: $value"

    override fun statsEntries(count: Int) = if (count == 1) "1 entry" else "$count entries"

    override fun tier(tier: Int) = "Tier $tier"

    override fun alert(kind: AlertKind, vehicle: String) =
        when (kind) {
            AlertKind.WeekBefore -> "$vehicle · due in a week"
            AlertKind.OnTheDay -> "$vehicle · due today"
        }

    override fun communityRange(low: String, high: String) = "Most between $low and $high"

    override fun communityReports(count: Long) = if (count == 1L) "1 report" else "$count reports"
}

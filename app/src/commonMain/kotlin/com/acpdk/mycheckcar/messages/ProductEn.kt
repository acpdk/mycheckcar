package com.acpdk.mycheckcar.messages

import com.acpdk.mycheckcar.car.AlertKind
import com.acpdk.mycheckcar.car.DistanceUnit
import com.acpdk.mycheckcar.car.Economy
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.ExpenseType
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.IncomeType
import com.acpdk.mycheckcar.car.Item
import com.acpdk.mycheckcar.car.Package
import com.acpdk.mycheckcar.car.ServiceType
import com.acpdk.mycheckcar.car.VolumeUnit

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
    override val entryCharge = "Charge"
    override val serviceDone = "What was done"
    override val serviceDoneHint = "Each part schedules its own reminder from this service."
    override val serviceAlways = "Always included"
    override val serviceAdd = "Add a part"
    override val serviceStandard = "Save as my standard"
    override val serviceNext = "Next service"
    override val serviceNothingDue = "Nothing due in the next month or 1,000 km."
    override val serviceLog = "Log this service"
    override val maintenancePlan = "Maintenance plan"
    override val maintenanceScheduled = "Scheduled"
    override val maintenanceUnknown = "Not logged yet"
    override val maintenanceUnknownHint = "Log a service with these parts, or enter when they were last done, to get reminders."
    override val maintenanceOff = "Reminders off"
    override val maintenanceNoInterval = "No interval"
    override val maintenanceItemHint = "Usual interval for this vehicle. Leave a field empty if it does not apply."
    override val maintenanceRemind = "Remind me"
    override val maintenanceLastDate = "Last done"
    override val maintenanceLastHint = "Only if it was done before you logged it here."
    override val maintenanceReset = "Restore the usual values"
    override val packages = "Service packages"
    override val packagesHint = "What each service includes by default."
    override val packagesIntro = "Tick the parts your workshop usually does in each service. You can still change them each time."
    override val vehicleDistance = "Distance"
    override val vehicleVolume = "Volume"
    override val vehicleEconomy = "Fuel economy"
    override val categories = "Your categories"
    override val categoriesHint = "Add your own when logging a service or an expense."
    override val categoriesEmpty = "No categories of your own yet."
    override val categoryNew = "New category…"
    override val categoryName = "Name"
    override val categoryRename = "Rename"
    override val categoryDelete = "Delete"
    override val categoryDeleteTitle = "Delete this category?"
    override val categoryDeleteText = "Its entries keep their amount and show the generic type."
    override val entryIncome = "Income"
    override val entryIncomeType = "Type"
    override val vehicleWork = "I use it for work"
    override val vehicleWorkHint = "Taxi, ride-hailing or deliveries: log your income and see the balance."
    override val statsWork = "Work"
    override val statsIncome = "Income"
    override val statsBalance = "Balance"
    override val entryEnergyFuel = "Fuel"
    override val entryEnergyElectric = "Electricity"
    override val entryFullCharge = "Charged to full"
    override val entryFullChargeHint = "Consumption is measured between two full charges."
    override val entryMissedCharge = "I skipped a charge before this one"
    override val statsElectric = "Electric use"
    override val statsChargingHint = "Needs two full charges."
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
    override val reminderService = "What is it?"
    override val reminderServiceHint =
        "Insurance, road tax or financing fill in the usual interval. " +
            "Services are reminded part by part from the maintenance plan."
    override val reminderServiceNone = "None"
    override val reminderTitle = "Title"
    override val reminderTitleMissing = "Enter a title."
    override val reminderDueMissing = "Set a date, a mileage or both."
    override val reminderDate = "Date"
    override val reminderEveryMonths = "Repeat every (months)"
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
    override val communityHint = "Off unless you turn it on. Never your plate, your location or your identity."
    override val statsCommunity = "Drivers like you"
    override val statsCommunityConsumption = "Usual consumption"
    override val statsCommunityCost = "Usual cost per km"
    override val statsCommunityFuel = "Fuel price"
    override val statsCommunityEmpty = "Not enough data from cars like yours yet."
    override val shareTitle = "Help other drivers know what to expect"
    override val shareReason =
        "What a car really consumes and costs is the most useful thing the next owner of the same " +
            "model can know. Sharing it, anonymously, turns your logbook into their answer."
    override val shareBenefitYours =
        "A real comparison for your own car: usual consumption, cost per km and fuel price for the " +
            "same model."
    override val shareBenefitOthers = "Others see what a model really costs before buying it, or when something seems off."
    override val shareBenefitPrivate =
        "Anonymous by design. Never the plate, the vehicle's name, notes, exact dates, the exact " +
            "odometer or your location."
    override val sharePreview = "What would be sent"
    override val shareWithdraw =
        "It's up to you: the app works exactly the same, and you can turn sharing off at any time " +
            "in Settings."
    override val sharePurposes =
        "Reports are used for the community totals shown in the app, for statistics and for " +
            "anonymous datasets. They are never sold or shared one by one."
    override val shareDetails = "Read all the details"
    override val shareAccept = "Share anonymously"
    override val notNow = "Not now"
    override val sharedData = "Shared data"
    override val sharedDataRow = "What is sent, why and for how long"
    override val sharingOn = "Sharing is on. Reports go out at most once a day."
    override val sharingOff = "Sharing is off. Nothing is sent."
    override val whatIsSent = "What is sent"
    override val sentVehicle = "Make, model, year and fuel of each vehicle"
    override val sentFuel = "Consumption of each closed month, between full tanks"
    override val sentServices = "Service prices, and the time and distance between services of the same type"
    override val sentCosts = "Total cost and distance of each closed year"
    override val sentPlace = "Country (the phone's region) and currency"
    override val neverSent =
        "Never sent: the plate, the vehicle's name, notes, exact dates, the exact odometer (it is " +
            "rounded to 10,000 km) or your location."
    override val waitingToSend = "Waiting to send"
    override val whyTitle = "Why"
    override val whyText =
        "To know what each model really consumes and costs, and how often its services come due, " +
            "to give those answers back to everyone who uses the app, and to study them as anonymous " +
            "statistics."
    override val detailsTitle = "The details"
    override val legalBasis = "Legal basis"
    override val legalBasisText =
        "Your consent. You can withdraw it at any time; reports already sent stay, because nothing " +
            "links them to you."
    override val responsible = "Who is responsible"
    override val whereItGoes = "Where it goes"
    override val whereItGoesText = "Only to the app's own server. Nothing is sold or passed on to third parties."
    override val howItIsUsed = "How it is used"
    override val howItIsUsedText =
        "Inside the service, for the community totals, statistics and anonymous datasets. Anything " +
            "shown or published is a total of at least 10 reports; never report by report."
    override val howLong = "How long"
    override val howLongText = "Reports are deleted after 24 months."
    override val deleting = "Deleting"
    override val deletingText =
        "Sent reports can't be found again, because nothing identifies them. Turning sharing off " +
            "deletes what is still waiting on this phone."
    override val answersDownload = "Downloading the totals"
    override val answersDownloadText =
        "Once a day the app downloads the community totals, whether you share or not. The download " +
            "carries none of your data. Like any connection it shows your IP address; the server only " +
            "uses it to stop abuse and never stores it."
    override val privacyPolicy = "Privacy policy"
    override val lastSent = "Last batch sent"
    override val nothingSent = "Nothing sent yet."
    override val dataImport = "Import from CSV"
    override val dataImportHint = "Adds the vehicles and entries of a MyCheckCar CSV; repeated entries are skipped."
    override val dataImportFailed = "That file is not a MyCheckCar CSV."
    override val dataDelete = "Delete all data"
    override val dataDeleteTitle = "Delete all data forever?"
    override val dataDeleteText =
        "Vehicles, entries, reminders, settings and reports waiting to be sent are deleted from " +
            "this phone. There is no copy in the cloud, so this can't be undone."
    override val dataDeleteAction = "Delete everything"
    override val dataDeleted = "All data deleted"
    override val supportWeb = "acpdk.com"
    override val supportWebRow = "Who makes MyCheckCar"

    override val statsEmptyTitle = "No data yet"
    override val statsEmptyText = "Once you log fill-ups and costs, your fuel use and cost per kilometre show up here."
    override val statsConsumption = "Average fuel use"
    override val statsConsumptionHint = "Needs two full-tank fill-ups"
    override val statsCostPerKm = "Cost per km"
    override val statsSpent = "Total spent"
    override val statsDistance = "Distance"
    override val statsMonthly = "Spending per month"
    override val statsRangeHalf = "6 months"
    override val statsRangeYear = "1 year"
    override val statsRangeTwo = "2 years"
    override val statsConsumptionTrend = "Consumption over time"
    override val statsPriceTrend = "Price paid per litre or kWh"
    override val statsTrendEmpty = "Two full-tank fill-ups in this period are needed to draw it."
    override val statsPriceEmpty = "Fill-ups with amount and volume in this period show here."
    override val statsByKind = "By type"
    override val statsNone = "—"

    override val dataTitle = "Your data"
    override val dataHint =
        "Everything stays on this phone, outside the cloud backup and device transfer. Export a CSV " +
            "to keep a copy or to move to another phone."
    override val dataExport = "Export to CSV"
    override val dataExportHint = "Every vehicle and entry, for a spreadsheet or to import on another phone."
    override val dataExportFailed = "Couldn't export. Try again."

    override val supportTitle = "Support MyCheckCar"
    override val supporters = "Supporters"
    override val supportersRow = "The people who keep this app free"
    override val supportersTitle = "Free, no catch"
    override val supportersIntro =
        "Every app I make and publish is completely free: no ads, no payments, no accounts and no selling data. " +
            "If MyCheckCar helps you, you can back it on Patreon and your name shows up here with every update."
    override val supportPatreon = "Back it on Patreon"
    override val supportPatreonNote = "Opens Patreon in your browser. Backing it is voluntary and unlocks nothing in the app."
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
            EntryKind.Income -> "Income"
        }

    @Suppress("CyclomaticComplexMethod")
    override fun service(type: ServiceType) =
        when (type) {
            ServiceType.General -> "General service"
            ServiceType.OilChange -> "Oil change"
            ServiceType.AirFilter -> "Air filter"
            ServiceType.CabinFilter -> "Cabin filter"
            ServiceType.FuelFilter -> "Fuel filter"
            ServiceType.SparkPlugs -> "Spark plugs"
            ServiceType.Fluids -> "Fluids top-up"
            ServiceType.BrakePads -> "Brake pads"
            ServiceType.BrakeDiscs -> "Brake discs"
            ServiceType.BrakeFluid -> "Brake fluid"
            ServiceType.Coolant -> "Coolant"
            ServiceType.TimingBelt -> "Timing belt"
            ServiceType.Battery -> "Battery"
            ServiceType.Tyres -> "Tyres"
            ServiceType.TyreRotation -> "Tyre rotation"
            ServiceType.Alignment -> "Wheel alignment"
            ServiceType.Clutch -> "Clutch"
            ServiceType.Suspension -> "Suspension"
            ServiceType.AirConditioning -> "Air conditioning"
            ServiceType.Inspection -> "Technical inspection"
            ServiceType.Repair -> "Repair"
        }

    override fun expense(type: ExpenseType) =
        when (type) {
            ExpenseType.Insurance -> "Insurance"
            ExpenseType.Tax -> "Road tax"
            ExpenseType.Parking -> "Parking"
            ExpenseType.Tolls -> "Tolls"
            ExpenseType.Washing -> "Washing"
            ExpenseType.Fine -> "Fine"
            ExpenseType.Financing -> "Financing or leasing"
            ExpenseType.Accessories -> "Accessories"
            ExpenseType.Other -> "Other"
        }

    override fun entryOdometerLast(km: String) = "The last entry showed $km."

    override fun entryVolume(unit: String) = if (unit == "kWh") "Energy (kWh)" else if (unit == "gal") "Gallons" else "Litres"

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

    override fun statsEnergyPerKm(value: String) = "Energy: $value"

    override fun statsEntries(count: Int) = if (count == 1) "1 entry" else "$count entries"

    override fun tier(tier: Int) = "Tier $tier"

    override fun supportersCount(count: Int) =
        if (count == 1) "1 person keeps this app free" else "$count people keep this app free"

    override fun alert(kind: AlertKind, vehicle: String) =
        when (kind) {
            AlertKind.WeekBefore -> "$vehicle · due in a week"
            AlertKind.OnTheDay -> "$vehicle · due today"
        }

    override fun communityRange(low: String, high: String) = "Most between $low and $high"

    override fun communityReports(count: Long) = if (count == 1L) "1 report" else "$count reports"

    override fun dataImported(count: Int) = if (count == 1) "1 entry imported" else "$count entries imported"

    override fun dataImportLine(line: Int) = "That file is not a MyCheckCar CSV (line $line)."

    override fun income(type: IncomeType) =
        when (type) {
            IncomeType.Rides -> "Rides"
            IncomeType.Tips -> "Tips"
            IncomeType.Delivery -> "Deliveries"
            IncomeType.Mileage -> "Mileage paid back"
            IncomeType.Other -> "Other income"
        }

    override fun reminderOdometer(unit: String) = "At odometer ($unit)"

    override fun reminderEveryDistance(unit: String) = "Repeat every ($unit)"

    override fun distanceUnit(unit: DistanceUnit) =
        when (unit) {
            DistanceUnit.Km -> "Kilometres"
            DistanceUnit.Mi -> "Miles"
        }

    override fun volumeUnit(unit: VolumeUnit) =
        when (unit) {
            VolumeUnit.Litre -> "Litres"
            VolumeUnit.UsGallon -> "US gallons"
            VolumeUnit.ImperialGallon -> "Imperial gallons"
        }

    override fun economy(economy: Economy) =
        when (economy) {
            Economy.LitresPer100 -> "l/100 km"
            Economy.KmPerLitre -> "km/l"
            Economy.MpgUs -> "mpg (US)"
            Economy.MpgUk -> "mpg (UK)"
        }

    @Suppress("CyclomaticComplexMethod")
    override fun item(item: Item) =
        when (item) {
            Item.EngineOil -> "Engine oil"
            Item.OilFilter -> "Oil filter"
            Item.AirFilter -> "Air filter"
            Item.CabinFilter -> "Cabin filter"
            Item.FuelFilter -> "Fuel filter"
            Item.SparkPlugs -> "Spark plugs"
            Item.BrakeFluid -> "Brake fluid"
            Item.Coolant -> "Coolant"
            Item.TimingBelt -> "Timing belt"
            Item.AccessoryBelt -> "Accessory belt"
            Item.BrakePads -> "Brake pads"
            Item.BrakeDiscs -> "Brake discs"
            Item.Tyres -> "Tyres"
            Item.TyreRotation -> "Tyre rotation"
            Item.Alignment -> "Wheel alignment"
            Item.Battery -> "12 V battery"
            Item.Wipers -> "Wiper blades"
            Item.TransmissionOil -> "Gearbox oil"
            Item.AirConditioning -> "Air conditioning"
            Item.Inspection -> "Technical inspection"
            Item.Checkup -> "General check-up"
        }

    override fun pkg(pkg: Package) =
        when (pkg) {
            Package.OilChange -> "Oil change"
            Package.Basic -> "Basic service"
            Package.Intermediate -> "Intermediate service"
            Package.Full -> "Full service"
            Package.Electric -> "Electric car service"
            Package.Brakes -> "Brakes"
            Package.Tyres -> "Tyres"
            Package.TimingBelt -> "Timing belt kit"
            Package.Inspection -> "Technical inspection"
            Package.Battery -> "Battery"
            Package.AirConditioning -> "Air conditioning"
            Package.Repair -> "Repair"
        }

    override fun serviceDue(items: String, due: String) = "Next service: $items · $due"

    override fun everyMonths(months: Int) = if (months == 1) "Every month" else "Every $months months"

    override fun maintenanceNext(next: String) = "next $next"
}

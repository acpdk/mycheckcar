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
internal interface ProductMessages {
    val decimal: Char
    val months: List<String>
    val save: String

    val log: String
    val stats: String
    val reminders: String
    val vehicles: String

    val vehiclePick: String
    val vehicleNew: String
    val vehicle: String
    val vehiclesEmptyTitle: String
    val vehiclesEmptyText: String
    val vehicleCurrent: String
    val vehicleArchived: String
    val vehicleName: String
    val vehicleNameHint: String
    val vehicleNameMissing: String
    val vehicleMake: String
    val vehicleModel: String
    val vehicleYear: String
    val vehicleYearInvalid: String
    val vehiclePlate: String
    val vehiclePlateHint: String
    val vehicleFuel: String
    val vehicleCurrency: String
    val vehicleArchive: String
    val vehicleArchiveHint: String
    val vehicleDelete: String
    val vehicleDeleteTitle: String
    val vehicleDeleteText: String

    val logNoVehicleTitle: String
    val logNoVehicleText: String
    val logEmptyTitle: String
    val logEmptyText: String

    val entryNew: String
    val entryRefuel: String
    val entryService: String
    val entryExpense: String
    val entryDelete: String
    val entryDeleted: String
    val entryDate: String
    val entryDateHint: String
    val entryDateInvalid: String
    val entryOdometer: String
    val entryOdometerInvalid: String
    val entryVolumeInvalid: String
    val entryServiceType: String
    val entryExpenseType: String
    val entryAmountInvalid: String
    val entryFullTank: String
    val entryCharge: String
    val serviceDone: String
    val serviceDoneHint: String
    val serviceAlways: String
    val serviceAdd: String
    val serviceStandard: String
    val serviceNext: String
    val serviceNothingDue: String
    val serviceLog: String
    val maintenancePlan: String
    val maintenanceScheduled: String
    val maintenanceUnknown: String
    val maintenanceUnknownHint: String
    val maintenanceOff: String
    val maintenanceNoInterval: String
    val maintenanceItemHint: String
    val maintenanceRemind: String
    val maintenanceLastDate: String
    val maintenanceLastHint: String
    val maintenanceReset: String
    val packages: String
    val packagesHint: String
    val packagesIntro: String
    val vehicleDistance: String
    val vehicleVolume: String
    val vehicleEconomy: String
    val categories: String
    val categoriesHint: String
    val categoriesEmpty: String
    val categoryNew: String
    val categoryName: String
    val categoryRename: String
    val categoryDelete: String
    val categoryDeleteTitle: String
    val categoryDeleteText: String
    val entryIncome: String
    val entryIncomeType: String
    val vehicleWork: String
    val vehicleWorkHint: String
    val statsWork: String
    val statsIncome: String
    val statsBalance: String
    val entryEnergyFuel: String
    val entryEnergyElectric: String
    val entryFullCharge: String
    val entryFullChargeHint: String
    val entryMissedCharge: String
    val statsElectric: String
    val statsChargingHint: String
    val entryFullTankHint: String
    val entryMissed: String
    val entryMissedHint: String
    val entryNote: String

    val reminder: String
    val reminderNew: String
    val reminderDelete: String
    val reminderOpen: String
    val reminderOverdue: String
    val reminderSoon: String
    val reminderLater: String
    val reminderService: String
    val reminderServiceHint: String
    val reminderServiceNone: String
    val reminderTitle: String
    val reminderTitleMissing: String
    val reminderDueMissing: String
    val reminderDate: String
    val reminderEveryMonths: String
    val reminderRepeatHint: String
    val reminderNumberInvalid: String
    val remindersEmptyTitle: String
    val remindersEmptyText: String
    val notifyTitle: String
    val notifyReminders: String
    val notifyHint: String
    val notifyBlocked: String
    val communityTitle: String
    val communityShare: String
    val communityHint: String
    val statsCommunity: String
    val statsCommunityConsumption: String
    val statsCommunityCost: String
    val statsCommunityFuel: String
    val statsCommunityEmpty: String
    val shareTitle: String
    val shareReason: String
    val shareBenefitYours: String
    val shareBenefitOthers: String
    val shareBenefitPrivate: String
    val sharePreview: String
    val shareWithdraw: String
    val sharePurposes: String
    val shareDetails: String
    val shareAccept: String
    val notNow: String
    val sharedData: String
    val sharedDataRow: String
    val sharingOn: String
    val sharingOff: String
    val whatIsSent: String
    val sentVehicle: String
    val sentFuel: String
    val sentServices: String
    val sentCosts: String
    val sentPlace: String
    val neverSent: String
    val waitingToSend: String
    val whyTitle: String
    val whyText: String
    val detailsTitle: String
    val legalBasis: String
    val legalBasisText: String
    val responsible: String
    val whereItGoes: String
    val whereItGoesText: String
    val howItIsUsed: String
    val howItIsUsedText: String
    val howLong: String
    val howLongText: String
    val deleting: String
    val deletingText: String
    val answersDownload: String
    val answersDownloadText: String
    val privacyPolicy: String
    val lastSent: String
    val nothingSent: String
    val dataImport: String
    val dataImportHint: String
    val dataImportFailed: String
    val dataDelete: String
    val dataDeleteTitle: String
    val dataDeleteText: String
    val dataDeleteAction: String
    val dataDeleted: String
    val supportWeb: String
    val supportWebRow: String

    val statsEmptyTitle: String
    val statsEmptyText: String
    val statsConsumption: String
    val statsConsumptionHint: String
    val statsCostPerKm: String
    val statsSpent: String
    val statsDistance: String
    val statsMonthly: String
    val statsRangeHalf: String
    val statsRangeYear: String
    val statsRangeTwo: String
    val statsConsumptionTrend: String
    val statsPriceTrend: String
    val statsTrendEmpty: String
    val statsPriceEmpty: String
    val statsByKind: String
    val statsNone: String

    val dataTitle: String
    val dataHint: String
    val dataExport: String
    val dataExportHint: String
    val dataExportFailed: String

    val supportTitle: String
    val supporters: String
    val supportersRow: String
    val supportersTitle: String
    val supportersIntro: String
    val supportPatreon: String
    val supportPatreonNote: String
    val supportersNames: String
    val supportersHint: String
    val supportersEmpty: String

    fun fuel(fuel: Fuel): String

    fun kind(kind: EntryKind): String

    fun service(type: ServiceType): String

    fun expense(type: ExpenseType): String

    fun item(item: Item): String

    fun pkg(pkg: Package): String

    fun serviceDue(items: String, due: String): String

    fun everyMonths(months: Int): String

    fun maintenanceNext(next: String): String

    fun reminderOdometer(unit: String): String

    fun reminderEveryDistance(unit: String): String

    fun distanceUnit(unit: DistanceUnit): String

    fun volumeUnit(unit: VolumeUnit): String

    fun economy(economy: Economy): String

    fun income(type: IncomeType): String

    fun entryOdometerLast(km: String): String

    fun entryVolume(unit: String): String

    fun entryAmount(currency: String): String

    fun daysLeft(days: Long): String

    fun daysLate(days: Long): String

    fun kmLeft(km: String): String

    fun kmLate(km: String): String

    fun statsLast(value: String): String

    fun statsFuelPerKm(value: String): String

    fun statsEnergyPerKm(value: String): String

    fun statsEntries(count: Int): String

    fun tier(tier: Int): String

    fun supportersCount(count: Int): String

    fun alert(kind: AlertKind, vehicle: String): String

    fun communityRange(low: String, high: String): String

    fun communityReports(count: Long): String

    fun dataImported(count: Int): String

    fun dataImportLine(line: Int): String

}

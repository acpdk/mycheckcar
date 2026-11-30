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
internal object ProductEs : ProductMessages {
    override val decimal = ','
    override val months = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sept", "oct", "nov", "dic")
    override val save = "Guardar"

    override val log = "Registro"
    override val stats = "Estadísticas"
    override val reminders = "Recordatorios"
    override val vehicles = "Vehículos"

    override val vehiclePick = "Vehículo"
    override val vehicleNew = "Añadir vehículo"
    override val vehicle = "Vehículo"
    override val vehiclesEmptyTitle = "Aún no hay vehículos"
    override val vehiclesEmptyText = "Añade tu coche o tu moto para empezar a llevar sus gastos."
    override val vehicleCurrent = "En uso"
    override val vehicleArchived = "Archivado"
    override val vehicleName = "Nombre"
    override val vehicleNameHint = "Por ejemplo, El León"
    override val vehicleNameMissing = "Escribe un nombre, una marca o un modelo."
    override val vehicleMake = "Marca"
    override val vehicleModel = "Modelo"
    override val vehicleYear = "Año"
    override val vehicleYearInvalid = "Escribe un año como 2016."
    override val vehiclePlate = "Matrícula"
    override val vehiclePlateHint = "Solo se guarda en este dispositivo."
    override val vehicleFuel = "Combustible"
    override val vehicleCurrency = "Moneda"
    override val vehicleArchive = "Archivar"
    override val vehicleArchiveHint = "Lo oculta del selector sin borrar su historial."
    override val vehicleDelete = "Eliminar vehículo"
    override val vehicleDeleteTitle = "¿Eliminar este vehículo?"
    override val vehicleDeleteText = "Se borran también todos sus registros y recordatorios. No se puede deshacer."

    override val logNoVehicleTitle = "Empieza por tu vehículo"
    override val logNoVehicleText = "Añade un vehículo y apunta repostajes, mantenimientos y gastos."
    override val logEmptyTitle = "Aún no hay registros"
    override val logEmptyText = "Apunta tu próximo repostaje con el depósito lleno para calcular el consumo real."

    override val entryNew = "Añadir"
    override val entryRefuel = "Repostaje"
    override val entryService = "Mantenimiento"
    override val entryExpense = "Gasto"
    override val entryDelete = "Eliminar registro"
    override val entryDeleted = "Registro eliminado"
    override val entryDate = "Fecha"
    override val entryDateHint = "AAAA-MM-DD"
    override val entryDateInvalid = "Escribe una fecha como 2026-11-29."
    override val entryOdometer = "Cuentakilómetros"
    override val entryOdometerInvalid = "Escribe los kilómetros que marca el coche."
    override val entryVolumeInvalid = "Escribe la cantidad repostada."
    override val entryServiceType = "Tipo"
    override val entryExpenseType = "Tipo"
    override val entryAmountInvalid = "Escribe el importe, por ejemplo 45,30."
    override val entryFullTank = "Depósito lleno"
    override val entryCharge = "Carga"
    override val serviceDone = "Qué se hizo"
    override val serviceDoneHint = "Cada pieza programa su propio aviso a partir de este mantenimiento."
    override val serviceAlways = "Siempre incluido"
    override val serviceAdd = "Añadir pieza"
    override val serviceStandard = "Guardar como mi estándar"
    override val serviceNext = "Próximo mantenimiento"
    override val serviceNothingDue = "Nada pendiente en el próximo mes ni en 1.000 km."
    override val serviceLog = "Anotar este mantenimiento"
    override val maintenancePlan = "Plan de mantenimiento"
    override val maintenanceScheduled = "Programado"
    override val maintenanceUnknown = "Sin registrar"
    override val maintenanceUnknownHint =
        "Anota un mantenimiento con estas piezas, o indica cuándo se hicieron por última vez, para " +
            "recibir avisos."
    override val maintenanceOff = "Sin avisos"
    override val maintenanceNoInterval = "Sin intervalo"
    override val maintenanceItemHint = "Intervalo habitual para este vehículo. Deja vacío lo que no aplique."
    override val maintenanceRemind = "Avisarme"
    override val maintenanceLastDate = "Última vez"
    override val maintenanceLastHint = "Solo si se hizo antes de anotarlo aquí."
    override val maintenanceReset = "Restablecer los valores habituales"
    override val packages = "Paquetes de mantenimiento"
    override val packagesHint = "Qué incluye por defecto cada mantenimiento."
    override val packagesIntro = "Marca las piezas que tu taller suele hacer en cada mantenimiento. Podrás cambiarlas cada vez."
    override val vehicleDistance = "Distancia"
    override val vehicleVolume = "Volumen"
    override val vehicleEconomy = "Consumo en"
    override val categories = "Categorías propias"
    override val categoriesHint = "Añade las tuyas al anotar un mantenimiento o un gasto."
    override val categoriesEmpty = "Todavía no tienes categorías propias."
    override val categoryNew = "Nueva categoría…"
    override val categoryName = "Nombre"
    override val categoryRename = "Renombrar"
    override val categoryDelete = "Borrar"
    override val categoryDeleteTitle = "¿Borrar esta categoría?"
    override val categoryDeleteText = "Sus registros conservan el importe y muestran el tipo genérico."
    override val entryIncome = "Ingreso"
    override val entryIncomeType = "Tipo"
    override val vehicleWork = "Lo uso para trabajar"
    override val vehicleWorkHint = "Taxi, VTC o reparto: anota tus ingresos y ve el balance."
    override val statsWork = "Trabajo"
    override val statsIncome = "Ingresos"
    override val statsBalance = "Balance"
    override val entryEnergyFuel = "Combustible"
    override val entryEnergyElectric = "Electricidad"
    override val entryFullCharge = "Carga completa"
    override val entryFullChargeHint = "El consumo se mide entre dos cargas completas."
    override val entryMissedCharge = "Me salté alguna carga antes de esta"
    override val statsElectric = "Consumo eléctrico"
    override val statsChargingHint = "Hacen falta dos cargas completas."
    override val entryFullTankHint = "El consumo se calcula entre dos repostajes con el depósito lleno."
    override val entryMissed = "Me salté algún repostaje antes de este"
    override val entryMissedHint = "Así este tramo no cuenta para el consumo."
    override val entryNote = "Nota"

    override val reminder = "Recordatorio"
    override val reminderNew = "Nuevo recordatorio"
    override val reminderDelete = "Eliminar recordatorio"
    override val reminderOpen = "Ver"
    override val reminderOverdue = "Vencido"
    override val reminderSoon = "Pronto"
    override val reminderLater = "Más adelante"
    override val reminderService = "¿Qué es?"
    override val reminderServiceHint =
        "Seguro, impuesto o financiación rellenan el intervalo habitual. " +
            "Los mantenimientos se avisan pieza a pieza desde el plan de mantenimiento."
    override val reminderServiceNone = "Ninguno"
    override val reminderTitle = "Título"
    override val reminderTitleMissing = "Escribe un título."
    override val reminderDueMissing = "Pon una fecha, unos kilómetros o los dos."
    override val reminderDate = "Fecha"
    override val reminderEveryMonths = "Repetir cada (meses)"
    override val reminderRepeatHint = "Déjalo vacío si no se repite."
    override val reminderNumberInvalid = "Escribe un número entero."
    override val remindersEmptyTitle = "Sin recordatorios"
    override val remindersEmptyText = "Añade la inspección técnica, el seguro o el cambio de aceite y te avisaremos aquí."
    override val notifyTitle = "Avisos"
    override val notifyReminders = "Avisar de los recordatorios"
    override val notifyHint =
        "Una semana antes de la fecha y el mismo día, a las 9:00." +
            " Los recordatorios por kilómetros aparecen en el registro al anotar el cuentakilómetros."
    override val notifyBlocked = "Las notificaciones de MyCheckCar están bloqueadas. Actívalas en los ajustes del sistema."
    override val communityTitle = "Comunidad"
    override val communityShare = "Compartir datos anónimos"
    override val communityHint = "Desactivado salvo que lo actives. Nunca tu matrícula, tu ubicación ni tu identidad."
    override val statsCommunity = "Conductores como tú"
    override val statsCommunityConsumption = "Consumo habitual"
    override val statsCommunityCost = "Coste por km habitual"
    override val statsCommunityFuel = "Precio del combustible"
    override val statsCommunityEmpty = "Aún no hay suficientes datos de coches como el tuyo."
    override val shareTitle = "Ayuda a otros conductores a saber qué esperar"
    override val shareReason =
        "Lo que un coche consume y cuesta de verdad es lo más útil que puede saber el siguiente " +
            "dueño del mismo modelo. Compartirlo, de forma anónima, convierte tu registro en su " +
            "respuesta."
    override val shareBenefitYours =
        "Una comparación real para tu propio coche: consumo habitual, coste por km y precio del " +
            "combustible del mismo modelo."
    override val shareBenefitOthers = "Otros ven lo que cuesta de verdad un modelo antes de comprarlo o cuando algo no cuadra."
    override val shareBenefitPrivate =
        "Anónimo por diseño. Nunca la matrícula, el nombre del vehículo, las notas, las fechas " +
            "exactas, los kilómetros exactos ni tu ubicación."
    override val sharePreview = "Lo que se enviaría"
    override val shareWithdraw =
        "Tú decides: la app funciona exactamente igual y puedes desactivar el uso compartido en " +
            "cualquier momento en Ajustes."
    override val sharePurposes =
        "Los informes se usan para los totales de la comunidad que muestra la app, para " +
            "estadísticas y para conjuntos de datos anónimos. Nunca se venden ni se comparten uno a uno."
    override val shareDetails = "Leer todos los detalles"
    override val shareAccept = "Compartir de forma anónima"
    override val notNow = "Ahora no"
    override val sharedData = "Datos compartidos"
    override val sharedDataRow = "Qué se envía, por qué y durante cuánto tiempo"
    override val sharingOn = "El uso compartido está activado. Los informes salen como mucho una vez al día."
    override val sharingOff = "El uso compartido está desactivado. No se envía nada."
    override val whatIsSent = "Qué se envía"
    override val sentVehicle = "Marca, modelo, año y combustible de cada vehículo"
    override val sentFuel = "Consumo de cada mes cerrado, entre depósitos llenos"
    override val sentServices = "Precios de los mantenimientos y el tiempo y la distancia entre mantenimientos del mismo tipo"
    override val sentCosts = "Gasto total y distancia de cada año cerrado"
    override val sentPlace = "País (la región del teléfono) y moneda"
    override val neverSent =
        "Nunca se envía: la matrícula, el nombre del vehículo, las notas, las fechas exactas, los " +
            "kilómetros exactos (se redondean a 10.000 km) ni tu ubicación."
    override val waitingToSend = "Pendientes de enviar"
    override val whyTitle = "Por qué"
    override val whyText =
        "Para saber lo que consume y cuesta de verdad cada modelo y cada cuánto tocan sus " +
            "mantenimientos, devolver esas respuestas a todos los que usan la app y estudiarlas como " +
            "estadísticas anónimas."
    override val detailsTitle = "Los detalles"
    override val legalBasis = "Base jurídica"
    override val legalBasisText =
        "Tu consentimiento. Puedes retirarlo en cualquier momento; los informes ya enviados " +
            "permanecen, porque nada los vincula contigo."
    override val responsible = "Quién es el responsable"
    override val whereItGoes = "Adónde van"
    override val whereItGoesText = "Solo al servidor propio de la app. No se vende ni se cede nada a terceros."
    override val howItIsUsed = "Cómo se usan"
    override val howItIsUsedText =
        "Dentro del servicio, para los totales de la comunidad, estadísticas y conjuntos de datos " +
            "anónimos. Lo que se muestra o se publica son totales de al menos 10 informes; nunca " +
            "informe a informe."
    override val howLong = "Durante cuánto tiempo"
    override val howLongText = "Los informes se eliminan a los 24 meses."
    override val deleting = "Eliminación"
    override val deletingText =
        "Los informes enviados no se pueden volver a encontrar, ya que nada los identifica. Al " +
            "desactivar el uso compartido se elimina lo que aún está pendiente en este teléfono."
    override val answersDownload = "Descarga de los totales"
    override val answersDownloadText =
        "Una vez al día la app descarga los totales de la comunidad, compartas o no. La descarga no " +
            "lleva ningún dato tuyo. Como cualquier conexión, muestra tu dirección IP; el servidor solo " +
            "la usa para frenar abusos y nunca la almacena."
    override val privacyPolicy = "Política de privacidad"
    override val lastSent = "Último lote enviado"
    override val nothingSent = "Todavía no se ha enviado nada."
    override val dataImport = "Importar desde CSV"
    override val dataImportHint = "Añade los vehículos y registros de un CSV de MyCheckCar; los registros repetidos se omiten."
    override val dataImportFailed = "Ese archivo no es un CSV de MyCheckCar."
    override val dataDelete = "Borrar todos los datos"
    override val dataDeleteTitle = "¿Borrar todos los datos para siempre?"
    override val dataDeleteText =
        "Se borran de este teléfono los vehículos, los registros, los recordatorios, los ajustes y " +
            "los informes pendientes de enviar. No hay copia en la nube, así que no se puede deshacer."
    override val dataDeleteAction = "Borrar todo"
    override val dataDeleted = "Datos borrados"
    override val supportWeb = "acpdk.com"
    override val supportWebRow = "Quién hace MyCheckCar"

    override val statsEmptyTitle = "Aún no hay datos"
    override val statsEmptyText = "Cuando apuntes repostajes y gastos verás aquí tu consumo y lo que te cuesta cada kilómetro."
    override val statsConsumption = "Consumo medio"
    override val statsConsumptionHint = "Necesita dos repostajes con depósito lleno"
    override val statsCostPerKm = "Coste por km"
    override val statsSpent = "Gasto total"
    override val statsDistance = "Distancia"
    override val statsMonthly = "Gasto por mes"
    override val statsRangeHalf = "6 meses"
    override val statsRangeYear = "1 año"
    override val statsRangeTwo = "2 años"
    override val statsConsumptionTrend = "Evolución del consumo"
    override val statsPriceTrend = "Precio pagado por litro o kWh"
    override val statsTrendEmpty = "Hacen falta dos repostajes con el depósito lleno en este periodo para dibujarlo."
    override val statsPriceEmpty = "Aquí aparecen los repostajes del periodo con importe y cantidad."
    override val statsByKind = "Por tipo"
    override val statsNone = "—"

    override val dataTitle = "Tus datos"
    override val dataHint =
        "Todo se queda en este teléfono, fuera de la copia en la nube y de la transferencia entre " +
            "dispositivos. Exporta un CSV para guardar una copia o pasarlo a otro teléfono."
    override val dataExport = "Exportar a CSV"
    override val dataExportHint =
        "Todos los vehículos y registros, para una hoja de cálculo o para importarlos en otro " +
            "teléfono."
    override val dataExportFailed = "No se pudo exportar. Inténtalo de nuevo."

    override val supportTitle = "Apoya MyCheckCar"
    override val supporters = "Mecenas"
    override val supportersRow = "Las personas que mantienen esta app gratis"
    override val supportersTitle = "Gratis, sin trampa"
    override val supportersIntro =
        "Todas las apps que creo y publico son completamente gratis: sin anuncios, sin pagos, sin cuentas y sin vender datos. " +
            "Si MyCheckCar te ayuda, puedes apoyarla en Patreon y tu nombre aparecerá aquí, en cada actualización."
    override val supportPatreon = "Apoyar en Patreon"
    override val supportPatreonNote = "Se abre Patreon en el navegador. Apoyar es voluntario y no desbloquea nada en la app."
    override val supportersNames = "Mecenas"
    override val supportersHint = "Los nombres nuevos se añaden en cada actualización."
    override val supportersEmpty = "Aún no hay nombres. El tuyo puede ser el primero."

    override fun fuel(fuel: Fuel) =
        when (fuel) {
            Fuel.Petrol -> "Gasolina"
            Fuel.Diesel -> "Diésel"
            Fuel.Hybrid -> "Híbrido"
            Fuel.PlugInHybrid -> "Híbrido enchufable"
            Fuel.Electric -> "Eléctrico"
            Fuel.Lpg -> "GLP"
            Fuel.Cng -> "GNC"
        }

    override fun kind(kind: EntryKind) =
        when (kind) {
            EntryKind.Refuel -> "Combustible"
            EntryKind.Service -> "Mantenimiento"
            EntryKind.Expense -> "Otros gastos"
            EntryKind.Income -> "Ingresos"
        }

    @Suppress("CyclomaticComplexMethod")
    override fun service(type: ServiceType) =
        when (type) {
            ServiceType.General -> "Revisión general"
            ServiceType.OilChange -> "Cambio de aceite"
            ServiceType.AirFilter -> "Filtro de aire"
            ServiceType.CabinFilter -> "Filtro de habitáculo"
            ServiceType.FuelFilter -> "Filtro de combustible"
            ServiceType.SparkPlugs -> "Bujías"
            ServiceType.Fluids -> "Niveles y líquidos"
            ServiceType.BrakePads -> "Pastillas de freno"
            ServiceType.BrakeDiscs -> "Discos de freno"
            ServiceType.BrakeFluid -> "Líquido de frenos"
            ServiceType.Coolant -> "Refrigerante"
            ServiceType.TimingBelt -> "Correa de distribución"
            ServiceType.Battery -> "Batería"
            ServiceType.Tyres -> "Neumáticos"
            ServiceType.TyreRotation -> "Rotación de neumáticos"
            ServiceType.Alignment -> "Alineación"
            ServiceType.Clutch -> "Embrague"
            ServiceType.Suspension -> "Suspensión"
            ServiceType.AirConditioning -> "Aire acondicionado"
            ServiceType.Inspection -> "Inspección técnica"
            ServiceType.Repair -> "Reparación"
        }

    override fun expense(type: ExpenseType) =
        when (type) {
            ExpenseType.Insurance -> "Seguro"
            ExpenseType.Tax -> "Impuesto de circulación"
            ExpenseType.Parking -> "Aparcamiento"
            ExpenseType.Tolls -> "Peajes"
            ExpenseType.Washing -> "Lavado"
            ExpenseType.Fine -> "Multa"
            ExpenseType.Financing -> "Financiación o renting"
            ExpenseType.Accessories -> "Accesorios"
            ExpenseType.Other -> "Otro"
        }

    override fun entryOdometerLast(km: String) = "El último registro marcaba $km."

    override fun entryVolume(unit: String) = if (unit == "kWh") "Energía (kWh)" else if (unit == "gal") "Galones" else "Litros"

    override fun entryAmount(currency: String) = "Importe ($currency)"

    override fun daysLeft(days: Long) =
        when (days) {
            0L -> "hoy"
            1L -> "mañana"
            else -> "en $days días"
        }

    override fun daysLate(days: Long) = if (days == 1L) "hace 1 día" else "hace $days días"

    override fun kmLeft(km: String) = "faltan $km"

    override fun kmLate(km: String) = "pasado por $km"

    override fun statsLast(value: String) = "Último tramo: $value"

    override fun statsFuelPerKm(value: String) = "Combustible: $value"

    override fun statsEnergyPerKm(value: String) = "Energía: $value"

    override fun statsEntries(count: Int) = if (count == 1) "1 registro" else "$count registros"

    override fun tier(tier: Int) = "Nivel $tier"

    override fun supportersCount(count: Int) =
        if (count == 1) "1 persona mantiene esta app gratis" else "$count personas mantienen esta app gratis"

    override fun alert(kind: AlertKind, vehicle: String) =
        when (kind) {
            AlertKind.WeekBefore -> "$vehicle · vence en una semana"
            AlertKind.OnTheDay -> "$vehicle · vence hoy"
        }

    override fun communityRange(low: String, high: String) = "La mayoría entre $low y $high"

    override fun communityReports(count: Long) = if (count == 1L) "1 informe" else "$count informes"

    override fun dataImported(count: Int) = if (count == 1) "1 registro importado" else "$count registros importados"

    override fun dataImportLine(line: Int) = "Ese archivo no es un CSV de MyCheckCar (línea $line)."

    override fun income(type: IncomeType) =
        when (type) {
            IncomeType.Rides -> "Viajes"
            IncomeType.Tips -> "Propinas"
            IncomeType.Delivery -> "Repartos"
            IncomeType.Mileage -> "Kilometraje pagado"
            IncomeType.Other -> "Otros ingresos"
        }

    override fun reminderOdometer(unit: String) = "Con el cuentakilómetros en ($unit)"

    override fun reminderEveryDistance(unit: String) = "Repetir cada ($unit)"

    override fun distanceUnit(unit: DistanceUnit) =
        when (unit) {
            DistanceUnit.Km -> "Kilómetros"
            DistanceUnit.Mi -> "Millas"
        }

    override fun volumeUnit(unit: VolumeUnit) =
        when (unit) {
            VolumeUnit.Litre -> "Litros"
            VolumeUnit.UsGallon -> "Galones de EE. UU."
            VolumeUnit.ImperialGallon -> "Galones imperiales"
        }

    override fun economy(economy: Economy) =
        when (economy) {
            Economy.LitresPer100 -> "l/100 km"
            Economy.KmPerLitre -> "km/l"
            Economy.MpgUs -> "mpg (EE. UU.)"
            Economy.MpgUk -> "mpg (R. U.)"
        }

    @Suppress("CyclomaticComplexMethod")
    override fun item(item: Item) =
        when (item) {
            Item.EngineOil -> "Aceite de motor"
            Item.OilFilter -> "Filtro de aceite"
            Item.AirFilter -> "Filtro de aire"
            Item.CabinFilter -> "Filtro de habitáculo"
            Item.FuelFilter -> "Filtro de combustible"
            Item.SparkPlugs -> "Bujías"
            Item.BrakeFluid -> "Líquido de frenos"
            Item.Coolant -> "Refrigerante"
            Item.TimingBelt -> "Correa de distribución"
            Item.AccessoryBelt -> "Correa de accesorios"
            Item.BrakePads -> "Pastillas de freno"
            Item.BrakeDiscs -> "Discos de freno"
            Item.Tyres -> "Neumáticos"
            Item.TyreRotation -> "Rotación de neumáticos"
            Item.Alignment -> "Alineación"
            Item.Battery -> "Batería de 12 V"
            Item.Wipers -> "Escobillas"
            Item.TransmissionOil -> "Aceite de caja de cambios"
            Item.AirConditioning -> "Aire acondicionado"
            Item.Inspection -> "Inspección técnica"
            Item.Checkup -> "Revisión general"
        }

    override fun pkg(pkg: Package) =
        when (pkg) {
            Package.OilChange -> "Cambio de aceite"
            Package.Basic -> "Mantenimiento básico"
            Package.Intermediate -> "Mantenimiento intermedio"
            Package.Full -> "Mantenimiento completo"
            Package.Electric -> "Mantenimiento de eléctrico"
            Package.Brakes -> "Frenos"
            Package.Tyres -> "Neumáticos"
            Package.TimingBelt -> "Kit de distribución"
            Package.Inspection -> "Inspección técnica"
            Package.Battery -> "Batería"
            Package.AirConditioning -> "Aire acondicionado"
            Package.Repair -> "Reparación"
        }

    override fun serviceDue(items: String, due: String) = "Próximo mantenimiento: $items · $due"

    override fun everyMonths(months: Int) = if (months == 1) "Cada mes" else "Cada $months meses"

    override fun maintenanceNext(next: String) = "próximo: $next"
}

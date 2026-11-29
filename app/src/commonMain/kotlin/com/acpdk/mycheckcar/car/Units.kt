package com.acpdk.mycheckcar.car

import kotlin.math.roundToLong

public enum class DistanceUnit(public val id: String, public val km: Double, public val label: String) {
    Km("km", 1.0, "km"),
    Mi("mi", 1.609344, "mi"),
    ;

    public companion object {
        public fun of(id: String?): DistanceUnit = entries.firstOrNull { it.id == id } ?: Km
    }
}

public enum class VolumeUnit(public val id: String, public val ml: Double, public val label: String) {
    Litre("l", 1_000.0, "l"),
    UsGallon("gal_us", 3_785.411784, "gal"),
    ImperialGallon("gal_uk", 4_546.09, "gal"),
    ;

    public companion object {
        public fun of(id: String?): VolumeUnit = entries.firstOrNull { it.id == id } ?: Litre
    }
}

public enum class Economy(public val id: String) {
    LitresPer100("l100"),
    KmPerLitre("km_l"),
    MpgUs("mpg_us"),
    MpgUk("mpg_uk"),
    ;

    public companion object {
        public fun of(id: String?): Economy = entries.firstOrNull { it.id == id } ?: LitresPer100
    }
}

public data class Units(
    val distance: DistanceUnit = DistanceUnit.Km,
    val volume: VolumeUnit = VolumeUnit.Litre,
    val economy: Economy = Economy.LitresPer100,
) {
    public fun distance(km: Long): Double = km / distance.km

    public fun toKm(value: Double): Long = (value * distance.km).roundToLong()

    public fun volume(stored: Long, electric: Boolean): Double = if (electric) stored / THOUSAND else stored / volume.ml

    public fun toStored(thousandths: Long, electric: Boolean): Long =
        if (electric) thousandths else (thousandths / THOUSAND * volume.ml).roundToLong()

    public fun volumeLabel(electric: Boolean): String = if (electric) "kWh" else volume.label

    public fun economy(per100: Double, electric: Boolean): Double =
        when (economy) {
            Economy.LitresPer100 -> per100
            Economy.KmPerLitre -> HUNDRED / per100
            Economy.MpgUs -> if (electric) MI_PER_KWH / per100 else MPG_US / per100
            Economy.MpgUk -> if (electric) MI_PER_KWH / per100 else MPG_UK / per100
        }

    public fun economyLabel(electric: Boolean): String =
        when (economy) {
            Economy.LitresPer100 -> if (electric) "kWh/100 km" else "l/100 km"
            Economy.KmPerLitre -> if (electric) "km/kWh" else "km/l"
            Economy.MpgUs, Economy.MpgUk -> if (electric) "mi/kWh" else "mpg"
        }

    public fun perDistance(perKm: Double): Double = perKm * distance.km

    public fun perVolume(perLitre: Double, electric: Boolean): Double = if (electric) perLitre else perLitre * volume.ml / THOUSAND

    public companion object {
        public val Metric: Units = Units()
        private const val THOUSAND = 1_000.0
        private const val HUNDRED = 100.0
        private const val MPG_US = 235.214583
        private const val MPG_UK = 282.480936
        private const val MI_PER_KWH = 62.1371192
    }
}

public object Regions {
    private val US = setOf("US", "LR", "MM")
    private val UK = setOf("GB", "IM", "JE", "GG")
    private val KM_PER_LITRE =
        setOf(
            "MX", "CO", "BR", "PE", "EC", "CL", "AR", "BO", "PY", "UY", "VE", "JP", "IN", "ID", "PH", "TH", "VN", "KR", "BD", "PK", "LK",
            "NP",
        )
    private val POINT_DECIMAL = setOf("MX", "GT", "HN", "SV", "NI", "PA", "DO", "PR", "US")
    private val COMMA_DECIMAL = setOf("ZA")
    private val EURO =
        setOf(
            "ES", "FR", "DE", "IT", "PT", "NL", "BE", "LU", "AT", "IE", "FI", "GR", "SK", "SI", "EE", "LV", "LT", "MT", "CY", "HR",
            "AD", "MC", "SM", "VA", "ME", "XK",
        )
    private val CURRENCY =
        mapOf(
            "US" to "USD", "GB" to "GBP", "MX" to "MXN", "AR" to "ARS", "CO" to "COP", "CL" to "CLP", "PE" to "PEN", "BR" to "BRL",
            "UY" to "UYU", "PY" to "PYG", "BO" to "BOB", "VE" to "VES", "EC" to "USD", "PA" to "USD", "SV" to "USD", "PR" to "USD",
            "GT" to "GTQ", "HN" to "HNL", "NI" to "NIO", "CR" to "CRC", "DO" to "DOP", "CU" to "CUP", "CA" to "CAD", "AU" to "AUD",
            "NZ" to "NZD", "CH" to "CHF", "SE" to "SEK", "NO" to "NOK", "DK" to "DKK", "PL" to "PLN", "CZ" to "CZK", "HU" to "HUF",
            "RO" to "RON", "BG" to "BGN", "TR" to "TRY", "JP" to "JPY", "CN" to "CNY", "IN" to "INR", "KR" to "KRW", "ZA" to "ZAR",
            "MA" to "MAD", "AE" to "AED", "SA" to "SAR", "IL" to "ILS", "PH" to "PHP", "ID" to "IDR", "TH" to "THB", "VN" to "VND",
            "MY" to "MYR", "SG" to "SGD", "EG" to "EGP", "NG" to "NGN", "KE" to "KES", "UA" to "UAH", "RS" to "RSD", "IS" to "ISK",
        )

    public fun units(region: String?): Units =
        when (region?.uppercase()) {
            in US -> Units(DistanceUnit.Mi, VolumeUnit.UsGallon, Economy.MpgUs)
            in UK -> Units(DistanceUnit.Mi, VolumeUnit.Litre, Economy.MpgUk)
            in KM_PER_LITRE -> Units(economy = Economy.KmPerLitre)
            else -> Units.Metric
        }

    public fun currency(region: String?): String {
        val code = region?.uppercase() ?: return "EUR"
        return if (code in EURO) "EUR" else CURRENCY[code] ?: "EUR"
    }

    public fun decimal(region: String?, language: Char): Char {
        val code = region?.uppercase()
        return when {
            language == ',' && code in POINT_DECIMAL -> '.'
            language == '.' && code in COMMA_DECIMAL -> ','
            else -> language
        }
    }
}

public object Currencies {
    public val all: List<String> =
        (
            "AED AFN ALL AMD ANG AOA ARS AUD AWG AZN BAM BBD BDT BGN BHD BIF BMD BND BOB BRL BSD BTN BWP BYN BZD CAD CDF CHF CLP CNY " +
                "COP CRC CUP CVE CZK DJF DKK DOP DZD EGP ERN ETB EUR FJD FKP GBP GEL GHS GIP GMD GNF GTQ GYD HKD HNL HTG HUF IDR ILS " +
                "INR IQD IRR ISK JMD JOD JPY KES KGS KHR KMF KPW KRW KWD KYD KZT LAK LBP LKR LRD LSL LYD MAD MDL MGA MKD MMK MNT MOP " +
                "MRU MUR MVR MWK MXN MYR MZN NAD NGN NIO NOK NPR NZD OMR PAB PEN PGK PHP PKR PLN PYG QAR RON RSD RUB RWF SAR SBD SCR " +
                "SDG SEK SGD SHP SLE SOS SRD SSP STN SVC SYP SZL THB TJS TMT TND TOP TRY TTD TWD TZS UAH UGX USD UYU UZS VES VND VUV " +
                "WST XAF XCD XOF XPF YER ZAR ZMW ZWG"
        ).split(' ')
}

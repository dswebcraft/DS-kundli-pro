package com.example.data.model

enum class AppThemeMode(val id: String) {
    SAFFRON_LIGHT("saffron"),
    CLEAN_LIGHT("modern"),
    MIDNIGHT_DARK("dark")
}

enum class AppLanguage(val code: String, val nativeName: String, val englishName: String) {
    EN("en", "English", "English"),
    HI("hi", "हिन्दी", "Hindi"),
    MR("mr", "मराठी", "Marathi"),
    GU("gu", "ગુજરાતી", "Gujarati"),
    BN("bn", "বাংলা", "Bengali"),
    TA("ta", "தமிழ்", "Tamil"),
    TE("te", "తెలుగు", "Telugu"),
    KN("kn", "ಕನ್ನಡ", "Kannada"),
    ML("ml", "മലയാളം", "Malayalam"),
    PA("pa", "ਪੰਜਾਬੀ", "Punjabi")
}

enum class AyanamshaType(val id: String, val label: String) {
    LAHIRI("lahiri", "Lahiri (Chitrapaksha)"),
    RAMAN("raman", "B.V. Raman"),
    KP("kp", "KP (Krishnamurti)")
}

enum class ChartStyle { NORTH, SOUTH }

enum class ChartDivision { D1_LAGNA, MOON, D9_NAVAMSHA }

enum class Gender(val id: String) { MALE("male"), FEMALE("female"), OTHER("other") }

enum class PlanetId(val index: Int, val symbol: String) {
    SUN(0, "Su"),
    MOON(1, "Mo"),
    MARS(2, "Ma"),
    MERCURY(3, "Me"),
    JUPITER(4, "Ju"),
    VENUS(5, "Ve"),
    SATURN(6, "Sa"),
    RAHU(7, "Ra"),
    KETU(8, "Ke")
}

data class CityLocation(
    val name: String,
    val state: String,
    val country: String = "India",
    val latitude: Double,
    val longitude: Double,
    val timezoneOffset: Double = 5.5
)

data class BirthDetails(
    val name: String = "Aarav Sharma",
    val gender: Gender = Gender.MALE,
    val year: Int = 1995,
    val month: Int = 8,
    val day: Int = 15,
    val hour: Int = 10,
    val minute: Int = 30,
    val placeName: String = "New Delhi, Delhi",
    val latitude: Double = 28.6139,
    val longitude: Double = 77.2090,
    val timezoneOffset: Double = 5.5
) {
    fun dateString(): String = "%04d-%02d-%02d".format(year, month, day)
    fun timeString(): String = "%02d:%02d".format(hour, minute)
}

data class PlanetPosition(
    val planet: PlanetId,
    val tropicalLongitude: Double,
    val siderealLongitude: Double,
    val rashiIndex: Int,           // 0..11 (Aries..Pisces)
    val degreeInRashi: Double,     // 0..30
    val nakshatraIndex: Int,       // 0..26
    val pada: Int,                 // 1..4
    val isRetrograde: Boolean,
    val houseFromLagna: Int,       // 1..12
    val houseFromMoon: Int,        // 1..12
    val navamshaRashiIndex: Int    // 0..11
)

data class KundliResult(
    val details: BirthDetails,
    val ayanamshaType: AyanamshaType,
    val ayanamshaDegrees: Double,
    val julianDay: Double,
    val lagnaLongitude: Double,
    val lagnaRashiIndex: Int,
    val lagnaDegreeInRashi: Double,
    val lagnaNakshatraIndex: Int,
    val lagnaPada: Int,
    val lagnaNavamshaRashiIndex: Int,
    val moonRashiIndex: Int,
    val moonNakshatraIndex: Int,
    val moonPada: Int,
    val planets: List<PlanetPosition>,
    val mahadashas: List<MahadashaPeriod>,
    val transits: List<TransitItem>
)

data class AntardashaPeriod(
    val lord: PlanetId,
    val startEpochMillis: Long,
    val endEpochMillis: Long
)

data class MahadashaPeriod(
    val lord: PlanetId,
    val startEpochMillis: Long,
    val endEpochMillis: Long,
    val isCurrent: Boolean,
    val antardashas: List<AntardashaPeriod>
)

data class TransitItem(
    val planet: PlanetId,
    val rashiIndex: Int,
    val degreeInRashi: Double,
    val isRetrograde: Boolean,
    val houseFromMoon: Int,
    val houseFromLagna: Int,
    val favorability: Int // -1 challenging, 0 neutral, 1 favorable
)

data class ChoghadiyaSlot(
    val typeIndex: Int,   // 0=Amrit,1=Shubh,2=Labh,3=Chal,4=Rog,5=Kaal,6=Udveg
    val startTime: String,
    val endTime: String,
    val isDay: Boolean,
    val isGood: Boolean
)

data class PanchangResult(
    val dateLabel: String,
    val cityName: String,
    val vaarIndex: Int,        // 0=Sunday .. 6=Saturday
    val tithiNumber: Int,      // 1..30 (1..15 Shukla, 16..30 Krishna)
    val tithiNameIndex: Int,   // 0..14
    val isShuklaPaksha: Boolean,
    val nakshatraIndex: Int,   // 0..26
    val yogaIndex: Int,        // 0..26
    val karanaIndex: Int,      // 0..10
    val moonRashiIndex: Int,
    val sunRashiIndex: Int,
    val sunriseTime: String,
    val sunsetTime: String,
    val rahuKaal: String,
    val yamaganda: String,
    val abhijitMuhurat: String,
    val choghadiyaDay: List<ChoghadiyaSlot>,
    val choghadiyaNight: List<ChoghadiyaSlot>
)

data class RashifalEntry(
    val rashiIndex: Int,
    val luckScore: Int,     // 60..98
    val luckyNumber: Int,
    val luckyColorKey: String,
    val moodKey: String,
    val tipIndex: Int
)

data class KootaScore(
    val key: String,        // varna, vashya, tara, yoni, maitri, gana, bhakoot, nadi
    val obtained: Double,
    val maxScore: Double,
    val boyAttr: String,
    val girlAttr: String,
    val noteKey: String
)

data class MangalDoshaInfo(
    val isBoyManglik: Boolean,
    val isGirlManglik: Boolean,
    val boyHouse: Int,
    val girlHouse: Int,
    val boyMoonHouse: Int,
    val girlMoonHouse: Int,
    val isCancelled: Boolean
)

data class MilanResult(
    val boyDetails: BirthDetails,
    val girlDetails: BirthDetails,
    val boyKundli: KundliResult,
    val girlKundli: KundliResult,
    val totalScore: Double,
    val maxScore: Double = 36.0,
    val kootas: List<KootaScore>,
    val mangalDosha: MangalDoshaInfo,
    val verdictKey: String
)

data class SavedProfile(
    val id: String,
    val name: String,
    val gender: Gender,
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int,
    val placeName: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffset: Double,
    val ayanamshaId: String,
    val createdAt: Long,
    val syncedToCloud: Boolean = false
) {
    fun toBirthDetails() = BirthDetails(
        name = name,
        gender = gender,
        year = year,
        month = month,
        day = day,
        hour = hour,
        minute = minute,
        placeName = placeName,
        latitude = latitude,
        longitude = longitude,
        timezoneOffset = timezoneOffset
    )
}

enum class PlanStatus(val id: String) {
    FREE("free"),
    TRIAL("trial"),
    PRO_MONTHLY("pro_monthly"),
    PRO_YEARLY("pro_yearly"),
    PRO_LIFETIME("pro_lifetime"),
    REVOKED("revoked")
}

data class LicenseState(
    val deviceId: String,
    val planStatus: PlanStatus = PlanStatus.FREE,
    val trialStartMillis: Long = 0L,
    val expiresAtMillis: Long = 0L,
    val userPhone: String = "",
    val licenseKey: String = "",
    val approvedByAdmin: Boolean = false,
    val isSynced: Boolean = false,
    val statusMessage: String = ""
) {
    val isProActive: Boolean
        get() {
            val now = System.currentTimeMillis()
            return when (planStatus) {
                PlanStatus.PRO_LIFETIME -> true
                PlanStatus.PRO_MONTHLY, PlanStatus.PRO_YEARLY -> expiresAtMillis == 0L || now < expiresAtMillis
                PlanStatus.TRIAL -> trialStartMillis > 0L && now < (trialStartMillis + 3L * 24 * 60 * 60 * 1000)
                else -> false
            }
        }

    val trialDaysRemaining: Int
        get() {
            if (planStatus != PlanStatus.TRIAL || trialStartMillis <= 0L) return 0
            val diff = (trialStartMillis + 3L * 24 * 60 * 60 * 1000) - System.currentTimeMillis()
            if (diff <= 0L) return 0
            return ((diff + 86_399_999L) / 86_400_000L).toInt().coerceIn(1, 3)
        }
}

data class AdminLicenseRecord(
    val deviceId: String,
    val userName: String,
    val userPhone: String,
    val planStatus: String,
    val approvedByAdmin: Boolean,
    val licenseKey: String,
    val expiresAt: String
)

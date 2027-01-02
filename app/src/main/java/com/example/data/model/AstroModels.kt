package com.example.data.model

enum class AppThemeMode(val id: String) {
    SAFFRON_LIGHT("saffron"),
    CLEAN_LIGHT("modern"),
    MIDNIGHT_DARK("dark")
}

enum class AppLanguage(val code: String, val nativeName: String, val englishName: String, val localeTag: String) {
    EN("en", "English", "English", "en-IN"),
    HI("hi", "हिन्दी", "Hindi", "hi-IN"),
    MR("mr", "मराठी", "Marathi", "mr-IN"),
    GU("gu", "ગુજરાતી", "Gujarati", "gu-IN"),
    BN("bn", "বাংলা", "Bengali", "bn-IN"),
    TA("ta", "தமிழ்", "Tamil", "ta-IN"),
    TE("te", "తెలుగు", "Telugu", "te-IN"),
    KN("kn", "ಕನ್ನಡ", "Kannada", "kn-IN"),
    ML("ml", "മലയാളം", "Malayalam", "ml-IN"),
    PA("pa", "ਪੰਜਾਬੀ", "Punjabi", "pa-IN")
}

enum class AyanamshaType(val id: String, val label: String) {
    LAHIRI("lahiri", "Lahiri (Chitrapaksha)"),
    RAMAN("raman", "B.V. Raman"),
    KP("kp", "KP (Krishnamurti)")
}

enum class ChartStyle { NORTH, SOUTH, EAST }

enum class PdfReportMode { COMPACT_3_PAGE, FULL_BOOK }

enum class ChartDivision {
    D1_LAGNA,
    MOON,
    D9_NAVAMSHA,
    BHAV_CHALIT,
    D7_SAPTAMSHA,
    D10_DASHAMSHA,
    D12_DWADASHAMSHA
}

enum class Gender(val id: String) { MALE("male"), FEMALE("female"), OTHER("other") }

enum class RelationshipTag(val id: String, val label: String) {
    SELF("self", "Self"),
    SPOUSE("spouse", "Spouse"),
    CHILD("child", "Child"),
    PARENT("parent", "Parent"),
    CLIENT("client", "Client")
}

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
    val stateName: String = "Uttar Pradesh",
    val placeName: String = "Lucknow, Uttar Pradesh",
    val latitude: Double = 26.8467,
    val longitude: Double = 80.9462,
    val timezoneOffset: Double = 5.5
) {
    fun dateString(): String = "%04d-%02d-%02d".format(year, month, day)
    fun timeString(): String = "%02d:%02d".format(hour, minute)
    val districtOnly: String get() = placeName.substringBefore(",").trim()

    fun encodeQrPayload(): String =
        "DSK1|${name.replace("|", " ")}|${dateString()}|${timeString()}|${stateName.replace("|", " ")}|${districtOnly.replace("|", " ")}|${"%.4f".format(latitude)}|${"%.4f".format(longitude)}|${timezoneOffset}|${gender.id.first().uppercaseChar()}"

    companion object {
        fun decodeQrPayload(raw: String): BirthDetails? = runCatching {
            val s = raw.trim()
            if (!s.startsWith("DSK1|")) return@runCatching null
            val p = s.split("|")
            if (p.size < 10) return@runCatching null
            val dateParts = p[2].split("-")
            val timeParts = p[3].split(":")
            if (dateParts.size != 3 || timeParts.size != 2) return@runCatching null
            val gender = when (p[9].uppercase()) {
                "F" -> Gender.FEMALE
                "O" -> Gender.OTHER
                else -> Gender.MALE
            }
            val lat = p[6].toDoubleOrNull()?.takeIf { it.isFinite() }?.coerceIn(-66.0, 66.0) ?: 28.6139
            val lon = p[7].toDoubleOrNull()?.takeIf { it.isFinite() }?.coerceIn(-180.0, 180.0) ?: 77.2090
            val tz = p[8].toDoubleOrNull()?.takeIf { it.isFinite() }?.coerceIn(-12.0, 14.0) ?: 5.5
            BirthDetails(
                name = p[1].trim().ifBlank { "Profile" },
                gender = gender,
                year = (dateParts[0].toIntOrNull() ?: 1995).coerceIn(1900, 2100),
                month = (dateParts[1].toIntOrNull() ?: 1).coerceIn(1, 12),
                day = (dateParts[2].toIntOrNull() ?: 1).coerceIn(1, 31),
                hour = (timeParts[0].toIntOrNull() ?: 12).coerceIn(0, 23),
                minute = (timeParts[1].toIntOrNull() ?: 0).coerceIn(0, 59),
                stateName = p[4].trim(),
                placeName = if (p[4].isNotBlank()) "${p[5].trim()}, ${p[4].trim()}" else p[5].trim(),
                latitude = lat,
                longitude = lon,
                timezoneOffset = tz
            )
        }.getOrNull()
    }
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
    val navamshaRashiIndex: Int,   // 0..11
    val isCombust: Boolean = false,
    val signLord: PlanetId = PlanetId.MARS,
    val starLord: PlanetId = PlanetId.KETU,
    val subLord: PlanetId = PlanetId.KETU,
    val d7RashiIndex: Int = rashiIndex,
    val d10RashiIndex: Int = rashiIndex,
    val d12RashiIndex: Int = rashiIndex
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
    val transits: List<TransitItem>,
    val isPrashna: Boolean = false,
    val lagnaD7RashiIndex: Int = lagnaRashiIndex,
    val lagnaD10RashiIndex: Int = lagnaRashiIndex,
    val lagnaD12RashiIndex: Int = lagnaRashiIndex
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
    val isGood: Boolean,
    val startHourDecimal: Double = 0.0,
    val endHourDecimal: Double = 0.0
)

data class HoraSlot(
    val planet: PlanetId,
    val startTime: String,
    val endTime: String,
    val startHourDecimal: Double,
    val endHourDecimal: Double,
    val isActive: Boolean,
    val isDay: Boolean,
    val activityHint: String
)

data class PanchangResult(
    val dateLabel: String,
    val cityName: String,
    val vaarIndex: Int,
    val tithiNumber: Int,
    val tithiNameIndex: Int,
    val isShuklaPaksha: Boolean,
    val nakshatraIndex: Int,
    val yogaIndex: Int,
    val karanaIndex: Int,
    val moonRashiIndex: Int,
    val sunRashiIndex: Int,
    val sunriseTime: String,
    val sunsetTime: String,
    val rahuKaal: String,
    val yamaganda: String,
    val abhijitMuhurat: String,
    val choghadiyaDay: List<ChoghadiyaSlot>,
    val choghadiyaNight: List<ChoghadiyaSlot>,
    val liveChoghadiya: ChoghadiyaSlot? = null,
    val isNowRahuKaal: Boolean = false,
    val horas: List<HoraSlot> = emptyList()
)

data class RashifalEntry(
    val rashiIndex: Int,
    val luckScore: Int,
    val luckyNumber: Int,
    val luckyColorKey: String,
    val moodKey: String,
    val tipIndex: Int
)

data class KootaScore(
    val key: String,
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

data class MilanCompatibilityBars(
    val emotionalPercent: Int,
    val familyPercent: Int,
    val financesPercent: Int,
    val careerPercent: Int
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
    val verdictKey: String,
    val compatibilityBars: MilanCompatibilityBars = MilanCompatibilityBars(70, 72, 68, 74),
    val mangalCancellationReason: String = "",
    val nadiBhakootRemedy: String = ""
)

// --- Super-App & Deep Faladesh Models ---

data class ShadbalaEntry(
    val planet: PlanetId,
    val score: Int,          // 0..100
    val status: String,      // Strong / Average / Weak
    val dignityLabel: String // Exalted / Own Sign / Friend / Neutral / Debilitated
)

data class YogaDoshaItem(
    val title: String,
    val isDosha: Boolean,
    val isPresent: Boolean,
    val severityLabel: String,
    val description: String
)

data class ProbabilityMeter(
    val title: String,
    val percent: Int,
    val reason: String
)

data class DashaLifePhase(
    val periodTitle: String,
    val dateRange: String,
    val isCurrent: Boolean,
    val careerText: String,
    val moneyText: String,
    val marriageText: String,
    val healthText: String,
    val antardashaSummary: String = "",
    val whatToDo: String = "",
    val whatToAvoid: String = ""
)

data class HouseReading(
    val houseNumber: Int,
    val title: String,
    val rashiIndex: Int,
    val lord: PlanetId,
    val occupants: List<PlanetId>,
    val reading: String
)

data class PlanetReading(
    val planet: PlanetId,
    val house: Int,
    val rashiIndex: Int,
    val dignity: String,
    val score: Int,
    val isRetrograde: Boolean,
    val isCombust: Boolean,
    val controlsAndStrength: String,
    val positiveEffect: String,
    val challengeAndRemedy: String
)

data class LalKitabRemedy(
    val planet: PlanetId,
    val house: Int,
    val remedy: String
)

data class LuckyGuide(
    val luckyColor: String,
    val luckyNumber: Int,
    val luckyDay: String,
    val gemstone: String,
    val gemstoneNote: String,
    val rudraksha: String,
    val mantra: String,
    val weakestPlanet: PlanetId
)

data class GocharImpactItem(
    val planet: PlanetId,
    val transitRashiIndex: Int,
    val houseFromMoon: Int,
    val badge: String, // Good / Average / Caution
    val takeaway: String
)

data class SadeSatiTimelineItem(
    val periodLabel: String,
    val phaseName: String,
    val status: String, // Past / Current / Upcoming
    val explanation: String
)

data class LifeSummaryReport(
    val strengthsText: String,
    val growthDriversText: String,
    val challengesText: String,
    val sadeSatiStatus: String,
    val isSadeSatiActive: Boolean,
    val varshaphal2027: String,
    val meters: List<ProbabilityMeter>,
    val dashaPhases: List<DashaLifePhase>,
    val yogasAndDoshas: List<YogaDoshaItem>,
    val shadbala: List<ShadbalaEntry>,
    val lalKitabUpay: List<LalKitabRemedy>,
    val luckyGuide: LuckyGuide,
    val prashnaGuidance: String = "",
    val houseReadings: List<HouseReading> = emptyList(),
    val planetReadings: List<PlanetReading> = emptyList(),
    val savScores: List<Int> = List(12) { 28 },
    val mangalDoshaStatus: String = "None",
    val mangalDoshaReason: String = "",
    val sadeSatiTimeline: List<SadeSatiTimelineItem> = emptyList(),
    val gocharImpacts: List<GocharImpactItem> = emptyList()
)

data class PanditBranding(
    val enabled: Boolean = false,
    val shopName: String = "",
    val phoneNumber: String = "",
    val city: String = ""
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
    val stateName: String = "Uttar Pradesh",
    val placeName: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffset: Double,
    val ayanamshaId: String,
    val createdAt: Long,
    val syncedToCloud: Boolean = false,
    val relationshipTag: RelationshipTag = RelationshipTag.SELF,
    val notes: String = "",
    val feeStatus: String = "Pending",
    val feeAmount: String = "",
    val followUpDate: String = ""
) {
    fun toBirthDetails() = BirthDetails(
        name = name,
        gender = gender,
        year = year,
        month = month,
        day = day,
        hour = hour,
        minute = minute,
        stateName = stateName,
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

data class MuhuratDateItem(
    val category: String,
    val dateStr: String,
    val tithiHint: String,
    val auspiciousWindow: String,
    val nakshatra: String
)

data class FestivalItem(
    val title: String,
    val dateStr: String,
    val category: String, // Festival / Ekadashi / Pradosh / Chaturthi / Purnima / Amavasya / Grahan
    val note: String
)

data class GrahanItem(
    val title: String,
    val dateStr: String,
    val type: String,     // Solar / Lunar
    val sutakTime: String,
    val peakTime: String,
    val guidance: String
)

data class DreamEntry(
    val keyword: String,
    val hindiTerm: String,
    val isAuspicious: Boolean,
    val meaning: String
)

data class BabyNameEntry(
    val name: String,
    val meaning: String,
    val gender: String // Boy / Girl
)

data class BhaktiTextItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val deity: String,
    val lyrics: String
)

data class SamagriChecklist(
    val id: String,
    val festivalTitle: String,
    val items: List<String>
)

data class VratKathaItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val storyText: String
)

data class GlossaryItem(
    val term: String,
    val hindiTerm: String,
    val explanationEn: String,
    val explanationHi: String
)

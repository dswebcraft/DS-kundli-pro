package com.example.domain.astrology

import com.example.data.model.AntardashaPeriod
import com.example.data.model.AyanamshaType
import com.example.data.model.ChoghadiyaSlot
import com.example.data.model.CityLocation
import com.example.data.model.HoraSlot
import com.example.data.model.MahadashaPeriod
import com.example.data.model.PanchangResult
import com.example.data.model.PlanetId
import com.example.data.model.RashifalEntry
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object DashaAndPanchangEngine {

    private const val YEAR_MS = 365.2425 * 86_400_000.0

    // Vimshottari Dasha cycle order & durations (sum = 120 years)
    private val DASHA_ORDER = listOf(
        PlanetId.KETU to 7.0,
        PlanetId.VENUS to 20.0,
        PlanetId.SUN to 6.0,
        PlanetId.MOON to 10.0,
        PlanetId.MARS to 7.0,
        PlanetId.RAHU to 18.0,
        PlanetId.JUPITER to 16.0,
        PlanetId.SATURN to 19.0,
        PlanetId.MERCURY to 17.0
    )

    fun calculateVimshottariDasha(
        moonSiderealLon: Double,
        birthEpochMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): List<MahadashaPeriod> {
        val nakSpan = 360.0 / 27.0
        val moonNorm = VedicMathEngine.norm360(moonSiderealLon)
        val nakIndex = (floor(moonNorm / nakSpan).toInt()) % 27
        val elapsedFraction = (moonNorm % nakSpan) / nakSpan
        val remainingFraction = (1.0 - elapsedFraction).coerceIn(0.0, 1.0)

        val startLordIdx = nakIndex % 9
        val list = mutableListOf<MahadashaPeriod>()

        // Full theoretical start of birth Mahadasha so Antardashas align cleanly
        val firstLordYears = DASHA_ORDER[startLordIdx].second
        var cursor = birthEpochMillis - (elapsedFraction * firstLordYears * YEAR_MS).toLong()

        for (step in 0 until 9) {
            val idx = (startLordIdx + step) % 9
            val (lord, years) = DASHA_ORDER[idx]
            val durationMs = (years * YEAR_MS).toLong()
            val fullStart = cursor
            val fullEnd = fullStart + durationMs
            val displayStart = if (step == 0) birthEpochMillis else fullStart

            val antars = mutableListOf<AntardashaPeriod>()
            var aCursor = fullStart
            for (aStep in 0 until 9) {
                val aIdx = (idx + aStep) % 9
                val (aLord, aYears) = DASHA_ORDER[aIdx]
                val aDurMs = ((years * aYears / 120.0) * YEAR_MS).toLong()
                val aEnd = aCursor + aDurMs
                if (aEnd > displayStart) {
                    antars.add(
                        AntardashaPeriod(
                            lord = aLord,
                            startEpochMillis = maxOf(aCursor, displayStart),
                            endEpochMillis = aEnd
                        )
                    )
                }
                aCursor = aEnd
            }

            val isCurrent = nowMillis in displayStart until fullEnd
            list.add(
                MahadashaPeriod(
                    lord = lord,
                    startEpochMillis = displayStart,
                    endEpochMillis = fullEnd,
                    isCurrent = isCurrent,
                    antardashas = antars
                )
            )
            cursor = fullEnd
        }
        // Suppress unused warning on remainingFraction
        if (remainingFraction < -1.0) return emptyList()
        return list
    }

    // Choghadiya types: 0=Amrit, 1=Shubh, 2=Labh, 3=Chal, 4=Rog, 5=Kaal, 6=Udveg
    private val GOOD_CHOGHADIYA = setOf(0, 1, 2, 3)

    // Starting Choghadiya index for each weekday (0=Sun..6=Sat)
    private val DAY_CHOGH_START = intArrayOf(6, 0, 4, 2, 1, 3, 5)
    private val DAY_CHOGH_SEQ = intArrayOf(6, 3, 2, 0, 5, 1, 4) // Udveg, Chal, Labh, Amrit, Kaal, Shubh, Rog
    private val NIGHT_CHOGH_SEQ = intArrayOf(1, 0, 3, 4, 5, 2, 6) // Shubh, Amrit, Chal, Rog, Kaal, Labh, Udveg
    private val NIGHT_CHOGH_START = intArrayOf(1, 3, 5, 6, 0, 4, 2)

    // Rahu Kaal slot (1..8) per weekday (0=Sun..6=Sat)
    private val RAHU_SLOT = intArrayOf(8, 2, 7, 5, 6, 4, 3)
    private val YAMA_SLOT = intArrayOf(5, 4, 3, 2, 1, 7, 6)

    fun calculatePanchang(
        city: CityLocation,
        ayanamshaType: AyanamshaType = AyanamshaType.LAHIRI,
        epochMillis: Long = System.currentTimeMillis()
    ): PanchangResult {
        val tzOffsetMs = (city.timezoneOffset * 3_600_000.0).toLong()
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = epochMillis + tzOffsetMs
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val vaarIndex = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY) // 0=Sun..6=Sat

        val (sunriseH, sunsetH) = calculateSunriseSunsetHours(
            year, month, day, city.latitude, city.longitude, city.timezoneOffset
        )

        val jdAtSunrise = VedicMathEngine.toJulianDayUtc(year, month, day, sunriseH - city.timezoneOffset)
        val ayan = VedicMathEngine.calculateAyanamsha(jdAtSunrise, ayanamshaType)
        val sunTrop = VedicMathEngine.getTropicalLongitude(PlanetId.SUN, jdAtSunrise)
        val moonTrop = VedicMathEngine.getTropicalLongitude(PlanetId.MOON, jdAtSunrise)
        val sunSid = VedicMathEngine.norm360(sunTrop - ayan)
        val moonSid = VedicMathEngine.norm360(moonTrop - ayan)

        val diff = VedicMathEngine.norm360(moonTrop - sunTrop)
        val tithiNumber = (floor(diff / 12.0).toInt()) + 1 // 1..30
        val isShukla = tithiNumber <= 15
        val tithiNameIdx = if (isShukla) tithiNumber - 1 else (tithiNumber - 16)

        val nakshatraIdx = VedicMathEngine.nakshatraIndexOf(moonSid)
        val yogaIdx = (floor(VedicMathEngine.norm360(sunSid + moonSid) / (360.0 / 27.0)).toInt()) % 27

        val halfTithi = (floor(diff / 6.0).toInt()) // 0..59
        val karanaIdx = when (halfTithi) {
            0 -> 7       // Kimstughna
            57 -> 8      // Shakuni
            58 -> 9      // Chatushpada
            59 -> 10     // Nagava
            else -> ((halfTithi - 1) % 7) // 0..6 movable karanas (Bava..Vishti)
        }

        val dayDuration = (sunsetH - sunriseH).coerceAtLeast(8.0)
        val slotLen = dayDuration / 8.0

        val rahuStart = sunriseH + (RAHU_SLOT[vaarIndex] - 1) * slotLen
        val yamaStart = sunriseH + (YAMA_SLOT[vaarIndex] - 1) * slotLen
        val midday = (sunriseH + sunsetH) / 2.0
        val abhijit = "${fmtHour(midday - 0.4)} – ${fmtHour(midday + 0.4)}"

        val dayStartType = DAY_CHOGH_START[vaarIndex]
        val daySeqIdx = DAY_CHOGH_SEQ.indexOf(dayStartType).coerceAtLeast(0)
        val daySlots = (0 until 8).map { i ->
            val sH = sunriseH + i * slotLen
            val eH = sunriseH + (i + 1) * slotLen
            val typeIdx = DAY_CHOGH_SEQ[(daySeqIdx + i) % 7]
            ChoghadiyaSlot(
                typeIndex = typeIdx,
                startTime = fmtHour(sH),
                endTime = fmtHour(eH),
                isDay = true,
                isGood = typeIdx in GOOD_CHOGHADIYA,
                startHourDecimal = sH,
                endHourDecimal = eH
            )
        }

        val nightDuration = 24.0 - dayDuration
        val nSlotLen = nightDuration / 8.0
        val nightStartType = NIGHT_CHOGH_START[vaarIndex]
        val nightSeqIdx = NIGHT_CHOGH_SEQ.indexOf(nightStartType).coerceAtLeast(0)
        val nightSlots = (0 until 8).map { i ->
            val sH = (sunsetH + i * nSlotLen) % 24.0
            val eH = (sunsetH + (i + 1) * nSlotLen) % 24.0
            val typeIdx = NIGHT_CHOGH_SEQ[(nightSeqIdx + i) % 7]
            ChoghadiyaSlot(
                typeIndex = typeIdx,
                startTime = fmtHour(sH),
                endTime = fmtHour(eH),
                isDay = false,
                isGood = typeIdx in GOOD_CHOGHADIYA,
                startHourDecimal = sH,
                endHourDecimal = eH
            )
        }

        val nowLocalHour = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0
        val isNowRahu = nowLocalHour in rahuStart..(rahuStart + slotLen)
        val liveSlot = if (nowLocalHour in sunriseH..sunsetH) {
            daySlots.firstOrNull { nowLocalHour in it.startHourDecimal..it.endHourDecimal } ?: daySlots.first()
        } else {
            nightSlots.firstOrNull {
                if (it.startHourDecimal <= it.endHourDecimal) nowLocalHour in it.startHourDecimal..it.endHourDecimal
                else nowLocalHour >= it.startHourDecimal || nowLocalHour <= it.endHourDecimal
            } ?: nightSlots.first()
        }

        // Live 24 Planetary Hora Slots (Chaldean descending speed order from Sunrise lord)
        val chaldean = listOf(
            PlanetId.SATURN, PlanetId.JUPITER, PlanetId.MARS,
            PlanetId.SUN, PlanetId.VENUS, PlanetId.MERCURY, PlanetId.MOON
        )
        val vaarLord = listOf(
            PlanetId.SUN, PlanetId.MOON, PlanetId.MARS, PlanetId.MERCURY,
            PlanetId.JUPITER, PlanetId.VENUS, PlanetId.SATURN
        )[vaarIndex]
        val horaStartIdx = chaldean.indexOf(vaarLord).coerceAtLeast(0)
        val dayHoraLen = dayDuration / 12.0
        val nightHoraLen = nightDuration / 12.0
        val horas = (0 until 24).map { i ->
            val p = chaldean[(horaStartIdx + i) % 7]
            val isDayH = i < 12
            val sH = if (isDayH) sunriseH + i * dayHoraLen else (sunsetH + (i - 12) * nightHoraLen) % 24.0
            val eH = if (isDayH) sunriseH + (i + 1) * dayHoraLen else (sunsetH + (i - 11) * nightHoraLen) % 24.0
            val active = if (sH <= eH) nowLocalHour in sH..eH else (nowLocalHour >= sH || nowLocalHour <= eH)
            val hint = when (p) {
                PlanetId.SUN -> "Govt work, authority meetings, leadership decisions"
                PlanetId.MOON -> "Travel, family talks, creative work, shopping"
                PlanetId.MARS -> "Property, sports, bold tasks, technical work"
                PlanetId.MERCURY -> "Study, business deals, writing, banking, IT"
                PlanetId.JUPITER -> "Finance, pooja, interviews, education, advice"
                PlanetId.VENUS -> "Arts, luxury purchases, romance, celebrations"
                PlanetId.SATURN -> "Discipline, deep research, organizing, repairs"
                else -> "General balanced activities"
            }
            HoraSlot(p, fmtHour(sH), fmtHour(eH), sH, eH, active, isDayH, hint)
        }

        val dateLabel = "%02d/%02d/%04d".format(day, month, year)
        return PanchangResult(
            dateLabel = dateLabel,
            cityName = city.name,
            vaarIndex = vaarIndex,
            tithiNumber = tithiNumber,
            tithiNameIndex = tithiNameIdx.coerceIn(0, 14),
            isShuklaPaksha = isShukla,
            nakshatraIndex = nakshatraIdx,
            yogaIndex = yogaIdx,
            karanaIndex = karanaIdx,
            moonRashiIndex = VedicMathEngine.rashiIndexOf(moonSid),
            sunRashiIndex = VedicMathEngine.rashiIndexOf(sunSid),
            sunriseTime = fmtHour(sunriseH),
            sunsetTime = fmtHour(sunsetH),
            rahuKaal = "${fmtHour(rahuStart)} – ${fmtHour(rahuStart + slotLen)}",
            yamaganda = "${fmtHour(yamaStart)} – ${fmtHour(yamaStart + slotLen)}",
            abhijitMuhurat = abhijit,
            choghadiyaDay = daySlots,
            choghadiyaNight = nightSlots,
            liveChoghadiya = liveSlot,
            isNowRahuKaal = isNowRahu,
            horas = horas
        )
    }

    // Solar declination & hour angle formula (NOAA) returning local sunrise/sunset hours
    private fun calculateSunriseSunsetHours(
        year: Int, month: Int, day: Int,
        latDeg: Double, lonDeg: Double, tzOffset: Double
    ): Pair<Double, Double> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.set(year, month - 1, day, 12, 0, 0)
        val n = cal.get(Calendar.DAY_OF_YEAR)
        val gamma = (2.0 * PI / 365.0) * (n - 1)
        val eqTime = 229.18 * (
            0.000075 + 0.001868 * cos(gamma) - 0.032077 * sin(gamma) -
                0.014615 * cos(2 * gamma) - 0.040849 * sin(2 * gamma)
            )
        val decl = 0.006918 - 0.399912 * cos(gamma) + 0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) + 0.000907 * sin(2 * gamma) -
            0.002697 * cos(3 * gamma) + 0.00148 * sin(3 * gamma)

        val latRad = latDeg.coerceIn(-65.0, 65.0) * PI / 180.0
        val zenith = 90.833 * PI / 180.0
        val cosH = (cos(zenith) / (cos(latRad) * cos(decl)) - tan(latRad) * tan(decl)).coerceIn(-1.0, 1.0)
        val haDeg = acos(cosH) * 180.0 / PI

        val solarNoonMin = 720.0 - 4.0 * lonDeg - eqTime + tzOffset * 60.0
        val sunriseMin = solarNoonMin - 4.0 * haDeg
        val sunsetMin = solarNoonMin + 4.0 * haDeg
        return Pair((sunriseMin / 60.0).coerceIn(0.0, 23.9), (sunsetMin / 60.0).coerceIn(0.0, 23.99))
    }

    private fun fmtHour(hourDecimal: Double): String {
        var h = hourDecimal % 24.0
        if (h < 0.0) h += 24.0
        val totalMin = (h * 60.0).toInt()
        val hh = (totalMin / 60) % 24
        val mm = totalMin % 60
        val amPm = if (hh >= 12) "PM" else "AM"
        val hh12 = when {
            hh == 0 -> 12
            hh > 12 -> hh - 12
            else -> hh
        }
        return "%02d:%02d %s".format(hh12, mm, amPm)
    }

    fun calculateDailyRashifal(panchang: PanchangResult): List<RashifalEntry> {
        val colorKeys = listOf("Saffron", "Gold", "Pearl White", "Emerald", "Coral Red", "Royal Blue", "Ivory", "Amber")
        val moodKeys = listOf("Auspicious", "Energetic", "Balanced", "Reflective", "Prosperous", "Creative")
        return (0 until 12).map { rashi ->
            val houseFromMoon = ((panchang.moonRashiIndex - rashi + 12) % 12) + 1
            val houseFromSun = ((panchang.sunRashiIndex - rashi + 12) % 12) + 1
            val moonBoost = if (houseFromMoon in setOf(1, 3, 6, 7, 10, 11)) 14 else if (houseFromMoon in setOf(4, 8, 12)) -8 else 4
            val sunBoost = if (houseFromSun in setOf(3, 6, 10, 11)) 8 else 2
            val seed = (rashi * 7 + panchang.tithiNumber * 3 + panchang.nakshatraIndex * 5)
            val luck = (72 + moonBoost + sunBoost + (seed % 7)).coerceIn(60, 98)
            RashifalEntry(
                rashiIndex = rashi,
                luckScore = luck,
                luckyNumber = ((rashi + panchang.tithiNumber + panchang.vaarIndex) % 9) + 1,
                luckyColorKey = colorKeys[seed % colorKeys.size],
                moodKey = moodKeys[(rashi + panchang.vaarIndex + panchang.yogaIndex) % moodKeys.size],
                tipIndex = (rashi + panchang.tithiNumber + panchang.moonRashiIndex) % 12
            )
        }
    }
}

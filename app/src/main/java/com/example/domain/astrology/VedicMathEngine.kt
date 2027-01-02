package com.example.domain.astrology

import com.example.data.model.AyanamshaType
import com.example.data.model.BirthDetails
import com.example.data.model.KundliResult
import com.example.data.model.PlanetId
import com.example.data.model.PlanetPosition
import com.example.data.model.TransitItem
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Pure-Kotlin high-precision mathematical ephemeris engine implementing Jean Meeus
 * Astronomical Algorithms (VSOP/Keplerian orbital elements + ELP2000 Moon terms)
 * with switchable Lahiri (Chitrapaksha), B.V. Raman, and KP Ayanamshas.
 */
object VedicMathEngine {

    private const val DEG2RAD = PI / 180.0
    private const val RAD2DEG = 180.0 / PI

    fun norm360(deg: Double): Double {
        var r = deg % 360.0
        if (r < 0.0) r += 360.0
        return r
    }

    fun toJulianDayUtc(year: Int, month: Int, day: Int, hourDecimalUtc: Double): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + (a / 4)
        return floor(365.25 * (y + 4716)) +
            floor(30.6001 * (m + 1)) +
            day + (hourDecimalUtc / 24.0) + b - 1524.5
    }

    fun birthDetailsToJd(details: BirthDetails): Double {
        val localHour = details.hour + details.minute / 60.0
        val utcHour = localHour - details.timezoneOffset
        return toJulianDayUtc(details.year, details.month, details.day, utcHour)
    }

    fun birthDetailsToEpochMillis(details: BirthDetails): Long {
        val tzOffsetMs = (details.timezoneOffset * 3_600_000.0).toLong()
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.set(details.year, details.month - 1, details.day, details.hour, details.minute, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis - tzOffsetMs
    }

    fun epochMillisToJd(millis: Long): Double {
        return millis / 86_400_000.0 + 2440587.5
    }

    fun calculateAyanamsha(jd: Double, type: AyanamshaType): Double {
        val t = (jd - 2451545.0) / 36525.0
        val lahiri = 23.8530556 + 1.396042 * t + 0.000308 * t * t
        return when (type) {
            AyanamshaType.LAHIRI -> lahiri
            AyanamshaType.RAMAN -> 22.404444 + 1.396042 * t + 0.000308 * t * t
            AyanamshaType.KP -> lahiri - 0.097222
        }
    }

    private fun obliquityDeg(t: Double): Double {
        return 23.43929111 - 0.01300417 * t - 0.000000164 * t * t + 0.0000005036 * t * t * t
    }

    fun calculateTropicalAscendant(jd: Double, latDeg: Double, lonDeg: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val gmst = norm360(
            280.46061837 + 360.98564736629 * (jd - 2451545.0) +
                0.000387933 * t * t - (t * t * t) / 38710000.0
        )
        val lst = norm360(gmst + lonDeg)
        val ramcRad = lst * DEG2RAD
        val epsRad = obliquityDeg(t) * DEG2RAD
        val latRad = latDeg.coerceIn(-66.0, 66.0) * DEG2RAD
        val y = cos(ramcRad)
        val x = -(sin(ramcRad) * cos(epsRad) + tan(latRad) * sin(epsRad))
        return norm360(atan2(y, x) * RAD2DEG)
    }

    // Meeus Ch. 25 Sun apparent geocentric ecliptic longitude
    private fun sunTropicalLon(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val l0 = norm360(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
        val m = norm360(357.52911 + 35999.05029 * t - 0.0001537 * t * t)
        val mRad = m * DEG2RAD
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(mRad) +
            (0.019993 - 0.000101 * t) * sin(2 * mRad) +
            0.000289 * sin(3 * mRad)
        val trueLon = l0 + c
        val omega = 125.04 - 1934.136 * t
        return norm360(trueLon - 0.00569 - 0.00478 * sin(omega * DEG2RAD))
    }

    // Meeus Ch. 47 Moon geocentric ecliptic longitude (high-accuracy series)
    private fun moonTropicalLon(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val lPrime = norm360(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t + t * t * t / 538841.0)
        val d = norm360(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t + t * t * t / 545868.0) * DEG2RAD
        val m = norm360(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t) * DEG2RAD
        val mPrime = norm360(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t + t * t * t / 69699.0) * DEG2RAD
        val f = norm360(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t) * DEG2RAD
        val e = 1.0 - 0.002516 * t - 0.0000074 * t * t

        val sumL = 6288774 * sin(mPrime) +
            1274027 * sin(2 * d - mPrime) +
            658314 * sin(2 * d) +
            213618 * sin(2 * mPrime) -
            185116 * e * sin(m) -
            114332 * sin(2 * f) +
            58793 * sin(2 * d - 2 * mPrime) +
            57066 * e * sin(2 * d - m - mPrime) +
            53322 * sin(2 * d + mPrime) +
            45758 * e * sin(2 * d - m) -
            40923 * e * sin(m - mPrime) -
            34720 * sin(d) -
            30383 * e * sin(m + mPrime) +
            15327 * sin(2 * d - 2 * f) -
            12528 * sin(mPrime + 2 * f) +
            10980 * sin(mPrime - 2 * f) +
            10675 * sin(4 * d - mPrime) +
            10034 * sin(3 * mPrime) +
            8548 * sin(4 * d - 2 * mPrime) -
            7888 * e * sin(2 * d + m - mPrime) -
            6766 * e * sin(2 * d + m) -
            5163 * sin(mPrime - d) +
            4987 * e * sin(d + m) +
            4036 * e * sin(2 * d - m + mPrime) +
            3994 * sin(2 * d + 2 * mPrime) +
            3861 * sin(4 * d) +
            3665 * sin(2 * d - 3 * mPrime)

        return norm360(lPrime + sumL / 1_000_000.0)
    }

    private data class OrbitalElements(
        val n0: Double, val nRate: Double,
        val i0: Double, val iRate: Double,
        val w0: Double, val wRate: Double,
        val a0: Double,
        val e0: Double, val eRate: Double,
        val m0: Double, val mRate: Double
    )

    private fun heliocentricXYZ(el: OrbitalElements, dDays: Double): Triple<Double, Double, Double> {
        val n = norm360(el.n0 + el.nRate * dDays) * DEG2RAD
        val i = (el.i0 + el.iRate * dDays) * DEG2RAD
        val w = norm360(el.w0 + el.wRate * dDays) * DEG2RAD
        val a = el.a0
        val e = el.e0 + el.eRate * dDays
        val m = norm360(el.m0 + el.mRate * dDays) * DEG2RAD

        var eccentric = m + e * sin(m) * (1.0 + e * cos(m))
        repeat(8) {
            val delta = (eccentric - e * sin(eccentric) - m) / (1.0 - e * cos(eccentric))
            eccentric -= delta
            if (abs(delta) < 1e-9) return@repeat
        }

        val xv = a * (cos(eccentric) - e)
        val yv = a * (sqrt(1.0 - e * e) * sin(eccentric))
        val v = atan2(yv, xv)
        val r = sqrt(xv * xv + yv * yv)

        val xh = r * (cos(n) * cos(v + w) - sin(n) * sin(v + w) * cos(i))
        val yh = r * (sin(n) * cos(v + w) + cos(n) * sin(v + w) * cos(i))
        val zh = r * (sin(v + w) * sin(i))
        return Triple(xh, yh, zh)
    }

    // J2000.0 Keplerian orbital elements (days since 2000-01-01 12:00 UTC)
    private val EARTH_EL = OrbitalElements(
        0.0, 0.0, 0.0, 0.0,
        102.93768193, 0.32327364 / 36525.0,
        1.00000261,
        0.01671123, -0.00004392 / 36525.0,
        357.5291092, 35999.0502909 / 36525.0
    )

    private val MERCURY_EL = OrbitalElements(
        48.33076593, -0.12534081 / 36525.0,
        7.00497902, -0.00594749 / 36525.0,
        29.12703035, 0.16047689 / 36525.0,
        0.38709927,
        0.20563593, 0.00001906 / 36525.0,
        174.79252722, 149472.67411175 / 36525.0
    )

    private val VENUS_EL = OrbitalElements(
        76.67984255, -0.27769418 / 36525.0,
        3.39467605, -0.00078890 / 36525.0,
        54.88424, 0.05964 / 36525.0,
        0.72333566,
        0.00677672, -0.00004107 / 36525.0,
        50.41612, 58517.81538729 / 36525.0
    )

    private val MARS_EL = OrbitalElements(
        49.55953891, -0.29257343 / 36525.0,
        1.84969142, -0.00813131 / 36525.0,
        286.5021, 0.73368 / 36525.0,
        1.52371034,
        0.09339410, 0.00007882 / 36525.0,
        19.3730, 19140.30268499 / 36525.0
    )

    private val JUPITER_EL = OrbitalElements(
        100.47390909, 0.20469106 / 36525.0,
        1.30439695, -0.00183714 / 36525.0,
        273.867, 0.16450 / 36525.0,
        5.20288700,
        0.04838624, -0.00013253 / 36525.0,
        20.0202, 3034.74612775 / 36525.0
    )

    private val SATURN_EL = OrbitalElements(
        113.66242448, -0.28867794 / 36525.0,
        2.48599187, 0.00193609 / 36525.0,
        339.392, 0.29524 / 36525.0,
        9.53667594,
        0.05386179, -0.00050991 / 36525.0,
        317.0207, 1222.49362201 / 36525.0
    )

    private fun planetGeocentricTropicalLon(el: OrbitalElements, jd: Double): Double {
        val d = jd - 2451545.0
        val (xp, yp, _) = heliocentricXYZ(el, d)
        val (xe, ye, _) = heliocentricXYZ(EARTH_EL, d)
        return norm360(atan2(yp - ye, xp - xe) * RAD2DEG)
    }

    private fun rahuMeanTropicalLon(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        return norm360(125.04452 - 1934.136261 * t + 0.0020708 * t * t + t * t * t / 450000.0)
    }

    fun getTropicalLongitude(planet: PlanetId, jd: Double): Double = when (planet) {
        PlanetId.SUN -> sunTropicalLon(jd)
        PlanetId.MOON -> moonTropicalLon(jd)
        PlanetId.MERCURY -> planetGeocentricTropicalLon(MERCURY_EL, jd)
        PlanetId.VENUS -> planetGeocentricTropicalLon(VENUS_EL, jd)
        PlanetId.MARS -> planetGeocentricTropicalLon(MARS_EL, jd)
        PlanetId.JUPITER -> planetGeocentricTropicalLon(JUPITER_EL, jd)
        PlanetId.SATURN -> planetGeocentricTropicalLon(SATURN_EL, jd)
        PlanetId.RAHU -> rahuMeanTropicalLon(jd)
        PlanetId.KETU -> norm360(rahuMeanTropicalLon(jd) + 180.0)
    }

    fun isRetrograde(planet: PlanetId, jd: Double): Boolean {
        if (planet == PlanetId.SUN || planet == PlanetId.MOON) return false
        if (planet == PlanetId.RAHU || planet == PlanetId.KETU) return true
        val lon1 = getTropicalLongitude(planet, jd - 0.25)
        val lon2 = getTropicalLongitude(planet, jd + 0.25)
        var diff = lon2 - lon1
        if (diff > 180.0) diff -= 360.0
        if (diff < -180.0) diff += 360.0
        return diff < 0.0
    }

    fun rashiIndexOf(siderealLon: Double): Int = (floor(norm360(siderealLon) / 30.0).toInt()) % 12

    fun degreeInRashiOf(siderealLon: Double): Double = norm360(siderealLon) % 30.0

    fun nakshatraIndexOf(siderealLon: Double): Int {
        val span = 360.0 / 27.0
        return (floor(norm360(siderealLon) / span).toInt()) % 27
    }

    fun padaOf(siderealLon: Double): Int {
        val span = 360.0 / 27.0
        val posInNak = norm360(siderealLon) % span
        return ((posInNak / (span / 4.0)).toInt() + 1).coerceIn(1, 4)
    }

    fun navamshaRashiOf(siderealLon: Double): Int {
        return (floor(norm360(siderealLon) * 9.0 / 30.0).toInt()) % 12
    }

    // D7 Saptamsha: Odd sign starts from same sign; Even sign starts from 7th sign
    fun saptamshaRashiOf(siderealLon: Double): Int {
        val rashi = rashiIndexOf(siderealLon)
        val part = floor(degreeInRashiOf(siderealLon) * 7.0 / 30.0).toInt().coerceIn(0, 6)
        val start = if (rashi % 2 == 0) rashi else (rashi + 6) % 12
        return (start + part) % 12
    }

    // D10 Dashamsha: Odd sign starts from same sign; Even sign starts from 9th sign
    fun dashamshaRashiOf(siderealLon: Double): Int {
        val rashi = rashiIndexOf(siderealLon)
        val part = floor(degreeInRashiOf(siderealLon) * 10.0 / 30.0).toInt().coerceIn(0, 9)
        val start = if (rashi % 2 == 0) rashi else (rashi + 8) % 12
        return (start + part) % 12
    }

    // D12 Dwadashamsha: Always starts from same sign
    fun dwadashamshaRashiOf(siderealLon: Double): Int {
        val rashi = rashiIndexOf(siderealLon)
        val part = floor(degreeInRashiOf(siderealLon) * 12.0 / 30.0).toInt().coerceIn(0, 11)
        return (rashi + part) % 12
    }

    private val SIGN_LORDS = arrayOf(
        PlanetId.MARS, PlanetId.VENUS, PlanetId.MERCURY, PlanetId.MOON,
        PlanetId.SUN, PlanetId.MERCURY, PlanetId.VENUS, PlanetId.MARS,
        PlanetId.JUPITER, PlanetId.SATURN, PlanetId.SATURN, PlanetId.JUPITER
    )

    private val VIM_LORDS = arrayOf(
        PlanetId.KETU, PlanetId.VENUS, PlanetId.SUN, PlanetId.MOON,
        PlanetId.MARS, PlanetId.RAHU, PlanetId.JUPITER, PlanetId.SATURN, PlanetId.MERCURY
    )

    private val VIM_YEARS = doubleArrayOf(7.0, 20.0, 6.0, 10.0, 7.0, 18.0, 16.0, 19.0, 17.0)

    fun signLordOf(rashiIndex: Int): PlanetId = SIGN_LORDS[((rashiIndex % 12) + 12) % 12]

    fun kpLordsOf(siderealLon: Double): Triple<PlanetId, PlanetId, PlanetId> {
        val norm = norm360(siderealLon)
        val signLord = signLordOf(rashiIndexOf(norm))
        val nakSpan = 360.0 / 27.0
        val nakIdx = nakshatraIndexOf(norm)
        val starIdx = nakIdx % 9
        val starLord = VIM_LORDS[starIdx]
        val posInNak = norm % nakSpan
        var cursor = 0.0
        var subLord = starLord
        for (i in 0 until 9) {
            val lIdx = (starIdx + i) % 9
            val subSpan = nakSpan * (VIM_YEARS[lIdx] / 120.0)
            if (posInNak <= cursor + subSpan + 1e-9) {
                subLord = VIM_LORDS[lIdx]
                break
            }
            cursor += subSpan
        }
        return Triple(signLord, starLord, subLord)
    }

    private fun angularDistance(lonA: Double, lonB: Double): Double {
        val d = abs(norm360(lonA) - norm360(lonB))
        return if (d > 180.0) 360.0 - d else d
    }

    private fun isCombustWithSun(planet: PlanetId, planetLon: Double, sunLon: Double, isRetro: Boolean): Boolean {
        val orb = when (planet) {
            PlanetId.MOON -> 12.0
            PlanetId.MARS -> 17.0
            PlanetId.MERCURY -> if (isRetro) 12.0 else 14.0
            PlanetId.JUPITER -> 11.0
            PlanetId.VENUS -> if (isRetro) 8.0 else 10.0
            PlanetId.SATURN -> 15.0
            else -> return false
        }
        return angularDistance(planetLon, sunLon) <= orb
    }

    fun formatDegreeDms(deg: Double): String {
        val d = floor(deg).toInt()
        val mTotal = (deg - d) * 60.0
        val m = floor(mTotal).toInt()
        return "%02d°%02d'".format(d, m)
    }

    fun calculateKundli(
        details: BirthDetails,
        ayanamshaType: AyanamshaType = AyanamshaType.LAHIRI,
        nowMillis: Long = System.currentTimeMillis()
    ): KundliResult {
        val jd = birthDetailsToJd(details)
        val ayan = calculateAyanamsha(jd, ayanamshaType)
        val lagnaTrop = calculateTropicalAscendant(jd, details.latitude, details.longitude)
        val lagnaSid = norm360(lagnaTrop - ayan)
        val lagnaRashi = rashiIndexOf(lagnaSid)

        val sunSid = norm360(getTropicalLongitude(PlanetId.SUN, jd) - ayan)
        val moonTrop = getTropicalLongitude(PlanetId.MOON, jd)
        val moonSid = norm360(moonTrop - ayan)
        val moonRashi = rashiIndexOf(moonSid)
        val moonNak = nakshatraIndexOf(moonSid)
        val moonPada = padaOf(moonSid)

        val positions = PlanetId.entries.map { p ->
            val trop = getTropicalLongitude(p, jd)
            val sid = norm360(trop - ayan)
            val rashi = rashiIndexOf(sid)
            val retro = isRetrograde(p, jd)
            val (sLord, stLord, subLord) = kpLordsOf(sid)
            PlanetPosition(
                planet = p,
                tropicalLongitude = trop,
                siderealLongitude = sid,
                rashiIndex = rashi,
                degreeInRashi = degreeInRashiOf(sid),
                nakshatraIndex = nakshatraIndexOf(sid),
                pada = padaOf(sid),
                isRetrograde = retro,
                houseFromLagna = ((rashi - lagnaRashi + 12) % 12) + 1,
                houseFromMoon = ((rashi - moonRashi + 12) % 12) + 1,
                navamshaRashiIndex = navamshaRashiOf(sid),
                isCombust = isCombustWithSun(p, sid, sunSid, retro),
                signLord = sLord,
                starLord = stLord,
                subLord = subLord,
                d7RashiIndex = saptamshaRashiOf(sid),
                d10RashiIndex = dashamshaRashiOf(sid),
                d12RashiIndex = dwadashamshaRashiOf(sid)
            )
        }

        val birthEpoch = birthDetailsToEpochMillis(details)
        val mahadashas = DashaAndPanchangEngine.calculateVimshottariDasha(
            moonSiderealLon = moonSid,
            birthEpochMillis = birthEpoch,
            nowMillis = nowMillis
        )

        val transits = calculateTransits(
            lagnaRashi = lagnaRashi,
            moonRashi = moonRashi,
            ayanamshaType = ayanamshaType,
            nowMillis = nowMillis
        )

        return KundliResult(
            details = details,
            ayanamshaType = ayanamshaType,
            ayanamshaDegrees = ayan,
            julianDay = jd,
            lagnaLongitude = lagnaSid,
            lagnaRashiIndex = lagnaRashi,
            lagnaDegreeInRashi = degreeInRashiOf(lagnaSid),
            lagnaNakshatraIndex = nakshatraIndexOf(lagnaSid),
            lagnaPada = padaOf(lagnaSid),
            lagnaNavamshaRashiIndex = navamshaRashiOf(lagnaSid),
            moonRashiIndex = moonRashi,
            moonNakshatraIndex = moonNak,
            moonPada = moonPada,
            planets = positions,
            mahadashas = mahadashas,
            transits = transits,
            lagnaD7RashiIndex = saptamshaRashiOf(lagnaSid),
            lagnaD10RashiIndex = dashamshaRashiOf(lagnaSid),
            lagnaD12RashiIndex = dwadashamshaRashiOf(lagnaSid)
        )
    }

    fun calculateTransits(
        lagnaRashi: Int,
        moonRashi: Int,
        ayanamshaType: AyanamshaType,
        nowMillis: Long = System.currentTimeMillis()
    ): List<TransitItem> {
        val jdNow = epochMillisToJd(nowMillis)
        val ayanNow = calculateAyanamsha(jdNow, ayanamshaType)
        return PlanetId.entries.map { p ->
            val sid = norm360(getTropicalLongitude(p, jdNow) - ayanNow)
            val rashi = rashiIndexOf(sid)
            val hMoon = ((rashi - moonRashi + 12) % 12) + 1
            val hLagna = ((rashi - lagnaRashi + 12) % 12) + 1
            val fav = transitFavorability(p, hMoon)
            TransitItem(
                planet = p,
                rashiIndex = rashi,
                degreeInRashi = degreeInRashiOf(sid),
                isRetrograde = isRetrograde(p, jdNow),
                houseFromMoon = hMoon,
                houseFromLagna = hLagna,
                favorability = fav
            )
        }
    }

    private fun transitFavorability(planet: PlanetId, houseFromMoon: Int): Int {
        val good = when (planet) {
            PlanetId.SUN -> setOf(3, 6, 10, 11)
            PlanetId.MOON -> setOf(1, 3, 6, 7, 10, 11)
            PlanetId.MARS -> setOf(3, 6, 11)
            PlanetId.MERCURY -> setOf(2, 4, 6, 8, 10, 11)
            PlanetId.JUPITER -> setOf(2, 5, 7, 9, 11)
            PlanetId.VENUS -> setOf(1, 2, 3, 4, 5, 8, 9, 11, 12)
            PlanetId.SATURN -> setOf(3, 6, 11)
            PlanetId.RAHU, PlanetId.KETU -> setOf(3, 6, 11)
        }
        val tough = setOf(4, 8, 12)
        return when {
            houseFromMoon in good -> 1
            houseFromMoon in tough -> -1
            else -> 0
        }
    }
}

package com.example

import com.example.data.cities.IndianCities
import com.example.data.model.AyanamshaType
import com.example.data.model.BirthDetails
import com.example.data.model.Gender
import com.example.domain.astrology.DashaAndPanchangEngine
import com.example.domain.astrology.KundliMilanEngine
import com.example.domain.astrology.VedicMathEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VedicEngineUnitTest {

    @Test
    fun lahiriAyanamshaAtJ2000IsAccurate() {
        val jd2000 = 2451545.0
        val ayan = VedicMathEngine.calculateAyanamsha(jd2000, AyanamshaType.LAHIRI)
        assertEquals(23.853, ayan, 0.01)
    }

    @Test
    fun kundliCalculatesNinePlanetsAndValidDashas() {
        val details = BirthDetails(
            name = "Test",
            gender = Gender.MALE,
            year = 1995, month = 8, day = 15, hour = 10, minute = 30,
            placeName = "New Delhi", latitude = 28.6139, longitude = 77.2090, timezoneOffset = 5.5
        )
        val result = VedicMathEngine.calculateKundli(details, AyanamshaType.LAHIRI)
        assertEquals(9, result.planets.size)
        assertEquals(9, result.mahadashas.size)
        assertTrue(result.lagnaRashiIndex in 0..11)
        assertTrue(result.moonNakshatraIndex in 0..26)
        assertEquals(9, result.transits.size)
        // Ketu is always 180 degrees opposite Rahu
        val rahu = result.planets.first { it.planet.symbol == "Ra" }
        val ketu = result.planets.first { it.planet.symbol == "Ke" }
        val sep = VedicMathEngine.norm360(ketu.siderealLongitude - rahu.siderealLongitude)
        assertEquals(180.0, sep, 0.001)
    }

    @Test
    fun panchangAndMilanAreWithinValidBounds() {
        val delhi = IndianCities.all.first()
        val panchang = DashaAndPanchangEngine.calculatePanchang(delhi, AyanamshaType.LAHIRI)
        assertTrue(panchang.tithiNumber in 1..30)
        assertEquals(8, panchang.choghadiyaDay.size)
        assertEquals(8, panchang.choghadiyaNight.size)
        val rashifal = DashaAndPanchangEngine.calculateDailyRashifal(panchang)
        assertEquals(12, rashifal.size)

        val b = BirthDetails(year = 1994, month = 5, day = 12, hour = 9, minute = 15)
        val g = BirthDetails(year = 1996, month = 11, day = 23, hour = 14, minute = 40)
        val milan = KundliMilanEngine.calculateMilan(b, g)
        assertEquals(8, milan.kootas.size)
        assertTrue(milan.totalScore in 0.0..36.0)
    }
}

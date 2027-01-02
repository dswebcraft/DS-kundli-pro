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

    @Test
    fun stateAndDistrictCoverageIncludesAllStatesAnd75UpDistricts() {
        assertEquals(36, IndianCities.allStates.size)
        assertEquals(75, IndianCities.districtsForState("Uttar Pradesh").size)
    }

    @Test
    fun qrPayloadRoundtripPreservesBirthDetails() {
        val original = BirthDetails(
            name = "Aarav Sharma",
            gender = Gender.MALE,
            year = 1995, month = 8, day = 15, hour = 10, minute = 30,
            stateName = "Uttar Pradesh",
            placeName = "Lucknow, Uttar Pradesh",
            latitude = 26.8467,
            longitude = 80.9462,
            timezoneOffset = 5.5
        )
        val encoded = original.encodeQrPayload()
        assertTrue(encoded.startsWith("DSK1|"))
        val decoded = BirthDetails.decodeQrPayload(encoded)
        assertTrue(decoded != null)
        assertEquals(original.name, decoded!!.name)
        assertEquals(original.year, decoded.year)
        assertEquals(original.month, decoded.month)
        assertEquals(original.day, decoded.day)
        assertEquals(original.hour, decoded.hour)
        assertEquals(original.minute, decoded.minute)
        assertEquals(original.stateName, decoded.stateName)
        assertEquals(original.latitude, decoded.latitude, 0.001)
        assertEquals(original.longitude, decoded.longitude, 0.001)
    }

    @Test
    fun lifeSummarySwapnaAndQrMatrixAreValid() {
        val k = VedicMathEngine.calculateKundli(BirthDetails(), AyanamshaType.LAHIRI)
        val summary = com.example.domain.astrology.LifeSummaryEngine.generate(k, com.example.data.model.AppLanguage.EN)
        assertEquals(4, summary.meters.size)
        assertTrue(summary.yogasAndDoshas.size >= 6)
        assertEquals(9, summary.shadbala.size)
        assertEquals(4, summary.dashaPhases.size)
        assertTrue(summary.lalKitabUpay.isNotEmpty())

        assertTrue(com.example.data.content.SwapnaAndBhaktiData.dreams.size >= 100)

        val qr = com.example.util.QrCodeGenerator.encode("upi://pay?pa=dswebcraft@upi&pn=DS%20WebCraft&cu=INR")
        assertTrue(qr.size >= 21)
        assertEquals(qr.size, qr.first().size)
    }

    @Test
    fun v3DivisionalChartsKpSavHorasAndDeepReadingsAreValid() {
        val k = VedicMathEngine.calculateKundli(BirthDetails(), AyanamshaType.LAHIRI)
        assertTrue(k.lagnaD7RashiIndex in 0..11)
        assertTrue(k.lagnaD10RashiIndex in 0..11)
        assertTrue(k.lagnaD12RashiIndex in 0..11)
        k.planets.forEach { p ->
            assertTrue(p.d7RashiIndex in 0..11)
            assertTrue(p.d10RashiIndex in 0..11)
            assertTrue(p.d12RashiIndex in 0..11)
            assertTrue(p.signLord in com.example.data.model.PlanetId.entries)
            assertTrue(p.starLord in com.example.data.model.PlanetId.entries)
            assertTrue(p.subLord in com.example.data.model.PlanetId.entries)
        }

        val summary = com.example.domain.astrology.LifeSummaryEngine.generate(k, com.example.data.model.AppLanguage.HI)
        assertEquals(12, summary.savScores.size)
        assertEquals(337, summary.savScores.sum())
        assertEquals(12, summary.houseReadings.size)
        assertEquals(9, summary.planetReadings.size)
        assertTrue(summary.dashaPhases.all { it.antardashaSummary.isNotBlank() && it.whatToDo.isNotBlank() && it.whatToAvoid.isNotBlank() })

        val delhi = IndianCities.all.first()
        val panchang = DashaAndPanchangEngine.calculatePanchang(delhi, AyanamshaType.LAHIRI)
        assertEquals(24, panchang.horas.size)
        assertEquals(12, panchang.horas.count { it.isDay })
        assertEquals(12, panchang.horas.count { !it.isDay })
    }

    @Test
    fun v4MangalBhangSadeSatiGocharMilanBarsAndVratDataAreValid() {
        val k = VedicMathEngine.calculateKundli(BirthDetails(), AyanamshaType.LAHIRI)
        val summary = com.example.domain.astrology.LifeSummaryEngine.generate(k, com.example.data.model.AppLanguage.EN)
        assertTrue(summary.mangalDoshaStatus.isNotBlank())
        assertTrue(summary.sadeSatiTimeline.isNotEmpty())
        assertEquals(4, summary.gocharImpacts.size)

        val b = BirthDetails(year = 1994, month = 5, day = 12, hour = 9, minute = 15)
        val g = BirthDetails(year = 1996, month = 11, day = 23, hour = 14, minute = 40)
        val milan = KundliMilanEngine.calculateMilan(b, g)
        assertTrue(milan.compatibilityBars.emotionalPercent in 0..100)
        assertTrue(milan.compatibilityBars.familyPercent in 0..100)
        assertTrue(milan.compatibilityBars.financesPercent in 0..100)
        assertTrue(milan.compatibilityBars.careerPercent in 0..100)

        assertEquals(6, com.example.data.content.VratAndGlossaryData.samagriChecklists.size)
        assertEquals(4, com.example.data.content.VratAndGlossaryData.vratKathas.size)
        assertEquals(8, com.example.data.content.VratAndGlossaryData.glossaryItems.size)
        assertTrue(com.example.data.content.VratAndGlossaryData.quickFindByName("Aarav") != null)
    }
}

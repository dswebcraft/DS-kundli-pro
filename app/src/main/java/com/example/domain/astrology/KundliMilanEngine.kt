package com.example.domain.astrology

import com.example.data.model.AyanamshaType
import com.example.data.model.BirthDetails
import com.example.data.model.KootaScore
import com.example.data.model.MangalDoshaInfo
import com.example.data.model.MilanResult
import com.example.data.model.PlanetId
import kotlin.math.abs

/**
 * Traditional North/South Indian Ashtakoot Gun Milan (36 points) & Mangal Dosha engine.
 */
object KundliMilanEngine {

    // Varna of each Rashi: 0=Shudra, 1=Vaishya, 2=Kshatriya, 3=Brahmin
    private val RASHI_VARNA = intArrayOf(2, 1, 0, 3, 2, 1, 0, 3, 2, 1, 0, 3)
    private val VARNA_NAMES = arrayOf("Shudra", "Vaishya", "Kshatriya", "Brahmin")

    // Vashya group: 0=Chatushpada, 1=Manava, 2=Jalachara, 3=Vanachara, 4=Keeta
    private val RASHI_VASHYA = intArrayOf(0, 0, 1, 2, 3, 1, 1, 4, 1, 2, 1, 2)
    private val VASHYA_NAMES = arrayOf("Chatushpada", "Manava", "Jalachara", "Vanachara", "Keeta")

    // Yoni animal index (0..13) per Nakshatra (0..26)
    private val NAK_YONI = intArrayOf(
        0, 1, 2, 3, 3, 4, 5, 2, 5,
        6, 6, 7, 8, 9, 8, 9, 10, 10,
        4, 11, 12, 11, 13, 0, 13, 7, 1
    )
    private val YONI_NAMES = arrayOf(
        "Ashwa", "Gaja", "Mesha", "Sarpa", "Shwan", "Marjar", "Mushak",
        "Gau", "Mahish", "Vyaghra", "Mrig", "Vanar", "Nakul", "Simha"
    )
    // Enemy pairs in Yoni
    private val YONI_ENEMIES = setOf(
        0 to 8, 1 to 13, 2 to 11, 3 to 12, 4 to 10, 5 to 6, 7 to 9
    )

    // Gana per Nakshatra: 0=Deva, 1=Manushya, 2=Rakshasa
    private val NAK_GANA = intArrayOf(
        0, 1, 2, 1, 0, 1, 0, 0, 2,
        2, 1, 1, 0, 2, 0, 2, 0, 2,
        2, 1, 1, 0, 2, 2, 1, 1, 0
    )
    private val GANA_NAMES = arrayOf("Deva", "Manushya", "Rakshasa")

    // Nadi per Nakshatra: 0=Adi, 1=Madhya, 2=Antya
    private val NAK_NADI = intArrayOf(
        0, 1, 2, 2, 1, 0, 0, 1, 2,
        0, 1, 2, 2, 1, 0, 0, 1, 2,
        0, 1, 2, 2, 1, 0, 0, 1, 2
    )
    private val NADI_NAMES = arrayOf("Adi", "Madhya", "Antya")

    // Rashi lord (PlanetId)
    private val RASHI_LORD = arrayOf(
        PlanetId.MARS, PlanetId.VENUS, PlanetId.MERCURY, PlanetId.MOON,
        PlanetId.SUN, PlanetId.MERCURY, PlanetId.VENUS, PlanetId.MARS,
        PlanetId.JUPITER, PlanetId.SATURN, PlanetId.SATURN, PlanetId.JUPITER
    )

    // Planetary friendship table: 1=friend, 0=neutral, -1=enemy
    private val FRIENDS = mapOf(
        PlanetId.SUN to setOf(PlanetId.MOON, PlanetId.MARS, PlanetId.JUPITER),
        PlanetId.MOON to setOf(PlanetId.SUN, PlanetId.MERCURY),
        PlanetId.MARS to setOf(PlanetId.SUN, PlanetId.MOON, PlanetId.JUPITER),
        PlanetId.MERCURY to setOf(PlanetId.SUN, PlanetId.VENUS),
        PlanetId.JUPITER to setOf(PlanetId.SUN, PlanetId.MOON, PlanetId.MARS),
        PlanetId.VENUS to setOf(PlanetId.MERCURY, PlanetId.SATURN),
        PlanetId.SATURN to setOf(PlanetId.MERCURY, PlanetId.VENUS)
    )
    private val ENEMIES = mapOf(
        PlanetId.SUN to setOf(PlanetId.VENUS, PlanetId.SATURN),
        PlanetId.MOON to emptySet(),
        PlanetId.MARS to setOf(PlanetId.MERCURY),
        PlanetId.MERCURY to setOf(PlanetId.MOON),
        PlanetId.JUPITER to setOf(PlanetId.MERCURY, PlanetId.VENUS),
        PlanetId.VENUS to setOf(PlanetId.SUN, PlanetId.MOON),
        PlanetId.SATURN to setOf(PlanetId.SUN, PlanetId.MOON, PlanetId.MARS)
    )

    private fun relation(a: PlanetId, b: PlanetId): Int {
        if (a == b) return 1
        return when {
            b in (FRIENDS[a] ?: emptySet()) -> 1
            b in (ENEMIES[a] ?: emptySet()) -> -1
            else -> 0
        }
    }

    fun calculateMilan(
        boyDetails: BirthDetails,
        girlDetails: BirthDetails,
        ayanamshaType: AyanamshaType = AyanamshaType.LAHIRI
    ): MilanResult {
        val boyK = VedicMathEngine.calculateKundli(boyDetails, ayanamshaType)
        val girlK = VedicMathEngine.calculateKundli(girlDetails, ayanamshaType)

        val bR = boyK.moonRashiIndex
        val gR = girlK.moonRashiIndex
        val bN = boyK.moonNakshatraIndex
        val gN = girlK.moonNakshatraIndex

        // 1. Varna (1 pt)
        val bVarna = RASHI_VARNA[bR]
        val gVarna = RASHI_VARNA[gR]
        val varnaScore = if (bVarna >= gVarna) 1.0 else 0.0

        // 2. Vashya (2 pts)
        val bV = RASHI_VASHYA[bR]
        val gV = RASHI_VASHYA[gR]
        val vashyaScore = when {
            bV == gV -> 2.0
            (bV == 0 && gV == 1) || (bV == 1 && gV == 0) -> 1.0
            (bV == 1 && gV == 2) || (bV == 2 && gV == 1) -> 1.0
            (bV == 3 || gV == 3) -> 0.5
            else -> 1.0
        }

        // 3. Tara (3 pts)
        val distBG = ((gN - bN + 27) % 27) % 9
        val distGB = ((bN - gN + 27) % 27) % 9
        val badTara = setOf(2, 4, 6) // Vipat, Pratyak, Naidhana (0-indexed: 3rd,5th,7th)
        val taraScore = when {
            distBG !in badTara && distGB !in badTara -> 3.0
            distBG !in badTara || distGB !in badTara -> 1.5
            else -> 0.0
        }

        // 4. Yoni (4 pts)
        val bY = NAK_YONI[bN]
        val gY = NAK_YONI[gN]
        val isEnemyYoni = (bY to gY) in YONI_ENEMIES || (gY to bY) in YONI_ENEMIES
        val yoniScore = when {
            bY == gY -> 4.0
            isEnemyYoni -> 0.0
            abs(bY - gY) <= 2 -> 3.0
            abs(bY - gY) <= 5 -> 2.0
            else -> 1.0
        }

        // 5. Graha Maitri (5 pts)
        val bLord = RASHI_LORD[bR]
        val gLord = RASHI_LORD[gR]
        val r1 = relation(bLord, gLord)
        val r2 = relation(gLord, bLord)
        val maitriScore = when {
            bLord == gLord -> 5.0
            r1 == 1 && r2 == 1 -> 5.0
            (r1 == 1 && r2 == 0) || (r1 == 0 && r2 == 1) -> 4.0
            r1 == 0 && r2 == 0 -> 3.0
            (r1 == 1 && r2 == -1) || (r1 == -1 && r2 == 1) -> 1.0
            (r1 == 0 && r2 == -1) || (r1 == -1 && r2 == 0) -> 0.5
            else -> 0.0
        }

        // 6. Gana (6 pts)
        val bG = NAK_GANA[bN]
        val gG = NAK_GANA[gN]
        val ganaScore = when {
            bG == gG -> 6.0
            bG == 0 && gG == 1 -> 6.0
            bG == 1 && gG == 0 -> 5.0
            (bG == 2 && gG == 0) || (bG == 0 && gG == 2) -> 1.0
            else -> 0.0
        }

        // 7. Bhakoot (7 pts)
        val diffR = ((gR - bR + 12) % 12) + 1
        val badBhakoot = setOf(2, 12, 5, 9, 6, 8)
        val bhakootScore = if (diffR in badBhakoot && bLord != gLord) 0.0 else 7.0

        // 8. Nadi (8 pts)
        val bNa = NAK_NADI[bN]
        val gNa = NAK_NADI[gN]
        val nadiScore = if (bNa == gNa) 0.0 else 8.0

        val kootas = listOf(
            KootaScore("varna", varnaScore, 1.0, VARNA_NAMES[bVarna], VARNA_NAMES[gVarna], if (varnaScore > 0) "good" else "avg"),
            KootaScore("vashya", vashyaScore, 2.0, VASHYA_NAMES[bV], VASHYA_NAMES[gV], if (vashyaScore >= 1.5) "good" else "avg"),
            KootaScore("tara", taraScore, 3.0, "Star ${distBG + 1}", "Star ${distGB + 1}", if (taraScore >= 2.0) "good" else if (taraScore > 0) "avg" else "low"),
            KootaScore("yoni", yoniScore, 4.0, YONI_NAMES[bY], YONI_NAMES[gY], if (yoniScore >= 3.0) "good" else if (yoniScore >= 2.0) "avg" else "low"),
            KootaScore("maitri", maitriScore, 5.0, bLord.symbol, gLord.symbol, if (maitriScore >= 4.0) "good" else if (maitriScore >= 2.0) "avg" else "low"),
            KootaScore("gana", ganaScore, 6.0, GANA_NAMES[bG], GANA_NAMES[gG], if (ganaScore >= 5.0) "good" else if (ganaScore >= 1.0) "avg" else "low"),
            KootaScore("bhakoot", bhakootScore, 7.0, "H$diffR", "H${((bR - gR + 12) % 12) + 1}", if (bhakootScore > 0) "good" else "low"),
            KootaScore("nadi", nadiScore, 8.0, NADI_NAMES[bNa], NADI_NAMES[gNa], if (nadiScore > 0) "good" else "low")
        )

        val total = kootas.sumOf { it.obtained }

        // Mangal Dosha (Mars in 1, 2, 4, 7, 8, 12 from Lagna or Moon)
        val mangalHouses = setOf(1, 2, 4, 7, 8, 12)
        val boyMars = boyK.planets.first { it.planet == PlanetId.MARS }
        val girlMars = girlK.planets.first { it.planet == PlanetId.MARS }
        val boyManglik = boyMars.houseFromLagna in mangalHouses || boyMars.houseFromMoon in mangalHouses
        val girlManglik = girlMars.houseFromLagna in mangalHouses || girlMars.houseFromMoon in mangalHouses
        val cancelled = (boyManglik && girlManglik) || (!boyManglik && !girlManglik)

        val verdict = when {
            total >= 28.0 -> "excellent"
            total >= 24.0 -> "very_good"
            total >= 18.0 -> "compatible"
            else -> "needs_remedy"
        }

        return MilanResult(
            boyDetails = boyDetails,
            girlDetails = girlDetails,
            boyKundli = boyK,
            girlKundli = girlK,
            totalScore = total,
            kootas = kootas,
            mangalDosha = MangalDoshaInfo(
                isBoyManglik = boyManglik,
                isGirlManglik = girlManglik,
                boyHouse = boyMars.houseFromLagna,
                girlHouse = girlMars.houseFromLagna,
                boyMoonHouse = boyMars.houseFromMoon,
                girlMoonHouse = girlMars.houseFromMoon,
                isCancelled = cancelled
            ),
            verdictKey = verdict
        )
    }
}

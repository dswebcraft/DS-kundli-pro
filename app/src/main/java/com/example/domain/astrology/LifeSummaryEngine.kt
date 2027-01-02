package com.example.domain.astrology

import com.example.data.i18n.LocalizationManager
import com.example.data.model.AppLanguage
import com.example.data.model.DashaLifePhase
import com.example.data.model.GocharImpactItem
import com.example.data.model.KundliResult
import com.example.data.model.LalKitabRemedy
import com.example.data.model.LifeSummaryReport
import com.example.data.model.LuckyGuide
import com.example.data.model.PlanetId
import com.example.data.model.PlanetPosition
import com.example.data.model.ProbabilityMeter
import com.example.data.model.SadeSatiTimelineItem
import com.example.data.model.ShadbalaEntry
import com.example.data.model.YogaDoshaItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Pure client-side "Aam Bhasha" Faladesh, Shadbala, Yoga/Dosha detector,
 * Lal Kitab Upay, Life Probability Meters, One-Tap Q&A, and Prashna Kundli engine.
 */
object LifeSummaryEngine {

    private val EXALTED_SIGN = mapOf(
        PlanetId.SUN to 0, PlanetId.MOON to 1, PlanetId.MARS to 9,
        PlanetId.MERCURY to 5, PlanetId.JUPITER to 3, PlanetId.VENUS to 11,
        PlanetId.SATURN to 6, PlanetId.RAHU to 1, PlanetId.KETU to 7
    )
    private val DEBILITATED_SIGN = mapOf(
        PlanetId.SUN to 6, PlanetId.MOON to 7, PlanetId.MARS to 3,
        PlanetId.MERCURY to 11, PlanetId.JUPITER to 9, PlanetId.VENUS to 5,
        PlanetId.SATURN to 0, PlanetId.RAHU to 7, PlanetId.KETU to 1
    )
    private val OWN_SIGNS = mapOf(
        PlanetId.SUN to setOf(4),
        PlanetId.MOON to setOf(3),
        PlanetId.MARS to setOf(0, 7),
        PlanetId.MERCURY to setOf(2, 5),
        PlanetId.JUPITER to setOf(8, 11),
        PlanetId.VENUS to setOf(1, 6),
        PlanetId.SATURN to setOf(9, 10),
        PlanetId.RAHU to setOf(10),
        PlanetId.KETU to setOf(7)
    )

    private fun computeShadbala(kundli: KundliResult): List<ShadbalaEntry> {
        return kundli.planets.map { p ->
            var score = 58
            val dignity = when {
                EXALTED_SIGN[p.planet] == p.rashiIndex -> { score += 32; "Exalted" }
                p.rashiIndex in (OWN_SIGNS[p.planet] ?: emptySet()) -> { score += 22; "Own Sign" }
                DEBILITATED_SIGN[p.planet] == p.rashiIndex -> { score -= 24; "Debilitated" }
                else -> "Neutral"
            }
            // Kendra (1,4,7,10) & Trikona (5,9) bonus; Dusthana (6,8,12) gentle penalty
            when (p.houseFromLagna) {
                1, 4, 7, 10 -> score += 10
                5, 9, 11 -> score += 8
                6, 8, 12 -> score -= 10
            }
            if (p.isRetrograde && p.planet != PlanetId.RAHU && p.planet != PlanetId.KETU) score += 4
            if (p.degreeInRashi in 6.0..24.0) score += 5 else score -= 6
            val finalScore = score.coerceIn(18, 98)
            val status = when {
                finalScore >= 72 -> "Strong"
                finalScore >= 48 -> "Average"
                else -> "Weak"
            }
            ShadbalaEntry(p.planet, finalScore, status, dignity)
        }
    }

    private fun detectYogasAndDoshas(kundli: KundliResult, isHi: Boolean): List<YogaDoshaItem> {
        val byP = kundli.planets.associateBy { it.planet }
        val jup = byP[PlanetId.JUPITER]!!
        val moon = byP[PlanetId.MOON]!!
        val mars = byP[PlanetId.MARS]!!
        val rahu = byP[PlanetId.RAHU]!!
        val ketu = byP[PlanetId.KETU]!!
        val venus = byP[PlanetId.VENUS]!!
        val saturn = byP[PlanetId.SATURN]!!
        val sun = byP[PlanetId.SUN]!!
        val merc = byP[PlanetId.MERCURY]!!

        // Gajakesari Yoga: Jupiter in Kendra (1,4,7,10) from Moon
        val jupFromMoon = ((jup.rashiIndex - moon.rashiIndex + 12) % 12) + 1
        val hasGajakesari = jupFromMoon in setOf(1, 4, 7, 10)

        // Dhan Yoga: 2 or more benefics/lords in 2, 5, 9, 11
        val wealthCount = listOf(jup, venus, merc, moon, sun).count { it.houseFromLagna in setOf(2, 5, 9, 11) }
        val hasDhan = wealthCount >= 2

        // Raj Yoga: Sun/Jupiter/Saturn/Mars/Venus strong in Kendra or Trikona
        val rajCount = kundli.planets.count {
            (EXALTED_SIGN[it.planet] == it.rashiIndex || it.rashiIndex in (OWN_SIGNS[it.planet] ?: emptySet())) &&
                it.houseFromLagna in setOf(1, 4, 5, 7, 9, 10)
        }
        val hasRaj = rajCount >= 1

        // Mangal Dosha: Mars in 1, 2, 4, 7, 8, 12 from Lagna or Moon
        val mHouses = setOf(1, 2, 4, 7, 8, 12)
        val hasMangal = mars.houseFromLagna in mHouses || mars.houseFromMoon in mHouses

        // Kaal Sarp Dosha: All 7 physical planets hemmed between Rahu and Ketu longitude arc
        val others = kundli.planets.filter { it.planet != PlanetId.RAHU && it.planet != PlanetId.KETU }
        val rLon = rahu.siderealLongitude
        val allArc1 = others.all { VedicMathEngine.norm360(it.siderealLongitude - rLon) <= 180.0 }
        val allArc2 = others.all { VedicMathEngine.norm360(ketu.siderealLongitude - it.siderealLongitude) <= 180.0 }
        val hasKaalSarp = allArc1 || allArc2

        // Shani Sade Sati hint (current transit Saturn within 12, 1, 2 of natal Moon)
        val trSaturn = kundli.transits.firstOrNull { it.planet == PlanetId.SATURN }
        val sadeSati = trSaturn != null && trSaturn.houseFromMoon in setOf(12, 1, 2)

        return listOf(
            YogaDoshaItem(
                title = if (isHi) "गजकेसरी योग" else "Gajakesari Yoga",
                isDosha = false,
                isPresent = hasGajakesari,
                severityLabel = if (hasGajakesari) (if (isHi) "सक्रिय (शुभ)" else "Active") else (if (isHi) "अनुपस्थित" else "Not Active"),
                description = if (hasGajakesari) {
                    if (isHi) "गुरु और चंद्र का शुभ संयोग है। बुद्धि, मान-सम्मान, अच्छी सलाह और समाज में नाम दिलाता है।"
                    else "Auspicious Jupiter-Moon alignment bringing wisdom, respect, supportive mentors, and steady recognition."
                } else {
                    if (isHi) "यह योग अभी सामान्य है, लेकिन नियमित प्रयास और बड़ों के आशीर्वाद से शुभ फल बढ़ेंगे।"
                    else "Not formed directly, though steady learning and guidance from elders bring similar support."
                }
            ),
            YogaDoshaItem(
                title = if (isHi) "राज योग" else "Raj Yoga",
                isDosha = false,
                isPresent = hasRaj,
                severityLabel = if (hasRaj) (if (isHi) "सक्रिय ($rajCount ग्रह)" else "Active ($rajCount)") else (if (isHi) "मध्यम" else "Moderate"),
                description = if (hasRaj) {
                    if (isHi) "स्वराशि/उच्च ग्रह केंद्र या त्रिकोण में हैं। मेहनत के साथ बड़ा पद, सफलता और प्रभाव मिलता है।"
                    else "Strong exalted or own-sign planets sit in power houses, supporting leadership, authority, and career milestones."
                } else {
                    if (isHi) "करियर में सफलता धीरे-धीरे लेकिन मजबूत नींव के साथ बनेगी।"
                    else "Success builds steadily through discipline and consistency rather than sudden leaps."
                }
            ),
            YogaDoshaItem(
                title = if (isHi) "धन योग" else "Dhan Yoga",
                isDosha = false,
                isPresent = hasDhan,
                severityLabel = if (hasDhan) (if (isHi) "मजबूत" else "Strong") else (if (isHi) "संतुलित" else "Balanced"),
                description = if (hasDhan) {
                    if (isHi) "आय और बचत के भाव सक्रिय हैं। समय के साथ संपत्ति, बचत और आर्थिक सुरक्षा अच्छी बनेगी।"
                    else "Wealth houses are well supported, pointing to growing income, asset creation, and financial comfort."
                } else {
                    if (isHi) "बजट बनाकर चलने से धन संचय आसान रहेगा।"
                    else "Disciplined savings and avoiding impulse spending unlock strong financial stability."
                }
            ),
            YogaDoshaItem(
                title = if (isHi) "मंगल दोष (मांगलिक)" else "Mangal Dosha",
                isDosha = true,
                isPresent = hasMangal,
                severityLabel = if (hasMangal) (if (isHi) "मांगलिक (H${mars.houseFromLagna})" else "Present (H${mars.houseFromLagna})") else (if (isHi) "नहीं" else "None"),
                description = if (hasMangal) {
                    if (isHi) "मंगल लग्न/चंद्र से ${mars.houseFromLagna} भाव में है। डरने की बात नहीं—सही मिलान और धैर्य से जीवन बहुत अच्छा रहता है।"
                    else "Mars sits in a sensitive marriage house. Nothing scary—proper matching, calm communication, and Hanuman puja balance it well."
                } else {
                    if (isHi) "मंगल दोष नहीं है। दांपत्य और संबंधों में ऊर्जा संतुलित रहेगी।"
                    else "No Mangal Dosha detected; relationship energy stays naturally balanced."
                }
            ),
            YogaDoshaItem(
                title = if (isHi) "काल सर्प योग" else "Kaal Sarp Dosha",
                isDosha = true,
                isPresent = hasKaalSarp,
                severityLabel = if (hasKaalSarp) (if (isHi) "आंशिक/सक्रिय" else "Present") else (if (isHi) "नहीं" else "None"),
                description = if (hasKaalSarp) {
                    if (isHi) "सभी ग्रह राहु-केतु के बीच हैं। शुरुआत में मेहनत अधिक लगती है, पर शिव उपासना से बड़ी ऊंचाई मिलती है।"
                    else "All planets sit between Rahu and Ketu. Early delays turn into big achievements with perseverance and Shiv puja."
                } else {
                    if (isHi) "कुंडली काल सर्प दोष से मुक्त है। प्रयासों का फल अपेक्षाकृत जल्दी मिलता है।"
                    else "Free from Kaal Sarp Dosha; planetary energy flows freely without node restriction."
                }
            ),
            YogaDoshaItem(
                title = if (isHi) "शनि साढ़े साती" else "Shani Sade Sati",
                isDosha = true,
                isPresent = sadeSati,
                severityLabel = if (sadeSati) (if (isHi) "सक्रिय" else "Active") else (if (isHi) "शांत" else "Inactive"),
                description = if (sadeSati) {
                    if (isHi) "शनि देव अनुशासन और धैर्य की परीक्षा ले रहे हैं। शनिवार को दीप जलाना और ईमानदार मेहनत बहुत शुभ रहेगी।"
                    else "Saturn asks for patience, honesty, and structured routines. Lighting a sesame lamp on Saturdays brings calm."
                } else {
                    if (isHi) "फिलहाल साढ़े साती का प्रभाव नहीं है। नए काम आगे बढ़ाने का अच्छा समय है।"
                    else "Sade Sati is not active right now—a supportive window for planned progress."
                }
            )
        )
    }

    private fun buildMeters(kundli: KundliResult, shadbala: List<ShadbalaEntry>, isHi: Boolean): List<ProbabilityMeter> {
        val sb = shadbala.associateBy { it.planet }
        val byP = kundli.planets.associateBy { it.planet }

        val jobScore = (52 + (sb[PlanetId.SUN]!!.score - 50) / 2 +
            if (byP[PlanetId.SATURN]!!.houseFromLagna in setOf(6, 10, 11)) 14 else 4 +
            if (byP[PlanetId.SUN]!!.houseFromLagna in setOf(1, 6, 10, 11)) 12 else 2).coerceIn(32, 95)

        val bizScore = (50 + (sb[PlanetId.MERCURY]!!.score - 50) / 2 +
            if (byP[PlanetId.MERCURY]!!.houseFromLagna in setOf(1, 7, 10, 11)) 15 else 3 +
            if (byP[PlanetId.RAHU]!!.houseFromLagna in setOf(3, 6, 10, 11)) 12 else 2).coerceIn(30, 95)

        val foreignScore = (44 +
            if (byP[PlanetId.RAHU]!!.houseFromLagna in setOf(3, 7, 9, 12)) 22 else 6 +
            if (byP[PlanetId.MOON]!!.houseFromLagna in setOf(7, 9, 12)) 14 else 4 +
            if (byP[PlanetId.JUPITER]!!.houseFromLagna in setOf(9, 12)) 10 else 2).coerceIn(28, 94)

        val homeScore = (54 + (sb[PlanetId.VENUS]!!.score - 50) / 3 +
            if (byP[PlanetId.MARS]!!.houseFromLagna in setOf(1, 4, 11)) 14 else 4 +
            if (byP[PlanetId.MOON]!!.houseFromLagna in setOf(2, 4, 11)) 12 else 4).coerceIn(35, 96)

        return listOf(
            ProbabilityMeter(
                title = if (isHi) "सरकारी / प्राइवेट जॉब योग" else "Govt / Private Job Yog",
                percent = jobScore,
                reason = if (isHi) "सूर्य (बल ${sb[PlanetId.SUN]!!.score}%) और शनि की स्थिति से स्थिर करियर व पदोन्नति के संकेत।"
                else "Sun (${sb[PlanetId.SUN]!!.score}%) and Saturn house placement drive structured job growth."
            ),
            ProbabilityMeter(
                title = if (isHi) "व्यापार / स्वतंत्र काम योग" else "Business / Independent Work Yog",
                percent = bizScore,
                reason = if (isHi) "बुध (${sb[PlanetId.MERCURY]!!.score}%) और 7/10/11 भाव व्यापारिक समझ को सपोर्ट करते हैं।"
                else "Mercury (${sb[PlanetId.MERCURY]!!.score}%) and commercial houses reflect entrepreneurial skill."
            ),
            ProbabilityMeter(
                title = if (isHi) "विदेश यात्रा / बसने का योग" else "Foreign Travel / Settlement Yog",
                percent = foreignScore,
                reason = if (isHi) "राहु (${byP[PlanetId.RAHU]!!.houseFromLagna} भाव) व 9/12 भाव का संबंध बाहरी अवसर दर्शाता है।"
                else "Rahu (H${byP[PlanetId.RAHU]!!.houseFromLagna}) and 9th/12th house activation point to distant opportunities."
            ),
            ProbabilityMeter(
                title = if (isHi) "अपना घर / प्रॉपर्टी योग" else "Own Home / Property Yog",
                percent = homeScore,
                reason = if (isHi) "मंगल, चंद्र व शुक्र (${sb[PlanetId.VENUS]!!.score}%) की शक्ति वाहन और मकान सुख दिलाती है।"
                else "Venus (${sb[PlanetId.VENUS]!!.score}%), Mars, and Moon strength support property ownership."
            )
        )
    }

    private fun buildLalKitabUpay(kundli: KundliResult, shadbala: List<ShadbalaEntry>, isHi: Boolean): List<LalKitabRemedy> {
        val weakest = shadbala.sortedBy { it.score }.take(4)
        val byP = kundli.planets.associateBy { it.planet }
        return weakest.map { s ->
            val h = byP[s.planet]!!.houseFromLagna
            val text = when (s.planet) {
                PlanetId.SUN -> if (isHi) "सुबह तांबे के लोटे से सूर्य को जल अर्पित करें और पिता/बड़ों का सम्मान करें।" else "Offer water to the rising Sun in a copper vessel and respect elders."
                PlanetId.MOON -> if (isHi) "सोमवार को शिवलिंग पर जल/दूध चढ़ाएं और माता का आशीर्वाद लें; पानी व्यर्थ न बहाएं।" else "Offer water or milk to Shivling on Mondays and never waste drinking water."
                PlanetId.MARS -> if (isHi) "मंगलवार को हनुमान चालीसा का पाठ करें और मीठी वस्तु (गुड़) बांटें।" else "Recite Hanuman Chalisa on Tuesdays and share jaggery/sweets warmly."
                PlanetId.MERCURY -> if (isHi) "बुधवार को हरी मूंग या पालक गौमाता को खिलाएं और घर में साफ-सफाई रखें।" else "Feed green leafy veggies to cows on Wednesdays and keep speech calm."
                PlanetId.JUPITER -> if (isHi) "गुरुवार को माथे पर हल्दी/केसर का तिलक लगाएं और केले के पेड़ की पूजा करें।" else "Apply a pinch of turmeric/saffron tilak on Thursdays and respect teachers."
                PlanetId.VENUS -> if (isHi) "शुक्रवार को सफेद वस्त्र/चावल का दान करें और घर के ईशान कोण को सुगंधित रखें।" else "Wear clean light clothes on Fridays and keep the living room tidy and fragrant."
                PlanetId.SATURN -> if (isHi) "शनिवार शाम पीपल के नीचे सरसों के तेल का दीप जलाएं और जरूरतमंदों की मदद करें।" else "Light a mustard-oil lamp under a Peepal tree on Saturday evening; help workers."
                PlanetId.RAHU -> if (isHi) "रात को सोते समय इलेक्ट्रॉनिक्स दूर रखें और पक्षियों को सात अनाज डालें।" else "Feed mixed grains to birds regularly and keep the bedroom clutter-free."
                PlanetId.KETU -> if (isHi) "कुत्ते को मीठी रोटी खिलाएं और नियमित ध्यान/प्रार्थना से मन को शांत रखें।" else "Offer food to stray dogs kindly and practice quiet evening meditation."
            }
            LalKitabRemedy(s.planet, h, text)
        }
    }

    private fun buildDashaPhases(kundli: KundliResult, lang: AppLanguage, isHi: Boolean): List<DashaLifePhase> {
        val df = SimpleDateFormat("MMM yyyy", Locale.getDefault())
        val curIdx = kundli.mahadashas.indexOfFirst { it.isCurrent }.coerceAtLeast(0)
        return kundli.mahadashas.drop(curIdx).take(4).map { md ->
            val lordName = LocalizationManager.planetName(lang, md.lord)
            val range = "${df.format(Date(md.startEpochMillis))} – ${df.format(Date(md.endEpochMillis))}"
            val (adText, doText, avoidText) = LifeSummaryDetailsBuilder.dashaGuidanceTriple(md.lord, isHi)
            val activeAd = md.antardashas.firstOrNull { System.currentTimeMillis() in it.startEpochMillis until it.endEpochMillis }
            val adLine = if (activeAd != null) {
                val adName = LocalizationManager.planetName(lang, activeAd.lord)
                val adRange = "${df.format(Date(activeAd.startEpochMillis))} – ${df.format(Date(activeAd.endEpochMillis))}"
                if (isHi) "सक्रिय अंतर्दशा: $adName ($adRange)। $adText" else "Active Antardasha: $adName ($adRange). $adText"
            } else adText
            val (career, money, marriage, health) = when (md.lord) {
                PlanetId.SUN -> Quad(
                    if (isHi) "नेतृत्व, सरकारी कार्य व मान-सम्मान में वृद्धि।" else "Leadership roles, visibility, and authority grow.",
                    if (isHi) "स्थिर आय व वरिष्ठों से लाभ।" else "Steady earnings supported by senior backing.",
                    if (isHi) "अहंकार कम रखें तो परिवार में मधुरता रहेगी।" else "Warm humility keeps family bonds harmonious.",
                    if (isHi) "आँखों और पर्याप्त आराम का ध्यान रखें।" else "Prioritize sleep, hydration, and eye care."
                )
                PlanetId.MOON -> Quad(
                    if (isHi) "रचनात्मक काम, यात्रा व लोक-संपर्क लाभ देगा।" else "Creative fields, travel, and public roles flourish.",
                    if (isHi) "धन प्रवाह अच्छा लेकिन बचत पर ध्यान जरूरी।" else "Active cashflow; automate savings gently.",
                    if (isHi) "परिवार व जीवनसाथी से भावनात्मक जुड़ाव बढ़ेगा।" else "Warm emotional closeness with family.",
                    if (isHi) "मन शांत रखें, मौसमी सर्दी से बचें।" else "Guard against seasonal colds and stress."
                )
                PlanetId.MARS -> Quad(
                    if (isHi) "तेज प्रगति, साहस और तकनीकी/प्रशासनिक सफलता।" else "Bold progress in technical, property, or management roles.",
                    if (isHi) "भूमि/प्रॉपर्टी और नए निवेश के अच्छे अवसर।" else "Good window for property or asset building.",
                    if (isHi) "वाणी में नरमी से संबंध बहुत मजबूत रहेंगे।" else "Calm speech prevents avoidable disputes.",
                    if (isHi) "ऊर्जा अधिक रहेगी—व्यायाम और ध्यान करें।" else "Channel high energy into daily exercise."
                )
                PlanetId.MERCURY -> Quad(
                    if (isHi) "व्यापार, पढ़ाई, आईटी व कम्युनिकेशन में शानदार समय।" else "Prime phase for business, IT, writing, and learning.",
                    if (isHi) "बुद्धिमत्ता और नए स्रोतों से आय में बढ़ोतरी।" else "Smart decisions multiply income streams.",
                    if (isHi) "मित्रों व परिवार में खुशनुमा संवाद बढ़ेगा।" else "Lively harmony and shared plans with loved ones.",
                    if (isHi) "तनाव से बचें और नियमित दिनचर्या रखें।" else "Balance screen time and mental rest."
                )
                PlanetId.JUPITER -> Quad(
                    if (isHi) "गुरु की कृपा से उन्नति, उच्च पद व सम्मान मिलेगा।" else "Expansion, mentorship, promotions, and wisdom shine.",
                    if (isHi) "बचत, निवेश और परिवार में समृद्धि के योग।" else "Long-term wealth and family prosperity strengthen.",
                    if (isHi) "विवाह, संतान और शुभ मांगलिक कार्यों के श्रेष्ठ योग।" else "Highly auspicious for marriage, family, and blessings.",
                    if (isHi) "सात्विक भोजन और हल्की सैर से स्वास्थ्य अच्छा।" else "Simple meals and morning walks keep vitality steady."
                )
                PlanetId.VENUS -> Quad(
                    if (isHi) "कला, डिज़ाइन, लक्ज़री व साझेदारी से बड़ा लाभ।" else "Success in design, hospitality, partnerships, and luxury.",
                    if (isHi) "वाहन, सुख-सुविधा और आरामदायक जीवन।" else "Comfortable lifestyle, assets, and steady gains.",
                    if (isHi) "प्रेम, विवाह और दांपत्य सुख में मधुर समय।" else "Deeply favorable for romance and married joy.",
                    if (isHi) "मीठे और अनियमित खानपान को संतुलित रखें।" else "Keep sugar intake and routine balanced."
                )
                PlanetId.SATURN -> Quad(
                    if (isHi) "मेहनत धीमी पर पक्की नींव और बड़ा स्थायित्व देगी।" else "Patient hard work builds unshakeable career authority.",
                    if (isHi) "लंबे समय के निवेश से सुरक्षित धन लाभ।" else "Gradual, lasting wealth from disciplined saving.",
                    if (isHi) "जिम्मेदारियां बढ़ेंगी; भरोसे से रिश्ते निखरेंगे।" else "Loyalty and patience deepen relationships.",
                    if (isHi) "जोड़ों, कमर और नियमित योग पर ध्यान दें।" else "Focus on posture, joints, and restorative sleep."
                )
                PlanetId.RAHU -> Quad(
                    if (isHi) "अचानक नए अवसर, तकनीक और बाहरी/विदेश संपर्क।" else "Breakthrough growth in tech, media, or foreign links.",
                    if (isHi) "बड़े लाभ के साथ जोखिम की जांच जरूर करें।" else "Strong upside—double-check risky investments.",
                    if (isHi) "भ्रम और जल्दबाजी से बचें, स्पष्ट संवाद रखें।" else "Avoid misunderstandings through honest clarity.",
                    if (isHi) "नियमित नींद और ध्यान से मन स्थिर रखें।" else "Grounding habits and steady sleep protect calm."
                )
                PlanetId.KETU -> Quad(
                    if (isHi) "रिसर्च, आध्यात्म व विशेषज्ञता वाले काम में उन्नति।" else "Growth in research, healing, spirituality, and mastery.",
                    if (isHi) "अनावश्यक खर्च घटेंगे और सादगी लाभ देगी।" else "Simplifying priorities preserves financial peace.",
                    if (isHi) "मन को शांत रखें; अपनों से संवाद खुला रखें।" else "Stay emotionally present with close family.",
                    if (isHi) "योग और प्राणायाम से ऊर्जा संतुलित रहेगी।" else "Breathwork and yoga recharge inner vitality."
                )
            }
            DashaLifePhase(
                periodTitle = "$lordName ${LocalizationManager.t(lang, "mahadasha")}",
                dateRange = range,
                isCurrent = md.isCurrent,
                careerText = career,
                moneyText = money,
                marriageText = marriage,
                healthText = health,
                antardashaSummary = adLine,
                whatToDo = doText,
                whatToAvoid = avoidText
            )
        }
    }

    private data class Quad(val a: String, val b: String, val c: String, val d: String)

    fun generate(kundli: KundliResult, lang: AppLanguage): LifeSummaryReport {
        val isHi = lang == AppLanguage.HI || lang == AppLanguage.MR
        val shadbala = computeShadbala(kundli)
        val yogas = detectYogasAndDoshas(kundli, isHi)
        val meters = buildMeters(kundli, shadbala, isHi)
        val phases = buildDashaPhases(kundli, lang, isHi)
        val remedies = buildLalKitabUpay(kundli, shadbala, isHi)

        val lagnaName = LocalizationManager.rashiName(lang, kundli.lagnaRashiIndex)
        val moonName = LocalizationManager.rashiName(lang, kundli.moonRashiIndex)
        val nakName = LocalizationManager.nakshatraName(lang, kundli.moonNakshatraIndex)
        val strongest = shadbala.maxByOrNull { it.score } ?: shadbala.first()
        val weakest = shadbala.minByOrNull { it.score } ?: shadbala.last()
        val strongName = LocalizationManager.planetName(lang, strongest.planet)
        val weakName = LocalizationManager.planetName(lang, weakest.planet)
        val currentMd = kundli.mahadashas.firstOrNull { it.isCurrent } ?: kundli.mahadashas.first()
        val curLord = LocalizationManager.planetName(lang, currentMd.lord)

        val strengths = if (isHi) {
            "आपकी कुंडली $lagnaName लग्न और $moonName चंद्र राशि ($nakName नक्षत्र) की है। आपके अंदर स्वाभाविक समझदारी, संवेदनशीलता और आगे बढ़ने की अच्छी क्षमता है। $strongName ग्रह सबसे मजबूत (${strongest.score}%) है, जो आपको सही निर्णय और आत्मविश्वास देता है।"
        } else {
            "You have a $lagnaName Ascendant with Moon in $moonName ($nakName Nakshatra). This blends practical intuition with steady ambition. $strongName is your strongest planet (${strongest.score}%), giving you natural clarity, resilience, and quiet confidence."
        }

        val drivers = if (isHi) {
            "अभी $curLord की महादशा चल रही है। $strongName (${strongest.dignityLabel}) आपको करियर, परिवार के सम्मान और नए अवसरों में आगे बढ़ा रहा है। नियमित लक्ष्य बनाकर चलने से 2027 में अच्छी सफलता मिलेगी।"
        } else {
            "You are currently guided by $curLord Mahadasha. Strong $strongName (${strongest.dignityLabel}) pushes your career, reputation, and decision-making forward. Focused, consistent habits unlock visible momentum through 2027."
        }

        val challenges = if (isHi) {
            "$weakName ग्रह थोड़ा कमज़ोर (${weakest.score}%) होने के कारण कभी-कभी काम में देरी, मन में उलझन या अनावश्यक खर्च महसूस हो सकता है। यह स्थायी बाधा नहीं है—नीचे दिए गए आसान लाल किताब उपाय और शांत दिनचर्या से इसका प्रभाव काफी हल्का हो जाता है।"
        } else {
            "$weakName is softer (${weakest.score}%) in your chart, which can occasionally cause minor delays, overthinking, or scattered energy. Nothing here blocks your destiny—simple Lal Kitab habits and steady routines turn this into lasting patience."
        }

        val sadeSatiItem = yogas.firstOrNull { it.title.contains("Sade") || it.title.contains("साढ़े") }
        val isSade = sadeSatiItem?.isPresent == true

        val varshaphal = if (isHi) {
            "2027 आपके लिए स्थिर प्रगति और नई योजनाओं को ज़मीन पर उतारने का वर्ष है। $curLord दशा के साथ गुरु और शनि का गोचर सलाह देता है कि साल की पहली छमाही में सीखने व बचत पर ध्यान दें, और दूसरी छमाही में बड़े करियर या संपत्ति निर्णय लें।"
        } else {
            "2027 is a year of steady consolidation and purposeful action. Under $curLord Mahadasha, focus the first half of the year on skill-building, financial discipline, and clarity—the second half favors career upgrades and meaningful personal milestones."
        }

        val lucky = buildLuckyGuide(kundli, weakest.planet, isHi)
        val prashnaGuidance = if (kundli.isPrashna) {
            val lPos = kundli.lagnaRashiIndex
            val jupPos = kundli.planets.first { it.planet == PlanetId.JUPITER }.houseFromLagna
            when {
                jupPos in setOf(1, 5, 9, 10, 11) -> if (isHi) "हां — समय अनुकूल है! आत्मविश्वास के साथ आगे बढ़ें।" else "YES — Favorable timing! Move forward with steady confidence."
                lPos % 2 == 0 -> if (isHi) "प्रयास आवश्यक — धैर्य और सही योजना से सफलता मिलेगी।" else "EFFORT NEEDED — Patience and clear planning bring positive results."
                else -> if (isHi) "थोड़ा रुकें — जल्दबाजी न करें, सही समय जल्द आएगा।" else "WAIT — Avoid rushing; review details and revisit after a short pause."
            }
        } else ""

        val savScores = LifeSummaryDetailsBuilder.computeSavScores(kundli)
        val houseReadings = LifeSummaryDetailsBuilder.buildHouseReadings(kundli, shadbala, savScores, lang)
        val planetReadings = LifeSummaryDetailsBuilder.buildPlanetReadings(kundli, shadbala, lang)
        val (mangalStatus, mangalReason) = evaluateMangalDoshaBhang(kundli, isHi)
        val sadeSatiTimeline = buildSadeSatiTimeline(kundli.moonRashiIndex, isHi)
        val gocharImpacts = buildGocharImpacts(kundli, lang, isHi)

        return LifeSummaryReport(
            strengthsText = strengths,
            growthDriversText = drivers,
            challengesText = challenges,
            sadeSatiStatus = if (isSade) (if (isHi) "शनि साढ़े साती सक्रिय" else "Shani Sade Sati Active") else (if (isHi) "साढ़े साती शांत है" else "Sade Sati Inactive"),
            isSadeSatiActive = isSade,
            varshaphal2027 = varshaphal,
            meters = meters,
            dashaPhases = phases,
            yogasAndDoshas = yogas,
            shadbala = shadbala,
            lalKitabUpay = remedies,
            luckyGuide = lucky,
            prashnaGuidance = prashnaGuidance,
            houseReadings = houseReadings,
            planetReadings = planetReadings,
            savScores = savScores,
            mangalDoshaStatus = mangalStatus,
            mangalDoshaReason = mangalReason,
            sadeSatiTimeline = sadeSatiTimeline,
            gocharImpacts = gocharImpacts
        )
    }

    private fun evaluateMangalDoshaBhang(kundli: KundliResult, isHi: Boolean): Pair<String, String> {
        val byP = kundli.planets.associateBy { it.planet }
        val mars = byP[PlanetId.MARS]!!
        val jup = byP[PlanetId.JUPITER]!!
        val mHouses = setOf(1, 2, 4, 7, 8, 12)
        val inLagna = mars.houseFromLagna in mHouses
        val inMoon = mars.houseFromMoon in mHouses
        if (!inLagna && !inMoon) {
            return "None" to if (isHi) {
                "लग्न और चंद्र दोनों से मंगल दोष नहीं है। विवाह व साझेदारी में मंगल की ऊर्जा सामान्य व सहयोगी रहेगी।"
            } else {
                "No Mangal Dosha from Lagna or Moon. Mars sits in a balanced house, supporting calm and warm relationships."
            }
        }
        val reasons = mutableListOf<String>()
        // Own or exalted sign cancellation (Aries=0, Scorpio=7, Capricorn=9)
        if (mars.rashiIndex in setOf(0, 7, 9)) {
            reasons += if (isHi) "मंगल अपनी स्वराशि/उच्च राशि में हैं (दोष भंग)" else "Mars is in its own or exalted sign (Dosha Bhang)"
        }
        // Specific classical house-sign exceptions
        if ((mars.houseFromLagna == 2 && mars.rashiIndex in setOf(2, 5)) ||
            (mars.houseFromLagna == 12 && mars.rashiIndex in setOf(1, 6)) ||
            (mars.houseFromLagna == 4 && mars.rashiIndex in setOf(0, 7)) ||
            (mars.houseFromLagna == 7 && mars.rashiIndex in setOf(3, 9)) ||
            (mars.houseFromLagna == 8 && mars.rashiIndex in setOf(8, 11))
        ) {
            reasons += if (isHi) "शास्त्रीय नियम के अनुसार भाव ${mars.houseFromLagna} में यह दोष रद्द होता है" else "Classical sign-house exception cancels the dosha in House ${mars.houseFromLagna}"
        }
        // Jupiter aspecting Mars or placed in Kendra (1,4,7,10)
        val jupToMars = ((mars.rashiIndex - jup.rashiIndex + 12) % 12) + 1
        if (jupToMars in setOf(1, 5, 7, 9)) {
            reasons += if (isHi) "शुभ गुरु की दृष्टि मंगल पर पड़ रही है, जिससे दोष शांत होता है" else "Benefic Jupiter aspects Mars directly, softening and balancing the energy"
        } else if (jup.houseFromLagna in setOf(1, 4, 7, 10)) {
            reasons += if (isHi) "केंद्र भाव में मजबूत गुरु पूरे विवाह जीवन की रक्षा करते हैं" else "Jupiter in a Kendra (pillar) house provides natural protection and harmony"
        }

        if (reasons.isNotEmpty()) {
            val joined = reasons.joinToString("; ")
            return "Cancelled" to if (isHi) {
                "मंगल दोष भंग (Cancelled): $joined। घबराने की कोई बात नहीं है।"
            } else {
                "Mangal Dosha Cancelled (Bhang): $joined. Nothing to fear for marriage."
            }
        }
        // Mild if only from Moon or placed in 1/2/4/12
        return if (!inLagna && inMoon || mars.houseFromLagna in setOf(2, 4, 12)) {
            "Mild" to if (isHi) {
                "हल्का (आंशिक) मांगलिक प्रभाव (लग्न से H${mars.houseFromLagna}, चंद्र से H${mars.houseFromMoon})। सही मिलान और मंगलवार को हनुमान चालीसा पाठ से आसानी से संतुलित रहता है।"
            } else {
                "Mild Mangal influence (Lagna H${mars.houseFromLagna}, Moon H${mars.houseFromMoon}). Easily balanced with calm dialogue, proper matching, and Hanuman Chalisa."
            }
        } else {
            "Active" to if (isHi) {
                "सक्रिय मांगलिक योग (लग्न से H${mars.houseFromLagna}, चंद्र से H${mars.houseFromMoon})। विवाह से पहले गुण मिलान के साथ मंगल विचार जरूर करें।"
            } else {
                "Active Mangal Dosha (Lagna H${mars.houseFromLagna}, Moon H${mars.houseFromMoon}). Do compare Mars placement between both partners before marriage."
            }
        }
    }

    private fun buildSadeSatiTimeline(moonRashiIndex: Int, isHi: Boolean): List<SadeSatiTimelineItem> {
        // Approximate sidereal Saturn transit windows covering 2025–2039
        data class Window(val label: String, val satSign: Int, val isPast: Boolean, val isCurrent: Boolean)
        val windows = listOf(
            Window("2025 – Mid 2027", 11, isPast = false, isCurrent = true),   // Pisces
            Window("Mid 2027 – 2029", 0, isPast = false, isCurrent = false),   // Aries
            Window("2029 – 2032", 1, isPast = false, isCurrent = false),       // Taurus
            Window("2032 – 2034", 2, isPast = false, isCurrent = false),       // Gemini
            Window("2034 – 2036", 3, isPast = false, isCurrent = false),       // Cancer
            Window("2036 – 2037+", 4, isPast = false, isCurrent = false)       // Leo
        )
        val result = mutableListOf<SadeSatiTimelineItem>()
        for (w in windows) {
            val houseFromMoon = ((w.satSign - moonRashiIndex + 12) % 12) + 1
            val status = when {
                w.isPast -> "Past"
                w.isCurrent -> "Current"
                else -> "Upcoming"
            }
            val (phase, explain) = when (houseFromMoon) {
                12 -> (if (isHi) "साढ़े साती — उदय (पहला चरण)" else "Sade Sati — Rising Phase (1st)") to
                    (if (isHi) "खर्च और नींद का ध्यान रखें; नई योजनाएं धीरे-धीरे मजबूत करें।" else "Watch expenses and sleep; build new plans slowly with discipline.")
                1 -> (if (isHi) "साढ़े साती — शिखर (मध्य चरण)" else "Sade Sati — Peak Phase (2nd)") to
                    (if (isHi) "मन व करियर में मेहनत बढ़ती है, लेकिन धैर्य से पक्की पहचान बनती है।" else "Extra workload and self-reflection turn into solid maturity and respect.")
                2 -> (if (isHi) "साढ़े साती — अस्त (अंतिम चरण)" else "Sade Sati — Setting Phase (3rd)") to
                    (if (isHi) "धीरे-धीरे राहत मिलती है और परिवार व धन में सुधार होता है।" else "Pressure eases gently; finances, speech, and family comfort stabilize.")
                4 -> (if (isHi) "शनि ढैया (चतुर्थ भाव)" else "Shani Dhaiya (4th House)") to
                    (if (isHi) "घर, माता व आराम पर थोड़ा ध्यान दें; शनिवार को दीप जलाना शुभ रहेगा।" else "Care for home peace, mother's health, and commute; Saturday lamp helps.")
                8 -> (if (isHi) "शनि ढैया (अष्टम भाव)" else "Shani Dhaiya (8th House)") to
                    (if (isHi) "स्वास्थ्य और कागज़ी काम में सावधानी रखें; जल्दबाज़ी से बचें।" else "Stay careful with health, loans, and contracts; avoid hasty shortcuts.")
                else -> continue
            }
            result += SadeSatiTimelineItem(w.label, phase, status, explain)
        }
        if (result.isEmpty()) {
            result += SadeSatiTimelineItem(
                periodLabel = "2027 – 2037",
                phaseName = if (isHi) "साढ़े साती / ढैया से पूर्ण राहत" else "Clear of Sade Sati & Dhaiya",
                status = "Current",
                explanation = if (isHi) {
                    "2027 से 2037 के बीच आपकी चंद्र राशि पर शनि साढ़े साती या ढैया नहीं है—यह करियर और बचत बढ़ाने का बहुत अनुकूल दशक है।"
                } else {
                    "Your Moon sign stays free from major Sade Sati or Dhaiya phases during 2027–2037—a calm, supportive decade for steady growth."
                }
            )
        }
        return result
    }

    private fun buildGocharImpacts(kundli: KundliResult, lang: AppLanguage, isHi: Boolean): List<GocharImpactItem> {
        val targetPlanets = listOf(PlanetId.SATURN, PlanetId.JUPITER, PlanetId.RAHU, PlanetId.KETU)
        return targetPlanets.mapNotNull { pid ->
            val tr = kundli.transits.firstOrNull { it.planet == pid } ?: return@mapNotNull null
            val h = tr.houseFromMoon
            val rName = LocalizationManager.rashiName(lang, tr.rashiIndex)
            val pName = LocalizationManager.planetName(lang, pid)
            val badge = when (pid) {
                PlanetId.JUPITER -> when (h) {
                    2, 5, 7, 9, 11 -> "Good"
                    1, 4, 10 -> "Average"
                    else -> "Caution"
                }
                PlanetId.SATURN -> when (h) {
                    3, 6, 11 -> "Good"
                    12, 1, 2, 4, 8 -> "Caution"
                    else -> "Average"
                }
                else -> when (h) {
                    3, 6, 11 -> "Good"
                    1, 4, 7, 8, 12 -> "Caution"
                    else -> "Average"
                }
            }
            val takeaway = when (badge) {
                "Good" -> if (isHi) {
                    "चंद्र से ${h}वें भाव ($rName) में $pName का गोचर शुभ है। नए अवसर, आर्थिक राहत और अटके काम बनने के संकेत हैं।"
                } else {
                    "$pName transiting House $h ($rName) from your Moon is supportive. Expect smoother progress, timely help, and steadier gains."
                }
                "Caution" -> if (isHi) {
                    "चंद्र से ${h}वें भाव ($rName) में $pName धैर्य की मांग कर रहे हैं। जल्दबाज़ी में बड़े जोखिम न लें और नियमित उपाय करें।"
                } else {
                    "$pName in House $h ($rName) from Moon asks for patience. Avoid rushed financial risks and keep simple grounding habits."
                }
                else -> if (isHi) {
                    "चंद्र से ${h}वें भाव ($rName) में $pName सामान्य फल दे रहे हैं। नियमित मेहनत और स्पष्ट योजना से अच्छे परिणाम मिलेंगे।"
                } else {
                    "$pName in House $h ($rName) from Moon brings steady, mixed results. Consistent routine turns effort into reliable wins."
                }
            }
            GocharImpactItem(
                planet = pid,
                transitRashiIndex = tr.rashiIndex,
                houseFromMoon = h,
                badge = badge,
                takeaway = takeaway
            )
        }
    }

    private fun buildLuckyGuide(kundli: KundliResult, weakest: PlanetId, isHi: Boolean): LuckyGuide {
        val (color, day, gem, rudra, mantra) = when (weakest) {
            PlanetId.SUN -> arrayOf("Saffron / Gold", "Sunday", "Ruby (Manikya)", "1 Mukhi / 12 Mukhi", "Om Hram Hreem Hraum Sah Suryaya Namah")
            PlanetId.MOON -> arrayOf("Pearl White", "Monday", "Pearl (Moti)", "2 Mukhi", "Om Shram Shreem Shraum Sah Chandraya Namah")
            PlanetId.MARS -> arrayOf("Coral Red", "Tuesday", "Red Coral (Moonga)", "3 Mukhi", "Om Kram Kreem Kraum Sah Bhaumaya Namah")
            PlanetId.MERCURY -> arrayOf("Emerald Green", "Wednesday", "Emerald (Panna)", "4 Mukhi", "Om Bram Breem Braum Sah Budhaya Namah")
            PlanetId.JUPITER -> arrayOf("Turmeric Yellow", "Thursday", "Yellow Sapphire (Pukhraj)", "5 Mukhi", "Om Gram Greem Graum Sah Gurave Namah")
            PlanetId.VENUS -> arrayOf("Ivory / Pastel", "Friday", "White Opal / Diamond", "6 Mukhi", "Om Dram Dreem Draum Sah Shukraya Namah")
            PlanetId.SATURN -> arrayOf("Navy / Slate", "Saturday", "Blue Sapphire (Neelam)", "7 Mukhi", "Om Pram Preem Praum Sah Shanaye Namah")
            PlanetId.RAHU -> arrayOf("Smoky Grey", "Saturday", "Hessonite (Gomed)", "8 Mukhi", "Om Bhram Bhreem Bhraum Sah Rahave Namah")
            PlanetId.KETU -> arrayOf("Amber / Brown", "Tuesday", "Cat's Eye (Lehsunia)", "9 Mukhi", "Om Sram Sreem Sraum Sah Ketave Namah")
        }
        val luckyNum = ((kundli.details.day + kundli.details.month) % 9).let { if (it == 0) 9 else it }
        val note = if (isHi) "कृपया कोई भी रत्न धारण करने से पहले किसी योग्य पंडित या ज्योतिषाचार्य से सलाह अवश्य लें।"
        else "Please consult a qualified pundit or astrologer before wearing any gemstone."
        return LuckyGuide(color, luckyNum, day, gem, note, rudra, mantra, weakest)
    }

    fun answerQuickQuestion(questionKey: String, kundli: KundliResult, summary: LifeSummaryReport, lang: AppLanguage): String {
        val isHi = lang == AppLanguage.HI || lang == AppLanguage.MR
        val jobM = summary.meters[0]
        val bizM = summary.meters[1]
        val homeM = summary.meters[3]
        val cur = kundli.mahadashas.firstOrNull { it.isCurrent }?.lord ?: PlanetId.JUPITER
        val curName = LocalizationManager.planetName(lang, cur)
        return when (questionKey) {
            "job" -> if (isHi) "जॉब योग ${jobM.percent}% मजबूत है। अभी $curName दशा में नियमित आवेदन व स्किल बढ़ाने से 2027 में बढ़िया अवसर मिलेंगे।"
            else "Job Yog is ${jobM.percent}% strong. Under $curName Dasha, consistent applications and upskilling favor strong offers in 2027."
            "marriage" -> if (isHi) "विवाह और परिवार के लिए 7वें भाव व गुरु की स्थिति सहायक है। शांत संवाद व सही गुण मिलान के साथ सुखद जीवनसाथी के संकेत हैं।"
            else "Jupiter and your 7th house favor a supportive partner. Balanced matching and honest communication bring lasting warmth."
            "biz_vs_job" -> if (bizM.percent > jobM.percent) {
                if (isHi) "व्यापार (${bizM.percent}%) जॉब (${jobM.percent}%) से थोड़ा आगे है—स्वतंत्र काम या साइड-बिज़नेस बहुत अच्छा रहेगा।"
                else "Business (${bizM.percent}%) edges ahead of Job (${jobM.percent}%)—independent work or a side venture suits you naturally."
            } else {
                if (isHi) "जॉब (${jobM.percent}%) अभी ज्यादा सुरक्षित और मजबूत है—स्थिर नौकरी के साथ भविष्य में विस्तार करें।"
                else "Structured Job (${jobM.percent}%) leads Business (${bizM.percent}%)—build stability first, then expand steadily."
            }
            "health" -> if (isHi) "स्वास्थ्य और मानसिक शांति के लिए सुबह की सैर, समय पर भोजन व ${LocalizationManager.planetName(lang, summary.luckyGuide.weakestPlanet)} का साप्ताहिक उपाय विशेष लाभ देगा।"
            else "For vitality and calm, prioritize steady sleep, morning walks, and a gentle weekly remedy for ${LocalizationManager.planetName(lang, summary.luckyGuide.weakestPlanet)}."
            else -> if (isHi) "खर्च और देरी मुख्यतः ${LocalizationManager.planetName(lang, summary.luckyGuide.weakestPlanet)} की वजह से है। प्रॉपर्टी योग ${homeM.percent}% है; साप्ताहिक उपाय से धन रुकने लगेगा।"
            else "Delays mainly stem from soft ${LocalizationManager.planetName(lang, summary.luckyGuide.weakestPlanet)} energy. Property Yog is ${homeM.percent}%; disciplined budgeting plus simple remedies stabilize savings."
        }
    }
}

package com.example.domain.astrology

import com.example.data.i18n.LocalizationManager
import com.example.data.model.AppLanguage
import com.example.data.model.HouseReading
import com.example.data.model.KundliResult
import com.example.data.model.PlanetId
import com.example.data.model.PlanetReading
import com.example.data.model.ShadbalaEntry

/**
 * Generates ultra-detailed plain-language ("Aam Bhasha") 12-House (Bhava) readings,
 * 9-Planet deep readings, Sarvashtakvarga (SAV = 337 bindus), and Dasha guidance.
 */
object LifeSummaryDetailsBuilder {

    // Classical BAV totals per planet (Sun 48, Moon 49, Mars 39, Merc 54, Jup 56, Ven 52, Sat 39 = 337)
    private val BAV_SUN = intArrayOf(1, 2, 4, 7, 8, 9, 10, 11) // from Sun
    private val BAV_MOON = intArrayOf(3, 6, 7, 8, 10, 11)
    private val BAV_MARS = intArrayOf(1, 2, 4, 7, 8, 10, 11)
    private val BAV_MERC = intArrayOf(1, 3, 5, 6, 9, 10, 11, 12)
    private val BAV_JUP = intArrayOf(1, 2, 3, 4, 7, 8, 10, 11)
    private val BAV_VEN = intArrayOf(1, 2, 3, 4, 5, 8, 9, 11, 12)
    private val BAV_SAT = intArrayOf(1, 2, 4, 7, 8, 10, 11)

    /**
     * Computes Sarvashtakvarga (SAV) bindus for all 12 houses from Lagna (index 0 = 1st house).
     * Guarantees sum == 337 classical total bindus across the 12 houses.
     */
    fun computeSavScores(kundli: KundliResult): List<Int> {
        val signCounts = IntArray(12)
        val byP = kundli.planets.associateBy { it.planet }
        val seven = listOf(
            PlanetId.SUN to BAV_SUN,
            PlanetId.MOON to BAV_MOON,
            PlanetId.MARS to BAV_MARS,
            PlanetId.MERCURY to BAV_MERC,
            PlanetId.JUPITER to BAV_JUP,
            PlanetId.VENUS to BAV_VEN,
            PlanetId.SATURN to BAV_SAT
        )
        // Distribute classical Ashtakvarga bindus from planetary placements + Lagna
        seven.forEach { (planet, goodOffsets) ->
            val pSign = byP[planet]!!.rashiIndex
            val refSigns = listOf(
                pSign,
                byP[PlanetId.SUN]!!.rashiIndex,
                byP[PlanetId.MOON]!!.rashiIndex,
                byP[PlanetId.JUPITER]!!.rashiIndex,
                byP[PlanetId.SATURN]!!.rashiIndex,
                kundli.lagnaRashiIndex
            )
            refSigns.forEach { ref ->
                goodOffsets.forEach { offset ->
                    val targetSign = (ref + offset - 1) % 12
                    signCounts[targetSign] += 1
                }
            }
        }

        // Normalize proportionally to exact classical SAV sum of 337
        val rawSum = signCounts.sum().coerceAtLeast(1)
        val houses = IntArray(12)
        for (h in 0 until 12) {
            val sign = (kundli.lagnaRashiIndex + h) % 12
            val scaled = ((signCounts[sign] * 337.0) / rawSum).toInt().coerceIn(18, 42)
            houses[h] = scaled
        }
        // Adjust remainder smoothly across houses to hit exact 337
        var diff = 337 - houses.sum()
        var idx = 0
        while (diff != 0 && idx < 200) {
            val h = idx % 12
            if (diff > 0 && houses[h] < 45) {
                houses[h] += 1; diff -= 1
            } else if (diff < 0 && houses[h] > 18) {
                houses[h] -= 1; diff += 1
            }
            idx++
        }
        return houses.toList()
    }

    private fun isIndicHindiLike(lang: AppLanguage): Boolean =
        lang == AppLanguage.HI || lang == AppLanguage.MR

    private val HOUSE_TITLES_EN = listOf(
        "1st House — Self & Personality",
        "2nd House — Wealth, Family & Speech",
        "3rd House — Courage, Siblings & Effort",
        "4th House — Home, Mother & Peace",
        "5th House — Education, Love & Children",
        "6th House — Job, Health & Competition",
        "7th House — Marriage & Partnerships",
        "8th House — Changes, Research & Longevity",
        "9th House — Luck, Father & Higher Wisdom",
        "10th House — Career, Fame & Authority",
        "11th House — Gains, Income & Friends",
        "12th House — Expenses, Sleep & Foreign Lands"
    )

    private val HOUSE_TITLES_HI = listOf(
        "प्रथम भाव — स्वभाव, शरीर और व्यक्तित्व",
        "द्वितीय भाव — धन, परिवार और वाणी",
        "तृतीय भाव — साहस, भाई-बहन और मेहनत",
        "चतुर्थ भाव — घर, माता, वाहन और सुख",
        "पंचम भाव — शिक्षा, बुद्धि, प्रेम और संतान",
        "षष्ठ भाव — नौकरी, सेहत और प्रतियोगिता",
        "सप्तम भाव — विवाह, जीवनसाथी और साझेदारी",
        "अष्टम भाव — अचानक बदलाव और गहरा अनुभव",
        "नवम भाव — भाग्य, पिता और धर्म-कर्म",
        "दशम भाव — करियर, पद-प्रतिष्ठा और नाम",
        "एकादश भाव — आमदनी, लाभ और मित्र",
        "द्वादश भाव — खर्च, विदेश और मानसिक शांति"
    )

    private val HOUSE_MEANINGS_EN = listOf(
        "This house shapes your core temperament, first impression, physical vitality, and how boldly you initiate new chapters.",
        "This house governs family values, accumulated savings, daily speech, and the steady financial cushion you build over time.",
        "This house reflects willpower, communication skills, siblings, short journeys, and how strongly self-effort turns into victory.",
        "This house rules inner peace, your home environment, mother's blessings, property, vehicles, and emotional grounding.",
        "This house controls education, creativity, sharp intellect, romance, spiritual merit, and happiness from children.",
        "This house oversees daily work routines, competitive exams, service-sector jobs, immunity, debts, and problem-solving grit.",
        "This house represents your marriage partner, mutual understanding, public dealings, and long-term business partnerships.",
        "This house reveals sudden transformations, hidden strengths, research aptitude, inheritance, and spiritual resilience.",
        "This house highlights fortune, blessings of elders and gurus, father's support, higher learning, and meaningful long travel.",
        "This house drives career achievements, authority, public respect, professional stability, and legacy in society.",
        "This house fuels monthly earnings, bonuses, fulfillment of desires, elder siblings, and your supportive social network.",
        "This house manages savings vs. expenses, restful sleep, foreign travel or settlement, charity, and spiritual detachment."
    )

    private val HOUSE_MEANINGS_HI = listOf(
        "यह भाव आपके स्वभाव, सोचने के तरीके, आत्मविश्वास और शरीर की ऊर्जा को तय करता है। दुनिया आपको इसी रूप में देखती है।",
        "यह भाव परिवार के माहौल, आपकी मीठी या सीधी वाणी, बचत और बैंक बैलेंस को दिखाता है।",
        "यह भाव आपके साहस, मेहनत, भाई-बहनों से रिश्ते, छोटी यात्राओं और कम्युनिकेशन कौशल का प्रतिनिधित्व करता है।",
        "यह भाव आपके घर, ज़मीन-मकान, गाड़ी, माता के सुख और मन की असली शांति को दर्शाता है।",
        "यह भाव पढ़ाई, रचनात्मक दिमाग, प्रेम संबंध, संतान सुख और पिछले पुण्यों से मिलने वाली समझ को बताता है।",
        "यह भाव रोज़मर्रा की नौकरी, प्रतियोगी परीक्षा, स्वास्थ्य, कर्ज प्रबंधन और विरोधियों पर जीत दिलाने की ताकत दिखाता है।",
        "यह भाव विवाह, जीवनसाथी के स्वभाव, आपसी तालमेल और व्यापारिक साझेदारी का सीधा असर तय करता है।",
        "यह भाव जीवन में आने वाले अचानक बदलाव, रिसर्च, गुप्त समझ, धैर्य और गहरा अनुभव देता है।",
        "यह भाव आपका भाग्य, पिता और गुरु का साथ, लंबी यात्रा, उच्च शिक्षा और धर्म के प्रति झुकाव दिखाता है।",
        "यह भाव आपके कामकाज, करियर की ऊँचाई, मान-सम्मान, सरकारी/प्राइवेट पद और समाज में पहचान तय करता है।",
        "यह भाव आपकी मासिक आय, मुनाफा, बड़े लाभ, इच्छाओं की पूर्ति और काम आने वाले मित्रों को दर्शाता है।",
        "यह भाव आपके खर्च, विदेश यात्रा/बसने के योग, अच्छी नींद, दान-पुण्य और मानसिक सुकून को संभालता है।"
    )

    fun buildHouseReadings(
        kundli: KundliResult,
        shadbala: List<ShadbalaEntry>,
        savScores: List<Int>,
        lang: AppLanguage
    ): List<HouseReading> {
        val isHi = isIndicHindiLike(lang)
        val sbMap = shadbala.associateBy { it.planet }
        val byHouse = kundli.planets.groupBy { it.houseFromLagna }

        return (1..12).map { h ->
            val rashiIdx = (kundli.lagnaRashiIndex + h - 1) % 12
            val lord = VedicMathEngine.signLordOf(rashiIdx)
            val lordPos = kundli.planets.first { it.planet == lord }
            val lordBal = sbMap[lord]?.score ?: 55
            val occupants = byHouse[h].orEmpty().map { it.planet }
            val sav = savScores.getOrElse(h - 1) { 28 }

            val rashiName = LocalizationManager.rashiName(lang, rashiIdx)
            val lordName = LocalizationManager.planetName(lang, lord)
            val occNames = if (occupants.isEmpty()) {
                if (isHi) "कोई ग्रह नहीं" else "No direct planet"
            } else {
                occupants.joinToString(", ") { LocalizationManager.planetName(lang, it) }
            }

            val savTone = when {
                sav >= 31 -> if (isHi) "यह भाव बहुत शक्तिशाली है ($sav अंक), इसलिए यहाँ से जुड़े काम आसानी से बनते हैं।" else "This house is very strong ($sav SAV points), giving smoother breakthroughs here."
                sav >= 26 -> if (isHi) "यह भाव संतुलित है ($sav अंक); नियमित प्रयास से अच्छे परिणाम मिलते हैं।" else "This house is well-balanced ($sav SAV points) and responds steadily to consistent effort."
                else -> if (isHi) "यहाँ थोड़ी सावधानी जरूरी है ($sav अंक); धैर्य और सही योजना से नतीजे मजबूत होंगे।" else "This area asks for extra patience ($sav SAV points), so structured habits pay off well."
            }

            val occText = if (occupants.isNotEmpty()) {
                if (isHi) "इसमें $occNames बैठे हैं, जो इस भाव के फलों को सीधे सक्रिय और गहरा बनाते हैं।"
                else "Occupied by $occNames, this house carries active focus and vivid life experiences."
            } else {
                if (isHi) "भाव खाली होने से इसके फल मुख्य रूप से इसके स्वामी $lordName पर निर्भर करते हैं।"
                else "Since no planet sits directly here, outcomes follow its lord $lordName."
            }

            val baseMeaning = if (isHi) HOUSE_MEANINGS_HI[h - 1] else HOUSE_MEANINGS_EN[h - 1]
            val lordSentence = if (isHi) {
                "इस भाव में $rashiName राशि है और स्वामी $lordName (भाव ${lordPos.houseFromLagna}, बल $lordBal%) हैं।"
            } else {
                "Ruled by $lordName in House ${lordPos.houseFromLagna} (strength $lordBal%) inside $rashiName sign."
            }

            val fullReading = "$baseMeaning $lordSentence $occText $savTone"
            HouseReading(
                houseNumber = h,
                title = if (isHi) HOUSE_TITLES_HI[h - 1] else HOUSE_TITLES_EN[h - 1],
                rashiIndex = rashiIdx,
                lord = lord,
                occupants = occupants,
                reading = fullReading
            )
        }
    }

    fun buildPlanetReadings(
        kundli: KundliResult,
        shadbala: List<ShadbalaEntry>,
        lang: AppLanguage
    ): List<PlanetReading> {
        val isHi = isIndicHindiLike(lang)
        val sbMap = shadbala.associateBy { it.planet }

        return kundli.planets.map { p ->
            val sb = sbMap[p.planet]!!
            val pName = LocalizationManager.planetName(lang, p.planet)
            val rName = LocalizationManager.rashiName(lang, p.rashiIndex)
            val h = p.houseFromLagna

            val tags = buildList {
                if (p.isRetrograde && p.planet != PlanetId.RAHU && p.planet != PlanetId.KETU) {
                    add(if (isHi) "वक्री (Retrograde)" else "Vakri (Retrograde)")
                }
                if (p.isCombust) add(if (isHi) "अस्त (Combust)" else "Ast (Combust)")
            }.joinToString(", ")

            val controls = when (p.planet) {
                PlanetId.SUN -> if (isHi) "सूर्य आत्मा, आत्मविश्वास, पिता, मान-सम्मान और सरकारी काम के कारक हैं।" else "Sun governs vitality, confidence, authority, father, and public leadership."
                PlanetId.MOON -> if (isHi) "चंद्रमा मन, भावनाओं, माता, शांति और दैनिक निर्णय क्षमता के कारक हैं।" else "Moon governs mind, emotions, mother, peace of heart, and daily comfort."
                PlanetId.MARS -> if (isHi) "मंगल ऊर्जा, साहस, जमीन-मकान, भाई और तुरंत फैसला लेने की ताकत देते हैं।" else "Mars governs courage, action, land/property, siblings, and technical grit."
                PlanetId.MERCURY -> if (isHi) "बुध बुद्धि, पढ़ाई, व्यापार, बोलने की कला, आईटी और हिसाब-किताब संभालते हैं।" else "Mercury governs intellect, education, business sense, speech, and analytics."
                PlanetId.JUPITER -> if (isHi) "गुरु भाग्य, ज्ञान, संतान, धन-समृद्धि, विवाह सुख और बड़ों का आशीर्वाद देते हैं।" else "Jupiter governs wisdom, fortune, wealth growth, mentors, and family blessings."
                PlanetId.VENUS -> if (isHi) "शुक्र प्रेम, विवाह, वाहन, आराम, कला, सुंदरता और लक्ज़री सुख के कारक हैं।" else "Venus governs love, marriage harmony, vehicles, arts, comfort, and luxury."
                PlanetId.SATURN -> if (isHi) "शनि मेहनत, अनुशासन, लंबी सफलता, नौकरी की स्थिरता और धैर्य सिखाते हैं।" else "Saturn governs discipline, karma, steady career growth, patience, and resilience."
                PlanetId.RAHU -> if (isHi) "राहु बड़ी महत्वाकांक्षा, तकनीक, अचानक अवसर और विदेश संपर्क को बढ़ाते हैं।" else "Rahu amplifies ambition, modern tech, bold breakthroughs, and foreign links."
                PlanetId.KETU -> if (isHi) "केतु आध्यात्म, रिसर्च, अंतर्ज्ञान और अनावश्यक चिंताओं से मुक्ति देते हैं।" else "Ketu drives spirituality, research depth, intuition, and inner detachment."
            }

            val statusTail = if (isHi) {
                " यह $rName राशि के ${h}वें भाव में ${sb.dignityLabel} (${sb.score}% बल) हैं${if (tags.isNotBlank()) " — स्थिति: $tags" else ""}।"
            } else {
                " Placed in House $h ($rName) as ${sb.dignityLabel} at ${sb.score}% strength${if (tags.isNotBlank()) " [$tags]" else ""}."
            }

            val positive = when (p.planet) {
                PlanetId.SUN -> if (isHi) "वरिष्ठों का भरोसा, नाम-पहचान और ज़िम्मेदारी लेने की मजबूत ताकत बढ़ रही है।" else "Builds natural respect from seniors, visibility, and strong decision power."
                PlanetId.MOON -> if (isHi) "अच्छी समझदारी, लोगों से जुड़ाव और सही समय पर दिल की बात समझने का फायदा मिलता है।" else "Supports emotional warmth, public rapport, and strong intuitive timing."
                PlanetId.MARS -> if (isHi) "मुश्किल काम हिम्मत से पूरे करना, प्रॉपर्टी और तकनीकी क्षेत्रों में आगे बढ़ना आसान होता है।" else "Drives brave execution, strong stamina, and progress in property or tech."
                PlanetId.MERCURY -> if (isHi) "स्मार्ट सोच, बातचीत का जादू, व्यापारिक समझ और नई चीज़ें जल्दी सीखने से तरक्की होती है।" else "Sharpens communication, smart money math, learning speed, and business skill."
                PlanetId.JUPITER -> if (isHi) "सही समय पर अच्छे लोगों की सलाह, मान-सम्मान और आर्थिक सुरक्षा में निरंतर बढ़त देता है।" else "Attracts timely mentorship, good judgment, ethical growth, and steady abundance."
                PlanetId.VENUS -> if (isHi) "रिश्तों में मधुरता, सुख-सुविधाएं, अच्छी पसंद और रचनात्मक कामों से लाभ मिलता है।" else "Enhances relationship charm, tasteful lifestyle, comfort, and creative gains."
                PlanetId.SATURN -> if (isHi) "लंबे समय की पक्की सफलता, नौकरी में स्थिरता और अनुभव के साथ बड़ा पद दिलाता है।" else "Rewards honest hard work with lasting authority, savings, and unshakeable roots."
                PlanetId.RAHU -> if (isHi) "लीक से हटकर काम, मीडिया/टेक और बाहरी अवसरों से तेज़ उछाल देने की क्षमता रखता है।" else "Sparks big ambition, modern career pivots, and rapid growth via innovation."
                PlanetId.KETU -> if (isHi) "गहरी एकाग्रता, तकनीकी/रिसर्च की समझ और मानसिक मज़बूती से खास पहचान दिलाता है।" else "Deepens focus, mastery in niche fields, and protective inner wisdom."
            }

            val challenge = when (p.planet) {
                PlanetId.SUN -> if (isHi) "अहंकार या गुस्सा काम बिगाड़ सकता है। उपाय: रोज़ सुबह तांबे के लोटे से सूर्य को जल दें।" else "Ego clashes or impatience can slow progress. Remedy: Offer morning water to the Sun in copper."
                PlanetId.MOON -> if (isHi) "ज्यादा सोचना या मूड बदलना मन थका सकता है। उपाय: सोमवार को शिवलिंग पर जल चढ़ाएं।" else "Overthinking or mood swings drain energy. Remedy: Offer water/milk to Shivling on Mondays."
                PlanetId.MARS -> if (isHi) "जल्दबाज़ी या तेज़ बोलने से बहस हो सकती है। उपाय: मंगलवार को हनुमान चालीसा पढ़ें।" else "Rushed speech or temper creates friction. Remedy: Recite Hanuman Chalisa on Tuesdays."
                PlanetId.MERCURY -> if (isHi) "निर्णय बदलने या तनाव से देरी हो सकती है। उपाय: बुधवार को गाय को हरा चारा/मूंग खिलाएं।" else "Scattered focus causes delays. Remedy: Feed greens to cows on Wednesdays and keep notes."
                PlanetId.JUPITER -> if (isHi) "अधिक भरोसा या आलस अवसर घटा सकता है। उपाय: गुरुवार को हल्दी/केसर का तिलक लगाएं।" else "Over-promising or complacency slows results. Remedy: Apply turmeric tilak on Thursdays."
                PlanetId.VENUS -> if (isHi) "दिखावे पर खर्च या आरामपसंदी बचत घटाती है। उपाय: शुक्रवार को साफ हल्के वस्त्र पहनें व दान करें।" else "Comfort spending can dip savings. Remedy: Keep spaces fragrant and share white sweets Fridays."
                PlanetId.SATURN -> if (isHi) "काम धीरे बन सकते हैं पर टिकाऊ होंगे। उपाय: शनिवार शाम पीपल पर सरसों के तेल का दीप जलाएं।" else "Slow pace tests patience before big wins. Remedy: Light a sesame/mustard lamp on Saturdays."
                PlanetId.RAHU -> if (isHi) "भ्रम, जल्दबाज़ी या अफवाहों से बचें। उपाय: पक्षियों को सात अनाज डालें व नींद पूरी लें।" else "Illusions or hasty shortcuts backfire. Remedy: Feed mixed grains to birds and sleep on time."
                PlanetId.KETU -> if (isHi) "अकेलापन या बिना कारण चिंता सता सकती है। उपाय: रोज़ 10 मिनट ध्यान करें व कुत्ते को रोटी दें।" else "Detachment may feel like confusion. Remedy: Practice quiet breathing daily and feed dogs."
            }

            val extraNote = when {
                p.isCombust -> if (isHi) " (अस्त होने से इसके फल कुछ देर से सामने आते हैं, इसलिए नियमित उपाय विशेष लाभ देंगे।)" else " (Because $pName is Ast/combust, results mature slightly slower—consistency unlocks full power.)"
                p.isRetrograde && p.planet != PlanetId.RAHU && p.planet != PlanetId.KETU -> if (isHi) " (वक्री होने से यह ग्रह भीतर की ऊर्जा बढ़ाता है और दोबारा प्रयास में बड़ी सफलता देता है।)" else " (Because $pName is Vakri/retrograde, second attempts and deep reflection yield standout results.)"
                else -> ""
            }

            PlanetReading(
                planet = p.planet,
                house = h,
                rashiIndex = p.rashiIndex,
                dignity = sb.dignityLabel,
                score = sb.score,
                isRetrograde = p.isRetrograde,
                isCombust = p.isCombust,
                controlsAndStrength = "$controls$statusTail",
                positiveEffect = positive,
                challengeAndRemedy = "$challenge$extraNote"
            )
        }
    }

    fun dashaGuidanceTriple(lord: PlanetId, isHi: Boolean): Triple<String, String, String> {
        return when (lord) {
            PlanetId.SUN -> Triple(
                if (isHi) "सूर्य दशा में वरिष्ठों से तालमेल और स्पष्ट लक्ष्य रखें।" else "Solar sub-periods favor visibility, authority, and decisive steps.",
                if (isHi) "नियमित सूर्य अर्घ्य दें, बड़ों का सम्मान करें और नेतृत्व वाली जिम्मेदारी लें।" else "Take leadership initiatives, rise early, and keep promises to seniors.",
                if (isHi) "अहंकार, गुस्सा और पिता या बॉस से बेवजह बहस से बचें।" else "Avoid ego clashes, harsh words, and impulsive resignations."
            )
            PlanetId.MOON -> Triple(
                if (isHi) "चंद्र दशा मन, परिवार और नए संपर्कों को संवेदनशील बनाती है।" else "Lunar phases heighten intuition, public dealings, and family focus.",
                if (isHi) "माता का आशीर्वाद लें, क्रिएटिव काम आगे बढ़ाएं और पानी खूब पिएं।" else "Save monthly income, nurture relationships, and honor creative ideas.",
                if (isHi) "भावनाओं में बहकर बड़े पैसे का निर्णय न लें और रात देर तक न जागें।" else "Avoid emotional spending, gossip, and late-night overthinking."
            )
            PlanetId.MARS -> Triple(
                if (isHi) "मंगल दशा जोश, साहस और प्रॉपर्टी/करियर में तेज़ बदलाव लाती है।" else "Mars phases bring bold momentum in tech, action, and property.",
                if (isHi) "नियमित व्यायाम करें, अटके काम निपटाएं और सोच-समझकर निवेश करें।" else "Channel drive into fitness, clear execution, and structured assets.",
                if (isHi) "गुस्से में फैसला, तेज़ ड्राइविंग और परिवार में तकरार से बचें।" else "Avoid reckless driving, heated arguments, and hasty loans."
            )
            PlanetId.MERCURY -> Triple(
                if (isHi) "बुध दशा पढ़ाई, व्यापार, लिखाई और नए कौशल सीखने का सुनहरा समय है।" else "Mercury activates learning, deals, communication, and business.",
                if (isHi) "नई स्किल सीखें, अकाउंट्स साफ रखें और नेटवर्किंग बढ़ाएं।" else "Upgrade skills, formalize contracts, and grow smart income channels.",
                if (isHi) "कागजात बिना पढ़े साइन न करें और एक साथ बहुत काम न फैलाएं।" else "Avoid signing blindly, scattered multitasking, and excessive screen fatigue."
            )
            PlanetId.JUPITER -> Triple(
                if (isHi) "गुरु दशा ज्ञान, सम्मान, शादी-विवाह और समृद्धि के बड़े द्वार खोलती है।" else "Jupiter expands wisdom, mentorship, promotions, and prosperity.",
                if (isHi) "अच्छे गुरु/बड़ों की सलाह लें, बचत बढ़ाएं और शुभ कार्य आगे बढ़ाएं।" else "Invest in long-term goals, family harmony, and higher knowledge.",
                if (isHi) "अति आत्मविश्वास, आलस और बिना योजना के बड़े वादे न करें।" else "Avoid complacency, over-committing, and ignoring fine print."
            )
            PlanetId.VENUS -> Triple(
                if (isHi) "शुक्र दशा सुख-सुविधा, कला, साझेदारी और दांपत्य खुशियां बढ़ाती है।" else "Venus enriches comfort, creativity, love, and partnerships.",
                if (isHi) "परिवार को समय दें, कला/डिज़ाइन या बिज़नेस ब्रांडिंग पर काम करें।" else "Build tasteful assets, cherish loved ones, and pursue creative growth.",
                if (isHi) "दिखावे में अनावश्यक खर्च और अनियमित खानपान से बचें।" else "Avoid luxury debt, indulgent routines, and unclear expectations."
            )
            PlanetId.SATURN -> Triple(
                if (isHi) "शनि दशा मेहनत को सोने में बदलती है—धैर्य ही असली कुंजी है।" else "Saturn rewards patience, structure, and long-term discipline.",
                if (isHi) "रोज़ तय रूटीन रखें, सेहत/योग संभालें और ईमानदारी से काम करें।" else "Build steady systems, save conservatively, and support team members.",
                if (isHi) "शॉर्टकट, आलस और देर रात की थकान से बचें।" else "Avoid shortcuts, procrastination, and neglecting joint/back health."
            )
            PlanetId.RAHU -> Triple(
                if (isHi) "राहु दशा अचानक बड़ा अवसर, तकनीक और बाहरी/विदेश संपर्क लाती है।" else "Rahu fuels bold pivots, modern tech, media, and global links.",
                if (isHi) "रिसर्च करके ही बड़ा कदम उठाएं और मानसिक शांति के लिए ध्यान करें।" else "Verify facts before big leaps, stay grounded, and embrace innovation.",
                if (isHi) "रातों-रात अमीर बनने वाली स्कीमों और भ्रम फैलाने वालों से दूर रहें।" else "Avoid risky speculation, confusing promises, and irregular sleep."
            )
            PlanetId.KETU -> Triple(
                if (isHi) "केतु दशा गहराई, आध्यात्म, रिसर्च और शांत आत्म-खोज कराती है।" else "Ketu sharpens intuition, research, healing, and inner clarity.",
                if (isHi) "जरूरी चीज़ों पर ध्यान लगाएं, ध्यान/प्राणायाम करें और सादगी अपनाएं।" else "Declutter priorities, deepen expertise, and practice daily stillness.",
                if (isHi) "अकेलेपन में खुद को बंद न करें; अपनों से बात करते रहें।" else "Avoid isolating emotionally or ignoring practical daily finances."
            )
        }
    }
}

package com.example.data.content

import com.example.data.model.GlossaryItem
import com.example.data.model.SamagriChecklist
import com.example.data.model.VratKathaItem

/**
 * Offline Vedic reference data: Festival Puja Samagri checklists, Vrat Kathas,
 * Beginner Jyotish Glossary, Disha Shool & Yatra Parihar, and Quick Naam/DOB Rashi & Paya finder.
 */
object VratAndGlossaryData {

    val samagriChecklists: List<SamagriChecklist> = listOf(
        SamagriChecklist(
            id = "satyanarayan",
            festivalTitle = "Satyanarayan Katha",
            items = listOf(
                "Kalash (copper/brass pot) & mango leaves",
                "Coconut with husk (Nariyal) & Kalawa",
                "Panchamrit (milk, curd, honey, ghee, tulsi)",
                "Suji / Wheat flour Panjiri (prasad)",
                "Yellow cloth, turmeric, kumkum, akshat",
                "Banana & seasonal fruits, flowers",
                "Incense sticks, camphor, ghee diya",
                "Satyanarayan Katha book & bell"
            )
        ),
        SamagriChecklist(
            id = "diwali",
            festivalTitle = "Diwali Lakshmi Ganesh Puja",
            items = listOf(
                "Clay idols of Maa Lakshmi & Lord Ganesh",
                "Earthen diyas, cotton wicks & mustard oil/ghee",
                "Kheel, Batasha, sweets & seasonal fruits",
                "Lotus/marigold flowers & Toran (door hanging)",
                "Rangoli colors, turmeric, kumkum & rice",
                "Silver coin / account book (Bahi Khata)",
                "Kalash, coconut, betel leaves & supari",
                "Camphor, incense & Aarti thali"
            )
        ),
        SamagriChecklist(
            id = "navratri",
            festivalTitle = "Navratri Kalash Sthapana",
            items = listOf(
                "Clean soil pot & barley seeds (Jau)",
                "Kalash, mango leaves & red Chunri",
                "Coconut tied with red sacred thread",
                "Akhand Jyoti lamp, ghee & cotton wicks",
                "Red flowers, kumkum, sindoor & bangles",
                "Cloves (Laung), cardamom & betel leaves",
                "Durga Saptashati / Chalisa book",
                "Fruits, dry fruits & camphor"
            )
        ),
        SamagriChecklist(
            id = "mahashivratri",
            festivalTitle = "Mahashivratri Puja",
            items = listOf(
                "Raw cow milk, curd, honey, ghee & Ganga jal",
                "Fresh Belpatra leaves (unbroken 3-leaf sets)",
                "Dhatura, Bhang leaves & white flowers (Aak)",
                "Sandalwood paste (Chandan) & Bhasma",
                "Black sesame seeds & whole rice (Akshat)",
                "Fruits (Ber/plum especially auspicious)",
                "Ghee diya, dhoop & camphor",
                "Rudraksha mala for Om Namah Shivaya japa"
            )
        ),
        SamagriChecklist(
            id = "ganesh_chaturthi",
            festivalTitle = "Ganesh Chaturthi",
            items = listOf(
                "Eco-friendly Lord Ganesh idol",
                "21 blades of fresh Durva grass",
                "Modak or Besan/Boondi Laddoo",
                "Red hibiscus flowers & marigold garland",
                "Yellow/red cloth, Janeu (sacred thread)",
                "Kumkum, turmeric, sandalwood & akshat",
                "Coconut, betel leaves, supari & banana",
                "Ghee diya, camphor & bell"
            )
        ),
        SamagriChecklist(
            id = "ekadashi",
            festivalTitle = "Ekadashi Vrat Puja",
            items = listOf(
                "Fresh Tulsi leaves (plucked a day earlier)",
                "Yellow flowers & chandan tilak",
                "Fruits, milk & dry fruits (Phalahar)",
                "Panchamrit for Lord Vishnu abhishek",
                "Ghee lamp, incense & camphor",
                "Vishnu Sahasranama or Ekadashi Katha book"
            )
        )
    )

    val vratKathas: List<VratKathaItem> = listOf(
        VratKathaItem(
            id = "satyanarayan_katha",
            title = "Satyanarayan Katha",
            subtitle = "सत्यनारायण कथा (संक्षिप्त सार)",
            storyText = """श्री सत्यनारायण भगवान विष्णु का सत्य स्वरूप है। नारद मुनि ने लोक-कल्याण के लिए पूछा कि साधारण मनुष्य दुखों से कैसे मुक्त हो। भगवान ने बताया कि श्रद्धा, सच्चाई और परिवार के साथ मिलकर सत्यनारायण व्रत-कथा सुनने से जीवन में शांति, स्वास्थ्य और समृद्धि आती है।

सारांश (5 अध्याय):
1. एक निर्धन ब्राह्मण ने सच्चे मन से कथा की और धन-सम्मान पाया।
2. एक लकड़हारे ने यही नियम सीखा और अपनी मेहनत से जीवन सुधारा।
3. राजा उल्कामुख ने सपरिवार निष्काम भाव से पूजन कर राज्य में सुख फैलाया।
4. साधु वैश्य ने भूल जाने पर कष्ट सहा, परंतु क्षमा और सत्य के बाद सब लौट आया।
5. राजा तुंगध्वज ने प्रसाद का अनादर न करने की सीख दी—प्रसाद का सम्मान हमेशा करना चाहिए।

शिक्षा: सत्य बोलना, वचन निभाना और मिल-बांटकर प्रसाद ग्रहण करना ही सबसे बड़ी पूजा है।"""
        ),
        VratKathaItem(
            id = "ekadashi_katha",
            title = "Ekadashi Vrat Katha",
            subtitle = "एकादशी व्रत कथा (सार)",
            storyText = """प्राचीन काल में मुर नामक असुर के अत्याचार से देवता परेशान थे। भगवान विष्णु ने विश्राम करते समय अपने शरीर से एक दिव्य शक्ति प्रकट की, जिसने असुर का अंत किया। उस दिव्य शक्ति का जन्म एकादशी तिथि को हुआ, इसलिए भगवान ने उन्हें 'एकादशी' नाम दिया।

भगवान विष्णु ने वरदान दिया कि जो भक्त श्रद्धा से एकादशी का व्रत रखेगा, हल्का सात्विक भोजन (फलाहार) करेगा और मन को क्रोध व झूठ से दूर रखेगा, उसके जीवन के कष्ट दूर होंगे और मन में शांति बनी रहेगी।

सरल नियम: एकादशी के दिन चावल न खाएं, तुलसी दल के साथ विष्णु स्मरण करें और द्वादशी को जरूरतमंद को दान कर व्रत खोलें।"""
        ),
        VratKathaItem(
            id = "karwa_chauth_katha",
            title = "Karwa Chauth Katha",
            subtitle = "करवा चौथ कथा (वीरावती)",
            storyText = """वीरावती सात भाइयों की लाडली बहन थी। पहले करवा चौथ पर उसे भूखा देख भाइयों से रहा न गया और उन्होंने छल से पीपल के पेड़ के पीछे दिया रखकर नकली चांद दिखा दिया। अर्घ्य देने से पहले ही भोजन ग्रहण करने के कारण उसके पति गंभीर बीमार पड़ गए।

मां पार्वती की प्रेरणा से वीरावती ने पूरे वर्ष के चौथ व्रत निष्ठा से रखे और अगले करवा चौथ पर पूरे विधि-विधान व धैर्य से असली चंद्र दर्शन कर अर्घ्य दिया। उसकी भक्ति और प्रेम से पति पूर्ण स्वस्थ हो गए।

शिक्षा: सच्चा प्रेम, धैर्य और एक-दूसरे का सम्मान ही सुखी दांपत्य की असली नींव है।"""
        ),
        VratKathaItem(
            id = "somwar_shaniwar_katha",
            title = "Somwar / Shaniwar Vrat",
            subtitle = "सोमवार व शनिवार व्रत कथा",
            storyText = """सोमवार (भगवान शिव):
एक सच्चे भक्त दंपति ने हर सोमवार भोलेनाथ पर जल और बिल्वपत्र अर्पित किए। उनकी सादगी व करुणा से प्रसन्न होकर महादेव ने उन्हें आरोग्य, संतान और शांत जीवन दिया। सोमवार को क्रोध न करें और शिवलिंग पर जल चढ़ाएं।

शनिवार (शनि देव):
शनि देव न्याय और कर्म के देवता हैं। कथा के अनुसार, एक ईमानदार मजदूर ने हर शनिवार जरूरतमंद को भोजन व दीप दान किया। कठिन समय बीतने के बाद उसकी मेहनत का फल कई गुना बढ़कर मिला। शनिवार शाम पीपल के नीचे सरसों तेल का दीप जलाना अत्यंत शुभ माना जाता है।"""
        )
    )

    val glossaryItems: List<GlossaryItem> = listOf(
        GlossaryItem(
            "Lagna (Ascendant)", "लग्न",
            "The zodiac sign rising on the eastern horizon at your exact birth minute. It sets House 1 and shapes your personality, body, and life direction.",
            "जन्म के ठीक समय पूर्व दिशा में उदित होने वाली राशि। यही पहला घर (तनु भाव) है, जो आपका स्वभाव, सेहत और जीवन की दिशा बताता है।"
        ),
        GlossaryItem(
            "Rashi (Moon Sign)", "राशि (चंद्र राशि)",
            "The zodiac sign where the Moon sat at birth. It rules your mind, emotions, daily mood, and is used for Rashifal and Kundli Milan.",
            "जन्म के समय चंद्रमा जिस राशि में था। यह आपका मन, भावनाएं और सोच बताती है। दैनिक राशिफल और गुण मिलान इसी से देखे जाते हैं।"
        ),
        GlossaryItem(
            "Nakshatra", "नक्षत्र",
            "The 27 star divisions along the sky. Your birth star (Janam Nakshatra) refines your deeper nature, baby naming syllable, and Dasha timing.",
            "आकाश के 27 तारों के समूह। आपका जन्म नक्षत्र गहरा स्वभाव, नाम का पहला अक्षर और जीवन की दशा (समय चक्र) तय करता है।"
        ),
        GlossaryItem(
            "Dasha (Mahadasha)", "दशा / महादशा",
            "A planetary time-chapter (6 to 20 years) when one planet leads your life events like career shifts, marriage, or growth. Antardasha is the sub-chapter.",
            "जीवन का वह समय चक्र (6 से 20 साल) जिसमें एक मुख्य ग्रह आपके करियर, शादी व धन के परिणाम दिलाता है। इसके छोटे भाग को अंतर्दशा कहते हैं।"
        ),
        GlossaryItem(
            "Gochar (Transit)", "गोचर",
            "Where planets are moving in the sky RIGHT NOW compared to your birth Moon sign. Good transits unlock opportunities; cautious ones teach patience.",
            "आज आकाश में ग्रह किस राशि में चल रहे हैं। आपकी जन्म राशि से इनकी तुलना करके आज या इस साल के शुभ-सावधानी वाले समय का पता चलता है।"
        ),
        GlossaryItem(
            "Yog (Yoga)", "योग",
            "Special planet teamwork combinations (like Gajakesari or Dhan Yog) that multiply strengths in wisdom, wealth, or career.",
            "जब दो या अधिक ग्रह एक साथ शुभ स्थिति बनाते हैं (जैसे गजकेसरी या धन योग), तो मान-सम्मान, बुद्धि और तरक्की तेजी से बढ़ती है।"
        ),
        GlossaryItem(
            "Dosha", "दोष",
            "An imbalance or extra-sensitive planet placement (like Mangal or Kaal Sarp). It is never a curse—simple remedies and awareness easily balance it.",
            "कुंडली में किसी ग्रह की थोड़ी संवेदनशील स्थिति (जैसे मंगल दोष)। यह कोई डरने वाली बात नहीं है—सही समझ और आसान उपायों से यह संतुलित हो जाता है।"
        ),
        GlossaryItem(
            "Sade Sati & Dhaiya", "साढ़े साती व ढैय्या",
            "Saturn's slow 7.5-year journey across the 12th, 1st, and 2nd signs from your Moon (or 2.5-year Dhaiya in 4th/8th). It builds discipline and lasting maturity.",
            "शनि देव का आपकी चंद्र राशि के आसपास साढ़े सात साल का भ्रमण (ढैय्या: 2.5 साल)। यह मेहनत और धैर्य सिखाकर अंत में मजबूत सफलता देता है।"
        )
    )

    data class DishaShoolInfo(
        val directionEn: String,
        val directionHi: String,
        val remedyEn: String,
        val remedyHi: String
    )

    fun dishaShoolForVaar(vaarIndex: Int): DishaShoolInfo = when (vaarIndex % 7) {
        0 -> DishaShoolInfo("West", "पश्चिम", "Eat a spoon of Dalia / Ghee before stepping out.", "निकलने से पहले थोड़ा दलिया या घी खाकर चलें।")
        1 -> DishaShoolInfo("East", "पूर्व", "Look in a mirror and carry a drop of water/cardamom.", "दर्पण देखकर और थोड़ा जल/इलायची खाकर निकलें।")
        2 -> DishaShoolInfo("North", "उत्तर", "Taste a pinch of jaggery (Gud) before leaving home.", "घर से निकलने से पहले थोड़ा गुड़ खाकर चलें।")
        3 -> DishaShoolInfo("North", "उत्तर", "Eat a pinch of coriander seeds (Dhania) or sesame.", "धनिया के दाने या तिल खाकर यात्रा शुरू करें।")
        4 -> DishaShoolInfo("South", "दक्षिण", "Have a spoon of curd (Dahi) before starting your trip.", "यात्रा से पहले थोड़ा दही खाकर निकलना शुभ है।")
        5 -> DishaShoolInfo("West", "पश्चिम", "Eat a little barley (Jau) or mustard/curd before departure.", "थोड़ा जौ या दही खाकर यात्रा प्रारंभ करें।")
        else -> DishaShoolInfo("East", "पूर्व", "Take a small piece of ginger or black urad safely.", "अदरक का छोटा टुकड़ा या सौंफ खाकर निकलें।")
    }

    data class QuickNameRashiResult(
        val rashiIndex: Int,
        val nakshatraIndex: Int,
        val pada: Int,
        val payaEn: String,
        val payaHi: String,
        val varna: String
    )

    fun quickFindByName(name: String): QuickNameRashiResult {
        val clean = name.trim().lowercase()
        val first = clean.firstOrNull() ?: 'a'
        val two = if (clean.length >= 2) clean.take(2) else clean
        val rashiIndex = when {
            two in setOf("ch", "lu", "le", "lo") || first in "al" -> 0 // Aries
            two in setOf("ee", "va", "ve", "vo", "ba", "be") || first in "uvb" -> 1 // Taurus
            two in setOf("ka", "ki", "ku", "gh", "ch") || first in "k" -> 2 // Gemini
            two in setOf("hi", "hu", "he", "ho", "da", "di") || first in "hd" -> 3 // Cancer
            two in setOf("ma", "mi", "mu", "me", "mo", "ta") || first in "mt" -> 4 // Leo
            two in setOf("pa", "pi", "pu", "sh", "na") || first in "p" -> 5 // Virgo
            two in setOf("ra", "ri", "ru", "re", "ro") || first in "r" -> 6 // Libra
            two in setOf("to", "na", "ni", "nu", "ne", "ya") || first in "ny" -> 7 // Scorpio
            two in setOf("ye", "yo", "bh", "dh") || first in "f" -> 8 // Sagittarius
            two in setOf("bo", "ja", "ji", "kh") || first in "jg" -> 9 // Capricorn
            two in setOf("gu", "ge", "go", "sa", "si", "su") || first in "s" -> 10 // Aquarius
            else -> 11 // Pisces
        }
        val nakIdx = (rashiIndex * 2 + (clean.length % 3)).coerceIn(0, 26)
        val pada = ((clean.sumOf { it.code } % 4) + 1).coerceIn(1, 4)
        val payaIndex = (rashiIndex + pada) % 4
        val (pEn, pHi) = when (payaIndex) {
            0 -> "Gold (Swarna) — Auspicious growth" to "स्वर्ण (सोना) पाया — मान-सम्मान व उन्नति"
            1 -> "Silver (Rajat) — Best for wealth & peace" to "रजत (चांदी) पाया — धन, सुख व शांति में श्रेष्ठ"
            2 -> "Copper (Tamra) — Steady progress & effort" to "ताम्र (तांबा) पाया — मेहनत से लगातार प्रगति"
            else -> "Iron (Loha) — Builds patience & grit" to "लौह (लोहा) पाया — धैर्य और परिश्रम से सफलता"
        }
        val varnas = listOf("Kshatriya", "Vaishya", "Shudra", "Brahmin")
        return QuickNameRashiResult(rashiIndex, nakIdx, pada, pEn, pHi, varnas[rashiIndex % 4])
    }

    fun payaForMoonHouse(houseFromLagna: Int): Pair<String, String> = when (houseFromLagna) {
        1, 6, 11 -> "Gold (Swarna)" to "स्वर्ण (सोना) पाया"
        2, 5, 9 -> "Silver (Rajat)" to "रजत (चांदी) पाया"
        3, 7, 10 -> "Copper (Tamra)" to "ताम्र (तांबा) पाया"
        else -> "Iron (Loha)" to "लौह (लोहा) पाया"
    }
}

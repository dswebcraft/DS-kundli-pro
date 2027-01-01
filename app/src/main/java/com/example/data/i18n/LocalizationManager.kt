package com.example.data.i18n

import com.example.data.model.AppLanguage
import com.example.data.model.PlanetId

object LocalizationManager {

    private val uiEn = mapOf(
        "nav_home" to "Panchang",
        "nav_kundli" to "Kundli",
        "nav_milan" to "Milan",
        "nav_saved" to "Saved",
        "nav_pro" to "Pro",
        "home_greeting" to "Today's Panchang",
        "panchang_title" to "Daily Panchang",
        "tithi" to "Tithi",
        "vaar" to "Vaar",
        "nakshatra" to "Nakshatra",
        "yoga" to "Yoga",
        "karana" to "Karana",
        "sunrise" to "Sunrise",
        "sunset" to "Sunset",
        "rahu_kaal" to "Rahu Kaal",
        "yamaganda" to "Yamaganda",
        "abhijit" to "Abhijit Muhurat",
        "choghadiya_day" to "Day Choghadiya",
        "choghadiya_night" to "Night Choghadiya",
        "rashifal_title" to "Daily Rashifal",
        "lucky_no" to "Lucky No.",
        "lucky_color" to "Color",
        "kundli_title" to "Janam Kundli",
        "full_name" to "Full Name",
        "gender" to "Gender",
        "male" to "Male",
        "female" to "Female",
        "other" to "Other",
        "dob" to "Date of Birth",
        "tob" to "Time of Birth",
        "pob" to "Place of Birth",
        "ayanamsha" to "Ayanamsha",
        "generate_kundli" to "Generate Kundli",
        "save_profile" to "Save Profile",
        "export_pdf" to "Export PDF",
        "tab_charts" to "Charts",
        "tab_planets" to "Planets",
        "tab_dasha" to "Dasha",
        "tab_gochar" to "Gochar",
        "north_indian" to "North Indian",
        "south_indian" to "South Indian",
        "d1_lagna" to "Lagna (D1)",
        "moon_chart" to "Moon",
        "d9_navamsha" to "Navamsha (D9)",
        "planet" to "Planet",
        "rashi" to "Sign",
        "degree" to "Degree",
        "house" to "House",
        "pada" to "Pada",
        "mahadasha" to "Vimshottari Mahadasha",
        "antardasha" to "Antardasha",
        "current" to "Current",
        "milan_title" to "Kundli Milan",
        "boy_details" to "Boy's Birth Details",
        "girl_details" to "Girl's Birth Details",
        "match_btn" to "Calculate Gun Milan",
        "ashtakoot_score" to "Ashtakoot Score",
        "mangal_dosha" to "Mangal Dosha Check",
        "manglik" to "Manglik",
        "non_manglik" to "Non-Manglik",
        "cancelled" to "Balanced / Cancelled",
        "saved_title" to "Saved Kundlis",
        "saved_empty" to "No saved profiles yet",
        "saved_empty_hint" to "Generate a Janam Kundli and tap Save Profile to keep family charts offline.",
        "sync_cloud" to "Sync to Supabase",
        "pro_title" to "DS Kundli Pro",
        "upgrade_title" to "Unlock Full Vedic Insights",
        "start_trial" to "Start 3-Day Free Trial",
        "restore_purchase" to "Restore Purchase / Recovery",
        "whatsapp_activate" to "Send Screenshot on WhatsApp",
        "copy_upi" to "Copy UPI ID",
        "settings_title" to "Settings & Preferences",
        "language" to "Language",
        "theme" to "Theme",
        "theme_saffron" to "Saffron Gold",
        "theme_modern" to "Modern Light",
        "theme_dark" to "Midnight Dark",
        "about_title" to "About DS WebCraft",
        "support_email_label" to "Official Support",
        "admin_mode" to "Admin Mode",
        "pro_locked_title" to "Pro Feature",
        "pro_locked_desc" to "Start a 3-day free trial or upgrade to DS Kundli Pro to unlock Navamsha D9, full Vimshottari Dasha, Kundli Milan, and PDF Report Export."
    )

    private val uiHi = mapOf(
        "nav_home" to "पंचांग",
        "nav_kundli" to "कुंडली",
        "nav_milan" to "मिलान",
        "nav_saved" to "सहेजे",
        "nav_pro" to "प्रो",
        "home_greeting" to "आज का पंचांग",
        "panchang_title" to "दैनिक पंचांग",
        "tithi" to "तिथि",
        "vaar" to "वार",
        "nakshatra" to "नक्षत्र",
        "yoga" to "योग",
        "karana" to "करण",
        "sunrise" to "सूर्योदय",
        "sunset" to "सूर्यास्त",
        "rahu_kaal" to "राहुकाल",
        "yamaganda" to "यमगंड",
        "abhijit" to "अभिजीत मुहूर्त",
        "choghadiya_day" to "दिन का चौघड़िया",
        "choghadiya_night" to "रात का चौघड़िया",
        "rashifal_title" to "आज का राशिफल",
        "lucky_no" to "शुभ अंक",
        "lucky_color" to "शुभ रंग",
        "kundli_title" to "जन्म कुंडली",
        "full_name" to "पूरा नाम",
        "gender" to "लिंग",
        "male" to "पुरुष",
        "female" to "महिला",
        "other" to "अन्य",
        "dob" to "जन्म तिथि",
        "tob" to "जन्म समय",
        "pob" to "जन्म स्थान",
        "ayanamsha" to "अयनांश",
        "generate_kundli" to "कुंडली बनाएं",
        "save_profile" to "प्रोफ़ाइल सहेजें",
        "export_pdf" to "PDF डाउनलोड",
        "tab_charts" to "चार्ट",
        "tab_planets" to "ग्रह",
        "tab_dasha" to "दशा",
        "tab_gochar" to "गोचर",
        "north_indian" to "उत्तर भारतीय",
        "south_indian" to "दक्षिण भारतीय",
        "d1_lagna" to "लग्न (D1)",
        "moon_chart" to "चंद्र कुंडली",
        "d9_navamsha" to "नवांश (D9)",
        "planet" to "ग्रह",
        "rashi" to "राशि",
        "degree" to "अंश",
        "house" to "भाव",
        "pada" to "पद",
        "mahadasha" to "विंशोत्तरी महादशा",
        "antardasha" to "अंतर्दशा",
        "current" to "वर्तमान",
        "milan_title" to "कुंडली मिलान",
        "boy_details" to "वर का जन्म विवरण",
        "girl_details" to "वधू का जन्म विवरण",
        "match_btn" to "गुण मिलान करें",
        "ashtakoot_score" to "अष्टकूट गुण",
        "mangal_dosha" to "मंगल दोष जांच",
        "manglik" to "मांगलिक",
        "non_manglik" to "अमांगलिक",
        "cancelled" to "संतुलित / निरस्त",
        "saved_title" to "सहेजी गई कुंडलियां",
        "saved_empty" to "अभी कोई प्रोफ़ाइल सहेजी नहीं गई",
        "saved_empty_hint" to "कुंडली बनाकर 'प्रोफ़ाइल सहेजें' पर टैप करें।",
        "sync_cloud" to "Supabase सिंक",
        "pro_title" to "DS Kundli Pro",
        "upgrade_title" to "सभी वैदिक फीचर्स अनलॉक करें",
        "start_trial" to "3-दिन का निःशुल्क ट्रायल",
        "restore_purchase" to "खरीदारी पुनर्स्थापित करें",
        "whatsapp_activate" to "WhatsApp पर स्क्रीनशॉट भेजें",
        "copy_upi" to "UPI ID कॉपी करें",
        "settings_title" to "सेटिंग्स और विकल्प",
        "language" to "भाषा",
        "theme" to "थीम",
        "theme_saffron" to "केसरिया स्वर्ण",
        "theme_modern" to "मॉडर्न लाइट",
        "theme_dark" to "मिडनाइट डार्क",
        "about_title" to "DS WebCraft के बारे में",
        "support_email_label" to "सहायता ईमेल",
        "admin_mode" to "एडमिन मोड",
        "pro_locked_title" to "प्रो फीचर",
        "pro_locked_desc" to "नवांश D9, पूर्ण विंशोत्तरी दशा, कुंडली मिलान और PDF रिपोर्ट के लिए 3-दिन का ट्रायल शुरू करें या Pro लें।"
    )

    private val uiOverrides: Map<AppLanguage, Map<String, String>> = mapOf(
        AppLanguage.MR to mapOf(
            "nav_home" to "पंचांग", "nav_kundli" to "कुंडली", "nav_milan" to "मिलान", "nav_saved" to "जतन", "nav_pro" to "प्रो",
            "panchang_title" to "दैनिक पंचांग", "kundli_title" to "जन्म कुंडली", "milan_title" to "कुंडली मिलान",
            "rashifal_title" to "आजचे राशीभविष्य", "generate_kundli" to "कुंडली तयार करा", "export_pdf" to "PDF रिपोर्ट",
            "language" to "भाषा", "theme" to "थीम", "tithi" to "तिथी", "nakshatra" to "नक्षत्र", "sunrise" to "सूर्योदय", "sunset" to "सूर्यास्त"
        ),
        AppLanguage.GU to mapOf(
            "nav_home" to "પંચાંગ", "nav_kundli" to "કુંડળી", "nav_milan" to "મિલાન", "nav_saved" to "સાચવેલ", "nav_pro" to "પ્રો",
            "panchang_title" to "દૈનિક પંચાંગ", "kundli_title" to "જન્મ કુંડળી", "milan_title" to "કુંડળી મિલાન",
            "rashifal_title" to "આજનું રાશિફળ", "generate_kundli" to "કુંડળી બનાવો", "export_pdf" to "PDF રિપોર્ટ",
            "language" to "ભાષા", "theme" to "થીમ", "tithi" to "તિથિ", "nakshatra" to "નક્ષત્ર", "sunrise" to "સૂર્યોદય", "sunset" to "સૂર્યાસ્ત"
        ),
        AppLanguage.BN to mapOf(
            "nav_home" to "পঞ্জিকা", "nav_kundli" to "কুষ্ঠি", "nav_milan" to "মিলন", "nav_saved" to "সংরক্ষিত", "nav_pro" to "প্রো",
            "panchang_title" to "দৈনিক পঞ্জিকা", "kundli_title" to "জন্ম কুষ্ঠি", "milan_title" to "যোটক বিচার",
            "rashifal_title" to "আজকের রাশিফল", "generate_kundli" to "কুষ্ঠি তৈরি করুন", "export_pdf" to "PDF রিপোর্ট",
            "language" to "ভাষা", "theme" to "থিম", "tithi" to "তিথি", "nakshatra" to "নক্ষত্র", "sunrise" to "সূর্যোদয়", "sunset" to "সূর্যাস্ত"
        ),
        AppLanguage.TA to mapOf(
            "nav_home" to "பஞ்சாங்கம்", "nav_kundli" to "ஜாதகம்", "nav_milan" to "பொருத்தம்", "nav_saved" to "சேமிப்பு", "nav_pro" to "ப்ரோ",
            "panchang_title" to "தினசரி பஞ்சாங்கம்", "kundli_title" to "ஜனன ஜாதகம்", "milan_title" to "திருமண பொருத்தம்",
            "rashifal_title" to "இன்றைய ராசிபலன்", "generate_kundli" to "ஜாதகம் உருவாக்கு", "export_pdf" to "PDF பதிவிறக்கம்",
            "language" to "மொழி", "theme" to "தீம்", "tithi" to "திதி", "nakshatra" to "நட்சத்திரம்", "sunrise" to "சூரிய உதயம்", "sunset" to "சூரிய அஸ்தமனம்"
        ),
        AppLanguage.TE to mapOf(
            "nav_home" to "పంచాంగం", "nav_kundli" to "జాతకం", "nav_milan" to "పొంతన", "nav_saved" to "సేవ్", "nav_pro" to "ప్రో",
            "panchang_title" to "దినసరి పంచాంగం", "kundli_title" to "జన్మ కుండలి", "milan_title" to "కుండలి మిలన్",
            "rashifal_title" to "నేటి రాశిఫలాలు", "generate_kundli" to "జాతకం రూపొందించండి", "export_pdf" to "PDF నివేదిక",
            "language" to "భాష", "theme" to "థీమ్", "tithi" to "తిథి", "nakshatra" to "నక్షత్రం", "sunrise" to "సూర్యోదయం", "sunset" to "సూర్యాస్తమయం"
        ),
        AppLanguage.KN to mapOf(
            "nav_home" to "ಪಂಚಾಂಗ", "nav_kundli" to "ಜಾತಕ", "nav_milan" to "ಹೊಂದಾಣಿಕೆ", "nav_saved" to "ಉಳಿಸಿದ", "nav_pro" to "ಪ್ರೊ",
            "panchang_title" to "ದೈನಂದಿನ ಪಂಚಾಂಗ", "kundli_title" to "ಜನ್ಮ ಕುಂಡಲಿ", "milan_title" to "ಕುಂಡಲಿ ಮಿಲನ",
            "rashifal_title" to "ಇಂದಿನ ರಾಶಿಭವಿಷ್ಯ", "generate_kundli" to "ಜಾತಕ ರಚಿಸಿ", "export_pdf" to "PDF ವರದಿ",
            "language" to "ಭಾಷೆ", "theme" to "ಥೀಮ್", "tithi" to "ತಿಥಿ", "nakshatra" to "ನಕ್ಷತ್ರ", "sunrise" to "ಸೂರ್ಯೋದಯ", "sunset" to "ಸೂರ್ಯಾಸ್ತ"
        ),
        AppLanguage.ML to mapOf(
            "nav_home" to "പഞ്ചാംഗം", "nav_kundli" to "ജാതകം", "nav_milan" to "പൊരുത്തം", "nav_saved" to "സൂക്ഷിച്ചത്", "nav_pro" to "പ്രോ",
            "panchang_title" to "പ്രതിദിന പഞ്ചാംഗം", "kundli_title" to "ജനന ജാതകം", "milan_title" to "ജാതക പൊരുത്തം",
            "rashifal_title" to "ഇന്നത്തെ രാശിഫലം", "generate_kundli" to "ജാതകം ഉണ്ടാക്കുക", "export_pdf" to "PDF റിപ്പോർട്ട്",
            "language" to "ഭാഷ", "theme" to "തീം", "tithi" to "തിഥി", "nakshatra" to "നക്ഷത്രം", "sunrise" to "സൂര്യോദയം", "sunset" to "സൂര്യാസ്തമയം"
        ),
        AppLanguage.PA to mapOf(
            "nav_home" to "ਪੰਚਾਂਗ", "nav_kundli" to "ਕੁੰਡਲੀ", "nav_milan" to "ਮਿਲਾਨ", "nav_saved" to "ਸੁਰੱਖਿਅਤ", "nav_pro" to "ਪ੍ਰੋ",
            "panchang_title" to "ਰੋਜ਼ਾਨਾ ਪੰਚਾਂਗ", "kundli_title" to "ਜਨਮ ਕੁੰਡਲੀ", "milan_title" to "ਕੁੰਡਲੀ ਮਿਲਾਨ",
            "rashifal_title" to "ਅੱਜ ਦਾ ਰਾਸ਼ੀਫਲ", "generate_kundli" to "ਕੁੰਡਲੀ ਬਣਾਓ", "export_pdf" to "PDF ਰਿਪੋਰਟ",
            "language" to "ਭਾਸ਼ਾ", "theme" to "ਥੀਮ", "tithi" to "ਤਿਥੀ", "nakshatra" to "ਨਕਸ਼ੱਤਰ", "sunrise" to "ਸੂਰਜ ਚੜ੍ਹਨ", "sunset" to "ਸੂਰਜ ਡੁੱਬਣ"
        )
    )

    fun t(lang: AppLanguage, key: String): String {
        if (lang == AppLanguage.HI) return uiHi[key] ?: uiEn[key] ?: key
        val override = uiOverrides[lang]?.get(key)
        return override ?: uiEn[key] ?: key
    }

    fun planetName(lang: AppLanguage, planet: PlanetId): String =
        AstroDictionaries.planets[lang]?.getOrNull(planet.index) ?: AstroDictionaries.planets[AppLanguage.EN]!![planet.index]

    fun planetShort(lang: AppLanguage, planet: PlanetId): String =
        AstroDictionaries.planetShort[lang]?.getOrNull(planet.index) ?: planet.symbol

    fun lagnaShort(lang: AppLanguage): String = AstroDictionaries.lagnaShort[lang] ?: "Asc"

    fun rashiName(lang: AppLanguage, index: Int): String {
        val safe = ((index % 12) + 12) % 12
        return AstroDictionaries.rashis[lang]?.getOrNull(safe) ?: AstroDictionaries.rashis[AppLanguage.EN]!![safe]
    }

    fun nakshatraName(lang: AppLanguage, index: Int): String {
        val safe = ((index % 27) + 27) % 27
        return when (lang) {
            AppLanguage.HI, AppLanguage.MR -> AstroDictionaries.nakshatrasHi[safe]
            AppLanguage.BN -> AstroDictionaries.nakshatrasBn[safe]
            AppLanguage.TA -> AstroDictionaries.nakshatrasTa[safe]
            AppLanguage.GU -> AstroDictionaries.nakshatrasGu[safe]
            AppLanguage.PA -> AstroDictionaries.nakshatrasPa[safe]
            else -> AstroDictionaries.nakshatrasEn[safe]
        }
    }

    fun vaarName(lang: AppLanguage, index: Int): String =
        AstroDictionaries.vaars[lang]?.getOrNull(index % 7) ?: AstroDictionaries.vaars[AppLanguage.EN]!![index % 7]

    fun tithiLabel(lang: AppLanguage, tithiNameIndex: Int, isShukla: Boolean): String {
        val paksha = when {
            lang == AppLanguage.HI || lang == AppLanguage.MR -> if (isShukla) "शुक्ल" else "कृष्ण"
            lang == AppLanguage.GU -> if (isShukla) "સુદ" else "વદ"
            lang == AppLanguage.BN -> if (isShukla) "শুক্ল" else "কৃষ্ণ"
            else -> if (isShukla) "Shukla" else "Krishna"
        }
        val name = if (lang == AppLanguage.HI || lang == AppLanguage.MR) {
            AstroDictionaries.tithisHi[tithiNameIndex.coerceIn(0, 14)]
        } else {
            AstroDictionaries.tithisEn[tithiNameIndex.coerceIn(0, 14)]
        }
        return "$paksha $name"
    }

    fun yogaName(index: Int): String = AstroDictionaries.yogasEn[index.coerceIn(0, 26)]
    fun karanaName(index: Int): String = AstroDictionaries.karanasEn[index.coerceIn(0, 10)]

    fun choghadiyaName(lang: AppLanguage, typeIndex: Int): String =
        AstroDictionaries.choghadiya[lang]?.getOrNull(typeIndex.coerceIn(0, 6))
            ?: AstroDictionaries.choghadiya[AppLanguage.EN]!![typeIndex.coerceIn(0, 6)]

    fun rashifalTip(lang: AppLanguage, index: Int): String {
        val safe = ((index % 12) + 12) % 12
        return if (lang == AppLanguage.HI || lang == AppLanguage.MR) {
            AstroDictionaries.rashifalTipsHi[safe]
        } else {
            AstroDictionaries.rashifalTipsEn[safe]
        }
    }

    fun kootaName(lang: AppLanguage, key: String): String {
        if (lang == AppLanguage.HI || lang == AppLanguage.MR) {
            return when (key) {
                "varna" -> "वर्ण"
                "vashya" -> "वश्य"
                "tara" -> "तारा"
                "yoni" -> "योनि"
                "maitri" -> "ग्रह मैत्री"
                "gana" -> "गण"
                "bhakoot" -> "भकूट"
                "nadi" -> "नाड़ी"
                else -> key
            }
        }
        return when (key) {
            "varna" -> "Varna"
            "vashya" -> "Vashya"
            "tara" -> "Tara"
            "yoni" -> "Yoni"
            "maitri" -> "Graha Maitri"
            "gana" -> "Gana"
            "bhakoot" -> "Bhakoot"
            "nadi" -> "Nadi"
            else -> key
        }
    }

    fun verdictLabel(lang: AppLanguage, key: String): String {
        if (lang == AppLanguage.HI || lang == AppLanguage.MR) {
            return when (key) {
                "excellent" -> "उत्तम मिलान"
                "very_good" -> "बहुत अच्छा मिलान"
                "compatible" -> "अनुकूल मिलान"
                else -> "उपाय आवश्यक"
            }
        }
        return when (key) {
            "excellent" -> "Excellent Match"
            "very_good" -> "Very Good Match"
            "compatible" -> "Compatible Match"
            else -> "Consult Astrologer"
        }
    }
}

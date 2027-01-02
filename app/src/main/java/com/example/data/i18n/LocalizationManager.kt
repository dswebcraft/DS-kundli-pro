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
        "live_now" to "Abhi ka Samay",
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
        "select_state" to "State / UT",
        "select_district" to "District",
        "ayanamsha" to "Ayanamsha",
        "generate_kundli" to "Generate Kundli",
        "prashna_kundli" to "Prashna Kundli",
        "save_profile" to "Save Profile",
        "export_pdf" to "Export PDF",
        "share_whatsapp" to "Share on WhatsApp",
        "tab_summary" to "Summary",
        "tab_charts" to "Charts",
        "tab_planets" to "Planets",
        "tab_dasha" to "Dasha",
        "tab_gochar" to "Gochar",
        "north_indian" to "North Indian",
        "south_indian" to "South Indian",
        "d1_lagna" to "Lagna (D1)",
        "moon_chart" to "Moon",
        "bhav_chalit" to "Bhav Chalit",
        "d9_navamsha" to "Navamsha (D9)",
        "planet" to "Planet",
        "rashi" to "Sign",
        "degree" to "Degree",
        "house" to "House",
        "pada" to "Pada",
        "mahadasha" to "Mahadasha",
        "antardasha" to "Antardasha",
        "current" to "Current",
        "summary_strengths" to "Core Strengths & Nature",
        "summary_growth" to "What Is Driving You Forward",
        "summary_challenges" to "Challenges & Practical Remedies",
        "life_meters" to "Life Probability Meters",
        "life_timeline" to "Life Timeline (Dasha Faladesh)",
        "lal_kitab" to "Lal Kitab Upay (Home Remedies)",
        "yogas_doshas" to "Yogas & Doshas",
        "shadbala" to "Planet Strength (Shadbala)",
        "lucky_guide" to "Lucky Guide & Mala",
        "listen_audio" to "Listen",
        "stop_audio" to "Stop",
        "baby_names" to "Baby Names (Naamkaran)",
        "milan_title" to "Kundli Milan",
        "boy_details" to "Boy's Birth Details",
        "girl_details" to "Girl's Birth Details",
        "match_btn" to "Calculate Gun Milan",
        "ashtakoot_score" to "Ashtakoot Score",
        "mangal_dosha" to "Mangal Dosha Check",
        "manglik" to "Manglik",
        "non_manglik" to "Non-Manglik",
        "cancelled" to "Balanced / Cancelled",
        "scan_qr" to "Import / Scan QR",
        "saved_title" to "Saved Kundlis",
        "saved_empty" to "No saved profiles yet",
        "saved_empty_hint" to "Generate a Janam Kundli and tap Save Profile to keep family charts offline.",
        "backup_json" to "Export Backup",
        "restore_json" to "Restore Backup",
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
        "tools_hub" to "Vastu, Bhakti & Tools",
        "vastu_compass" to "Vastu Compass",
        "numerology" to "Numerology",
        "muhurat_2027" to "Muhurat 2027",
        "festivals_grahan" to "Vrat & Grahan",
        "swapna_phal" to "Swapna Phal",
        "bhakti_reader" to "Bhakti & Chalisa",
        "aaj_ke_upay" to "Aaj ke Upay",
        "pandit_branding" to "Pandit Branded PDF (Pro)",
        "daily_reminder" to "Daily 7 AM Rashifal Alert",
        "bilingual_pdf" to "Bilingual PDF Labels",
        "pro_locked_title" to "Pro Feature",
        "pro_locked_desc" to "Start a 3-day free trial or upgrade to DS Kundli Pro to unlock Navamsha D9, full Vimshottari Dasha, Kundli Milan, Pandit PDF branding, and PDF Report Export.",
        "d7_saptamsha" to "Saptamsha (D7)",
        "d10_dashamsha" to "Dashamsha (D10)",
        "d12_dwadashamsha" to "Dwadashamsha (D12)",
        "tab_kp" to "KP View",
        "sav_grid" to "Ashtakavarga (SAV 337)",
        "hora_title" to "Planetary Hora Table",
        "pooja_sankalp" to "Pooja Sankalp",
        "app_lock" to "App Lock (PIN / Biometric)",
        "notes_log" to "Consultation Notes",
        "bhava_analysis" to "12-House (Bhava) Analysis",
        "planet_deep_reading" to "9-Planet Deep Reading",
        "share_card" to "1-Page Card",
        "save_wallpaper" to "Save Wallpaper",
        "vakri_badge" to "Vakri (R)",
        "ast_badge" to "Ast (C)",
        "east_indian" to "East Indian",
        "sample_kundli" to "View Sample",
        "pdf_compact" to "Compact 3-Page PDF",
        "pdf_full_book" to "Full Detailed Book PDF",
        "pdf_ready" to "PDF Ready",
        "open_pdf" to "Open PDF",
        "print_pdf" to "Print",
        "compare_charts" to "Compare Charts",
        "milan_bars_title" to "Compatibility Breakdown",
        "sade_sati_timeline" to "Sade Sati & Dhaiya (2027–2037)",
        "global_search_hint" to "Search tools, festivals, dreams…",
        "disha_shool" to "Disha Shool & Yatra",
        "puja_samagri" to "Puja Samagri",
        "vrat_kathas" to "Vrat Kathas",
        "rashi_paya_finder" to "Naam/DOB Paya",
        "glossary_title" to "Jyotish Seekhein",
        "large_font_mode" to "Large Text / Easy Read Mode",
        "quiet_hours" to "Notification Quiet Hours",
        "refresh_widget" to "Refresh Home Widget",
        "generate_pdf" to "Generate PDF",
        "cancel" to "Cancel",
        "done" to "Done",
        "share" to "Share",
        "close" to "Close",
        "save_log" to "Save Log",
        "fee_status" to "Fee Status",
        "fee_amount" to "Fee Amount (₹)",
        "followup_date" to "Follow-up Date",
        "paid" to "Paid",
        "pending" to "Pending",
        "listen_katha" to "Listen Katha",
        "stop_katha" to "Stop Audio",
        "pause_audio" to "Pause",
        "enter_first_name" to "Enter First Name (e.g., Aarav, Priya)",
        "naam_rashi" to "Naam Rashi",
        "janma_paya" to "Janma Paya (Active Kundli)",
        "ready_label" to "ready",
        "quiet_start" to "Start",
        "quiet_end" to "End",
        "large_font_hint" to "Senior-friendly bigger text (1.15x)",
        "mangal_bhang_title" to "Mangal Dosha Cancellation Check",
        "varshaphal_title" to "Varshaphal 2027 Overview",
        "quick_qa_title" to "One-Tap Life Q&A",
        "bilingual_checkbox_label" to "Bilingual labels (Selected Language + English)",
        "notes_search_hint" to "Search name or district…"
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
        "live_now" to "अभी का समय",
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
        "select_state" to "राज्य / केंद्रशासित",
        "select_district" to "जिला चुनें",
        "ayanamsha" to "अयनांश",
        "generate_kundli" to "कुंडली बनाएं",
        "prashna_kundli" to "प्रश्न कुंडली",
        "save_profile" to "प्रोफ़ाइल सहेजें",
        "export_pdf" to "PDF डाउनलोड",
        "share_whatsapp" to "WhatsApp शेयर",
        "tab_summary" to "फलादेश",
        "tab_charts" to "चार्ट",
        "tab_planets" to "ग्रह",
        "tab_dasha" to "दशा",
        "tab_gochar" to "गोचर",
        "north_indian" to "उत्तर भारतीय",
        "south_indian" to "दक्षिण भारतीय",
        "d1_lagna" to "लग्न (D1)",
        "moon_chart" to "चंद्र कुंडली",
        "bhav_chalit" to "भाव चलित",
        "d9_navamsha" to "नवांश (D9)",
        "planet" to "ग्रह",
        "rashi" to "राशि",
        "degree" to "अंश",
        "house" to "भाव",
        "pada" to "पद",
        "mahadasha" to "महादशा",
        "antardasha" to "अंतर्दशा",
        "current" to "वर्तमान",
        "summary_strengths" to "आपका स्वभाव और खूबियां",
        "summary_growth" to "किस वजह से आगे बढ़ रहे हैं",
        "summary_challenges" to "कमी / रुकावट और आसान उपाय",
        "life_meters" to "जीवन योग मीटर",
        "life_timeline" to "कब क्या होगा (दशा फलादेश)",
        "lal_kitab" to "लाल किताब उपाय (घरेलू)",
        "yogas_doshas" to "योग एवं दोष",
        "shadbala" to "ग्रह बल (षड्बल)",
        "lucky_guide" to "लकी गाइड व 108 माला",
        "listen_audio" to "सुनें",
        "stop_audio" to "रोकें",
        "baby_names" to "नामकरण (बच्चे के नाम)",
        "milan_title" to "कुंडली मिलान",
        "boy_details" to "वर का जन्म विवरण",
        "girl_details" to "वधू का जन्म विवरण",
        "match_btn" to "गुण मिलान करें",
        "ashtakoot_score" to "अष्टकूट गुण",
        "mangal_dosha" to "मंगल दोष जांच",
        "manglik" to "मांगलिक",
        "non_manglik" to "अमांगलिक",
        "cancelled" to "संतुलित / निरस्त",
        "scan_qr" to "QR स्कैन / इंपोर्ट",
        "saved_title" to "सहेजी गई कुंडलियां",
        "saved_empty" to "अभी कोई प्रोफ़ाइल सहेजी नहीं गई",
        "saved_empty_hint" to "कुंडली बनाकर 'प्रोफ़ाइल सहेजें' पर टैप करें।",
        "backup_json" to "बैकअप एक्सपोर्ट",
        "restore_json" to "बैकअप रीस्टोर",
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
        "tools_hub" to "वास्तु, भक्ति व टूल्स",
        "vastu_compass" to "वास्तु कम्पास",
        "numerology" to "अंक ज्योतिष",
        "muhurat_2027" to "शुभ मुहूर्त 2027",
        "festivals_grahan" to "व्रत व ग्रहण",
        "swapna_phal" to "स्वप्न फल",
        "bhakti_reader" to "चालीसा व आरती",
        "aaj_ke_upay" to "आज के उपाय",
        "pandit_branding" to "पंडित ब्रांडेड PDF (प्रो)",
        "daily_reminder" to "सुबह 7 बजे राशिफल अलर्ट",
        "bilingual_pdf" to "द्विभाषी PDF लेबल",
        "pro_locked_title" to "प्रो फीचर",
        "pro_locked_desc" to "नवांश D9, पूर्ण विंशोत्तरी दशा, कुंडली मिलान, पंडित PDF ब्रांडिंग और PDF रिपोर्ट के लिए 3-दिन का ट्रायल शुरू करें या Pro लें।",
        "d7_saptamsha" to "सप्तमांश (D7)",
        "d10_dashamsha" to "दशमांश (D10)",
        "d12_dwadashamsha" to "द्वादशांश (D12)",
        "tab_kp" to "केपी व्यू",
        "sav_grid" to "अष्टकवर्ग (SAV 337)",
        "hora_title" to "ग्रह होरा समय सारणी",
        "pooja_sankalp" to "पूजा संकल्प",
        "app_lock" to "ऐप लॉक (पिन / बायोमेट्रिक)",
        "notes_log" to "परामर्श नोट्स",
        "bhava_analysis" to "12-भाव विश्लेषण",
        "planet_deep_reading" to "9-ग्रह गहन फलादेश",
        "share_card" to "1-पेज कार्ड",
        "save_wallpaper" to "वॉलपेपर सेव",
        "vakri_badge" to "वक्री (R)",
        "ast_badge" to "अस्त (C)",
        "east_indian" to "पूर्व भारतीय",
        "sample_kundli" to "सैंपल देखें",
        "pdf_compact" to "संक्षिप्त 3-पेज PDF",
        "pdf_full_book" to "पूर्ण विस्तृत बुक PDF",
        "pdf_ready" to "PDF तैयार है",
        "open_pdf" to "PDF खोलें",
        "print_pdf" to "प्रिंट करें",
        "compare_charts" to "चार्ट तुलना",
        "milan_bars_title" to "वैवाहिक अनुकूलता मीटर",
        "sade_sati_timeline" to "साढ़े साती व ढैय्या (2027–2037)",
        "global_search_hint" to "टूल्स, त्योहार, सपने खोजें…",
        "disha_shool" to "दिशा शूल व यात्रा",
        "puja_samagri" to "पूजा सामग्री",
        "vrat_kathas" to "व्रत कथाएं",
        "rashi_paya_finder" to "नाम/जन्म पाया",
        "glossary_title" to "ज्योतिष सीखें",
        "large_font_mode" to "बड़ा फ़ॉन्ट (आसान पढ़ाई)",
        "quiet_hours" to "रात के शांत घंटे (अलर्ट बंद)",
        "refresh_widget" to "होम विजेट रिफ्रेश",
        "generate_pdf" to "PDF बनाएं",
        "cancel" to "रद्द करें",
        "done" to "पूर्ण",
        "share" to "शेयर",
        "close" to "बंद करें",
        "save_log" to "लॉग सेव करें",
        "fee_status" to "फीस स्थिति",
        "fee_amount" to "फीस राशि (₹)",
        "followup_date" to "अगली तारीख",
        "paid" to "प्राप्त (Paid)",
        "pending" to "बाकी (Pending)",
        "listen_katha" to "कथा सुनें",
        "stop_katha" to "ऑडियो रोकें",
        "pause_audio" to "रोकें",
        "enter_first_name" to "पहला नाम लिखें (जैसे: आरव, प्रिया)",
        "naam_rashi" to "नाम राशि",
        "janma_paya" to "जन्म पाया (सक्रिय कुंडली)",
        "ready_label" to "तैयार",
        "quiet_start" to "शुरू",
        "quiet_end" to "समाप्त",
        "large_font_hint" to "वरिष्ठ नागरिकों हेतु बड़ा टेक्स्ट (1.15x)",
        "mangal_bhang_title" to "मंगल दोष भंग जांच",
        "varshaphal_title" to "2027 वार्षिक राशिफल (Varshaphal)",
        "quick_qa_title" to "झटपट सवाल (Instant Answers)",
        "bilingual_checkbox_label" to "द्विभाषी लेबल (चुनी भाषा + English)",
        "notes_search_hint" to "नाम या जिला खोजें…"
    )

    private val uiOverrides: Map<AppLanguage, Map<String, String>> = mapOf(
        AppLanguage.MR to mapOf(
            "nav_home" to "पंचांग", "nav_kundli" to "कुंडली", "nav_milan" to "मिलान", "nav_saved" to "जतन", "nav_pro" to "प्रो",
            "panchang_title" to "दैनिक पंचांग", "kundli_title" to "जन्म कुंडली", "milan_title" to "कुंडली मिलान",
            "tab_summary" to "सारांश", "live_now" to "सध्याची वेळ", "vastu_compass" to "वास्तु होकायंत्र", "bhakti_reader" to "भक्ती व आरती",
            "rashifal_title" to "आजचे राशीभविष्य", "generate_kundli" to "कुंडली तयार करा", "export_pdf" to "PDF रिपोर्ट",
            "d7_saptamsha" to "सप्तमांश (D7)", "d10_dashamsha" to "दशमांश (D10)", "d12_dwadashamsha" to "द्वादशांश (D12)",
            "tab_kp" to "केपी व्ह्यू", "sav_grid" to "अष्टकवर्ग (SAV 337)", "hora_title" to "ग्रह होरा वेळापत्रक",
            "pooja_sankalp" to "पूजा संकल्प", "app_lock" to "अॅप लॉक (पिन / बायोमेट्रिक)", "notes_log" to "सल्ला नोंदी",
            "bhava_analysis" to "१२-भाव विश्लेषण", "planet_deep_reading" to "९-ग्रह सखोल फलादेश",
            "share_card" to "१-पेज कार्ड", "save_wallpaper" to "वॉलपेपर सेव्ह", "vakri_badge" to "वक्री (R)", "ast_badge" to "अस्त (C)",
            "east_indian" to "पूर्व भारतीय", "sample_kundli" to "नमुना पहा", "pdf_compact" to "संक्षिप्त ३-पेज PDF", "pdf_full_book" to "सविस्तर बुक PDF",
            "pdf_ready" to "PDF तयार आहे", "open_pdf" to "PDF उघडा", "print_pdf" to "प्रिंट", "compare_charts" to "तक्ता तुलना",
            "milan_bars_title" to "सुसंगतता मीटर", "sade_sati_timeline" to "साडेसाती व ढैय्या (२०२७–२०३७)",
            "global_search_hint" to "टूल्स, सण, स्वप्ने शोधा…", "disha_shool" to "दिशाशूल व प्रवास", "puja_samagri" to "पूजा साहित्य",
            "vrat_kathas" to "व्रत कथा", "rashi_paya_finder" to "नाव/जन्म पाया", "glossary_title" to "ज्योतिष शिका",
            "large_font_mode" to "मोठा फॉन्ट मोड", "quiet_hours" to "शांतता वेळ (अलर्ट बंद)", "refresh_widget" to "विजेट रिफ्रेश",
            "generate_pdf" to "PDF तयार करा", "cancel" to "रद्द करा", "done" to "पूर्ण", "share" to "शेअर", "close" to "बंद करा",
            "save_log" to "नोंद जतन करा", "fee_status" to "फी स्थिती", "paid" to "जमा", "pending" to "बाकी",
            "listen_katha" to "कथा ऐका", "stop_katha" to "ऑडिओ थांबवा", "pause_audio" to "थांबवा",
            "mangal_bhang_title" to "मंगळ दोष भंग तपासणी", "varshaphal_title" to "२०२७ वार्षिक राशिभविष्य", "quick_qa_title" to "झटपट उत्तरे"
        ),
        AppLanguage.GU to mapOf(
            "nav_home" to "પંચાંગ", "nav_kundli" to "કુંડળી", "nav_milan" to "મિલાન", "nav_saved" to "સાચવેલ", "nav_pro" to "પ્રો",
            "panchang_title" to "દૈનિક પંચાંગ", "kundli_title" to "જન્મ કુંડળી", "milan_title" to "કુંડળી મિલાન",
            "tab_summary" to "સારાંશ", "live_now" to "હાલનો સમય", "vastu_compass" to "વાસ્તુ કંપાસ", "bhakti_reader" to "ભક્તિ / ચાલીસા",
            "rashifal_title" to "આજનું રાશિફળ", "generate_kundli" to "કુંડળી બનાવો", "export_pdf" to "PDF રિપોર્ટ",
            "d7_saptamsha" to "સપ્તમાંશ (D7)", "d10_dashamsha" to "દશમાંશ (D10)", "d12_dwadashamsha" to "દ્વાદશાંશ (D12)",
            "tab_kp" to "કેપી વ્યૂ", "sav_grid" to "અષ્ટકવર્ગ (SAV 337)", "hora_title" to "ગ્રહ હોરા કોષ્ટક",
            "pooja_sankalp" to "પૂજા સંકલ્પ", "app_lock" to "એપ લોક (પિન / બાયોમેટ્રિક)", "notes_log" to "પરામર્શ નોંધ",
            "bhava_analysis" to "12-ભાવ વિશ્લેષણ", "planet_deep_reading" to "9-ગ્રહ ઊંડાણપૂર્વક ફળ",
            "share_card" to "1-પેજ કાર્ડ", "save_wallpaper" to "વોલપેપર સેવ", "vakri_badge" to "વક્રી (R)", "ast_badge" to "અસ્ત (C)",
            "east_indian" to "પૂર્વ ભારતીય", "sample_kundli" to "નમૂનો જુઓ", "pdf_compact" to "ટૂંકી 3-પેજ PDF", "pdf_full_book" to "પૂર્ણ બુક PDF",
            "pdf_ready" to "PDF તૈયાર છે", "open_pdf" to "PDF ખોલો", "print_pdf" to "પ્રિન્ટ", "compare_charts" to "કુંડળી તુલના",
            "milan_bars_title" to "સુસંગતતા મીટર", "sade_sati_timeline" to "સાડાસાતી અને ઢૈયા (2027–2037)",
            "global_search_hint" to "ટૂલ્સ, તહેવારો, સ્વપ્ન શોધો…", "disha_shool" to "દિશાશૂળ અને યાત્રા", "puja_samagri" to "પૂજા સામગ્રી",
            "vrat_kathas" to "વ્રત કથાઓ", "rashi_paya_finder" to "નામ/જન્મ પાયા", "glossary_title" to "જ્યોતિષ શીખો",
            "large_font_mode" to "મોટા અક્ષર મોડ", "quiet_hours" to "રાત્રિ શાંત સમય", "refresh_widget" to "વિજેટ રિફ્રેશ",
            "generate_pdf" to "PDF બનાવો", "cancel" to "રદ કરો", "done" to "પૂર્ણ", "share" to "શેર", "close" to "બંધ કરો",
            "save_log" to "નોંધ સાચવો", "fee_status" to "ફી સ્થિતિ", "paid" to "ચૂકવેલ", "pending" to "બાકી",
            "listen_katha" to "કથા સાંભળો", "stop_katha" to "ઓડિયો બંધ", "pause_audio" to "રોકો",
            "mangal_bhang_title" to "મંગળ દોષ ભંગ તપાસ", "varshaphal_title" to "2027 વાર્ષિક રાશિફળ", "quick_qa_title" to "ઝડપી જવાબો"
        ),
        AppLanguage.BN to mapOf(
            "nav_home" to "পঞ্জিকা", "nav_kundli" to "কুষ্ঠি", "nav_milan" to "মিলন", "nav_saved" to "সংরক্ষিত", "nav_pro" to "প্রো",
            "panchang_title" to "দৈনিক পঞ্জিকা", "kundli_title" to "জন্ম কুষ্ঠি", "milan_title" to "যোটক বিচার",
            "tab_summary" to "সারাংশ", "live_now" to "বর্তমান সময়", "vastu_compass" to "বাস্তু কম্পাস", "bhakti_reader" to "ভক্তি ও স্তোত্র",
            "rashifal_title" to "আজকের রাশিফল", "generate_kundli" to "কুষ্ঠি তৈরি করুন", "export_pdf" to "PDF রিপোর্ট",
            "d7_saptamsha" to "সপ্তমাংশ (D7)", "d10_dashamsha" to "দশমাংশ (D10)", "d12_dwadashamsha" to "দ্বাদশাংশ (D12)",
            "tab_kp" to "কেপি ভিউ", "sav_grid" to "অষ্টকবর্গ (SAV 337)", "hora_title" to "গ্রহ হোরা তালিকা",
            "pooja_sankalp" to "পূজা সংকল্প", "app_lock" to "অ্যাপ লক (পিন / বায়োমেট্রিক)", "notes_log" to "পরামর্শ নোট",
            "bhava_analysis" to "১২-ভাব বিশ্লেষণ", "planet_deep_reading" to "৯-গ্রহ বিস্তারিত ফল",
            "share_card" to "১-পেজ কার্ড", "save_wallpaper" to "ওয়ালপেপার সেভ", "vakri_badge" to "বক্রী (R)", "ast_badge" to "অস্ত (C)",
            "east_indian" to "পূর্ব ভারতীয়", "sample_kundli" to "নমুনা দেখুন", "pdf_compact" to "সংক্ষিপ্ত ৩-পৃষ্ঠা PDF", "pdf_full_book" to "পূর্ণ বই PDF",
            "pdf_ready" to "PDF প্রস্তুত", "open_pdf" to "PDF খুলুন", "print_pdf" to "প্রিন্ট", "compare_charts" to "ছক তুলনা",
            "milan_bars_title" to "সামঞ্জস্য মিটার", "sade_sati_timeline" to "সাড়ে সাতি ও ঢাইয়া (২০২৭–২০৩৭)",
            "global_search_hint" to "টুলস, উৎসব, স্বপ্ন খুঁজুন…", "disha_shool" to "দিকশূল ও যাত্রা", "puja_samagri" to "পূজা সামগ্রী",
            "vrat_kathas" to "ব্রত কথা", "rashi_paya_finder" to "নাম/জন্ম পায়া", "glossary_title" to "জ্যোতিষ শিখুন",
            "large_font_mode" to "বড় ফন্ট মোড", "quiet_hours" to "রাতের নীরব সময়", "refresh_widget" to "উইজেট রিফ্রেশ",
            "generate_pdf" to "PDF তৈরি করুন", "cancel" to "বাতিল", "done" to "সম্পন্ন", "share" to "শেয়ার", "close" to "বন্ধ করুন",
            "save_log" to "নোট সংরক্ষণ", "fee_status" to "ফি অবস্থা", "paid" to "পরিশোধিত", "pending" to "বাকি",
            "listen_katha" to "কথা শুনুন", "stop_katha" to "অডিও থামান", "pause_audio" to "বিরতি",
            "mangal_bhang_title" to "মঙ্গল দোষ ভঙ্গ যাচাই", "varshaphal_title" to "২০২৭ বার্ষিক ফল", "quick_qa_title" to "তাৎক্ষণিক প্রশ্নোত্তর"
        ),
        AppLanguage.TA to mapOf(
            "nav_home" to "பஞ்சாங்கம்", "nav_kundli" to "ஜாதகம்", "nav_milan" to "பொருத்தம்", "nav_saved" to "சேமிப்பு", "nav_pro" to "ப்ரோ",
            "panchang_title" to "தினசரி பஞ்சாங்கம்", "kundli_title" to "ஜனன ஜாதகம்", "milan_title" to "திருமண பொருத்தம்",
            "tab_summary" to "சுருக்கம்", "live_now" to "இப்போது நேரம்", "vastu_compass" to "வாஸ்து திசைக்காட்டி", "bhakti_reader" to "பக்தி / சாலிசா",
            "rashifal_title" to "இன்றைய ராசிபலன்", "generate_kundli" to "ஜாதகம் உருவாக்கு", "export_pdf" to "PDF பதிவிறக்கம்",
            "d7_saptamsha" to "சப்தாம்சம் (D7)", "d10_dashamsha" to "தசாம்சம் (D10)", "d12_dwadashamsha" to "துவாதசாம்சம் (D12)",
            "tab_kp" to "கேபி காட்சி", "sav_grid" to "அஷ்டகவர்க்கம் (SAV 337)", "hora_title" to "கிரக ஹோரை அட்டவணை",
            "pooja_sankalp" to "பூஜை சங்கல்பம்", "app_lock" to "ஆப் லாக் (பின் / பயோமெட்ரிக்)", "notes_log" to "ஆலோசனை குறிப்புகள்",
            "bhava_analysis" to "12-பாவ பகுப்பாய்வு", "planet_deep_reading" to "9-கிரக விரிவான பலன்",
            "share_card" to "1-பக்க அட்டை", "save_wallpaper" to "வால்பேப்பர் சேமி", "vakri_badge" to "வக்ரம் (R)", "ast_badge" to "அஸ்தமனம் (C)",
            "east_indian" to "கிழக்கு இந்திய", "sample_kundli" to "மாதிரி ஜாதகம்", "pdf_compact" to "3-பக்க PDF", "pdf_full_book" to "முழு PDF புத்தகம்",
            "pdf_ready" to "PDF தயார்", "open_pdf" to "PDF திற", "print_pdf" to "அச்சு", "compare_charts" to "கட்ட ஒப்பீடு",
            "milan_bars_title" to "பொருத்த அளவு", "sade_sati_timeline" to "ஏழரை சனி (2027–2037)",
            "global_search_hint" to "கருவிகள், பண்டிகை, கனவு…", "disha_shool" to "திசை சூலம்", "puja_samagri" to "பூஜை பொருட்கள்",
            "vrat_kathas" to "விரத கதைகள்", "rashi_paya_finder" to "பெயர் ராசி / பாதம்", "glossary_title" to "ஜோதிடம் கற்க",
            "large_font_mode" to "பெரிய எழுத்து முறை", "quiet_hours" to "அமைதி நேரம்", "refresh_widget" to "விட்ஜெட் புதுப்பி",
            "generate_pdf" to "PDF உருவாக்கு", "cancel" to "ரத்து", "done" to "முடிந்தது", "share" to "பகிர்", "close" to "மூடு",
            "save_log" to "சேமி", "fee_status" to "கட்டண நிலை", "paid" to "செலுத்தப்பட்டது", "pending" to "நிலுவை",
            "listen_katha" to "கதை கேள்", "stop_katha" to "நிறுத்து", "pause_audio" to "இடைநிறுத்து",
            "mangal_bhang_title" to "செவ்வாய் தோஷம் சோதனை", "varshaphal_title" to "2027 வருட பலன்", "quick_qa_title" to "உடனடி கேள்விகள்"
        ),
        AppLanguage.TE to mapOf(
            "nav_home" to "పంచాంగం", "nav_kundli" to "జాతకం", "nav_milan" to "పొంతన", "nav_saved" to "సేవ్", "nav_pro" to "ప్రో",
            "panchang_title" to "దినసరి పంచాంగం", "kundli_title" to "జన్మ కుండలి", "milan_title" to "కుండలి మిలన్",
            "tab_summary" to "సారాంశం", "live_now" to "ప్రస్తుత సమయం", "vastu_compass" to "వాస్తు దిక్సూచి", "bhakti_reader" to "భక్తి / చాలీసా",
            "rashifal_title" to "నేటి రాశిఫలాలు", "generate_kundli" to "జాతకం రూపొందించండి", "export_pdf" to "PDF నివేదిక",
            "d7_saptamsha" to "సప్తమాంశ (D7)", "d10_dashamsha" to "దశమాంశ (D10)", "d12_dwadashamsha" to "ద్వాదశాంశ (D12)",
            "tab_kp" to "కేపీ వ్యూ", "sav_grid" to "అష్టకవర్గ (SAV 337)", "hora_title" to "గ్రహ హోర పట్టిక",
            "pooja_sankalp" to "పూజ సంకల్పం", "app_lock" to "యాప్ లాక్ (పిన్ / బయోమెట్రిక్)", "notes_log" to "సంప్రదింపు గమనికలు",
            "bhava_analysis" to "12-భావ విశ్లేషణ", "planet_deep_reading" to "9-గ్రహ లోతైన ఫలితాలు",
            "share_card" to "1-పేజీ కార్డ్", "save_wallpaper" to "వాల్‌పేపర్ సేవ్", "vakri_badge" to "వక్ర (R)", "ast_badge" to "అస్తంగత (C)",
            "east_indian" to "తూర్పు భారతీయ", "sample_kundli" to "నమూనా చూడండి", "pdf_compact" to "3-పేజీ PDF", "pdf_full_book" to "పూర్తి PDF పుస్తకం",
            "pdf_ready" to "PDF సిద్ధం", "open_pdf" to "PDF తెరవండి", "print_pdf" to "ప్రింట్", "compare_charts" to "చార్ట్ పోలిక",
            "milan_bars_title" to "అనుకూలత మీటర్", "sade_sati_timeline" to "ఏలినాటి శని (2027–2037)",
            "global_search_hint" to "టూల్స్, పండుగలు, కలలు…", "disha_shool" to "దిశ శూల & యాత్ర", "puja_samagri" to "పూజా సామగ్రి",
            "vrat_kathas" to "వ్రత కథలు", "rashi_paya_finder" to "పేరు రాశి & పాయ", "glossary_title" to "జ్యోతిష్యం నేర్చుకోండి",
            "large_font_mode" to "పెద్ద అక్షరాల మోడ్", "quiet_hours" to "రాత్రి నిశ్శబ్ద సమయం", "refresh_widget" to "విడ్జెట్ రిఫ్రెష్",
            "generate_pdf" to "PDF సృష్టించు", "cancel" to "రద్దు", "done" to "పూర్తి", "share" to "షేర్", "close" to "మూసివేయి",
            "save_log" to "సేవ్ చేయి", "fee_status" to "ఫీజు స్థితి", "paid" to "చెల్లించారు", "pending" to "బకాయి",
            "listen_katha" to "కథ వినండి", "stop_katha" to "ఆపండి", "pause_audio" to "విరామం",
            "mangal_bhang_title" to "కుజ దోష భంగ పరిశీలన", "varshaphal_title" to "2027 వార్షిక ఫలం", "quick_qa_title" to "తక్షణ సమాధానాలు"
        ),
        AppLanguage.KN to mapOf(
            "nav_home" to "ಪಂಚಾಂಗ", "nav_kundli" to "ಜಾತಕ", "nav_milan" to "ಹೊಂದಾಣಿಕೆ", "nav_saved" to "ಉಳಿಸಿದ", "nav_pro" to "ಪ್ರೊ",
            "panchang_title" to "ದೈನಂದಿನ ಪಂಚಾಂಗ", "kundli_title" to "ಜನ್ಮ ಕುಂಡಲಿ", "milan_title" to "ಕುಂಡಲಿ ಮಿಲನ",
            "tab_summary" to "ಸಾರಾಂಶ", "live_now" to "ಈಗಿನ ಸಮಯ", "vastu_compass" to "ವಾಸ್ತು ದಿಕ್ಸೂಚಿ", "bhakti_reader" to "ಭಕ್ತಿ / ಚಾಲೀಸಾ",
            "rashifal_title" to "ಇಂದಿನ ರಾಶಿಭವಿಷ್ಯ", "generate_kundli" to "ಜಾತಕ ರಚಿಸಿ", "export_pdf" to "PDF ವರದಿ",
            "d7_saptamsha" to "ಸಪ್ತಮಾಂಶ (D7)", "d10_dashamsha" to "ದಶಮಾಂಶ (D10)", "d12_dwadashamsha" to "ದ್ವಾದಶಾಂಶ (D12)",
            "tab_kp" to "ಕೆಪಿ ವೀಕ್ಷಣೆ", "sav_grid" to "ಅಷ್ಟಕವರ್ಗ (SAV 337)", "hora_title" to "ಗ್ರಹ ಹೋರಾ ಕೋಷ್ಟಕ",
            "pooja_sankalp" to "ಪೂಜಾ ಸಂಕಲ್ಪ", "app_lock" to "ಆ್ಯಪ್ ಲಾಕ್ (ಪಿನ್ / ಬಯೋಮೆಟ್ರಿಕ್)", "notes_log" to "ಸಲಹೆ ಟಿಪ್ಪಣಿ",
            "bhava_analysis" to "12-ಭಾವ ವಿಶ್ಲೇಷಣೆ", "planet_deep_reading" to "9-ಗ್ರಹ ಆಳವಾದ ಫಲ",
            "share_card" to "1-ಪುಟ ಕಾರ್ಡ್", "save_wallpaper" to "ವಾಲ್‌ಪೇಪರ್ ಉಳಿಸಿ", "vakri_badge" to "ವಕ್ರಿ (R)", "ast_badge" to "ಅಸ್ತ (C)",
            "east_indian" to "ಪೂರ್ವ ಭಾರತೀಯ", "sample_kundli" to "ಮಾದರಿ ನೋಡಿ", "pdf_compact" to "3-ಪುಟ PDF", "pdf_full_book" to "ಪೂರ್ಣ PDF ಪುಸ್ತಕ",
            "pdf_ready" to "PDF ಸಿದ್ಧ", "open_pdf" to "PDF ತೆರೆಯಿರಿ", "print_pdf" to "ಪ್ರಿಂಟ್", "compare_charts" to "ಕುಂಡಲಿ ಹೋಲಿಕೆ",
            "milan_bars_title" to "ಹೊಂದಾಣಿಕೆ ಮೀಟರ್", "sade_sati_timeline" to "ಸಾಡೇ ಸಾತಿ (2027–2037)",
            "global_search_hint" to "ಟೂಲ್ಸ್, ಹಬ್ಬ, ಕನಸು ಹುಡುಕಿ…", "disha_shool" to "ದಿಶಾಶೂಲ & ಯಾತ್ರೆ", "puja_samagri" to "ಪೂಜಾ ಸಾಮಗ್ರಿ",
            "vrat_kathas" to "ವ್ರತ ಕಥೆಗಳು", "rashi_paya_finder" to "ಹೆಸರು ರಾಶಿ / ಪಾಯ", "glossary_title" to "ಜ್ಯೋತಿಷ್ಯ ಕಲಿಯಿರಿ",
            "large_font_mode" to "ದೊಡ್ಡ ಅಕ್ಷರ ಮೋಡ್", "quiet_hours" to "ರಾತ್ರಿ ಶಾಂತ ಸಮಯ", "refresh_widget" to "ವಿಜೆಟ್ ರಿಫ್ರೆಶ್",
            "generate_pdf" to "PDF ರಚಿಸಿ", "cancel" to "ರದ್ದು", "done" to "ಮುಗಿಯಿತು", "share" to "ಹಂಚಿ", "close" to "ಮುಚ್ಚಿ",
            "save_log" to "ಉಳಿಸಿ", "fee_status" to "ಶುಲ್ಕ ಸ್ಥಿತಿ", "paid" to "ಪಾವತಿಸಿದೆ", "pending" to "ಬಾಕಿ",
            "listen_katha" to "ಕಥೆ ಕೇಳಿ", "stop_katha" to "ನಿಲ್ಲಿಸಿ", "pause_audio" to "ವಿರಾಮ",
            "mangal_bhang_title" to "ಕುಜ ದೋಷ ಭಂಗ ಪರಿಶೀಲನೆ", "varshaphal_title" to "2027 ವಾರ್ಷಿಕ ಫಲ", "quick_qa_title" to "ತ್ವರಿತ ಉತ್ತರಗಳು"
        ),
        AppLanguage.ML to mapOf(
            "nav_home" to "പഞ്ചാംഗം", "nav_kundli" to "ജാതകം", "nav_milan" to "പൊരുത്തം", "nav_saved" to "സൂക്ഷിച്ചത്", "nav_pro" to "പ്രോ",
            "panchang_title" to "പ്രതിദിന പഞ്ചാംഗം", "kundli_title" to "ജനന ജാതകം", "milan_title" to "ജാതക പൊരുത്തം",
            "tab_summary" to "സംഗ്രഹം", "live_now" to "ഇപ്പോഴത്തെ സമയം", "vastu_compass" to "വാസ്തു കോമ്പസ്", "bhakti_reader" to "ഭക്തി / ചാലിസ",
            "rashifal_title" to "ഇന്നത്തെ രാശിഫലം", "generate_kundli" to "ജാതകം ഉണ്ടാക്കുക", "export_pdf" to "PDF റിപ്പോർട്ട്",
            "d7_saptamsha" to "സപ്താംശം (D7)", "d10_dashamsha" to "ദശാംശം (D10)", "d12_dwadashamsha" to "ദ്വാദശാംശം (D12)",
            "tab_kp" to "കെപി വ്യൂ", "sav_grid" to "അഷ്ടകവർഗ്ഗം (SAV 337)", "hora_title" to "ഗ്രഹ ഹോരാ പട്ടിക",
            "pooja_sankalp" to "പൂജാ സങ്കല്പം", "app_lock" to "ആപ്പ് ലോക്ക് (പിൻ / ബയോമെട്രിക്)", "notes_log" to "കൺസൾട്ടേഷൻ കുറിപ്പ്",
            "bhava_analysis" to "12-ഭാവ വിശകലനം", "planet_deep_reading" to "9-ഗ്രഹ വിശദമായ ഫലം",
            "share_card" to "1-പേജ് കാർഡ്", "save_wallpaper" to "വാൾപേപ്പർ സേവ്", "vakri_badge" to "വക്രം (R)", "ast_badge" to "മൗഢ്യം (C)",
            "east_indian" to "കിഴക്കൻ ഇന്ത്യൻ", "sample_kundli" to "സാമ്പിൾ കാണുക", "pdf_compact" to "3-പേജ് PDF", "pdf_full_book" to "പൂർണ്ണ PDF ബുക്ക്",
            "pdf_ready" to "PDF തയ്യാർ", "open_pdf" to "PDF തുറക്കുക", "print_pdf" to "പ്രിന്റ്", "compare_charts" to "ജാതക താരതമ്യം",
            "milan_bars_title" to "പൊരുത്ത മീറ്റർ", "sade_sati_timeline" to "ഏഴര ശനി (2027–2037)",
            "global_search_hint" to "ടൂളുകൾ, ഉത്സവങ്ങൾ, സ്വപ്നങ്ങൾ…", "disha_shool" to "ദിശാശൂലം & യാത്ര", "puja_samagri" to "പൂജാ സാമഗ്രികൾ",
            "vrat_kathas" to "വ്രത കഥകൾ", "rashi_paya_finder" to "പേര് രാശി / പാദ", "glossary_title" to "ജ്യോതിഷം പഠിക്കൂ",
            "large_font_mode" to "വലിയ അക്ഷര മോഡ്", "quiet_hours" to "രാത്രി ശാന്ത സമയം", "refresh_widget" to "വിഡ്ജറ്റ് പുതുക്കുക",
            "generate_pdf" to "PDF സൃഷ്ടിക്കുക", "cancel" to "റദ്ദാക്കുക", "done" to "പൂർത്തി", "share" to "പങ്കിടുക", "close" to "അടയ്ക്കുക",
            "save_log" to "സേവ് ചെയ്യുക", "fee_status" to "ഫീസ് നില", "paid" to "നൽകി", "pending" to "ബാക്കി",
            "listen_katha" to "കഥ കേൾക്കുക", "stop_katha" to "നിർത്തുക", "pause_audio" to "വിരാമം",
            "mangal_bhang_title" to "ചൊവ്വാ ദോഷ ഭംഗം", "varshaphal_title" to "2027 വാർഷിക ഫലം", "quick_qa_title" to "വേഗത്തിലുള്ള ഉത്തരങ്ങൾ"
        ),
        AppLanguage.PA to mapOf(
            "nav_home" to "ਪੰਚਾਂਗ", "nav_kundli" to "ਕੁੰਡਲੀ", "nav_milan" to "ਮਿਲਾਨ", "nav_saved" to "ਸੁਰੱਖਿਅਤ", "nav_pro" to "ਪ੍ਰੋ",
            "panchang_title" to "ਰੋਜ਼ਾਨਾ ਪੰਚਾਂਗ", "kundli_title" to "ਜਨਮ ਕੁੰਡਲੀ", "milan_title" to "ਕੁੰਡਲੀ ਮਿਲਾਨ",
            "tab_summary" to "ਸਾਰ", "live_now" to "ਹੁਣ ਦਾ ਸਮਾਂ", "vastu_compass" to "ਵਾਸਤੂ ਕੰਪਾਸ", "bhakti_reader" to "ਭਗਤੀ / ਚਾਲੀਸਾ",
            "rashifal_title" to "ਅੱਜ ਦਾ ਰਾਸ਼ੀਫਲ", "generate_kundli" to "ਕੁੰਡਲੀ ਬਣਾਓ", "export_pdf" to "PDF ਰਿਪੋਰਟ",
            "d7_saptamsha" to "ਸਪਤਮਾਂਸ਼ (D7)", "d10_dashamsha" to "ਦਸ਼ਮਾਂਸ਼ (D10)", "d12_dwadashamsha" to "ਦ੍ਵਾਦਸ਼ਾਂਸ਼ (D12)",
            "tab_kp" to "ਕੇਪੀ ਵਿਊ", "sav_grid" to "ਅਸ਼ਟਕਵਰਗ (SAV 337)", "hora_title" to "ਗ੍ਰਹਿ ਹੋਰਾ ਸਾਰਣੀ",
            "pooja_sankalp" to "ਪੂਜਾ ਸੰਕਲਪ", "app_lock" to "ਐਪ ਲਾਕ (ਪਿੰਨ / ਬਾਇਓਮੈਟ੍ਰਿਕ)", "notes_log" to "ਸਲਾਹ ਨੋਟਸ",
            "bhava_analysis" to "12-ਭਾਵ ਵਿਸ਼ਲੇਸ਼ਣ", "planet_deep_reading" to "9-ਗ੍ਰਹਿ ਡੂੰਘਾ ਫਲਾਦੇਸ਼",
            "share_card" to "1-ਪੇਜ ਕਾਰਡ", "save_wallpaper" to "ਵਾਲਪੇਪਰ ਸੇਵ", "vakri_badge" to "ਵਕ੍ਰੀ (R)", "ast_badge" to "ਅਸਤ (C)",
            "east_indian" to "ਪੂਰਬੀ ਭਾਰਤੀ", "sample_kundli" to "ਨਮੂਨਾ ਵੇਖੋ", "pdf_compact" to "3-ਪੇਜ PDF", "pdf_full_book" to "ਪੂਰੀ PDF ਕਿਤਾਬ",
            "pdf_ready" to "PDF ਤਿਆਰ ਹੈ", "open_pdf" to "PDF ਖੋਲ੍ਹੋ", "print_pdf" to "ਪ੍ਰਿੰਟ", "compare_charts" to "ਚਾਰਟ ਤੁਲਨਾ",
            "milan_bars_title" to "ਅਨੁਕੂਲਤਾ ਮੀਟਰ", "sade_sati_timeline" to "ਸਾੜ੍ਹੇ ਸਾਤੀ (2027–2037)",
            "global_search_hint" to "ਟੂਲ, ਤਿਉਹਾਰ, ਸੁਪਨੇ ਲੱਭੋ…", "disha_shool" to "ਦਿਸ਼ਾ ਸ਼ੂਲ ਤੇ ਯਾਤਰਾ", "puja_samagri" to "ਪੂਜਾ ਸਮੱਗਰੀ",
            "vrat_kathas" to "ਵਰਤ ਕਥਾਵਾਂ", "rashi_paya_finder" to "ਨਾਮ/ਜਨਮ ਪਾਇਆ", "glossary_title" to "ਜੋਤਿਸ਼ ਸਿੱਖੋ",
            "large_font_mode" to "ਵੱਡਾ ਫ਼ੋਂਟ ਮੋਡ", "quiet_hours" to "ਰਾਤ ਦੇ ਸ਼ਾਂਤ ਘੰਟੇ", "refresh_widget" to "ਵਿਜੇਟ ਰਿਫ੍ਰੈਸ਼",
            "generate_pdf" to "PDF ਬਣਾਓ", "cancel" to "ਰੱਦ ਕਰੋ", "done" to "ਮੁਕੰਮਲ", "share" to "ਸ਼ੇਅਰ", "close" to "ਬੰਦ ਕਰੋ",
            "save_log" to "ਸੇਵ ਕਰੋ", "fee_status" to "ਫੀਸ ਸਥਿਤੀ", "paid" to "ਅਦਾ ਕੀਤੀ", "pending" to "ਬਾਕੀ",
            "listen_katha" to "ਕਥਾ ਸੁਣੋ", "stop_katha" to "ਰੋਕੋ", "pause_audio" to "ਵਿਰਾਮ",
            "mangal_bhang_title" to "ਮੰਗਲ ਦੋਸ਼ ਭੰਗ ਜਾਂਚ", "varshaphal_title" to "2027 ਸਾਲਾਨਾ ਫਲ", "quick_qa_title" to "ਤੁਰੰਤ ਜਵਾਬ"
        )
    )

    fun t(lang: AppLanguage, key: String): String {
        if (lang == AppLanguage.HI) return uiHi[key] ?: uiEn[key] ?: key
        return uiOverrides[lang]?.get(key) ?: uiEn[key] ?: key
    }

    fun tBilingual(lang: AppLanguage, key: String, bilingual: Boolean): String {
        val primary = t(lang, key)
        if (!bilingual || lang == AppLanguage.EN) return primary
        val en = uiEn[key] ?: key
        return if (primary == en) primary else "$primary / $en"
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
                "varna" -> "वर्ण"; "vashya" -> "वश्य"; "tara" -> "तारा"; "yoni" -> "योनि"
                "maitri" -> "ग्रह मैत्री"; "gana" -> "गण"; "bhakoot" -> "भकूट"; "nadi" -> "नाड़ी"
                else -> key
            }
        }
        return when (key) {
            "varna" -> "Varna"; "vashya" -> "Vashya"; "tara" -> "Tara"; "yoni" -> "Yoni"
            "maitri" -> "Graha Maitri"; "gana" -> "Gana"; "bhakoot" -> "Bhakoot"; "nadi" -> "Nadi"
            else -> key
        }
    }

    fun verdictLabel(lang: AppLanguage, key: String): String {
        if (lang == AppLanguage.HI || lang == AppLanguage.MR) {
            return when (key) {
                "excellent" -> "उत्तम मिलान"; "very_good" -> "बहुत अच्छा मिलान"
                "compatible" -> "अनुकूल मिलान"; else -> "उपाय आवश्यक"
            }
        }
        return when (key) {
            "excellent" -> "Excellent Match"; "very_good" -> "Very Good Match"
            "compatible" -> "Compatible Match"; else -> "Consult Astrologer"
        }
    }
}

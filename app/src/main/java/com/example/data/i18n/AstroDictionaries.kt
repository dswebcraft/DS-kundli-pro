package com.example.data.i18n

import com.example.data.model.AppLanguage

object AstroDictionaries {

    val planets: Map<AppLanguage, List<String>> = mapOf(
        AppLanguage.EN to listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn", "Rahu", "Ketu"),
        AppLanguage.HI to listOf("सूर्य", "चंद्र", "मंगल", "बुध", "गुरु", "शुक्र", "शनि", "राहु", "केतु"),
        AppLanguage.MR to listOf("सूर्य", "चंद्र", "मंगळ", "बुध", "गुरु", "शुक्र", "शनि", "राहु", "केतु"),
        AppLanguage.GU to listOf("સૂર્ય", "ચંદ્ર", "મંગળ", "બુધ", "ગુરુ", "શુક્ર", "શનિ", "રાહુ", "કેતુ"),
        AppLanguage.BN to listOf("সূর্য", "চন্দ্র", "মঙ্গল", "বুধ", "বৃহস্পতি", "শুক্র", "শনি", "রাহু", "কেতু"),
        AppLanguage.TA to listOf("சூரியன்", "சந்திரன்", "செவ்வாய்", "புதன்", "குரு", "சுக்கிரன்", "சனி", "ராகு", "கேது"),
        AppLanguage.TE to listOf("సూర్యుడు", "చంద్రుడు", "కుజుడు", "బుధుడు", "గురుడు", "శుక్రుడు", "శని", "రాహువు", "కేతువు"),
        AppLanguage.KN to listOf("ಸೂರ್ಯ", "ಚಂದ್ರ", "ಮಂಗಳ", "ಬುಧ", "ಗುರು", "ಶುಕ್ರ", "ಶನಿ", "ರಾಹು", "ಕೇತು"),
        AppLanguage.ML to listOf("സൂര്യൻ", "ചന്ദ്രൻ", "ചൊവ്വ", "ബുധൻ", "വ്യാഴം", "ശുക്രൻ", "ശനി", "രാഹു", "കേതു"),
        AppLanguage.PA to listOf("ਸੂਰਜ", "ਚੰਦਰ", "ਮੰਗਲ", "ਬੁੱਧ", "ਗੁਰੂ", "ਸ਼ੁੱਕਰ", "ਸ਼ਨੀ", "ਰਾਹੂ", "ਕੇਤੂ")
    )

    val planetShort: Map<AppLanguage, List<String>> = mapOf(
        AppLanguage.EN to listOf("Su", "Mo", "Ma", "Me", "Ju", "Ve", "Sa", "Ra", "Ke"),
        AppLanguage.HI to listOf("सू", "चं", "मं", "बु", "गु", "शु", "श", "रा", "के"),
        AppLanguage.MR to listOf("सू", "चं", "मं", "बु", "गु", "शु", "श", "रा", "के"),
        AppLanguage.GU to listOf("સૂ", "ચં", "મં", "બુ", "ગુ", "શુ", "શ", "રા", "કે"),
        AppLanguage.BN to listOf("সূ", "চ", "ম", "বু", "বৃ", "শু", "শ", "রা", "কে"),
        AppLanguage.TA to listOf("சூ", "சந்", "செ", "பு", "கு", "சு", "ச", "ரா", "கே"),
        AppLanguage.TE to listOf("సూ", "చం", "కు", "బు", "గు", "శు", "శ", "రా", "కే"),
        AppLanguage.KN to listOf("ಸೂ", "ಚಂ", "ಮಂ", "ಬು", "ಗು", "ಶು", "ಶ", "ರಾ", "ಕೇ"),
        AppLanguage.ML to listOf("സൂ", "ച", "ചൊ", "ബു", "വ്യാ", "ശു", "ശ", "രാ", "കേ"),
        AppLanguage.PA to listOf("ਸੂ", "ਚੰ", "ਮੰ", "ਬੁੱ", "ਗੁ", "ਸ਼ੁ", "ਸ਼", "ਰਾ", "ਕੇ")
    )

    val lagnaShort: Map<AppLanguage, String> = mapOf(
        AppLanguage.EN to "Asc",
        AppLanguage.HI to "लग्न",
        AppLanguage.MR to "लग्न",
        AppLanguage.GU to "લગ્ન",
        AppLanguage.BN to "লগ্ন",
        AppLanguage.TA to "லக்",
        AppLanguage.TE to "లగ్న",
        AppLanguage.KN to "ಲಗ್ನ",
        AppLanguage.ML to "ലഗ്ന",
        AppLanguage.PA to "ਲਗਨ"
    )

    val rashis: Map<AppLanguage, List<String>> = mapOf(
        AppLanguage.EN to listOf("Aries", "Taurus", "Gemini", "Cancer", "Leo", "Virgo", "Libra", "Scorpio", "Sagittarius", "Capricorn", "Aquarius", "Pisces"),
        AppLanguage.HI to listOf("मेष", "वृषभ", "मिथुन", "कर्क", "सिंह", "कन्या", "तुला", "वृश्चिक", "धनु", "मकर", "कुंभ", "मीन"),
        AppLanguage.MR to listOf("मेष", "वृषभ", "मिथुन", "कर्क", "सिंह", "कन्या", "तुळ", "वृश्चिक", "धनु", "मकर", "कुंभ", "मीन"),
        AppLanguage.GU to listOf("મેષ", "વૃષભ", "મિથુન", "કર્ક", "સિંહ", "કન્યા", "તુલા", "વૃશ્ચિક", "ધનુ", "મકર", "કુંભ", "મીન"),
        AppLanguage.BN to listOf("মেষ", "বৃষ", "মিথুন", "কর্কট", "সিংহ", "কন্যা", "তুলা", "বৃশ্চিক", "ধনু", "মকর", "কুম্ভ", "মীন"),
        AppLanguage.TA to listOf("மேஷம்", "ரிஷபம்", "மிதுனம்", "கடகம்", "சிம்மம்", "கன்னி", "துலாம்", "விருச்சிகம்", "தனுசு", "மகரம்", "கும்பம்", "மீனம்"),
        AppLanguage.TE to listOf("మేషం", "వృషభం", "మిథునం", "కర్కాటకం", "సింహం", "కన్య", "తుల", "వృశ్చికం", "ధనుస్సు", "మకరం", "కుంభం", "మీనం"),
        AppLanguage.KN to listOf("ಮೇಷ", "ವೃಷಭ", "ಮಿಥುನ", "ಕರ್ಕಾಟಕ", "ಸಿಂಹ", "ಕನ್ಯಾ", "ತುಲಾ", "ವೃಶ್ಚಿಕ", "ಧನು", "ಮಕರ", "ಕುಂಭ", "ಮೀನ"),
        AppLanguage.ML to listOf("മേടം", "ഇടവം", "മിഥുനം", "കർക്കിടകം", "ചിങ്ങം", "കന്നി", "തുലാം", "വൃശ്ചികം", "ധനു", "മകരം", "കുംഭം", "മീനം"),
        AppLanguage.PA to listOf("ਮੇਖ", "ਬ੍ਰਿਖ", "ਮਿਥੁਨ", "ਕਰਕ", "ਸਿੰਘ", "ਕੰਨਿਆ", "ਤੁਲਾ", "ਬ੍ਰਿਸ਼ਚਕ", "ਧਨੁ", "ਮਕਰ", "ਕੁੰਭ", "ਮੀਨ")
    )

    val nakshatrasEn = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra",
        "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni",
        "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha",
        "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha",
        "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    )

    val nakshatrasHi = listOf(
        "अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशिरा", "आर्द्रा",
        "पुनर्वसु", "पुष्य", "अश्लेषा", "मघा", "पूर्वा फाल्गुनी", "उत्तरा फाल्गुनी",
        "हस्त", "चित्रा", "स्वाति", "विशाखा", "अनुराधा", "ज्येष्ठा",
        "मूल", "पूर्वाषाढ़ा", "उत्तराषाढ़ा", "श्रवण", "धनिष्ठा", "शतभिषा",
        "पूर्वाभाद्रपद", "उत्तराभाद्रपद", "रेवती"
    )

    val nakshatrasBn = listOf(
        "অশ্বিনী", "ভরণী", "কৃত্তিকা", "রোহিণী", "মৃগশিরা", "আর্দ্রা",
        "পুনর্বসু", "পুষ্যা", "অশ্লেষা", "মঘা", "পূর্বফল্গুনী", "উত্তরফল্গুনী",
        "হস্তা", "চিত্রা", "স্বাতী", "বিশাখা", "অনুরাধা", "জ্যেষ্ঠা",
        "মূলা", "পূর্বাষাঢ়া", "উত্তরাষাঢ়া", "শ্রবণা", "ধনিষ্ঠা", "শতভিষা",
        "পূর্বভাদ্রপদ", "উত্তরভাদ্রপদ", "রেবতী"
    )

    val nakshatrasTa = listOf(
        "அஸ்வினி", "பரணி", "கிருத்திகை", "ரோகிணி", "மிருகசீரிஷம்", "திருவாதிரை",
        "புனர்பூசம்", "பூசம்", "ஆயில்யம்", "மகம்", "பூரம்", "உத்திரம்",
        "ஹஸ்தம்", "சித்திரை", "சுவாதி", "விசாகம்", "அனுஷம்", "கேட்டை",
        "மூலம்", "பூராடம்", "உத்திராடம்", "திருவோணம்", "அவிட்டம்", "சதயம்",
        "பூரட்டாதி", "உத்திரட்டாதி", "ரேவதி"
    )

    val nakshatrasGu = listOf(
        "અશ્વિની", "ભરણી", "કૃત્તિકા", "રોહિણી", "મૃગશિરા", "આર્દ્રા",
        "પુનર્વસુ", "પુષ્ય", "આશ્લેષા", "મઘા", "પૂર્વા ફાલ્ગુની", "ઉત્તરા ફાલ્ગુની",
        "હસ્ત", "ચિત્રા", "સ્વાતિ", "વિશાખા", "અનુરાધા", "જ્યેષ્ઠા",
        "મૂળ", "પૂર્વાષાઢા", "ઉત્તરાષાઢા", "શ્રવણ", "ધનિષ્ઠા", "શતભિષા",
        "પૂર્વાભાદ્રપદ", "ઉત્તરાભાદ્રપદ", "રેવતી"
    )

    val nakshatrasPa = listOf(
        "ਅਸ਼ਵਨੀ", "ਭਰਣੀ", "ਕ੍ਰਿਤਿਕਾ", "ਰੋਹਿਣੀ", "ਮ੍ਰਿਗਸ਼ਿਰਾ", "ਆਰਦ੍ਰਾ",
        "ਪੁਨਰਵਸੂ", "ਪੁੱਸ਼", "ਅਸ਼ਲੇਸ਼ਾ", "ਮਘਾ", "ਪੂਰਵਾ ਫਾਲਗੁਨੀ", "ਉੱਤਰਾ ਫਾਲਗੁਨੀ",
        "ਹਸਤ", "ਚਿਤਰਾ", "ਸਵਾਤੀ", "ਵਿਸ਼ਾਖਾ", "ਅਨੁਰਾਧਾ", "ਜੇਠਾ",
        "ਮੂਲ", "ਪੂਰਵਾਸ਼ਾੜਾ", "ਉੱਤਰਾਸ਼ਾੜਾ", "ਸ਼੍ਰਵਣ", "ਧਨਿਸ਼ਠਾ", "ਸ਼ਤਭਿਸ਼ਾ",
        "ਪੂਰਵਾਭਾਦਰਪਦ", "ਉੱਤਰਾਭਾਦਰਪਦ", "ਰੇਵਤੀ"
    )

    val vaars: Map<AppLanguage, List<String>> = mapOf(
        AppLanguage.EN to listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"),
        AppLanguage.HI to listOf("रविवार", "सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार"),
        AppLanguage.MR to listOf("रविवार", "सोमवार", "मंगळवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार"),
        AppLanguage.GU to listOf("રવિવાર", "સોમવાર", "મંગળવાર", "બુધવાર", "ગુરુવાર", "શુક્રવાર", "શનિવાર"),
        AppLanguage.BN to listOf("রবিবার", "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার"),
        AppLanguage.TA to listOf("ஞாயிறு", "திங்கள்", "செவ்வாய்", "புதன்", "வியாழன்", "வெள்ளி", "சனி"),
        AppLanguage.TE to listOf("ఆదివారం", "సోమవారం", "మంగళవారం", "బుధవారం", "గురువారం", "శుక్రవారం", "శనివారం"),
        AppLanguage.KN to listOf("ಭಾನುವಾರ", "ಸೋಮವಾರ", "ಮಂಗಳವಾರ", "ಬುಧವಾರ", "ಗುರುವಾರ", "ಶುಕ್ರವಾರ", "ಶನಿವಾರ"),
        AppLanguage.ML to listOf("ഞായർ", "തിങ്കൾ", "ചൊവ്വ", "ബുധൻ", "വ്യാഴം", "വെള്ളി", "ശനി"),
        AppLanguage.PA to listOf("ਐਤਵਾਰ", "ਸੋਮਵਾਰ", "ਮੰਗਲਵਾਰ", "ਬੁੱਧਵਾਰ", "ਵੀਰਵਾਰ", "ਸ਼ੁੱਕਰਵਾਰ", "ਸ਼ਨੀਵਾਰ")
    )

    val tithisEn = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami", "Shashthi", "Saptami",
        "Ashtami", "Navami", "Dashami", "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Purnima/Amavasya"
    )

    val tithisHi = listOf(
        "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी", "षष्ठी", "सप्तमी",
        "अष्टमी", "नवमी", "दशमी", "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी", "पूर्णिमा/अमावस्या"
    )

    val yogasEn = listOf(
        "Vishkambha", "Priti", "Ayushman", "Saubhagya", "Shobhana", "Atiganda", "Sukarma",
        "Dhriti", "Shula", "Ganda", "Vriddhi", "Dhruva", "Vyaghata", "Harshana",
        "Vajra", "Siddhi", "Vyatipata", "Variyan", "Parigha", "Shiva", "Siddha",
        "Sadhya", "Shubha", "Shukla", "Brahma", "Indra", "Vaidhriti"
    )

    val karanasEn = listOf(
        "Bava", "Balava", "Kaulava", "Taitila", "Garaja", "Vanija", "Vishti",
        "Kimstughna", "Shakuni", "Chatushpada", "Nagava"
    )

    val choghadiya: Map<AppLanguage, List<String>> = mapOf(
        AppLanguage.EN to listOf("Amrit", "Shubh", "Labh", "Chal", "Rog", "Kaal", "Udveg"),
        AppLanguage.HI to listOf("अमृत", "शुभ", "लाभ", "चर", "रोग", "काल", "उद्वेग"),
        AppLanguage.MR to listOf("अमृत", "शुभ", "लाभ", "चर", "रोग", "काळ", "उद्वेग"),
        AppLanguage.GU to listOf("અમૃત", "શુભ", "લાભ", "ચલ", "રોગ", "કાળ", "ઉદ્વેગ"),
        AppLanguage.BN to listOf("অমৃত", "শুভ", "লাভ", "চর", "রোগ", "কাল", "উদ্বেগ"),
        AppLanguage.TA to listOf("அமிர்தம்", "சுபம்", "லாபம்", "சலம்", "ரோகம்", "காலம்", "உத்வேகம்"),
        AppLanguage.TE to listOf("అమృతం", "శుభం", "లాభం", "చరం", "రోగం", "కాలం", "ఉద్వేగం"),
        AppLanguage.KN to listOf("ಅಮೃತ", "ಶುಭ", "ಲಾಭ", "ಚರ", "ರೋಗ", "ಕಾಲ", "ಉದ್ವೇಗ"),
        AppLanguage.ML to listOf("അമൃതം", "ശുഭം", "ലാഭം", "ചരം", "രോഗം", "കാലം", "ഉദ്വേഗം"),
        AppLanguage.PA to listOf("ਅੰਮ੍ਰਿਤ", "ਸ਼ੁਭ", "ਲਾਭ", "ਚਰ", "ਰੋਗ", "ਕਾਲ", "ਉਦਵੇਗ")
    )

    val rashifalTipsEn = listOf(
        "Focus on clear communication at work. Evening brings peace with family and spiritual clarity.",
        "Financial decisions look steady today. Avoid impulsive spending and honor elder guidance.",
        "Creative ideas gain traction. A short journey or call from a friend uplifts your mood.",
        "Balance emotional energy with calm routines. Hydration and meditation keep vigor high.",
        "Leadership opportunities arise naturally. Share credit graciously to strengthen alliances.",
        "Organize pending tasks methodically. Attention to small details yields lasting reward.",
        "Harmony in partnerships shines today. Ideal moment for reconciliation and artistic pursuits.",
        "Deep focus helps solve a complex matter. Trust steady intuition over hasty opinions.",
        "Optimism guides new learning or travel plans. Keep promises practical and grounded.",
        "Discipline pays off visibly. Long-term career goals benefit from one focused step today.",
        "Innovative thinking attracts helpful allies. Stay open to fresh perspectives from peers.",
        "Compassion and reflection bring inner strength. Devote quiet time to prayer or creativity."
    )

    val rashifalTipsHi = listOf(
        "कार्यस्थल पर स्पष्ट संवाद रखें। शाम को परिवार के साथ शांति और मानसिक स्पष्टता मिलेगी।",
        "आर्थिक निर्णय आज संतुलित रहेंगे। अनावश्यक खर्च से बचें और बड़ों का मार्गदर्शन लें।",
        "रचनात्मक विचारों को गति मिलेगी। मित्र से बातचीत या छोटी यात्रा मन प्रसन्न करेगी।",
        "भावनात्मक ऊर्जा को शांत दिनचर्या से संतुलित करें। ध्यान और आराम स्वास्थ्य के लिए शुभ है।",
        "नेतृत्व के अवसर सहज रूप से सामने आएंगे। सहयोगियों का सम्मान करने से संबंध मजबूत होंगे।",
        "रुके हुए कार्यों को व्यवस्थित ढंग से पूरा करें। सूक्ष्म विवरण पर ध्यान लाभ देगा।",
        "साझेदारी और दांपत्य जीवन में सामंजस्य रहेगा। कला और सुलह के लिए उत्तम दिन है।",
        "गहन एकाग्रता से जटिल समस्या हल होगी। जल्दबाजी के बजाय धैर्य और विवेक रखें।",
        "ज्ञान और यात्रा से जुड़ी योजनाओं में उत्साह रहेगा। व्यावहारिक वादे ही करें।",
        "अनुशासन का सकारात्मक परिणाम मिलेगा। दीर्घकालिक लक्ष्य की ओर एक ठोस कदम बढ़ाएं।",
        "नए विचारों से शुभ सहयोगी जुड़ेंगे। सहकर्मियों के दृष्टिकोण का स्वागत करें।",
        "दया और आत्मचिंतन से आंतरिक शक्ति मिलेगी। साधना या सृजन के लिए समय निकालें।"
    )
}

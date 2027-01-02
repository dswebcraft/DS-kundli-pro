package com.example.data.content

import com.example.data.model.BabyNameEntry

object BabyNamesAndRemediesData {

    // 27 Nakshatras x 4 Pada starting syllables (108 total)
    val nakshatraSyllables: List<List<String>> = listOf(
        listOf("Chu", "Che", "Cho", "La"),      // Ashwini
        listOf("Li", "Lu", "Le", "Lo"),        // Bharani
        listOf("A", "E", "U", "Ea"),           // Krittika
        listOf("O", "Va", "Vi", "Vu"),         // Rohini
        listOf("Ve", "Vo", "Ka", "Ki"),        // Mrigashira
        listOf("Ku", "Gha", "Ng", "Chha"),     // Ardra
        listOf("Ke", "Ko", "Ha", "Hi"),        // Punarvasu
        listOf("Hu", "He", "Ho", "Da"),        // Pushya
        listOf("Di", "Du", "De", "Do"),        // Ashlesha
        listOf("Ma", "Mi", "Mu", "Me"),        // Magha
        listOf("Mo", "Ta", "Ti", "Tu"),        // Purva Phalguni
        listOf("Te", "To", "Pa", "Pi"),        // Uttara Phalguni
        listOf("Pu", "Sha", "Na", "Tha"),      // Hasta
        listOf("Pe", "Po", "Ra", "Ri"),        // Chitra
        listOf("Ru", "Re", "Ro", "Taa"),       // Swati
        listOf("Ti", "Tu", "Te", "To"),        // Vishakha
        listOf("Na", "Ni", "Nu", "Ne"),        // Anuradha
        listOf("No", "Ya", "Yi", "Yu"),        // Jyeshtha
        listOf("Ye", "Yo", "Bha", "Bhi"),      // Mula
        listOf("Bhu", "Dha", "Pha", "Dha"),    // Purva Ashadha
        listOf("Bhe", "Bho", "Ja", "Ji"),      // Uttara Ashadha
        listOf("Ju", "Je", "Jo", "Gha"),       // Shravana
        listOf("Ga", "Gi", "Gu", "Ge"),        // Dhanishta
        listOf("Go", "Sa", "Si", "Su"),        // Shatabhisha
        listOf("Se", "So", "Da", "Di"),        // Purva Bhadrapada
        listOf("Du", "Tha", "Jha", "Da"),      // Uttara Bhadrapada
        listOf("De", "Do", "Cha", "Chi")       // Revati
    )

    private val nameBank: List<BabyNameEntry> = listOf(
        BabyNameEntry("Aarav", "Peaceful, wise", "Boy"),
        BabyNameEntry("Advait", "Unique, non-dual", "Boy"),
        BabyNameEntry("Ansh", "Sacred portion", "Boy"),
        BabyNameEntry("Aryan", "Noble", "Boy"),
        BabyNameEntry("Atharv", "Lord Ganesha, first Veda", "Boy"),
        BabyNameEntry("Bhavya", "Grand, auspicious", "Boy"),
        BabyNameEntry("Chirag", "Guiding lamp", "Boy"),
        BabyNameEntry("Darsh", "Sight of the divine", "Boy"),
        BabyNameEntry("Devansh", "Part of God", "Boy"),
        BabyNameEntry("Dhruv", "Pole star, steadfast", "Boy"),
        BabyNameEntry("Gaurav", "Honor, pride", "Boy"),
        BabyNameEntry("Harsh", "Joy, happiness", "Boy"),
        BabyNameEntry("Ishaan", "Lord Shiva, Northeast", "Boy"),
        BabyNameEntry("Jai", "Victory", "Boy"),
        BabyNameEntry("Kabir", "Great saint & poet", "Boy"),
        BabyNameEntry("Kartik", "Courageous, festive month", "Boy"),
        BabyNameEntry("Keshav", "Lord Krishna", "Boy"),
        BabyNameEntry("Lakshya", "Clear goal", "Boy"),
        BabyNameEntry("Madhav", "Lord Krishna", "Boy"),
        BabyNameEntry("Manav", "Humane, noble soul", "Boy"),
        BabyNameEntry("Mohit", "Enchanted", "Boy"),
        BabyNameEntry("Naksh", "Moon, celestial feature", "Boy"),
        BabyNameEntry("Nihaal", "Blissful, content", "Boy"),
        BabyNameEntry("Omkar", "Sacred Om sound", "Boy"),
        BabyNameEntry("Parth", "Arjuna, focused", "Boy"),
        BabyNameEntry("Pranav", "Sacred syllable Om", "Boy"),
        BabyNameEntry("Raghav", "Lord Shri Ram", "Boy"),
        BabyNameEntry("Reyansh", "Ray of divine light", "Boy"),
        BabyNameEntry("Rishi", "Sage, wise seer", "Boy"),
        BabyNameEntry("Rohan", "Ascending, healing", "Boy"),
        BabyNameEntry("Rudra", "Lord Shiva", "Boy"),
        BabyNameEntry("Samarth", "Capable, strong", "Boy"),
        BabyNameEntry("Shaurya", "Bravery", "Boy"),
        BabyNameEntry("Siddharth", "One who achieves purpose", "Boy"),
        BabyNameEntry("Surya", "The radiant Sun", "Boy"),
        BabyNameEntry("Tanmay", "Deeply absorbed", "Boy"),
        BabyNameEntry("Tejas", "Brilliance, aura", "Boy"),
        BabyNameEntry("Vedant", "Essence of Vedas", "Boy"),
        BabyNameEntry("Vihaan", "Dawn of new era", "Boy"),
        BabyNameEntry("Vivaan", "Full of life, morning rays", "Boy"),
        BabyNameEntry("Yash", "Fame, glory", "Boy"),
        // Girls
        BabyNameEntry("Aadhya", "First power, Maa Durga", "Girl"),
        BabyNameEntry("Ananya", "Matchless, unique", "Girl"),
        BabyNameEntry("Anika", "Graceful, Maa Durga", "Girl"),
        BabyNameEntry("Anvi", "Compassionate goddess", "Girl"),
        BabyNameEntry("Avni", "Earth", "Girl"),
        BabyNameEntry("Bhavna", "Pure emotion", "Girl"),
        BabyNameEntry("Charvi", "Beautiful, graceful", "Girl"),
        BabyNameEntry("Diya", "Sacred lamp", "Girl"),
        BabyNameEntry("Gauri", "Radiant, Maa Parvati", "Girl"),
        BabyNameEntry("Harshita", "Joyful", "Girl"),
        BabyNameEntry("Ishita", "Desired, greatness", "Girl"),
        BabyNameEntry("Janhvi", "Sacred River Ganga", "Girl"),
        BabyNameEntry("Kavya", "Poetry in motion", "Girl"),
        BabyNameEntry("Kiara", "Bright light", "Girl"),
        BabyNameEntry("Lakshmi", "Goddess of prosperity", "Girl"),
        BabyNameEntry("Mahima", "Glory, grace", "Girl"),
        BabyNameEntry("Meera", "Devotee of Krishna", "Girl"),
        BabyNameEntry("Myra", "Beloved, auspicious", "Girl"),
        BabyNameEntry("Navya", "New, praiseworthy", "Girl"),
        BabyNameEntry("Niharika", "Dew drops, galaxy", "Girl"),
        BabyNameEntry("Pari", "Angelic", "Girl"),
        BabyNameEntry("Prisha", "God's beloved gift", "Girl"),
        BabyNameEntry("Radhika", "Prosperous, beloved", "Girl"),
        BabyNameEntry("Riya", "Graceful singer", "Girl"),
        BabyNameEntry("Saanvi", "Maa Lakshmi", "Girl"),
        BabyNameEntry("Shruti", "Sacred Vedic sound", "Girl"),
        BabyNameEntry("Siya", "Goddess Sita", "Girl"),
        BabyNameEntry("Sneha", "Affection, warmth", "Girl"),
        BabyNameEntry("Tanvi", "Delicate, graceful", "Girl"),
        BabyNameEntry("Trisha", "Aspiration", "Girl"),
        BabyNameEntry("Vaishnavi", "Devotee of Vishnu", "Girl"),
        BabyNameEntry("Vanya", "Gracious gift", "Girl"),
        BabyNameEntry("Vedika", "Sacred altar, knowledge", "Girl")
    )

    fun syllableFor(nakshatraIndex: Int, pada: Int): String {
        val list = nakshatraSyllables.getOrNull(nakshatraIndex.coerceIn(0, 26)) ?: return "A"
        return list.getOrNull((pada - 1).coerceIn(0, 3)) ?: list.first()
    }

    fun namesForSyllable(syllable: String): List<BabyNameEntry> {
        val prefix = syllable.lowercase().take(1)
        val exact = nameBank.filter { it.name.lowercase().startsWith(syllable.lowercase()) }
        if (exact.size >= 4) return exact
        return (exact + nameBank.filter { it.name.lowercase().startsWith(prefix) }).distinctBy { it.name }.take(8)
            .ifEmpty { nameBank.take(8) }
    }

    fun dailyRemediesForVaar(vaarIndex: Int): List<String> = when (vaarIndex % 7) {
        0 -> listOf(
            "Offer morning water (Arghya) to Surya Dev in a copper vessel",
            "Touch parents' or elders' feet for blessings",
            "Wear saffron, gold, or warm white today"
        )
        1 -> listOf(
            "Offer clean water or milk to Shivling and chant Om Namah Shivaya",
            "Avoid wasting water and keep speech gentle",
            "Spend 5 calm minutes in evening breathing meditation"
        )
        2 -> listOf(
            "Recite Hanuman Chalisa once with calm devotion",
            "Share jaggery or sweet fruit with someone",
            "Keep anger low and channel energy into focused action"
        )
        3 -> listOf(
            "Feed green leafy vegetables or soaked moong to cows",
            "Chant Om Gam Ganapataye Namah 11 times",
            "Organize workspace and clear pending messages"
        )
        4 -> listOf(
            "Apply a light turmeric/saffron tilak on forehead",
            "Offer water to banana/tulsi plant and honor teachers",
            "Read a few inspiring spiritual lines"
        )
        5 -> listOf(
            "Light a fragrant diya near the home temple",
            "Keep entrance and living room tidy & welcoming",
            "Offer white sweets or rice in quiet charity"
        )
        6 -> listOf(
            "Light a mustard-oil diya under a Peepal tree at dusk",
            "Treat helpers and workers with extra kindness",
            "Recite Shani Chalisa or Hanuman Chalisa"
        )
        else -> listOf("Light a morning diya", "Offer gratitude to elders", "Chant 11 sacred mantras")
    }

    fun vastuTipForBearing(degrees: Double): Pair<String, String> {
        val norm = ((degrees % 360.0) + 360.0) % 360.0
        return when {
            norm < 22.5 || norm >= 337.5 -> "North (Uttar)" to "Lord Kubera zone — ideal for Treasury, Office desk, and Career growth. Keep uncluttered & bright."
            norm < 67.5 -> "North-East (Ishan)" to "Most sacred zone — best for Mandir/Puja room, meditation & clean drinking water. Avoid heavy storage."
            norm < 112.5 -> "East (Purva)" to "Lord Surya zone — great for Main Entrance, morning sunlight, study & vitality."
            norm < 157.5 -> "South-East (Agni)" to "Fire element zone — ideal for Kitchen, stove (face East), and electrical appliances."
            norm < 202.5 -> "South (Dakshin)" to "Stability zone — keep heavy furniture here; avoid main entrance facing directly South if possible."
            norm < 247.5 -> "South-West (Nairutya)" to "Earth element zone — best for Master Bedroom, head toward South/East for restful sleep."
            norm < 292.5 -> "West (Paschim)" to "Varuna zone — ideal for Dining area, children's Study room, and gains/savings."
            else -> "North-West (Vayavya)" to "Air element zone — suited for Guest room, finished goods storage, and positive movement."
        }
    }

    fun numerologyMeaning(num: Int): Pair<String, String> = when (num) {
        1 -> "Sun (Surya)" to "Born leader, confident, original thinker. Best days: Sunday & Thursday."
        2 -> "Moon (Chandra)" to "Intuitive, gentle, creative peacemaker. Best days: Monday & Friday."
        3 -> "Jupiter (Guru)" to "Wise, optimistic teacher & communicator. Best days: Thursday & Tuesday."
        4 -> "Rahu" to "Practical builder, innovative & hardworking. Best days: Saturday & Sunday."
        5 -> "Mercury (Budh)" to "Quick-witted, adaptable business mind. Best days: Wednesday & Friday."
        6 -> "Venus (Shukra)" to "Charming, artistic, family-loving. Best days: Friday & Wednesday."
        7 -> "Ketu" to "Spiritual researcher, analytical & deep thinker. Best days: Monday & Thursday."
        8 -> "Saturn (Shani)" to "Disciplined achiever with lasting legacy. Best days: Saturday & Wednesday."
        9 -> "Mars (Mangal)" to "Courageous, generous & determined soul. Best days: Tuesday & Thursday."
        else -> "Sun" to "Balanced universal vibration."
    }

    fun reduceToSingleDigit(sum: Int): Int {
        var n = sum
        while (n > 9) {
            n = n.toString().sumOf { it.digitToIntOrNull() ?: 0 }
        }
        return if (n == 0) 9 else n
    }

    fun checkNumberCompatibility(rawInput: String, mulank: Int): Pair<Int, String> {
        val digits = rawInput.filter { it.isDigit() }
        if (digits.isEmpty()) return 0 to "Enter a mobile or vehicle number to check."
        val total = reduceToSingleDigit(digits.sumOf { it.digitToInt() })
        val friendly = mapOf(
            1 to setOf(1, 2, 3, 5, 9),
            2 to setOf(1, 2, 3, 5),
            3 to setOf(1, 2, 3, 5, 9),
            4 to setOf(5, 6, 8),
            5 to setOf(1, 2, 3, 5, 6),
            6 to setOf(4, 5, 6, 8),
            7 to setOf(1, 2, 5, 6),
            8 to setOf(4, 5, 6, 8),
            9 to setOf(1, 2, 3, 5, 9)
        )
        val verdict = when {
            total in (friendly[mulank] ?: emptySet()) -> "Lucky & Supportive ($total matches Mulank $mulank)"
            total == mulank -> "Very Strong Match ($total mirrors Mulank $mulank)"
            else -> "Neutral Vibration ($total with Mulank $mulank)"
        }
        return total to verdict
    }
}

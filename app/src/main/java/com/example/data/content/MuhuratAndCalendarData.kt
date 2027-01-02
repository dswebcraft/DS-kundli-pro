package com.example.data.content

import com.example.data.model.FestivalItem
import com.example.data.model.GrahanItem
import com.example.data.model.MuhuratDateItem

object MuhuratAndCalendarData {

    val muhuratCategories = listOf("All", "Marriage", "Griha Pravesh", "Vehicle", "Business", "Naming")

    val muhurat2027: List<MuhuratDateItem> = listOf(
        // Marriage (Vivah)
        MuhuratDateItem("Marriage", "22 Jan 2027", "Shukla Chaturdashi", "07:15 AM – 09:40 AM", "Punarvasu"),
        MuhuratDateItem("Marriage", "06 Feb 2027", "Krishna Amavasya", "08:05 AM – 10:30 AM", "Shravana"),
        MuhuratDateItem("Marriage", "14 Feb 2027", "Shukla Ashtami", "06:55 AM – 09:15 AM", "Rohini"),
        MuhuratDateItem("Marriage", "21 Feb 2027", "Shukla Purnima", "11:20 AM – 01:45 PM", "Magha"),
        MuhuratDateItem("Marriage", "19 Apr 2027", "Shukla Trayodashi", "07:10 AM – 09:50 AM", "Hasta"),
        MuhuratDateItem("Marriage", "27 Apr 2027", "Krishna Shashthi", "06:40 AM – 09:05 AM", "Mula"),
        MuhuratDateItem("Marriage", "14 May 2027", "Shukla Navami", "08:15 AM – 11:00 AM", "Uttara Phalguni"),
        MuhuratDateItem("Marriage", "26 May 2027", "Krishna Panchami", "07:05 AM – 09:30 AM", "Shravana"),
        MuhuratDateItem("Marriage", "18 Jun 2027", "Shukla Chaturdashi", "06:30 AM – 09:00 AM", "Anuradha"),
        MuhuratDateItem("Marriage", "17 Nov 2027", "Krishna Chaturthi", "07:35 AM – 10:15 AM", "Mrigashira"),
        MuhuratDateItem("Marriage", "24 Nov 2027", "Krishna Ekadashi", "08:20 AM – 10:50 AM", "Hasta"),
        MuhuratDateItem("Marriage", "04 Dec 2027", "Shukla Shashthi", "07:45 AM – 10:10 AM", "Dhanishta"),
        // Griha Pravesh
        MuhuratDateItem("Griha Pravesh", "25 Jan 2027", "Krishna Tritiya", "07:20 AM – 10:05 AM", "Uttara Phalguni"),
        MuhuratDateItem("Griha Pravesh", "12 Feb 2027", "Shukla Shashthi", "08:10 AM – 10:40 AM", "Revati"),
        MuhuratDateItem("Griha Pravesh", "18 Mar 2027", "Shukla Ekadashi", "06:50 AM – 09:35 AM", "Pushya"),
        MuhuratDateItem("Griha Pravesh", "16 Apr 2027", "Shukla Dashami", "07:00 AM – 09:45 AM", "Ashlesha"),
        MuhuratDateItem("Griha Pravesh", "20 May 2027", "Shukla Purnima", "06:45 AM – 09:20 AM", "Anuradha"),
        MuhuratDateItem("Griha Pravesh", "12 Nov 2027", "Shukla Trayodashi", "07:30 AM – 10:00 AM", "Revati"),
        MuhuratDateItem("Griha Pravesh", "08 Dec 2027", "Shukla Dashami", "08:05 AM – 10:35 AM", "Uttara Bhadrapada"),
        // Vehicle
        MuhuratDateItem("Vehicle", "15 Jan 2027", "Shukla Ashtami", "10:15 AM – 01:30 PM", "Ashwini"),
        MuhuratDateItem("Vehicle", "01 Feb 2027", "Krishna Dashami", "09:40 AM – 12:15 PM", "Anuradha"),
        MuhuratDateItem("Vehicle", "15 Mar 2027", "Shukla Ashtami", "08:30 AM – 11:20 AM", "Mrigashira"),
        MuhuratDateItem("Vehicle", "09 Apr 2027", "Shukla Tritiya", "09:15 AM – 12:30 PM", "Rohini"),
        MuhuratDateItem("Vehicle", "12 May 2027", "Shukla Saptami", "07:50 AM – 10:45 AM", "Pushya"),
        MuhuratDateItem("Vehicle", "29 Oct 2027", "Amavasya (Dhanteras)", "06:15 PM – 08:30 PM", "Hasta"),
        // Business Opening
        MuhuratDateItem("Business", "18 Jan 2027", "Shukla Ekadashi", "09:30 AM – 12:00 PM", "Rohini"),
        MuhuratDateItem("Business", "10 Feb 2027", "Shukla Chaturthi", "10:05 AM – 12:30 PM", "Uttara Bhadrapada"),
        MuhuratDateItem("Business", "16 Mar 2027", "Shukla Navami", "08:45 AM – 11:15 AM", "Punarvasu"),
        MuhuratDateItem("Business", "09 May 2027", "Akshaya Tritiya", "06:30 AM – 12:10 PM", "Rohini"),
        MuhuratDateItem("Business", "11 Oct 2027", "Vijayadashami", "07:10 AM – 11:45 AM", "Shravana"),
        MuhuratDateItem("Business", "29 Oct 2027", "Diwali Chopda Pujan", "06:20 PM – 08:40 PM", "Swati"),
        // Naming Ceremony (Naamkaran)
        MuhuratDateItem("Naming", "19 Jan 2027", "Shukla Dwadashi", "08:00 AM – 10:30 AM", "Mrigashira"),
        MuhuratDateItem("Naming", "14 Feb 2027", "Shukla Ashtami", "09:00 AM – 11:15 AM", "Rohini"),
        MuhuratDateItem("Naming", "24 Mar 2027", "Krishna Dwitiya", "08:20 AM – 10:50 AM", "Hasta"),
        MuhuratDateItem("Naming", "21 Apr 2027", "Krishna Pratipada", "07:45 AM – 10:15 AM", "Swati"),
        MuhuratDateItem("Naming", "16 May 2027", "Shukla Ekadashi", "08:15 AM – 10:40 AM", "Uttara Phalguni"),
        MuhuratDateItem("Naming", "18 Nov 2027", "Krishna Panchami", "08:30 AM – 11:00 AM", "Punarvasu")
    )

    val festivals2027: List<FestivalItem> = listOf(
        FestivalItem("Putrada Ekadashi", "18 Jan 2027", "Ekadashi", "Fasting for family blessings and clarity."),
        FestivalItem("Makar Sankranti / Pongal", "15 Jan 2027", "Festival", "Sun enters Makara (Capricorn); auspicious charity."),
        FestivalItem("Paush Purnima", "22 Jan 2027", "Purnima", "Holy bath, Satyanarayan katha & donation."),
        FestivalItem("Sankashti Chaturthi", "26 Jan 2027", "Chaturthi", "Evening moonrise Ganesh puja."),
        FestivalItem("Mauni Amavasya", "06 Feb 2027", "Amavasya", "Silence, Pitru Tarpan & charitable acts."),
        FestivalItem("Vasant Panchami", "11 Feb 2027", "Festival", "Saraswati Puja & auspicious new beginnings."),
        FestivalItem("Pradosh Vrat", "19 Feb 2027", "Pradosh", "Evening Lord Shiva worship during dusk."),
        FestivalItem("Maha Shivaratri", "06 Mar 2027", "Festival", "Night-long Shiv Abhishek & Om Namah Shivaya."),
        FestivalItem("Holika Dahan", "22 Mar 2027", "Festival", "Evening bonfire symbolizing victory of good."),
        FestivalItem("Holi (Rangwali)", "23 Mar 2027", "Festival", "Festival of colors, warmth & forgiveness."),
        FestivalItem("Chaitra Navratri / Gudi Padwa", "07 Apr 2027", "Festival", "Hindu New Year Vikram Samvat 2084."),
        FestivalItem("Ram Navami", "15 Apr 2027", "Festival", "Birth celebration of Lord Shri Ram."),
        FestivalItem("Hanuman Jayanti", "20 Apr 2027", "Purnima", "Recite Hanuman Chalisa & offer sindoor."),
        FestivalItem("Akshaya Tritiya", "09 May 2027", "Festival", "Ever-prosperous day for gold, charity & vows."),
        FestivalItem("Devshayani Ekadashi", "14 Jul 2027", "Ekadashi", "Chaturmas begins; spiritual discipline."),
        FestivalItem("Guru Purnima", "18 Jul 2027", "Purnima", "Honor teachers, mentors & elders."),
        FestivalItem("Raksha Bandhan", "17 Aug 2027", "Purnima", "Sibling bond ceremony."),
        FestivalItem("Janmashtami", "24 Aug 2027", "Festival", "Midnight birth festival of Lord Krishna."),
        FestivalItem("Ganesh Chaturthi", "04 Sep 2027", "Chaturthi", "Welcome Ganpati Bappa with modaks."),
        FestivalItem("Sharad Navratri Begins", "30 Sep 2027", "Festival", "Nine nights of Maa Durga worship."),
        FestivalItem("Dussehra (Vijayadashami)", "11 Oct 2027", "Festival", "Victory of dharma; auspicious new ventures."),
        FestivalItem("Karwa Chauth", "18 Oct 2027", "Chaturthi", "Fasting & moon worship for marital harmony."),
        FestivalItem("Dhanteras", "27 Oct 2027", "Festival", "Worship Lord Dhanvantari & Maa Lakshmi."),
        FestivalItem("Diwali (Deepavali)", "29 Oct 2027", "Amavasya", "Festival of lights & Lakshmi-Ganesh Puja."),
        FestivalItem("Chhath Puja", "04 Nov 2027", "Festival", "Sandhya & Usha Arghya to Surya Dev."),
        FestivalItem("Devutthana Ekadashi", "10 Nov 2027", "Ekadashi", "Tulsi Vivah & auspicious wedding season begins.")
    )

    val grahan2027: List<GrahanItem> = listOf(
        GrahanItem(
            title = "Annular Solar Eclipse (Surya Grahan)",
            dateStr = "06 Feb 2027",
            type = "Solar",
            sutakTime = "Not visible in India (No local Sutak)",
            peakTime = "09:29 PM IST (Global peak)",
            guidance = "Chant Gayatri Mantra peacefully; donate grains after eclipse ends globally."
        ),
        GrahanItem(
            title = "Penumbral Lunar Eclipse (Chandra Grahan)",
            dateStr = "20 Feb 2027",
            type = "Lunar",
            sutakTime = "Sutak not strictly applicable",
            peakTime = "04:43 AM IST (Peak)",
            guidance = "Keep meditation calm; avoid heavy late-night meals and offer prayers next morning."
        ),
        GrahanItem(
            title = "Total Solar Eclipse (Surya Grahan)",
            dateStr = "02 Aug 2027",
            type = "Solar",
            sutakTime = "02 Aug, 03:35 AM IST (12h prior)",
            peakTime = "03:36 PM IST (Partial visibility in W. India)",
            guidance = "Do's: Mantra japa, calm rest, Tulsi leaf in cooked food. Don'ts: Never look at Sun naked-eye, avoid cooking during peak."
        ),
        GrahanItem(
            title = "Penumbral Lunar Eclipse (Chandra Grahan)",
            dateStr = "17 Aug 2027",
            type = "Lunar",
            sutakTime = "Minimal Sutak (Penumbral)",
            peakTime = "12:43 PM IST (Daytime in India)",
            guidance = "Do's: Chant Om Namah Shivaya, practice kindness and donate white items like rice or milk."
        )
    )
}

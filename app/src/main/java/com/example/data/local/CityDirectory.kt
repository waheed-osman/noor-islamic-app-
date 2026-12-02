package com.example.data.local

import com.example.model.CityLocation

object CityDirectory {
    val cities: List<CityLocation> = listOf(
        CityLocation("مكة المكرمة", "Makkah", "La Mecque", "المملكة العربية السعودية", "Saudi Arabia", "Arabie saoudite", 21.4225, 39.8262, "Asia/Riyadh"),
        CityLocation("المدينة المنورة", "Madinah", "Médine", "المملكة العربية السعودية", "Saudi Arabia", "Arabie saoudite", 24.5247, 39.5692, "Asia/Riyadh"),
        CityLocation("الرياض", "Riyadh", "Riyad", "المملكة العربية السعودية", "Saudi Arabia", "Arabie saoudite", 24.7136, 46.6753, "Asia/Riyadh"),
        CityLocation("القاهرة", "Cairo", "Le Caire", "مصر", "Egypt", "Égypte", 30.0444, 31.2357, "Africa/Cairo"),
        CityLocation("الإسكندرية", "Alexandria", "Alexandrie", "مصر", "Egypt", "Égypte", 31.2001, 29.9187, "Africa/Cairo"),
        CityLocation("دبي", "Dubai", "Dubaï", "الإمارات", "UAE", "Émirats arabes unis", 25.2048, 55.2708, "Asia/Dubai"),
        CityLocation("الدوحة", "Doha", "Doha", "قطر", "Qatar", "Qatar", 25.2854, 51.5310, "Asia/Qatar"),
        CityLocation("الكويت", "Kuwait City", "Koweït", "الكويت", "Kuwait", "Koweït", 29.3759, 47.9774, "Asia/Kuwait"),
        CityLocation("عمّان", "Amman", "Amman", "الأردن", "Jordan", "Jordanie", 31.9454, 35.9284, "Asia/Amman"),
        CityLocation("القدس", "Jerusalem", "Jérusalem", "فلسطين", "Palestine", "Palestine", 31.7683, 35.2137, "Asia/Jerusalem"),
        CityLocation("بيروت", "Beirut", "Beyrouth", "لبنان", "Lebanon", "Liban", 33.8938, 35.5018, "Asia/Beirut"),
        CityLocation("الرباط", "Rabat", "Rabat", "المغرب", "Morocco", "Maroc", 34.0209, -6.8416, "Africa/Casablanca"),
        CityLocation("الدار البيضاء", "Casablanca", "Casablanca", "المغرب", "Morocco", "Maroc", 33.5731, -7.5898, "Africa/Casablanca"),
        CityLocation("الجزائر", "Algiers", "Alger", "الجزائر", "Algeria", "Algérie", 36.7538, 3.0588, "Africa/Algiers"),
        CityLocation("تونس", "Tunis", "Tunis", "تونس", "Tunisia", "Tunisie", 36.8065, 10.1815, "Africa/Tunis"),
        CityLocation("إسطنبول", "Istanbul", "Istanbul", "تركيا", "Turkey", "Turquie", 41.0082, 28.9784, "Europe/Istanbul"),
        CityLocation("كوالالمبور", "Kuala Lumpur", "Kuala Lumpur", "ماليزيا", "Malaysia", "Malaisie", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        CityLocation("جاكرتا", "Jakarta", "Jakarta", "إندونيسيا", "Indonesia", "Indonésie", -6.2088, 106.8456, "Asia/Jakarta"),
        CityLocation("كراتشي", "Karachi", "Karachi", "باكستان", "Pakistan", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        CityLocation("باريس", "Paris", "Paris", "فرنسا", "France", "France", 48.8566, 2.3522, "Europe/Paris"),
        CityLocation("ليون", "Lyon", "Lyon", "فرنسا", "France", "France", 45.7640, 4.8357, "Europe/Paris"),
        CityLocation("مرسيليا", "Marseille", "Marseille", "فرنسا", "France", "France", 43.2965, 5.3698, "Europe/Paris"),
        CityLocation("لندن", "London", "Londres", "المملكة المتحدة", "United Kingdom", "Royaume-Uni", 51.5074, -0.1278, "Europe/London"),
        CityLocation("نيويورك", "New York", "New York", "الولايات المتحدة", "United States", "États-Unis", 40.7128, -74.0060, "America/New_York"),
        CityLocation("تورونتو", "Toronto", "Toronto", "كندا", "Canada", "Canada", 43.6532, -79.3832, "America/Toronto")
    )

    fun nearestCity(latitude: Double, longitude: Double): CityLocation {
        return cities.minByOrNull { c ->
            val dLat = c.latitude - latitude
            val dLng = c.longitude - longitude
            dLat * dLat + dLng * dLng
        } ?: cities.first()
    }
}

package com.muslimhub.app.data.repository

import com.muslimhub.app.data.model.CityLocation

object WorldCities {
    val all: List<CityLocation> = listOf(
        // Saudi Arabia & Gulf
        CityLocation("makkah", "Makkah", "مكة المكرمة", "Saudi Arabia", "السعودية", 21.4225, 39.8262, "makkah"),
        CityLocation("madinah", "Madinah", "المدينة المنورة", "Saudi Arabia", "السعودية", 24.4672, 39.6112, "makkah"),
        CityLocation("riyadh", "Riyadh", "الرياض", "Saudi Arabia", "السعودية", 24.7136, 46.6753, "makkah"),
        CityLocation("jeddah", "Jeddah", "جدة", "Saudi Arabia", "السعودية", 21.4858, 39.1925, "makkah"),
        CityLocation("dammam", "Dammam", "الدمام", "Saudi Arabia", "السعودية", 26.4207, 50.0888, "makkah"),
        CityLocation("dubai", "Dubai", "دبي", "UAE", "الإمارات", 25.2048, 55.2708, "dubai"),
        CityLocation("abudhabi", "Abu Dhabi", "أبوظبي", "UAE", "الإمارات", 24.4539, 54.3773, "dubai"),
        CityLocation("sharjah", "Sharjah", "الشارقة", "UAE", "الإمارات", 25.3463, 55.4209, "dubai"),
        CityLocation("doha", "Doha", "الدوحة", "Qatar", "قطر", 25.2854, 51.5310, "qatar"),
        CityLocation("kuwait", "Kuwait City", "مدينة الكويت", "Kuwait", "الكويت", 29.3759, 47.9774, "kuwait"),
        CityLocation("manama", "Manama", "المنامة", "Bahrain", "البحرين", 26.2285, 50.5860, "makkah"),
        CityLocation("muscat", "Muscat", "مسقط", "Oman", "عمان", 23.5880, 58.3829, "makkah"),
        CityLocation("sanaa", "Sana'a", "صنعاء", "Yemen", "اليمن", 15.3694, 44.1910, "makkah"),

        // Egypt & Levant & Iraq
        CityLocation("cairo", "Cairo", "القاهرة", "Egypt", "مصر", 30.0444, 31.2357, "egyptian"),
        CityLocation("alexandria", "Alexandria", "الإسكندرية", "Egypt", "مصر", 31.2001, 29.9187, "egyptian"),
        CityLocation("giza", "Giza", "الجيزة", "Egypt", "مصر", 30.0131, 31.2089, "egyptian"),
        CityLocation("mansoura", "Mansoura", "المنصورة", "Egypt", "مصر", 31.0409, 31.3785, "egyptian"),
        CityLocation("aswan", "Aswan", "أسوان", "Egypt", "مصر", 24.0889, 32.8998, "egyptian"),
        CityLocation("jerusalem", "Jerusalem (Al-Quds)", "القدس", "Palestine", "فلسطين", 31.7683, 35.2137, "egyptian"),
        CityLocation("gaza", "Gaza", "غزة", "Palestine", "فلسطين", 31.5017, 34.4668, "egyptian"),
        CityLocation("amman", "Amman", "عمّان", "Jordan", "الأردن", 31.9454, 35.9284, "egyptian"),
        CityLocation("beirut", "Beirut", "بيروت", "Lebanon", "لبنان", 33.8938, 35.5018, "egyptian"),
        CityLocation("damascus", "Damascus", "دمشق", "Syria", "سوريا", 33.5138, 36.2765, "egyptian"),
        CityLocation("baghdad", "Baghdad", "بغداد", "Iraq", "العراق", 33.3152, 44.3661, "mwl"),

        // North Africa
        CityLocation("casablanca", "Casablanca", "الدار البيضاء", "Morocco", "المغرب", 33.5731, -7.5898, "mwl"),
        CityLocation("rabat", "Rabat", "الرباط", "Morocco", "المغرب", 34.0209, -6.8416, "mwl"),
        CityLocation("marrakesh", "Marrakesh", "مراكش", "Morocco", "المغرب", 31.6295, -7.9811, "mwl"),
        CityLocation("tunis", "Tunis", "تونس", "Tunisia", "تونس", 36.8065, 10.1815, "mwl"),
        CityLocation("algiers", "Algiers", "الجزائر", "Algeria", "الجزائر", 36.7538, 3.0588, "mwl"),
        CityLocation("tripoli", "Tripoli", "طرابلس", "Libya", "ليبيا", 32.8872, 13.1913, "egyptian"),
        CityLocation("khartoum", "Khartoum", "الخرطوم", "Sudan", "السودان", 15.5007, 32.5599, "egyptian"),

        // Turkey, South & Southeast Asia
        CityLocation("istanbul", "Istanbul", "إسطنبول", "Turkey", "تركيا", 41.0082, 28.9784, "turkey"),
        CityLocation("ankara", "Ankara", "أنقرة", "Turkey", "تركيا", 39.9334, 32.8597, "turkey"),
        CityLocation("karachi", "Karachi", "كراتشي", "Pakistan", "باكستان", 24.8607, 67.0011, "karachi"),
        CityLocation("lahore", "Lahore", "لاهور", "Pakistan", "باكستان", 31.5204, 74.3587, "karachi"),
        CityLocation("islamabad", "Islamabad", "إسلام آباد", "Pakistan", "باكستان", 33.6844, 73.0479, "karachi"),
        CityLocation("dhaka", "Dhaka", "دكا", "Bangladesh", "بنغلاديش", 23.8103, 90.4125, "karachi"),
        CityLocation("delhi", "New Delhi", "نيودلهي", "India", "الهند", 28.6139, 77.2090, "karachi"),
        CityLocation("mumbai", "Mumbai", "مومباي", "India", "الهند", 19.0760, 72.8777, "karachi"),
        CityLocation("hyderabad", "Hyderabad", "حيدر آباد", "India", "الهند", 17.3850, 78.4867, "karachi"),
        CityLocation("jakarta", "Jakarta", "جاكرتا", "Indonesia", "إندونيسيا", -6.2088, 106.8456, "singapore"),
        CityLocation("surabaya", "Surabaya", "سورابايا", "Indonesia", "إندونيسيا", -7.2575, 112.7521, "singapore"),
        CityLocation("kualalumpur", "Kuala Lumpur", "كوالالمبور", "Malaysia", "ماليزيا", 3.1390, 101.6869, "singapore"),
        CityLocation("singapore", "Singapore", "سنغافورة", "Singapore", "سنغافورة", 1.3521, 103.8198, "singapore"),

        // Europe
        CityLocation("london", "London", "لندن", "United Kingdom", "المملكة المتحدة", 51.5074, -0.1278, "mwl"),
        CityLocation("birmingham", "Birmingham", "برمنغهام", "United Kingdom", "المملكة المتحدة", 52.4862, -1.8904, "mwl"),
        CityLocation("manchester", "Manchester", "مانشستر", "United Kingdom", "المملكة المتحدة", 53.4808, -2.2426, "mwl"),
        CityLocation("paris", "Paris", "باريس", "France", "فرنسا", 48.8566, 2.3522, "mwl"),
        CityLocation("marseille", "Marseille", "مرسيليا", "France", "فرنسا", 43.2965, 5.3698, "mwl"),
        CityLocation("berlin", "Berlin", "برلين", "Germany", "ألمانيا", 52.5200, 13.4050, "mwl"),
        CityLocation("munich", "Munich", "ميونخ", "Germany", "ألمانيا", 48.1351, 11.5820, "mwl"),
        CityLocation("amsterdam", "Amsterdam", "أمستردام", "Netherlands", "هولندا", 52.3676, 4.9041, "mwl"),
        CityLocation("brussels", "Brussels", "بروكسل", "Belgium", "بلجيكا", 50.8503, 4.3517, "mwl"),
        CityLocation("madrid", "Madrid", "مدريد", "Spain", "إسبانيا", 40.4168, -3.7038, "mwl"),
        CityLocation("rome", "Rome", "روما", "Italy", "إيطاليا", 41.9028, 12.4964, "mwl"),
        CityLocation("stockholm", "Stockholm", "ستوكهولم", "Sweden", "السويد", 59.3293, 18.0686, "mwl"),
        CityLocation("oslo", "Oslo", "أوسلو", "Norway", "النرويج", 59.9139, 10.7522, "mwl"),
        CityLocation("moscow", "Moscow", "موسكو", "Russia", "روسيا", 55.7558, 37.6173, "mwl"),

        // Americas & Oceania
        CityLocation("newyork", "New York", "نيويورك", "United States", "الولايات المتحدة", 40.7128, -74.0060, "isna"),
        CityLocation("chicago", "Chicago", "شيكاغو", "United States", "الولايات المتحدة", 41.8781, -87.6298, "isna"),
        CityLocation("dearborn", "Dearborn", "ديربورن", "United States", "الولايات المتحدة", 42.3223, -83.1763, "isna"),
        CityLocation("houston", "Houston", "هيوستن", "United States", "الولايات المتحدة", 29.7604, -95.3698, "isna"),
        CityLocation("losangeles", "Los Angeles", "لوس أنجلوس", "United States", "الولايات المتحدة", 34.0522, -118.2437, "isna"),
        CityLocation("washington", "Washington, D.C.", "واشنطن", "United States", "الولايات المتحدة", 38.9072, -77.0369, "isna"),
        CityLocation("toronto", "Toronto", "تورنتو", "Canada", "كندا", 43.6532, -79.3832, "isna"),
        CityLocation("montreal", "Montreal", "مونتريال", "Canada", "كندا", 45.5017, -73.5673, "isna"),
        CityLocation("sydney", "Sydney", "سيدني", "Australia", "أستراليا", -33.8688, 151.2093, "mwl"),
        CityLocation("melbourne", "Melbourne", "ملبورن", "Australia", "أستراليا", -37.8136, 144.9631, "mwl"),
        CityLocation("tokyo", "Tokyo", "طوكيو", "Japan", "اليابان", 35.6762, 139.6503, "mwl")
    )
}

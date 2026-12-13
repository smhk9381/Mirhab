package com.example.quran

data class QuranAyah(
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabicText: String,
    val juz: Int,
    val page: Int,
    val hizbQuarter: Int,
    val hasSajda: Boolean
)

data class QuranSurah(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishTranslation: String,
    val revelationType: String,
    val ayahs: List<QuranAyah>
)

data class JuzEntry(
    val juzNumber: Int,
    val startSurah: Int,
    val startSurahName: String,
    val startAyah: Int,
    val firstArabicSnippet: String
)

data class QuranSearchHit(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val arabicText: String,
    val translationText: String?
)

data class AvailableTranslation(
    val editionId: String,
    val name: String,
    val language: String,
    val translator: String
)

data class ReciterProfile(
    val id: String,
    val name: String,
    val style: String,
    val cdnSlug: String
)

object QuranCatalogs {
    val availableTranslations = listOf(
        AvailableTranslation("en.sahih", "Saheeh International", "English", "Saheeh International"),
        AvailableTranslation("en.clearquran", "The Clear Quran", "English", "Dr. Mustafa Khattab"),
        AvailableTranslation("en.yusufali", "Yusuf Ali", "English", "Abdullah Yusuf Ali"),
        AvailableTranslation("en.pickthall", "Pickthall", "English", "Mohammed Marmaduke Pickthall"),
        AvailableTranslation("ur.jalandhry", "Fateh Muhammad Jalandhry", "Urdu", "Jalandhry"),
        AvailableTranslation("id.indonesian", "Bahasa Indonesia", "Indonesian", "Kemenag RI"),
        AvailableTranslation("fr.hamidullah", "Muhammad Hamidullah", "French", "Hamidullah"),
        AvailableTranslation("tr.diyanet", "Diyanet İşleri", "Turkish", "Diyanet")
    )

    val reciters = listOf(
        ReciterProfile("ar.alafasy", "Mishary Rashid Alafasy", "Murattal", "ar.alafasy"),
        ReciterProfile("ar.abdulbasitmurattal", "Abdul Basit Abdus Samad", "Murattal", "ar.abdulbasitmurattal"),
        ReciterProfile("ar.husary", "Mahmoud Khalil Al-Husary", "Muallim / Clear Tajweed", "ar.husary"),
        ReciterProfile("ar.shaatree", "Abu Bakr Al-Shatri", "Murattal", "ar.shaatree")
    )
}

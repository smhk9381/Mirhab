package com.example.data.local

import com.example.data.model.HabitCategory

object SeedCatalogs {

    val defaultGoodDeeds: List<HabitEntity> = listOf(
        HabitEntity(
            catalogKey = "quran_study",
            title = "Quran Study & Reading",
            description = "Read, reflect, or listen to verses of the Noble Quran",
            category = HabitCategory.QURAN_STUDY.name,
            targetCount = 1,
            unit = "session",
            isEnabled = true,
            isCustom = false
        ),
        HabitEntity(
            catalogKey = "morning_evening_adhkar",
            title = "Morning & Evening Adhkar",
            description = "Complete your daily remembrance via the built-in Zikr counter",
            category = HabitCategory.ZIKR_ADHKAR.name,
            targetCount = 1,
            unit = "session",
            isEnabled = true,
            isCustom = false
        ),
        HabitEntity(
            catalogKey = "refrain_tongue_gaze",
            title = "Refrained from Bad Deeds",
            description = "Guarded tongue from backbiting, harshness, and eyes from harm",
            category = HabitCategory.SELF_RESTRAINT.name,
            targetCount = 1,
            unit = "day",
            isEnabled = true,
            isCustom = false
        ),
        HabitEntity(
            catalogKey = "refrain_anger",
            title = "Controlled Anger & Showed Patience",
            description = "Responded with forbearance and calm during frustrating moments",
            category = HabitCategory.SELF_RESTRAINT.name,
            targetCount = 1,
            unit = "day",
            isEnabled = false,
            isCustom = false
        ),
        HabitEntity(
            catalogKey = "sunnah_rawatib",
            title = "Sunnah Rawatib Prayers",
            description = "Prayed the 12 daily voluntary Sunnah units around Salah",
            category = HabitCategory.SUNNAH.name,
            targetCount = 12,
            unit = "rak'ah",
            isEnabled = false,
            isCustom = false
        ),
        HabitEntity(
            catalogKey = "duha_prayer",
            title = "Duha (Forenoon) Prayer",
            description = "Offered at least 2 rak'ahs after sunrise before Dhuhr",
            category = HabitCategory.SUNNAH.name,
            targetCount = 2,
            unit = "rak'ah",
            isEnabled = false,
            isCustom = false
        ),
        HabitEntity(
            catalogKey = "tahajjud_witr",
            title = "Tahajjud / Night Prayer & Witr",
            description = "Stood in quiet night prayer or offered Witr before sleeping",
            category = HabitCategory.SUNNAH.name,
            targetCount = 1,
            unit = "session",
            isEnabled = false,
            isCustom = false
        ),
        HabitEntity(
            catalogKey = "daily_sadaqah",
            title = "Sadaqah & Act of Kindness",
            description = "Gave charity, helped someone, or offered a sincere smile",
            category = HabitCategory.CHARITY.name,
            targetCount = 1,
            unit = "act",
            isEnabled = true,
            isCustom = false
        ),
        HabitEntity(
            catalogKey = "honor_parents_family",
            title = "Honored Parents & Kinship",
            description = "Checked in on parents, served family, or made dua for them",
            category = HabitCategory.CHARITY.name,
            targetCount = 1,
            unit = "act",
            isEnabled = false,
            isCustom = false
        ),
        HabitEntity(
            catalogKey = "voluntary_fasting",
            title = "Voluntary Fasting (Mon/Thu)",
            description = "Observed a Sunnah fast for spiritual discipline",
            category = HabitCategory.FASTING.name,
            targetCount = 1,
            unit = "day",
            isEnabled = false,
            isCustom = false
        ),
        HabitEntity(
            catalogKey = "daily_istighfar",
            title = "Sincere Istighfar & Repentance",
            description = "Sought Allah's forgiveness mindfully throughout the day",
            category = HabitCategory.ZIKR_ADHKAR.name,
            targetCount = 1,
            unit = "session",
            isEnabled = false,
            isCustom = false
        ),
        HabitEntity(
            catalogKey = "guard_time",
            title = "Refrained from Time-Wasting",
            description = "Avoided mindless scrolling and used leisure purposefully",
            category = HabitCategory.SELF_RESTRAINT.name,
            targetCount = 1,
            unit = "day",
            isEnabled = false,
            isCustom = false
        )
    )

    val authenticAzkaarCatalog: List<AzkaarEntity> = listOf(
        AzkaarEntity(
            catalogKey = "subhanallah_33",
            title = "SubhanAllah (Tasbih)",
            arabicText = "سُبْحَانَ اللَّهِ",
            transliteration = "SubhanAllah",
            translation = "Glory be to Allah (far removed is He from every imperfection).",
            sourceReference = "Sahih Muslim 597 (After Salah)",
            category = "After Salah",
            dailyTarget = 33,
            isCustom = false,
            isFavorite = true
        ),
        AzkaarEntity(
            catalogKey = "alhamdulillah_33",
            title = "Alhamdulillah (Tahmid)",
            arabicText = "الْحَمْدُ لِلَّهِ",
            transliteration = "Alhamdulillah",
            translation = "All praise and gratitude belong to Allah.",
            sourceReference = "Sahih Muslim 597 (After Salah)",
            category = "After Salah",
            dailyTarget = 33,
            isCustom = false,
            isFavorite = true
        ),
        AzkaarEntity(
            catalogKey = "allahu_akbar_34",
            title = "Allahu Akbar (Takbir)",
            arabicText = "اللَّهُ أَكْبَرُ",
            transliteration = "Allahu Akbar",
            translation = "Allah is the Greatest.",
            sourceReference = "Sahih Muslim 597 (After Salah)",
            category = "After Salah",
            dailyTarget = 34,
            isCustom = false,
            isFavorite = true
        ),
        AzkaarEntity(
            catalogKey = "astaghfirullah_100",
            title = "Astaghfirullah (Istighfar)",
            arabicText = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
            transliteration = "Astaghfirullah al-'Azim wa atubu ilayh",
            translation = "I seek forgiveness from Allah the Almighty and repent to Him.",
            sourceReference = "Sahih al-Bukhari 6307 & Sahih Muslim 2702",
            category = "Daily Remembrance",
            dailyTarget = 100,
            isCustom = false,
            isFavorite = true
        ),
        AzkaarEntity(
            catalogKey = "subhanallahi_wa_bihamdihi_100",
            title = "SubhanAllahi wa bihamdihi",
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "SubhanAllahi wa bihamdihi",
            translation = "Glory be to Allah and praise Him.",
            sourceReference = "Sahih al-Bukhari 6405 & Sahih Muslim 2691",
            category = "Morning & Evening",
            dailyTarget = 100,
            isCustom = false
        ),
        AzkaarEntity(
            catalogKey = "subhanallahil_azim_33",
            title = "Two Light Words on the Tongue",
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            transliteration = "SubhanAllahi wa bihamdihi, SubhanAllahil-'Azim",
            translation = "Glory be to Allah and praise Him; Glory be to Allah, the Supreme.",
            sourceReference = "Sahih al-Bukhari 6406",
            category = "Daily Remembrance",
            dailyTarget = 33,
            isCustom = false
        ),
        AzkaarEntity(
            catalogKey = "tahlil_100",
            title = "Kalimah Tawhid (Tahlil)",
            arabicText = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "La ilaha illallahu wahdahu la sharika lahu, lahul-mulku wa lahul-hamdu wa huwa 'ala kulli shay'in qadir",
            translation = "There is no deity worthy of worship except Allah alone without partner; to Him belongs dominion and praise, and He is over all things competent.",
            sourceReference = "Sahih al-Bukhari 3293 & Sahih Muslim 2691",
            category = "Daily Remembrance",
            dailyTarget = 100,
            isCustom = false
        ),
        AzkaarEntity(
            catalogKey = "hawqalah_33",
            title = "Hawqalah (Treasure of Paradise)",
            arabicText = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "La hawla wa la quwwata illa billah",
            translation = "There is no might nor power except through Allah.",
            sourceReference = "Sahih al-Bukhari 4205 & Sahih Muslim 2704",
            category = "Strength & Relief",
            dailyTarget = 33,
            isCustom = false
        ),
        AzkaarEntity(
            catalogKey = "salawat_10",
            title = "Salawat upon the Prophet ﷺ",
            arabicText = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
            transliteration = "Allahumma salli wa sallim 'ala nabiyyina Muhammad",
            translation = "O Allah, send peace and blessings upon our Prophet Muhammad.",
            sourceReference = "Sahih Muslim 408 / At-Tabarani (Hisn al-Muslim)",
            category = "Morning & Evening",
            dailyTarget = 10,
            isCustom = false
        ),
        AzkaarEntity(
            catalogKey = "sayyidul_istighfar",
            title = "Sayyidul Istighfar",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ خَلَقْتَنِي وَأَنَا عَبْدُكَ وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allahumma Anta Rabbi la ilaha illa Anta, khalaqtani wa ana 'abduka...",
            translation = "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant... forgive me, for none forgives sins except You.",
            sourceReference = "Sahih al-Bukhari 6306",
            category = "Morning & Evening",
            dailyTarget = 1,
            isCustom = false
        ),
        AzkaarEntity(
            catalogKey = "hasbunallah_7",
            title = "HasbunAllah (Trust in Allah)",
            arabicText = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            transliteration = "HasbunAllahu wa ni'mal-Wakil",
            translation = "Allah is sufficient for us, and He is the best Disposer of affairs.",
            sourceReference = "Sahih al-Bukhari 4563 & Hisn al-Muslim",
            category = "Strength & Relief",
            dailyTarget = 7,
            isCustom = false
        ),
        AzkaarEntity(
            catalogKey = "raditu_billahi_3",
            title = "Contentment in Faith",
            arabicText = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا",
            transliteration = "Raditu billahi Rabban, wa bil-Islami dinan, wa bi-Muhammadin nabiyya",
            translation = "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad as my Prophet.",
            sourceReference = "Abu Dawud 5072 & Ahmad (Hisn al-Muslim)",
            category = "Morning & Evening",
            dailyTarget = 3,
            isCustom = false
        )
    )
}

package com.example.data

import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.math.max

enum class AddictionCategoryGroup(
    val key: String,
    val badge: String,
    val titleEn: String,
    val titleRoman: String,
    val titleUrdu: String,
    val descEn: String,
    val descRoman: String,
    val descUrdu: String
) {
    SEXUAL_DIGITAL(
        key = "sexual_digital",
        badge = "A",
        titleEn = "Sexual & Digital Addictions",
        titleRoman = "Sexual aur Digital Aadatein",
        titleUrdu = "جنسی اور ڈیجیٹل عادات",
        descEn = "Chastity protection, screen boundaries, urge surfing & digital discipline.",
        descRoman = "Nazar ki hifazat, screen limits, aur urge control.",
        descUrdu = "نگاہ کی حفاظت، اسکرین کی حدود اور نفسانی تقاضوں پر قابو۔"
    ),
    SUBSTANCE(
        key = "substance",
        badge = "B",
        titleEn = "Substance Addictions",
        titleRoman = "Nasha / Substance Aadatein",
        titleUrdu = "نشہ آور اشیاء کی عادات",
        descEn = "4Ds craving-delay protocol, physical recovery & medical safety care.",
        descRoman = "4Ds craving protocol, sehat ki bahali aur ehtiyat.",
        descUrdu = "طلب کو ٹالنے کا طریقہ، جسمانی بحالی اور طبی احتیاط۔"
    ),
    BEHAVIORAL(
        key = "behavioral",
        badge = "C",
        titleEn = "Behavioral Addictions",
        titleRoman = "Behavioral Aadatein",
        titleUrdu = "طرزِ عمل کی عادات",
        descEn = "Financial guardrails, cooling-off rules, mindful eating & impulse balance.",
        descRoman = "Paison ka tahaffuz, sabar aur balanced routine.",
        descUrdu = "مالی حفاظت، وقفی قاعدہ، متوازن غذا اور خود پر قابو۔"
    ),
    OTHER_HABITS(
        key = "other_habits",
        badge = "D",
        titleEn = "Other Harmful Habits",
        titleRoman = "Deegar Nuqsandeh Aadatein",
        titleUrdu = "دیگر نقصان دہ عادات",
        descEn = "2-minute focus rules, Sunnah anger pause & cognitive reframing.",
        descRoman = "Waqt ki qadar, gusse par qabu aur musbat soch.",
        descUrdu = "ٹال مٹول سے نجات، غصے پر قابو اور مثبت سوچ۔"
    );

    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU, AppLanguage.ARABIC -> titleUrdu
        AppLanguage.ROMAN_URDU -> titleRoman
        else -> titleEn
    }

    fun localizedDesc(language: AppLanguage): String = when (language) {
        AppLanguage.URDU, AppLanguage.ARABIC -> descUrdu
        AppLanguage.ROMAN_URDU -> descRoman
        else -> descEn
    }

    companion object {
        fun fromKey(key: String): AddictionCategoryGroup =
            entries.firstOrNull { it.key == key } ?: OTHER_HABITS
    }
}

enum class StruggleLevel(
    val key: String,
    val labelEn: String,
    val labelRoman: String,
    val labelUrdu: String
) {
    MILD("mild", "Mild", "Halka", "ہلکا"),
    MODERATE("moderate", "Moderate", "Darmiyana", "درمیانہ"),
    HIGH("high", "High", "Zyada", "زیادہ"),
    SEVERE("severe", "Severe", "Shadeed", "شدید");

    fun localizedLabel(language: AppLanguage): String = when (language) {
        AppLanguage.URDU, AppLanguage.ARABIC -> labelUrdu
        AppLanguage.ROMAN_URDU -> labelRoman
        else -> labelEn
    }

    companion object {
        fun fromKey(key: String): StruggleLevel =
            entries.firstOrNull { it.key == key } ?: MODERATE
    }
}

enum class SpiritualFocus(
    val key: String,
    val titleEn: String,
    val titleRoman: String,
    val titleUrdu: String,
    val descEn: String
) {
    PATIENCE_HOPE(
        key = "patience_hope",
        titleEn = "Quran: Patience & Hope",
        titleRoman = "Quran: Sabr aur Umeed",
        titleUrdu = "قرآن: صبر اور امید",
        descEn = "Daily verses on Allah's mercy, ease after hardship, and steadfastness."
    ),
    ISTIGHFAR_DHIKR(
        key = "istighfar_dhikr",
        titleEn = "Istighfar & Daily Dhikr",
        titleRoman = "Istighfar aur Rozana Zikr",
        titleUrdu = "استغفار اور روزانہ ذکر",
        descEn = "Gentle reminders for seeking forgiveness, Tasbih, and heart tranquility."
    ),
    PRAYER_DISCIPLINE(
        key = "prayer_discipline",
        titleEn = "5 Daily Prayers & Good Deeds",
        titleRoman = "5 Namazein aur Nekiyan",
        titleUrdu = "پانچ نمازیں اور نیکیاں",
        descEn = "Prayer check-ins, guarding Fajr/Isha, and practical daily acts of goodness."
    ),
    SEERAH_WISDOM(
        key = "seerah_wisdom",
        titleEn = "Seerah & Tazkiyah Lessons",
        titleRoman = "Seerat aur Islah-e-Nafs",
        titleUrdu = "سیرتِ نبوی ﷺ اور تزکیہ نفس",
        descEn = "Prophetic self-control, lowering the gaze, and Islamic character lessons."
    );

    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU, AppLanguage.ARABIC -> titleUrdu
        AppLanguage.ROMAN_URDU -> titleRoman
        else -> titleEn
    }

    companion object {
        fun fromKey(key: String): SpiritualFocus =
            entries.firstOrNull { it.key == key } ?: PATIENCE_HOPE
    }
}

data class AddictionCatalogItem(
    val id: String,
    val category: AddictionCategoryGroup,
    val titleEn: String,
    val titleRoman: String,
    val titleUrdu: String
) {
    fun localizedTitle(language: AppLanguage): String = when (language) {
        AppLanguage.URDU, AppLanguage.ARABIC -> titleUrdu
        AppLanguage.ROMAN_URDU -> titleRoman
        else -> titleEn
    }
}

data class UserAddictionTracker(
    val id: String,
    val title: String,
    val categoryGroup: String,
    val struggleLevel: String = StruggleLevel.MODERATE.key,
    val goalDays: Int = 30,
    val goalNote: String = "",
    val streakStartMillis: Long = System.currentTimeMillis(),
    val bestStreakDays: Int = 0,
    val cleanCheckInDates: List<String> = emptyList(),
    val relapseCount: Int = 0,
    val isCustom: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val category: AddictionCategoryGroup
        get() = AddictionCategoryGroup.fromKey(categoryGroup)

    val level: StruggleLevel
        get() = StruggleLevel.fromKey(struggleLevel)

    fun currentCleanDays(nowMillis: Long = System.currentTimeMillis()): Int {
        val elapsedDays = max(0L, (nowMillis - streakStartMillis) / 86_400_000L).toInt()
        return max(elapsedDays, cleanCheckInDates.size)
    }

    fun progressFraction(nowMillis: Long = System.currentTimeMillis()): Float {
        val safeGoal = max(1, goalDays)
        return (currentCleanDays(nowMillis).toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    }
}

data class PrivateJournalEntry(
    val entryId: String,
    val date: String = todayStr(),
    val mood: String = "Steady",
    val urgeIntensity: Int = 3,
    val title: String = "",
    val reflection: String = "",
    val gratitude: String = "",
    val linkedAddictionId: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class CategoryRecoveryStrategy(
    val category: AddictionCategoryGroup,
    val headlineEn: String,
    val headlineRoman: String,
    val headlineUrdu: String,
    val actionStepsEn: List<String>,
    val emergencyProtocolEn: String,
    val safetyNoteEn: String? = null
) {
    fun localizedHeadline(language: AppLanguage): String = when (language) {
        AppLanguage.URDU, AppLanguage.ARABIC -> headlineUrdu
        AppLanguage.ROMAN_URDU -> headlineRoman
        else -> headlineEn
    }
}

object AddictionCatalog {
    val allItems: List<AddictionCatalogItem> = listOf(
        // A. Sexual and Digital Addictions
        AddictionCatalogItem("masturbation", AddictionCategoryGroup.SEXUAL_DIGITAL, "Masturbation addiction", "Khud-lazzati ki aadat", "خود لذتی کی عادت"),
        AddictionCatalogItem("pornography", AddictionCategoryGroup.SEXUAL_DIGITAL, "Pornography addiction", "Fahash mawad ki aadat", "فحش مواد دیکھنے کی عادت"),
        AddictionCatalogItem("excessive_sexual_content", AddictionCategoryGroup.SEXUAL_DIGITAL, "Excessive sexual content consumption", "Ghair-akhlaqi content ki lat", "غیر اخلاقی مواد کی لت"),
        AddictionCatalogItem("compulsive_sexual", AddictionCategoryGroup.SEXUAL_DIGITAL, "Compulsive sexual behaviors", "Be-qabu shahwani rawaiye", "بے قابو شہوانی رویے"),
        AddictionCatalogItem("social_media", AddictionCategoryGroup.SEXUAL_DIGITAL, "Social media addiction", "Social media ki lat", "سوشل میڈیا کی لت"),
        AddictionCatalogItem("excessive_phone", AddictionCategoryGroup.SEXUAL_DIGITAL, "Excessive mobile phone usage", "Mobile phone ka be-ja istemal", "موبائل فون کا بے جا استعمال"),
        AddictionCatalogItem("gaming", AddictionCategoryGroup.SEXUAL_DIGITAL, "Gaming addiction", "Gaming ki lat", "گیمنگ کی لت"),
        AddictionCatalogItem("internet", AddictionCategoryGroup.SEXUAL_DIGITAL, "Internet addiction", "Internet ki be-qabu aadat", "انٹرنیٹ کی لت"),

        // B. Substance Addictions
        AddictionCatalogItem("smoking", AddictionCategoryGroup.SUBSTANCE, "Smoking and cigarettes", "Cigarette / tambaku noshi", "سگریٹ نوشی"),
        AddictionCatalogItem("vaping", AddictionCategoryGroup.SUBSTANCE, "Vaping and nicotine", "Vape aur nicotine", "ویپ اور نکوٹین"),
        AddictionCatalogItem("drug_addiction", AddictionCategoryGroup.SUBSTANCE, "Drug addiction", "Manshiyat ki lat", "منشیات کی لت"),
        AddictionCatalogItem("alcohol", AddictionCategoryGroup.SUBSTANCE, "Alcohol addiction", "Sharab noshi", "شراب نوشی"),
        AddictionCatalogItem("prescription_misuse", AddictionCategoryGroup.SUBSTANCE, "Prescription medication misuse", "Dawaon ka ghalat istemal", "نسخہ جاتی ادویات کا غلط استعمال"),

        // C. Behavioral Addictions
        AddictionCatalogItem("gambling", AddictionCategoryGroup.BEHAVIORAL, "Gambling and betting", "Jua aur shart lagana", "جوا اور شرط لگانا"),
        AddictionCatalogItem("sports_betting", AddictionCategoryGroup.BEHAVIORAL, "Sports betting", "Khelon par jua", "کھیلوں پر جوا"),
        AddictionCatalogItem("online_betting", AddictionCategoryGroup.BEHAVIORAL, "Online betting", "Online jua / betting apps", "آن لائن جوا"),
        AddictionCatalogItem("compulsive_shopping", AddictionCategoryGroup.BEHAVIORAL, "Compulsive shopping", "Be-qabu kharidari", "بے قابو خریداری"),
        AddictionCatalogItem("unhealthy_eating", AddictionCategoryGroup.BEHAVIORAL, "Unhealthy eating patterns", "Be-waqt aur nuqsandeh khana", "غیر صحت بخش خوراک"),
        AddictionCatalogItem("binge_eating", AddictionCategoryGroup.BEHAVIORAL, "Binge eating", "Had se zyada khane ki aadat", "حد سے زیادہ کھانے کی عادت"),
        AddictionCatalogItem("excessive_entertainment", AddictionCategoryGroup.BEHAVIORAL, "Excessive entertainment consumption", "Dramas / videos mein waqt zaya karna", "تفریح میں وقت ضائع کرنا"),

        // D. Other Harmful Habits
        AddictionCatalogItem("procrastination", AddictionCategoryGroup.OTHER_HABITS, "Procrastination", "Kaam kal par talna", "ٹال مٹول"),
        AddictionCatalogItem("excessive_screen_time", AddictionCategoryGroup.OTHER_HABITS, "Excessive screen time", "Zyada screen time", "زیادہ اسکرین ٹائم"),
        AddictionCatalogItem("anger_management", AddictionCategoryGroup.OTHER_HABITS, "Anger management", "Gusse par qabu na rehna", "غصے پر قابو"),
        AddictionCatalogItem("negative_thinking", AddictionCategoryGroup.OTHER_HABITS, "Negative thinking patterns", "Manfi aur mayoos soch", "منفی سوچ کے انداز")
    )

    fun byCategory(group: AddictionCategoryGroup): List<AddictionCatalogItem> =
        allItems.filter { it.category == group }

    fun createTrackerFromCatalog(
        item: AddictionCatalogItem,
        language: AppLanguage,
        struggleLevel: StruggleLevel = StruggleLevel.MODERATE,
        goalDays: Int = 30
    ): UserAddictionTracker = UserAddictionTracker(
        id = item.id,
        title = item.localizedTitle(language),
        categoryGroup = item.category.key,
        struggleLevel = struggleLevel.key,
        goalDays = goalDays
    )

    fun createCustomTracker(
        customName: String,
        struggleLevel: StruggleLevel = StruggleLevel.MODERATE,
        goalDays: Int = 30
    ): UserAddictionTracker {
        val cleaned = customName.trim()
        val slug = cleaned.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(36)
            .ifBlank { "custom_${System.currentTimeMillis()}" }
        return UserAddictionTracker(
            id = "custom_$slug",
            title = cleaned,
            categoryGroup = AddictionCategoryGroup.OTHER_HABITS.key,
            struggleLevel = struggleLevel.key,
            goalDays = goalDays,
            isCustom = true
        )
    }
}

object AddictionStrategiesLibrary {
    fun strategyFor(
        category: AddictionCategoryGroup,
        level: StruggleLevel = StruggleLevel.MODERATE,
        itemId: String = ""
    ): CategoryRecoveryStrategy {
        val intensityTip = when (level) {
            StruggleLevel.MILD -> "Start with consistent evening wind-down checkpoints."
            StruggleLevel.MODERATE -> "Pair daily tracking with strict trigger removal."
            StruggleLevel.HIGH -> "Activate phone-free bedroom rules and morning accountability."
            StruggleLevel.SEVERE -> "Use hourly urge-delay check-ins and lean on trusted human support."
        }
        return when (category) {
            AddictionCategoryGroup.SEXUAL_DIGITAL -> CategoryRecoveryStrategy(
                category = category,
                headlineEn = "Protect Private Space & Guard the Gaze",
                headlineRoman = "Tanhai aur Nazar ki Hifazat",
                headlineUrdu = "تنہائی اور نگاہ کی حفاظت کا نظام",
                actionStepsEn = listOf(
                    "Leave your phone charging outside the bedroom after sleep cutoff.",
                    "Unfollow provocative feeds and enable DNS/content filters today.",
                    "When urges hit, stand up immediately, make fresh Wudu, and move to a shared room.",
                    intensityTip
                ),
                emergencyProtocolEn = "5-Minute Rule: Open Panic Shield, breathe slowly for 10 counts, and step away from all screens."
            )
            AddictionCategoryGroup.SUBSTANCE -> CategoryRecoveryStrategy(
                category = category,
                headlineEn = "Ride the Craving Wave & Heal the Body",
                headlineRoman = "Talab ki Lehar Par Qabu aur Sehat",
                headlineUrdu = "طلب کی لہر کو توڑنا اور جسمانی بحالی",
                actionStepsEn = listOf(
                    "Use the 4Ds: Delay 10 minutes, Deep breathe, Drink cold water, Distract with a walk.",
                    "Clear cues (lighters, vapes, extra pills, bottles) out of arm's reach.",
                    "Track physical withdrawal wins—sleep quality, lung clarity, steady heart rate.",
                    intensityTip
                ),
                emergencyProtocolEn = "Cravings peak within 10–15 minutes. Drink a glass of water, chew miswak/gum, and step outdoors.",
                safetyNoteEn = if (itemId in setOf("alcohol", "drug_addiction", "prescription_misuse")) {
                    "Medical Safety Note: Sudden withdrawal from alcohol, opioids, or prescription sedatives can be dangerous—consult a physician or recovery clinic for safe tapering."
                } else {
                    "Tip: Consider talking to a pharmacist or doctor if nicotine withdrawal interrupts sleep or work."
                }
            )
            AddictionCategoryGroup.BEHAVIORAL -> CategoryRecoveryStrategy(
                category = category,
                headlineEn = "Break the Impulse Loop & Cool Down",
                headlineRoman = "Jazbati Faislon par Thanda Waqfa",
                headlineUrdu = "فوری خواہش اور جذباتی فیصلوں پر توقف",
                actionStepsEn = listOf(
                    if (itemId.contains("bet") || itemId == "gambling" || itemId == "compulsive_shopping") {
                        "Uninstall betting/shopping apps, remove saved cards, and apply a 48-hour purchase wait rule."
                    } else {
                        "Plan balanced meals/entertainment windows ahead of time instead of reactive boredom scrolling."
                    },
                    "Identify the HALT trigger first (Hungry, Angry, Lonely, Tired).",
                    "Celebrate money saved, calm digestion, or peaceful evenings in your private journal.",
                    intensityTip
                ),
                emergencyProtocolEn = "Pause for 48 hours before spending or logging in. Open Private Journal and write what emotion triggered the impulse."
            )
            AddictionCategoryGroup.OTHER_HABITS -> CategoryRecoveryStrategy(
                category = category,
                headlineEn = "Micro-Discipline, Sunnah Calm & Action",
                headlineRoman = "Chhota Qadam, Sabar aur Amal",
                headlineUrdu = "چھوٹے عملی قدم، صبر اور سیرتِ نبوی ﷺ",
                actionStepsEn = listOf(
                    if (itemId == "anger_management") {
                        "Follow the Sunnah anger cure: say A'udhu billah, sit down (or lie down), and make Wudu."
                    } else {
                        "Use the 2-Minute Rule: commit to just 2 focused minutes on a delayed task without perfectionism."
                    },
                    "Replace negative self-talk with Istighfar and realistic gratitude (Shukr).",
                    "Audit peak distraction hours and batch notifications off during deep focus.",
                    intensityTip
                ),
                emergencyProtocolEn = "Pause, lower your shoulders, recite 'HasbunAllahu wa ni'mal wakeel', and pick one 2-minute constructive action."
            )
        }
    }
}

enum class PrayerSlot(
    val key: String,
    val labelEn: String,
    val labelUrdu: String
) {
    FAJR("fajr", "Fajr", "فجر"),
    DHUHR("dhuhr", "Dhuhr", "ظہر"),
    ASR("asr", "Asr", "عصر"),
    MAGHRIB("maghrib", "Maghrib", "مغرب"),
    ISHA("isha", "Isha", "عشاء"),
    TAHAJJUD("tahajjud", "Tahajjud", "تہجد");

    fun localizedLabel(language: AppLanguage): String = when (language) {
        AppLanguage.URDU, AppLanguage.ARABIC -> labelUrdu
        else -> labelEn
    }
}

enum class SpiritualVerseTopic(val labelEn: String, val labelRoman: String, val labelUrdu: String) {
    PATIENCE("Patience", "Sabr", "صبر"),
    HOPE("Hope", "Umeed", "امید"),
    REPENTANCE("Repentance", "Taubah", "توبہ"),
    SELF_CONTROL("Self-Control", "Taqwa & Qabu", "تقویٰ و ضبط"),
    FORGIVENESS("Forgiveness", "Maghfirah", "مغفرت");

    fun localizedLabel(language: AppLanguage): String = when (language) {
        AppLanguage.URDU, AppLanguage.ARABIC -> labelUrdu
        AppLanguage.ROMAN_URDU -> labelRoman
        else -> labelEn
    }
}

data class CategorizedSpiritualVerse(
    val topic: SpiritualVerseTopic,
    val verse: VerseGuidance
)

data class AuthenticDuaGuide(
    val id: String,
    val titleEn: String,
    val titleRoman: String,
    val titleUrdu: String,
    val arabic: String,
    val transliteration: String,
    val translationEn: String,
    val translationRoman: String,
    val translationUrdu: String,
    val reference: String
)

data class SeerahLesson(
    val id: String,
    val titleEn: String,
    val titleRoman: String,
    val titleUrdu: String,
    val storySummaryEn: String,
    val storySummaryRoman: String,
    val storySummaryUrdu: String,
    val recoveryTakeawayEn: String,
    val sourceRef: String
)

data class IslamicEduArticle(
    val id: String,
    val badge: String,
    val titleEn: String,
    val titleRoman: String,
    val titleUrdu: String,
    val bodyEn: String,
    val bodyRoman: String,
    val bodyUrdu: String
)

object IslamicSpiritualLibrary {
    val categorizedVerses: List<CategorizedSpiritualVerse> = listOf(
        CategorizedSpiritualVerse(
            topic = SpiritualVerseTopic.PATIENCE,
            verse = VerseGuidance(
                ayahRef = "2:153",
                reference = "Surah Al-Baqarah 2:153",
                arabic = "يَا أَيُّهَا الَّذِينَ آمَنُوا اسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ ۚ إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
                urdu = "اے ایمان والو! صبر اور نماز کے ذریعے مدد حاصل کرو، بیشک اللہ صبر کرنے والوں کے ساتھ ہے۔",
                romanUrdu = "Aye imaan walo! Sabar aur namaz ke zariye madad mango, beshak Allah sabar karne walon ke saath hai.",
                english = "O you who have believed, seek help through patience and prayer. Indeed, Allah is with the patient.",
                ayahKeys = listOf("2:153")
            )
        ),
        CategorizedSpiritualVerse(
            topic = SpiritualVerseTopic.HOPE,
            verse = VerseGuidance(
                ayahRef = "12:87",
                reference = "Surah Yusuf 12:87",
                arabic = "وَلَا تَيْأَسُوا مِن رَّوْحِ اللَّهِ ۖ إِنَّهُ لَا يَيْأَسُ مِن رَّوْحِ اللَّهِ إِلَّا الْقَوْمُ الْكَافِرُونَ",
                urdu = "اور اللہ کی رحمت سے ناامید نہ ہو، بیشک اللہ کی رحمت سے صرف کافر ہی ناامید ہوتے ہیں۔",
                romanUrdu = "Aur Allah ki rehmat se mayoos na ho; beshak Allah ki rehmat se sirf na-shukre aur munkir hi mayoos hote hain.",
                english = "And do not despair of relief from Allah. Indeed, no one despairs of relief from Allah except the disbelieving people.",
                ayahKeys = listOf("12:87")
            )
        ),
        CategorizedSpiritualVerse(
            topic = SpiritualVerseTopic.REPENTANCE,
            verse = VerseGuidance(
                ayahRef = "66:8",
                reference = "Surah At-Tahrim 66:8",
                arabic = "يَا أَيُّهَا الَّذِينَ آمَنُوا تُوبُوا إِلَى اللَّهِ تَوْبَةً نَّصُوحًا عَسَىٰ رَبُّكُمْ أَن يُكَفِّرَ عَنكُمْ سَيِّئَاتِكُمْ",
                urdu = "اے ایمان والو! اللہ کے سامنے سچی توبہ کرو، امید ہے تمہارا رب تمہارے گناہ معاف فرما دے گا۔",
                romanUrdu = "Aye imaan walo! Allah ke saamne sachi taubah karo, umeed hai tumhara Rab tumhare gunah mita dega.",
                english = "O you who have believed, repent to Allah with sincere repentance. Perhaps your Lord will remove from you your misdeeds.",
                ayahKeys = listOf("66:8")
            )
        ),
        CategorizedSpiritualVerse(
            topic = SpiritualVerseTopic.SELF_CONTROL,
            verse = VerseGuidance(
                ayahRef = "79:40-41",
                reference = "Surah An-Nazi'at 79:40–41",
                arabic = "وَأَمَّا مَنْ خَافَ مَقَامَ رَبِّهِ وَنَهَى النَّفْسَ عَنِ الْهَوَىٰ ۝ فَإِنَّ الْجَنَّةَ هِيَ الْمَأْوَىٰ",
                urdu = "اور جو شخص اپنے رب کے سامنے کھڑے ہونے سے ڈرا اور نفس کو بری خواہش سے روکا، تو بیشک جنت ہی اس کا ٹھکانہ ہے۔",
                romanUrdu = "Aur jo shakhs apne Rab ke saamne kharay hone se dara aur apne nafs ko buri khwahish se roka — to beshak Jannat hi uska thikana hai.",
                english = "But as for him who feared the standing before his Lord and restrained his soul from unlawful desire, indeed Paradise will be his refuge.",
                ayahKeys = listOf("79:40", "79:41")
            )
        ),
        CategorizedSpiritualVerse(
            topic = SpiritualVerseTopic.FORGIVENESS,
            verse = VerseGuidance(
                ayahRef = "39:53",
                reference = "Surah Az-Zumar 39:53",
                arabic = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا",
                urdu = "کہہ دیجئے اے میرے بندو جنہوں نے اپنی جانوں پر زیادتی کی ہے، اللہ کی رحمت سے ناامید نہ ہو، بیشک اللہ تمام گناہ معاف فرماتا ہے۔",
                romanUrdu = "Keh do aye Mere bando jinhon ne apni jaanon par zyadati ki hai, Allah ki rehmat se mayoos na ho; beshak Allah sab gunah bakhsh deta hai.",
                english = "Say, O My servants who have transgressed against themselves, do not despair of Allah's mercy. Indeed, Allah forgives all sins.",
                ayahKeys = listOf("39:53")
            )
        )
    )

    val authenticDuas: List<AuthenticDuaGuide> = listOf(
        AuthenticDuaGuide(
            id = "dua_strength",
            titleEn = "For Patience & Firm Footing",
            titleRoman = "Sabar aur Sabit-Qadmi ki Dua",
            titleUrdu = "صبر اور ثابت قدمی کی دعا",
            arabic = "رَبَّنَا أَفْرِغْ عَلَيْنَا صَبْرًا وَثَبِّتْ أَقْدَامَنَا",
            transliteration = "Rabbana afrigh 'alayna sabran wa thabbit aqdamana.",
            translationEn = "Our Lord, pour upon us patience and plant firmly our feet.",
            translationRoman = "Aye hamare Rab! Hum par sabar undail de aur hamare qadam mazboot rakh.",
            translationUrdu = "اے ہمارے رب! ہم پر صبر نازل فرما اور ہمارے قدم مضبوط جما دے۔",
            reference = "Surah Al-Baqarah 2:250"
        ),
        AuthenticDuaGuide(
            id = "dua_steadfast_heart",
            titleEn = "For a Steadfast Heart",
            titleRoman = "Dil ki Istiqamat ki Dua",
            titleUrdu = "دل کی استقامت کی دعا",
            arabic = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",
            transliteration = "Ya Muqallibal-qulub, thabbit qalbi 'ala deenik.",
            translationEn = "O Turner of the hearts, keep my heart firm upon Your religion.",
            translationRoman = "Aye dilon ko pherne wale! Mere dil ko apne deen par sabit-qadam rakh.",
            translationUrdu = "اے دلوں کو پھیرنے والے! میرے دل کو اپنے دین پر ثابت قدم رکھ۔",
            reference = "Jami` at-Tirmidhi 2140"
        ),
        AuthenticDuaGuide(
            id = "dua_chastity",
            titleEn = "For Guidance, Chastity & Self-Sufficiency",
            titleRoman = "Hidayat, Paak-damni aur Izzat ki Dua",
            titleUrdu = "ہدایت، پاکدامنی اور استغناء کی دعا",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى",
            transliteration = "Allahumma inni as'alukal-huda wat-tuqa wal-'afafa wal-ghina.",
            translationEn = "O Allah, I ask You for guidance, piety, chastity, and contentment.",
            translationRoman = "Aye Allah! Main Tujh se hidayat, taqwa, paak-damni aur dil ki be-niyazi maangta hoon.",
            translationUrdu = "اے اللہ! میں تجھ سے ہدایت، تقویٰ، پاکدامنی اور غنا مانگتا ہوں۔",
            reference = "Sahih Muslim 2721"
        ),
        AuthenticDuaGuide(
            id = "dua_sayyid_istighfar",
            titleEn = "Seeking Sincere Forgiveness",
            titleRoman = "Bakhshish aur Taubah ki Dua",
            titleUrdu = "مغفرت اور توبہ کی دعا",
            arabic = "رَبِّ اغْفِرْ لِي وَتُبْ عَلَيَّ إِنَّكَ أَنْتَ التَّوَّابُ الرَّحِيمُ",
            transliteration = "Rabbighfir li wa tub 'alayya innaka Antat-Tawwabur-Raheem.",
            translationEn = "My Lord, forgive me and accept my repentance; indeed You are the Accepting of Repentance, the Merciful.",
            translationRoman = "Aye mere Rab! Mujhe bakhsh de aur meri taubah qabool farma; beshak Tu bada Taubah qabool karne wala meherban hai.",
            translationUrdu = "اے میرے رب! مجھے بخش دے اور میری توبہ قبول فرما، بیشک تو بڑا توبہ قبول کرنے والا مہربان ہے۔",
            reference = "Sunan Abi Dawud 1516"
        )
    )

    val seerahLessons: List<SeerahLesson> = listOf(
        SeerahLesson(
            id = "seerah_anger",
            titleEn = "True Strength Is Self-Restraint",
            titleRoman = "Asal Taqat Gusse aur Nafs par Qabu Hai",
            titleUrdu = "اصل طاقت نفس اور غصے پر قابو پانا ہے",
            storySummaryEn = "The Prophet Muhammad ﷺ taught his companions that the strongest person is not the one who wins a physical wrestling match, but the one who controls himself in a moment of intense anger or impulse.",
            storySummaryRoman = "Nabi Kareem ﷺ ne sikhaya ke asal pehlwan woh nahi jo kisi ko pachhar de, balke asal taqatwar woh hai jo gusse aur tezi ke waqt khud par qabu rakh le.",
            storySummaryUrdu = "نبی کریم ﷺ نے فرمایا کہ طاقتور وہ نہیں جو کشتی میں پچھاڑ دے، بلکہ طاقتور وہ ہے جو غصے کے وقت اپنے آپ پر قابو رکھے۔",
            recoveryTakeawayEn = "Every time you wait 5 minutes instead of giving in to a craving, you practice Prophetic strength.",
            sourceRef = "Sahih al-Bukhari 6114"
        ),
        SeerahLesson(
            id = "seerah_gradual",
            titleEn = "Consistency Over Sudden Extremes",
            titleRoman = "Thora Magar Musalsal Amal Allah ko Pasand Hai",
            titleUrdu = "تھوڑا مگر مستقل عمل اللہ کو سب سے زیادہ محبوب ہے",
            storySummaryEn = "In Madinah, the Prophet ﷺ gently discouraged exhausting unsustainable extremes and taught that the most beloved deeds to Allah are those done consistently, even if small.",
            storySummaryRoman = "Madinah mein Huzoor ﷺ ne sikhaya ke had se zyada bojh dalne ke bajaye woh amal Allah ko sab se zyada pasand hai jo rozana thora magar musalsal kiya jaye.",
            storySummaryUrdu = "نبی اکرم ﷺ نے سکھایا کہ اللہ کے نزدیک سب سے محبوب عمل وہ ہے جو ہمیشہ کیا جائے خواہ تھوڑا ہی ہو۔",
            recoveryTakeawayEn = "Do not despise a 1-day streak or 5 minutes of reading—small daily discipline rewires your entire year.",
            sourceRef = "Sahih al-Bukhari 6464"
        ),
        SeerahLesson(
            id = "seerah_youth_mercy",
            titleEn = "Compassion Without Shame",
            titleRoman = "Narm Rahnumai Baghair Zillat Ke",
            titleUrdu = "شرمندگی کے بغیر شفقت بھری رہنمائی",
            storySummaryEn = "When a young man openly admitted struggling with desire before the Prophet ﷺ, the Prophet ﷺ did not humiliate him—he spoke calmly, reasoned with empathy about dignity, and made dua for his heart's purity.",
            storySummaryRoman = "Jab ek naujawan ne khawahish ki pareshani bayan ki to Nabi ﷺ ne use sharminda karne ke bajaye narmi se samjhaya aur uske dil ki paaki ke liye dua farmai.",
            storySummaryUrdu = "جب ایک نوجوان نے اپنی خواہش کی کیفیت بیان کی تو آپ ﷺ نے اسے ڈانٹنے کے بجائے محبت سے سمجھایا اور دل کی پاکیزگی کی دعا فرمائی۔",
            recoveryTakeawayEn = "Healing starts in honest conversation and mercy, never self-hatred.",
            sourceRef = "Musnad Ahmad 22211"
        ),
        SeerahLesson(
            id = "seerah_companions",
            titleEn = "Choosing Righteous Environment & Friends",
            titleRoman = "Achha Mahol aur Nek Dost Chuno",
            titleUrdu = "اچھا ماحول اور نیک صحبت کا انتخاب",
            storySummaryEn = "The Prophet ﷺ compared a good companion to a carrier of musk who leaves you with fragrance or something beneficial, urging believers to surround themselves with uplifting environments.",
            storySummaryRoman = "Huzoor ﷺ ne nek dost ko mushk bechne wale jaisa qarar diya jiski sohbat se khushbu aur bhalai milti hai.",
            storySummaryUrdu = "آپ ﷺ نے نیک ساتھی کی مثال عطر بیچنے والے سے دی جس کی صحبت سے خیر اور خوشبو ملتی ہے۔",
            recoveryTakeawayEn = "Shape your digital feeds, bedroom, and daily company like protective armor.",
            sourceRef = "Sahih al-Bukhari 5534"
        )
    )

    val educationalArticles: List<IslamicEduArticle> = listOf(
        IslamicEduArticle(
            id = "edu_tazkiyah",
            badge = "Tazkiyah",
            titleEn = "Three-Step Purifying of the Heart",
            titleRoman = "Islah-e-Nafs ke 3 Buniyadi Qadam",
            titleUrdu = "تزکیہ نفس کے تین بنیادی مراحل",
            bodyEn = "Classical scholars summarize inner purification as: (1) Takhliyah — gently clearing triggers and sin cues; (2) Tahliyah — filling quiet hours with Salah, Quran, learning, and service; (3) Murabatah — guarding consistency night and morning.",
            bodyRoman = "Bazurgon ne islah ke 3 qadam bataye: (1) Gunah ke mahol se doori, (2) Khali waqt ko Namaz, Quran aur achay kamon se bharna, (3) Subah shaam apna muhasaba karna.",
            bodyUrdu = "علماء تزکیہ کے تین مراحل بیان کرتے ہیں: غلط ماحول سے دوری، خالی وقت کو نماز و قرآن اور مثبت کاموں سے بھرنا، اور صبح و شام اپنا محاسبہ کرنا۔"
        ),
        IslamicEduArticle(
            id = "edu_gaze",
            badge = "Self-Control",
            titleEn = "Why Allah Commands Lowering the Gaze",
            titleRoman = "Nazar ki Hifazat Dil ko Sukoon Deti Hai",
            titleUrdu = "نگاہ کی حفاظت دل کے سکون کی کنجی ہے",
            bodyEn = "The first glance is unintentional, while dwelling creates restless longing. Guarding what enters the eyes and screen protects mental peace, marital loyalty, and sweetness of worship.",
            bodyRoman = "Achanak parne wali nazar par pakar nahi, lekin dobara dekhna dil ko be-chain karta hai. Screen aur nazar ki hifazat dil ka itminan bachati hai.",
            bodyUrdu = "نگاہ اور اسکرین کی حفاظت انسان کے دل کو بے چینی سے بچاتی ہے اور عبادت کی حلاوت عطا کرتی ہے۔"
        ),
        IslamicEduArticle(
            id = "edu_prayer_anchor",
            badge = "Worship",
            titleEn = "Salah as Your Daily Reset Anchor",
            titleRoman = "5 Waqt ki Namaz Din ko Samet Deti Hai",
            titleUrdu = "پانچ وقت کی نماز دن کو سنوار دیتی ہے",
            bodyEn = "Spacing five daily prayers from dawn to night prevents an entire day from drifting away. Even after a mistake, standing in Wudu and prayer restores direction within hours.",
            bodyRoman = "Fajr se Isha tak 5 waqfe poore din ko bhatakne se rokte hain. Agar kahin laghzish ho bhi jaye to wuzu aur agli namaz foran wapas raste par le aati hai.",
            bodyUrdu = "فجر سے عشاء تک پانچ نمازیں دن کو بھٹکنے سے بچاتی ہیں۔ غلطی کے بعد بھی وضو اور نماز فوراً سیدھے راستے پر لے آتی ہے۔"
        )
    )

    val dailyGoodDeedsCatalog: List<String> = listOf(
        "Smiled & spoke kindly to parents/family",
        "Lowered gaze & avoided harmful feeds",
        "Gave quiet charity or helped someone",
        "Read 10+ Ayahs of Quran with meaning",
        "Made 100x Istighfar",
        "Sent Durood Sharif upon Prophet ﷺ"
    )

    data class SpiritualReminderContent(
        val title: String,
        val body: String
    )

    fun dailyReminderPayload(index: Int, focus: SpiritualFocus): SpiritualReminderContent {
        val safeIdx = ((index % 7) + 7) % 7
        return when (safeIdx) {
            0 -> {
                val item = categorizedVerses[index % categorizedVerses.size]
                SpiritualReminderContent(
                    title = "Quran (${item.topic.labelEn}) · ${item.verse.reference}",
                    body = "\"${item.verse.english}\"\n${item.verse.romanUrdu}"
                )
            }
            1 -> {
                val dua = authenticDuas[index % authenticDuas.size]
                SpiritualReminderContent(
                    title = "Dua: ${dua.titleEn}",
                    body = "${dua.arabic}\n${dua.transliteration}\n${dua.translationEn}"
                )
            }
            2 -> SpiritualReminderContent(
                title = "Prayer & Heart Check-In",
                body = "Did you guard your Salah today? Pause for Wudu, take a deep breath, and reconnect your heart with Allah."
            )
            3 -> SpiritualReminderContent(
                title = "Istighfar & Dhikr Nudge",
                body = "Recite 'Astagfirullah wa atubu ilayh' 10 times right now. Seeking forgiveness refreshes every difficult hour."
            )
            4 -> SpiritualReminderContent(
                title = "Daily Good Deed",
                body = "Do one quiet good deed today: check on your parents, give small charity, or send sincere dua for someone."
            )
            5 -> {
                val lesson = seerahLessons[index % seerahLessons.size]
                SpiritualReminderContent(
                    title = "Seerah Lesson: ${lesson.titleEn}",
                    body = "${lesson.recoveryTakeawayEn} (${lesson.sourceRef})"
                )
            }
            else -> {
                val article = educationalArticles[index % educationalArticles.size]
                SpiritualReminderContent(
                    title = "Islamic Reflection (${focus.titleEn}): ${article.titleEn}",
                    body = article.bodyEn
                )
            }
        }
    }
}

object MilestoneCelebrations {
    val milestoneDays = listOf(1, 3, 7, 14, 21, 30, 60, 90, 180, 365)

    fun isMilestoneDay(days: Int): Boolean = days in milestoneDays

    fun milestoneTitle(days: Int): String = when {
        days >= 365 -> "One Full Year of Renewal!"
        days >= 90 -> "90-Day Rewire Milestone!"
        days >= 30 -> "30 Days Strong!"
        days >= 21 -> "21 Days — New Habit Foundation!"
        days >= 7 -> "7 Days Clean — First Full Week!"
        days >= 3 -> "3 Days Steady!"
        else -> "Day 1 Victory — MashaAllah!"
    }
}

object PinSecurityHelper {
    fun hashPin(pin: String, existingSaltHex: String? = null): String {
        val salt = if (!existingSaltHex.isNullOrBlank()) {
            existingSaltHex
        } else {
            val bytes = ByteArray(12)
            SecureRandom().nextBytes(bytes)
            bytes.joinToString("") { "%02x".format(it) }
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$pin".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return "$salt$$digest"
    }

    fun verifyPin(pin: String, storedHash: String): Boolean {
        val parts = storedHash.split("$")
        if (parts.size != 2) return false
        val expected = hashPin(pin, parts[0])
        return MessageDigest.isEqual(
            expected.toByteArray(Charsets.UTF_8),
            storedHash.toByteArray(Charsets.UTF_8)
        )
    }
}

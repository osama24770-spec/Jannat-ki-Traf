package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.max

enum class AppLanguage(val code: String, val displayName: String, val isRtl: Boolean = false) {
    ROMAN_URDU("roman", "Roman Urdu", isRtl = false),
    ENGLISH("en", "English", isRtl = false),
    URDU("ur", "اردو", isRtl = true),
    ARABIC("ar", "العربية", isRtl = true),
    SPANISH("es", "Español", isRtl = false),
    HINDI("hi", "हिन्दी", isRtl = false)
}

enum class TilawatAudioMode(
    val code: String,
    val labelEn: String,
    val labelUrdu: String,
    val labelRoman: String
) {
    ONLY_ARABIC("ar_only", "Arabic Only", "صرف عربی", "Sirf Arabic"),
    ARABIC_AND_URDU("ar_ur", "Arabic + Urdu", "عربی + اردو ترجمہ", "Arabic + Urdu"),
    ARABIC_AND_ENGLISH("ar_en", "Arabic + English", "عربی + انگریزی", "Arabic + English"),
    URDU_ONLY("ur_only", "Urdu Only", "صرف اردو ترجمہ", "Sirf Urdu"),
    ENGLISH_ONLY("en_only", "English Only", "صرف انگریزی", "Sirf English");

    fun localizedLabel(language: AppLanguage): String = when (language) {
        AppLanguage.URDU -> labelUrdu
        AppLanguage.ARABIC -> labelUrdu
        AppLanguage.ENGLISH, AppLanguage.SPANISH -> labelEn
        else -> labelRoman
    }

    companion object {
        fun fromCode(code: String): TilawatAudioMode =
            entries.firstOrNull { it.code == code } ?: ARABIC_AND_URDU
    }
}

enum class RememberAllahOption(val key: String) {
    REMEMBERED("remembered"),
    REMEMBER_NOW("remember_now"),
    REMEMBERED_AND_DUA("remembered_dua")
}

enum class LetterRecipientType(val key: String) {
    FUTURE_SELF("future_self"),
    FUTURE_FAMILY("future_family")
}

data class PrivateLetterRecord(
    val letterId: String,
    val recipientType: String = LetterRecipientType.FUTURE_SELF.key,
    val title: String = "",
    val content: String = "",
    val commitments: List<String> = emptyList(),
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class SavedVerseRecord(
    val verseId: String,
    val ayahRef: String,
    val reference: String,
    val arabic: String,
    val translation: String,
    val situationId: String? = null,
    val savedAtMillis: Long = System.currentTimeMillis()
)

data class ExploredSituationRecord(
    val situationId: String,
    val categoryGroup: String,
    val exploreCount: Int = 1,
    val emergencyUsed: Boolean = false,
    val lastExploredMillis: Long = System.currentTimeMillis()
)

data class Profile(
    val id: Int = 1,
    val name: String = "",
    val email: String = "",
    val dateOfBirth: String = "1997-07-17",
    val birthYear: Int = 1997,
    val expectedLife: Int = 65,
    val religion: String = "Islam",
    val challengeStart: String = todayStr(),
    val lastRelapse: String? = null,
    val relapseCount: Int = 0,
    val bestStreakDays: Int = 0,
    val attemptCount: Int = 1,
    val streakStartMillis: Long = System.currentTimeMillis(),
    val sleepTime: String = "22:30",
    val remindersEnabled: Boolean = true,
    val setupComplete: Boolean = false,
    val hasSeenTour: Boolean = false,
    val language: String = AppLanguage.ROMAN_URDU.code,
    val themeMode: String = "dark",
    val selectedQari: String = QariVoice.ALAFASY.editionId,
    val tilawatAudioMode: String = TilawatAudioMode.ARABIC_AND_URDU.code,
    val spiritualFocus: String = SpiritualFocus.PATIENCE_HOPE.key,
    val reducedMotion: Boolean = false,
    val appLockEnabled: Boolean = false,
    val biometricUnlockEnabled: Boolean = true,
    val appLockPinHash: String = "",
    val azkar: List<String> = DEFAULT_AZKAR,
    val motivations: List<String> = DEFAULT_MOTIVATIONS,
    val customTriggers: List<String> = DEFAULT_TRIGGERS
) {
    val appLanguage: AppLanguage
        get() = AppLanguage.entries.firstOrNull { it.code == language } ?: AppLanguage.ROMAN_URDU

    val isDarkTheme: Boolean
        get() = themeMode != "bright"

    val qariVoice: QariVoice
        get() = QariVoice.fromId(selectedQari)

    val audioMode: TilawatAudioMode
        get() = TilawatAudioMode.fromCode(tilawatAudioMode)

    val spiritualFocusType: SpiritualFocus
        get() = SpiritualFocus.fromKey(spiritualFocus)

    companion object {
        val DEFAULT_AZKAR = listOf(
            "Astagfirullah",
            "SubhanAllah",
            "Alhamdulillah",
            "Allahu Akbar",
            "Durood Sharif",
            "La ilaha illAllah"
        )
        val DEFAULT_MOTIVATIONS = listOf(
            "Mayoosi na ho. Agar Allah saath hai to har mushkil aasaan hai.",
            "Allah ki raza aur sukoon-e-qalb",
            "Maa baap ki dua aur khushi",
            "Apni aakhirat aur Jannat-ul-Firdaus ki tayyari"
        )
        val DEFAULT_TRIGGERS = listOf(
            "Social media",
            "Tanhai",
            "Stress / Thakan",
            "Gussa",
            "Koi nahi"
        )
    }
}

data class DailyEntry(
    val date: String = todayStr(),
    val challengeDay: Int = 1,
    val goodDeed: String = "",
    val jannatWish: Int = 80,
    val avoidDozakh: Int = 80,
    val dozakh: String = "Definitely No",
    val satisfied: String = "",
    val rememberedAllah: String = "",
    val rememberAllahOption: String = "",
    val trigger: String = "",
    val motivation: String = "",
    val selectedZikr: String = "Astagfirullah",
    val tasbihTarget: Int = 100,
    val completedAzkar: List<String> = emptyList(),
    val tasbihCount: Int = 0,
    val astagfirullahCount: Int = 0,
    val checkInSlots: List<String> = emptyList(), // e.g. "morning", "midday", "afternoon", "evening"
    val prayersCompleted: List<String> = emptyList(), // e.g. "fajr", "dhuhr", "asr", "maghrib", "isha", "tahajjud"
    val goodDeedsCompleted: List<String> = emptyList(),
    val istighfarCount: Int = 0,
    val dhikrSessionCount: Int = 0,
    val challengeCompleted: Boolean = false,
    val nightDone: String? = null, // "yes", "no", or null
    val listeningSeconds: Int = 0
) {
    fun dailyProgressPercent(): Int {
        var score = 0
        if ("morning" in checkInSlots) score += 15
        if ("midday" in checkInSlots) score += 15
        if ("afternoon" in checkInSlots) score += 15
        if ("evening" in checkInSlots) score += 15
        if (rememberAllahOption.isNotBlank() || tasbihCount >= tasbihTarget) score += 20
        if (nightDone != null) score += 20
        return score.coerceIn(0, 100)
    }
}

data class LifeStats(
    val age: Int,
    val wasted: Int,
    val remaining: Int,
    val day: Int,
    val dozakhPct: Float,
    val jannatPct: Float
)

data class VerseGuidance(
    val ayahRef: String, // e.g. "39:53" or "93:1-5" for live Qari audio lookup
    val reference: String,
    val arabic: String,
    val urdu: String,
    val romanUrdu: String,
    val english: String,
    val directAudioUrl: String? = null,
    val isHadith: Boolean = false,
    val ayahKeys: List<String> = emptyList(),
    val audioUrls: List<String> = emptyList()
)

data class SurahTilawat(
    val id: String,
    val title: String,
    val subtitle: String,
    val surahNumber: Int,
    val ayahKeys: List<String>, // e.g. ["112:1", "112:2"...]
    val arabicLines: List<String>,
    val romanUrduTranslation: String,
    val urduTranslation: String,
    val englishTranslation: String,
    val reflectionNote: String,
    val fallbackAudioUrls: List<String>,
    val recommendedSeconds: Int = 120
)

object SpiritualVerses {
    // Startup Mercy Dialog: Allah did NOT abandon His sinful servants
    val startupMercyVerse = VerseGuidance(
        ayahRef = "39:53",
        reference = "Surah Az-Zumar 39:53",
        arabic = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا ۚ إِنَّهُ هُوَ الْغَفُورُ الرَّحِيمُ",
        urdu = "کہہ دیجئے: اے میرے بندو جنہوں نے اپنی جانوں پر زیادتی (گناہ) کی ہے، اللہ کی رحمت سے ناامید نہ ہو! اللہ نے تمہیں اکیلا نہیں چھوڑا، بیشک اللہ تمام گناہ معاف فرما دیتا ہے۔",
        romanUrdu = "Keh dijiye: Aye Mere bando jinhon ne apni jaanon par zyadati (gunah) ki hai, Allah ki rehmat se mayoos na ho! Allah ne apne gunahgar bandon ko akela nahi chhora — beshak Allah tamam gunah bakhsh deta hai.",
        english = "Say, 'O My servants who have transgressed against themselves, do not despair of the mercy of Allah. Allah has never abandoned you — indeed, Allah forgives all sins. He is the Forgiving, the Merciful.'"
    )

    val dailyMotivations: List<VerseGuidance> = listOf(
        VerseGuidance(
            ayahRef = "93:1-5",
            reference = "Surah Ad-Duha 93:1–5",
            arabic = "وَالضُّحَىٰ ۝ وَاللَّيْلِ إِذَا سَجَىٰ ۝ مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ ۝ وَلَلْآخِرَةُ خَيْرٌ لَّكَ مِنَ الْأُولَىٰ ۝ وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ",
            urdu = "چاشت کے وقت کی قسم اور رات کی جب وہ چھا جائے! آپ کے رب نے نہ آپ کو چھوڑا ہے اور نہ وہ ناراض ہوا ہے۔ اور یقیناً آخرت آپ کے لیے دنیا سے بہتر ہے، اور عنقریب آپ کا رب آپ کو اتنا عطا فرمائے گا کہ آپ خوش ہو جائیں گے۔",
            romanUrdu = "Chasht ki roshni aur sukoon wali raat ki qasam! Tumhare Rab ne na tumhein akela chhora hai aur na Woh naraz hua hai. Beshak tumhare liye aane wala waqt aur aakhirat pehle se bohot behtar hai — aur Allah tumhein itna ata farmayega ke tum razi ho jaoge.",
            english = "By the morning brightness, and by the night when it covers with darkness: your Lord has not forsaken you, nor has He become displeased. And the Hereafter is better for you than the first life; and your Lord will soon give you so that you are well pleased.",
            ayahKeys = listOf("93:1", "93:2", "93:3", "93:4", "93:5")
        ),
        VerseGuidance(
            ayahRef = "94:4-7",
            reference = "Surah Ash-Sharh 94:4–7",
            arabic = "وَرَفَعْنَا لَكَ ذِكْرَكَ ۝ فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ فَإِذَا فَرَغْتَ فَانصَبْ",
            urdu = "اور ہم نے آپ کا ذکر بلند کر دیا۔ پس بیشک ہر مشکل کے ساتھ آسانی ہے، یقیناً ہر تنگی کے ساتھ کشادگی ہے۔ پس جب آپ فارغ ہوں تو عبادت میں محنت کریں۔",
            romanUrdu = "Aur Humne tumhara zikr buland kar diya. Pas beshak har mushkil ke saath aasani hai — yaqeenan har tangi ke saath aasani hai! Jab tum farigh ho jao to Allah ki ibadat aur mehnat mein lag jao.",
            english = "And We raised high for you your repute. For indeed, with hardship will be ease. Indeed, with hardship will be ease. So when you have finished your duties, then stand up in devotion.",
            ayahKeys = listOf("94:4", "94:5", "94:6", "94:7")
        ),
        VerseGuidance(
            ayahRef = "13:27-29",
            reference = "Surah Ar-Ra'd 13:27–29",
            arabic = "قُلْ إِنَّ اللَّهَ يُضِلُّ مَن يَشَاءُ وَيَهْدِي إِلَيْهِ مَنْ أَنَابَ ۝ الَّذِينَ آمَنُوا وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ اللَّهِ ۗ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ۝ الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ طُوبَىٰ لَهُمْ وَحُسْنُ مَآبٍ",
            urdu = "کہہ دیجئے کہ اللہ جسے چاہتا ہے گمراہ کرتا ہے اور جو اس کی طرف رجوع کرے اسے ہدایت دیتا ہے۔ یہ وہ لوگ ہیں جو ایمان لائے اور ان کے دل اللہ کے ذکر سے مطمئن ہوتے ہیں۔ خبردار! اللہ کے ذکر ہی سے دلوں کو سکون ملتا ہے۔ جو ایمان لائے اور نیک عمل کیے ان کے لیے خوشخبری اور عمدہ ٹھکانہ ہے۔",
            romanUrdu = "Allah har us shakhs ko apni taraf hidayat deta hai jo sacha rujoo kare. Yeh woh log hain jinke dilon ko Allah ke zikr se sukoon milta hai — khabardar! Allah ke zikr hi se dilon ko itminan naseeb hota hai. Jo imaan laye aur nek amal kiye unke liye khushkhabri aur behtareen thikana hai.",
            english = "Say, 'Allah leaves astray whom He wills and guides to Himself whoever turns back to Him — those who have believed and whose hearts are assured by the remembrance of Allah. Unquestionably, by the remembrance of Allah hearts are assured.' Those who believe and do righteous deeds: joy is for them and a good return.",
            ayahKeys = listOf("13:27", "13:28", "13:29")
        ),
        VerseGuidance(
            ayahRef = "29:67-69",
            reference = "Surah Al-Ankabut 29:67–69",
            arabic = "أَوَلَمْ يَرَوْا أَنَّا جَعَلْنَا حَرَمًا آمِنًا وَيُتَخَطَّفُ النَّاسُ مِنْ حَوْلِهِمْ ۝ وَمَنْ أَظْلَمُ مِمَّنِ افْتَرَىٰ عَلَى اللَّهِ كَذِبًا أَوْ كَذَّبَ بِالْحَقِّ لَمَّا جَاءَهُ ۝ وَالَّذِينَ جَاهَدُوا فِينَا لَنَهْدِيَنَّهُمْ سُبُلَنَا ۚ وَإِنَّ اللَّهَ لَمَعَ الْمُحْسِنِينَ",
            urdu = "کیا انہوں نے نہیں دیکھا کہ ہم نے حرم کو امن کی جگہ بنایا حالانکہ ان کے اردگرد سے لوگ اچک لیے جاتے ہیں۔ اور اس سے بڑھ کر ظالم کون جو اللہ پر جھوٹ باندھے یا حق کو جھٹلائے۔ اور جو لوگ ہماری راہ میں کوشش کرتے ہیں ہم انہیں ضرور اپنے راستے دکھا دیتے ہیں، اور بیشک اللہ نیکی کرنے والوں کے ساتھ ہے۔",
            romanUrdu = "Kya unhon ne nahi dekha ke Allah ne aman ki panah di? Aur jo log Hamari raah mein apni khwahishat ke khilaf mehnat aur jaddojahad karte hain, Hum unhein zaroor Apne seedhe raaste dikha dete hain — aur beshak Allah neki karne walon ke saath hai.",
            english = "Have they not seen that We made a safe sanctuary while people are snatched away all around them? And those who strive for Us — We will surely guide them to Our ways. And indeed, Allah is with the doers of good.",
            ayahKeys = listOf("29:67", "29:68", "29:69")
        ),
        VerseGuidance(
            ayahRef = "2:284-286",
            reference = "Surah Al-Baqarah 2:284–286",
            arabic = "لِّلَّهِ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ وَإِن تُبْدُوا مَا فِي أَنفُسِكُمْ أَوْ تُخْفُوهُ يُحَاسِبْكُم بِهِ اللَّهُ ۝ آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ ۝ لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا",
            urdu = "آسمانوں اور زمین میں جو کچھ ہے سب اللہ کا ہے، تمہارے دلوں کی ہر بات وہ جانتا ہے۔ رسول اور مومنین اللہ اور اس کے وعدوں پر ایمان لائے۔ اللہ کسی جان پر اس کی طاقت سے زیادہ بوجھ نہیں ڈالتا، جو نیکی کی اس کا فائدہ اسی کو ہے — اے ہمارے رب! اگر ہم بھول جائیں یا خطا کر بیٹھیں تو ہمیں نہ پکڑنا۔",
            romanUrdu = "Aasmano aur zameen mein sab kuch Allah ka hai. Allah kisi jaan par uski himmat aur taqat se zyada bojh nahi daalta — har neki tumhare apne haq mein hai. Aye hamare Rab! Agar hum bhool jayein ya ghalti kar baithein to humse darguzar farma aur humein maaf kar de.",
            english = "To Allah belongs whatever is in the heavens and earth. The Messenger and believers have believed in what was revealed from his Lord. Allah does not charge a soul except with that within its capacity — it will have what it has gained. Our Lord, do not impose blame upon us if we have forgotten or erred.",
            ayahKeys = listOf("2:284", "2:285", "2:286"),
            audioUrls = listOf(
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/291.mp3",
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/292.mp3",
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/293.mp3"
            )
        ),
        VerseGuidance(
            ayahRef = "3:138-140",
            reference = "Surah Al-Imran 3:138–140",
            arabic = "هَٰذَا بَيَانٌ لِّلنَّاسِ وَهُدًى وَمَوْعِظَةٌ لِّلْمُتَّقِينَ ۝ وَلَا تَهِنُوا وَلَا تَحْزَنُوا وَأَنتُمُ الْأَعْلَوْنَ إِن كُنتُم مُّؤْمِنِينَ ۝ إِن يَمْسَسْكُمْ قَرْحٌ فَقَدْ مَسَّ الْقَوْمَ قَرْحٌ مِّثْلُهُ ۚ وَتِلْكَ الْأَيَّامُ نُدَاوِلُهَا بَيْنَ النَّاسِ",
            urdu = "یہ لوگوں کے لیے واضح بیان اور پرہیزگاروں کے لیے ہدایت و نصیحت ہے۔ پس کمزور نہ پڑو اور نہ غم کرو، تم ہی غالب رہو گے اگر تم سچے مومن ہو۔ اگر تمہیں کوئی زخم یا مشکل پہنچی ہے تو ویسی ہی مشکل دوسروں کو بھی پہنچی، اور ہم یہ دن لوگوں کے درمیان بدلتے رہتے ہیں۔",
            romanUrdu = "Yeh Quran logon ke liye roshan hidayat aur nasihat hai. Kamzor na paro aur gham na karo — agar tum sacha imaan rakhte ho to tum hi buland rahoge! Agar kabhi chot ya thokar lagi ho to ghabrao mat, Allah haalaat ko badalta rehta hai.",
            english = "This is a clear statement to the people and a guidance and instruction for those conscious of Allah. So do not weaken and do not grieve, and you will be superior if you are believers. If a wound should touch you, there has already touched the other people a wound similar to it — and these days We alternate among the people.",
            ayahKeys = listOf("3:138", "3:139", "3:140")
        ),
        VerseGuidance(
            ayahRef = "8:45-47",
            reference = "Surah Al-Anfal 8:45–47",
            arabic = "يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا لَقِيتُمْ فِئَةً فَاثْبُتُوا وَاذْكُرُوا اللَّهَ كَثِيرًا لَّعَلَّكُمْ تُفْلِحُونَ ۝ وَأَطِيعُوا اللَّهَ وَرَسُولَهُ وَلَا تَنَازَعُوا فَتَفْشَلُوا وَتَذْهَبَ رِيحُكُمْ ۖ وَاصْبِرُوا ۚ إِنَّ اللَّهَ مَعَ الصَّابِرِينَ ۝ وَلَا تَكُونُوا كَالَّذِينَ خَرَجُوا مِن دِيَارِهِم بَطَرًا وَرِئَاءَ النَّاسِ",
            urdu = "اے ایمان والو! جب تمہارا مقابلہ ہو تو ثابت قدم رہو اور اللہ کو کثرت سے یاد کرو تاکہ تم کامیاب ہو جاؤ۔ اور اللہ اور اس کے رسول کی اطاعت کرو اور صبر کرو، بیشک اللہ صبر کرنے والوں کے ساتھ ہے۔ اور غرور و دکھاوے والوں جیسے نہ بنو۔",
            romanUrdu = "Aye imaan walo! Jab azmaish samne aaye to mazboot qadam raho aur Allah ko bohot yaad karo taake kamiyab ho jao. Allah aur Rasool ﷺ ki itaat karo aur sabr rakho — beshak Allah sabr karne walon ke saath hai.",
            english = "O you who have believed, when you encounter a force, stand firm and remember Allah much that you may succeed. Obey Allah and His Messenger, do not dispute and lose heart, and be patient; indeed, Allah is with the patient. Do not be like those who came out insolently and to be seen by people.",
            ayahKeys = listOf("8:45", "8:46", "8:47")
        ),
        VerseGuidance(
            ayahRef = "65:2-4",
            reference = "Surah At-Talaq 65:2–4",
            arabic = "وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا ۝ وَيَرْزُقْهُ مِنْ حَيْثُ لَا يَحْتَسِبُ ۚ وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ ۚ إِنَّ اللَّهَ بَالِغُ أَمْرِهِ ۝ وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مِنْ أَمْرِهِ يُسْرًا",
            urdu = "اور جو اللہ سے ڈرتا ہے اللہ اس کے لیے نکلنے کا راستہ بنا دیتا ہے، اور اسے ایسی جگہ سے رزق و مدد عطا کرتا ہے جہاں سے اسے گمان بھی نہ ہو۔ اور جو اللہ پر بھروسہ کرے تو اللہ اسے کافی ہے۔ اور جو تقویٰ اختیار کرے اللہ اس کے کام میں آسانی فرما دیتا ہے۔",
            romanUrdu = "Jo Allah ka khauf aur taqwa rakhta hai, Allah uske liye har mushkil se nikalne ka rasta bana deta hai aur be-hisab ata farmata hai. Jo Allah par bharosa kare to Allah uske liye kaafi hai — aur Allah har kaam mein aasani kar deta hai.",
            english = "Whoever fears Allah — He will make for him a way out and will provide for him from where he does not expect. And whoever relies upon Allah — then He is sufficient for him. And whoever fears Allah — He will make for him of his matter ease.",
            ayahKeys = listOf("65:2", "65:3", "65:4")
        ),
        VerseGuidance(
            ayahRef = "2:152-154",
            reference = "Surah Al-Baqarah 2:152–154",
            arabic = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ ۝ يَا أَيُّهَا الَّذِينَ آمَنُوا اسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ ۚ إِنَّ اللَّهَ مَعَ الصَّابِرِينَ ۝ وَلَا تَقُولُوا لِمَن يُقْتَلُ فِي سَبِيلِ اللَّهِ أَمْوَاتٌ ۚ بَلْ أَحْيَاءٌ وَلَٰكِن لَّا تَشْعُرُونَ",
            urdu = "پس تم مجھے یاد کرو میں تمہیں یاد کروں گا اور میرا شکر ادا کرو، ناشکری نہ کرو۔ اے ایمان والو! صبر اور نماز سے مدد مانگو، بیشک اللہ صبر کرنے والوں کے ساتھ ہے۔ اور جو اللہ کی راہ میں جان دیں انہیں مردہ نہ کہو بلکہ وہ زندہ ہیں۔",
            romanUrdu = "Pas tum Mujhe yaad karo, Main tumhein yaad karunga aur Mera shukr ada karo. Aye imaan walo! Sabr aur namaz se madad talab karo — beshak Allah sabr karne walon ke saath hai.",
            english = "So remember Me; I will remember you. And be grateful to Me and do not deny Me. O you who have believed, seek help through patience and prayer. Indeed, Allah is with the patient. And do not say about those killed in the way of Allah that they are dead; rather, they are alive, though you perceive it not.",
            ayahKeys = listOf("2:152", "2:153", "2:154"),
            audioUrls = listOf(
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/159.mp3",
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/160.mp3",
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/161.mp3"
            )
        ),
        VerseGuidance(
            ayahRef = "39:53-55",
            reference = "Surah Az-Zumar 39:53–55",
            arabic = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا ۚ إِنَّهُ هُوَ الْغَفُورُ الرَّحِيمُ ۝ وَأَنِيبُوا إِلَىٰ رَبِّكُمْ وَأَسْلِمُوا لَهُ مِن قَبْلِ أَن يَأْتِيَكُمُ الْعَذَابُ ثُمَّ لَا تُنصَرُونَ ۝ وَاتَّبِعُوا أَحْسَنَ مَا أُنزِلَ إِلَيْكُم مِّن رَّبِّكُم",
            urdu = "کہہ دیجئے اے میرے بندو جنہوں نے اپنی جانوں پر زیادتی کی ہے، اللہ کی رحمت سے ناامید نہ ہو، بیشک اللہ تمام گناہ معاف فرما دیتا ہے۔ اور اپنے رب کی طرف لوٹ آؤ اور اس کے فرمانبردار بن جاؤ۔ اور اس بہترین کتاب کی پیروی کرو جو تمہارے رب کی طرف سے نازل کی گئی ہے۔",
            romanUrdu = "Keh do aye Mere bando jinhon ne apni jaanon par zyadati ki: Allah ki rehmat se mayoos na ho! Beshak Allah sare gunah bakhsh deta hai. Apne Rab ki taraf rujoo karo, Uske farmanbardar bano, aur behtareen hidayat par chalo.",
            english = "Say, 'O My servants who have transgressed against themselves, do not despair of the mercy of Allah. Indeed, Allah forgives all sins.' Return in repentance to your Lord and submit to Him before punishment arrives, and follow the best of what was revealed to you from your Lord.",
            ayahKeys = listOf("39:53", "39:54", "39:55")
        ),
        VerseGuidance(
            ayahRef = "25:70-72",
            reference = "Surah Al-Furqan 25:70–72",
            arabic = "إِلَّا مَن تَابَ وَآمَنَ وَعَمِلَ عَمَلًا صَالِحًا فَأُولَٰئِكَ يُبَدِّلُ اللَّهُ سَيِّئَاتِهِمْ حَسَنَاتٍ ۗ وَكَانَ اللَّهُ غَفُورًا رَّحِيمًا ۝ وَمَن تَابَ وَعَمِلَ صَالِحًا فَإِنَّهُ يَتُوبُ إِلَى اللَّهِ مَتَابًا ۝ وَالَّذِينَ لَا يَشْهَدُونَ الزُّورَ وَإِذَا مَرُّوا بِاللَّغْوِ مَرُّوا كِرَامًا",
            urdu = "مگر جس نے توبہ کی، ایمان لایا اور نیک عمل کیے تو اللہ ان کی برائیوں کو بھی نیکیوں میں بدل دیتا ہے، اور اللہ بڑا بخشنے والا مہربان ہے۔ اور جو توبہ کرے اور نیک عمل کرے وہ حقیقی معنوں میں اللہ کی طرف لوٹتا ہے۔ اور وہ لوگ جھوٹ اور لغو کاموں سے عزت کے ساتھ گزر جاتے ہیں۔",
            romanUrdu = "Jo shakhs sachi taubah kare, imaan laye aur nek amal kare, Allah uski pichli buraiyon ko bhi nekiyon se badal deta hai! Aur jo laghv aur be-hayai ke paas se guzre to sharafat ke saath nazrein bacha kar guzar jata hai.",
            english = "Except for those who repent, believe, and do righteous work — for them Allah will replace their evil deeds with good, and Allah is Forgiving and Merciful. Whoever repents and does righteousness truly turns back to Allah. And they are those who do not witness falsehood, and when they pass near ill speech, they pass by with dignity.",
            ayahKeys = listOf("25:70", "25:71", "25:72")
        ),
        VerseGuidance(
            ayahRef = "103:1-3",
            reference = "Surah Al-Asr 103:1–3",
            arabic = "وَالْعَصْرِ ۝ إِنَّ الْإِنسَانَ لَفِي خُسْرٍ ۝ إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ",
            urdu = "زمانے کی قسم! بیشک انسان بڑے نقصان میں ہے۔ سوائے ان لوگوں کے جو ایمان لائے، نیک عمل کرتے رہے، اور آپس میں حق کی نصیحت اور صبر کی تلقین کرتے رہے۔",
            romanUrdu = "Waqt aur zamane ki qasam! Beshak har insaan ghaate aur nuqsan mein hai — siwaye un logon ke jo sacha imaan laye, nek amal karein, aur haq aur sabr par qaim rahein.",
            english = "By time, indeed mankind is in loss — except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience.",
            ayahKeys = listOf("103:1", "103:2", "103:3")
        ),
        VerseGuidance(
            ayahRef = "14:6-8",
            reference = "Surah Ibrahim 14:6–8",
            arabic = "وَإِذْ قَالَ مُوسَىٰ لِقَوْمِهِ اذْكُرُوا نِعْمَةَ اللَّهِ عَلَيْكُمْ ۝ وَإِذْ تَأَذَّنَ رَبُّكُمْ لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ ۖ وَلَئِن كَفَرْتُمْ إِنَّ عَذَابِي لَشَدِيدٌ ۝ وَقَالَ مُوسَىٰ إِن تَكْفُرُوا أَنتُمْ وَمَن فِي الْأَرْضِ جَمِيعًا فَإِنَّ اللَّهَ لَغَنِيٌّ حَمِيدٌ",
            urdu = "اور جب موسیٰ نے اپنی قوم سے فرمایا: اللہ کی نعمتوں کو یاد کرو۔ اور جب تمہارے رب نے اعلان فرما دیا کہ اگر تم شکر ادا کرو گے تو میں تمہیں اور زیادہ عطا کروں گا، اور اگر ناشکری کرو گے تو میرا عذاب سخت ہے۔ بیشک اللہ بے نیاز اور تعریف کے لائق ہے۔",
            romanUrdu = "Allah ki naimaton ko yaad rakho! Aur tumhare Rab ka wada hai: agar tum shukr ada karoge to Main tumhein aur zyada barkat aur quwwat ata karunga.",
            english = "Remember the favor of Allah upon you. And remember when your Lord proclaimed, 'If you are grateful, I will surely increase you; but if you deny, indeed My punishment is severe.' Indeed, Allah is Free of need and Praiseworthy.",
            ayahKeys = listOf("14:6", "14:7", "14:8")
        )
    )

    fun dailyIndexForDate(dateStr: String): Int {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val d = sdf.parse(dateStr) ?: return 0
            val cal = Calendar.getInstance().apply { time = d }
            (cal.get(Calendar.DAY_OF_YEAR) + cal.get(Calendar.YEAR)) % dailyMotivations.size
        } catch (_: Exception) {
            0
        }
    }

    fun verseForRememberOption(option: RememberAllahOption, dayOffset: Int = 0): VerseGuidance = when (option) {
        RememberAllahOption.REMEMBERED -> {
            val pool = listOf(
                VerseGuidance(
                    ayahRef = "2:152",
                    reference = "Surah Al-Baqarah 2:152",
                    arabic = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
                    urdu = "پس تم مجھے یاد کرو، میں تمہیں یاد کروں گا، اور میرا شکر ادا کرو۔",
                    romanUrdu = "Pas tum Mujhe yaad karo, Main tumhein yaad karunga, aur Mera shukr ada karo.",
                    english = "So remember Me; I will remember you. And be grateful to Me and do not deny Me.",
                    directAudioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/159.mp3"
                ),
                VerseGuidance(
                    ayahRef = "33:41",
                    reference = "Surah Al-Ahzab 33:41",
                    arabic = "يَا أَيُّهَا الَّذِينَ آمَنُوا اذْكُرُوا اللَّهَ ذِكْرًا كَثِيرًا",
                    urdu = "اے ایمان والو! اللہ کو کثرت سے یاد کیا کرو۔",
                    romanUrdu = "Aye imaan walo! Allah ko bohot zyada yaad kiya karo.",
                    english = "O you who have believed, remember Allah with much remembrance."
                )
            )
            pool[dayOffset % pool.size]
        }
        RememberAllahOption.REMEMBER_NOW -> {
            val pool = listOf(
                VerseGuidance(
                    ayahRef = "3:135",
                    reference = "Surah Al-Imran 3:135",
                    arabic = "وَالَّذِينَ إِذَا فَعَلُوا فَاحِشَةً أَوْ ظَلَمُوا أَنفُسَهُمْ ذَكَرُوا اللَّهَ فَاسْتَغْفَرُوا لِذُنُوبِهِمْ",
                    urdu = "اور جب وہ کوئی غلطی کر بیٹھتے ہیں تو فوراً اللہ کو یاد کرتے ہیں اور معافی مانگتے ہیں۔",
                    romanUrdu = "Aur jab woh koi ghalti kar baithte hain to fauran Allah ko yaad karke maafi maangte hain!",
                    english = "And those who, when they commit an immorality or wrong themselves, remember Allah and seek forgiveness.",
                    directAudioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/428.mp3"
                ),
                VerseGuidance(
                    ayahRef = "11:114",
                    reference = "Surah Hud 11:114",
                    arabic = "إِنَّ الْحَسَنَاتِ يُذْهِبْنَ السَّيِّئَاتِ",
                    urdu = "بیشک نیکیاں برائیوں کو مٹا دیتی ہیں۔",
                    romanUrdu = "Beshak nekiyan buraiyon ko mita deti hain.",
                    english = "Indeed, good deeds do away with misdeeds."
                )
            )
            pool[dayOffset % pool.size]
        }
        RememberAllahOption.REMEMBERED_AND_DUA -> {
            val pool = listOf(
                VerseGuidance(
                    ayahRef = "2:186",
                    reference = "Surah Al-Baqarah 2:186",
                    arabic = "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ",
                    urdu = "اور جب میرے بندے آپ سے میرے بارے میں پوچھیں تو بیشک میں قریب ہوں، دعا کرنے والے کی دعا قبول کرتا ہوں۔",
                    romanUrdu = "Beshak Main qareeb hoon; dua karne wale ki pukaar qabool karta hoon.",
                    english = "Indeed I am near. I respond to the invocation of the supplicant when he calls upon Me.",
                    directAudioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/193.mp3"
                ),
                VerseGuidance(
                    ayahRef = "40:60",
                    reference = "Surah Ghafir 40:60",
                    arabic = "ادْعُونِي أَسْتَجِبْ لَكُمْ",
                    urdu = "مجھ سے دعا کرو، میں تمہاری دعا قبول کروں گا۔",
                    romanUrdu = "Mujhse dua maango, Main tumhari dua zaroor qabool karunga.",
                    english = "Call upon Me; I will respond to you."
                )
            )
            pool[dayOffset % pool.size]
        }
    }

    val relapseRecoveryVerse = startupMercyVerse
}

object SurahCatalog {
    val items: List<SurahTilawat> = listOf(
        SurahTilawat(
            id = "surah_mulk",
            title = "Surah Al-Mulk (67:1–30)",
            subtitle = "Raat ki tilawat · Qabr ke azaab se hifazat",
            surahNumber = 67,
            ayahKeys = (1..30).map { "67:$it" },
            arabicLines = listOf(
                "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ ۝ الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ الْعَزِيزُ الْغَفُورُ",
                "الَّذِي خَلَقَ سَبْعَ سَمَاوَاتٍ طِبَاقًا ۖ مَّا تَرَىٰ فِي خَلْقِ الرَّحْمَٰنِ مِن تَفَاوُتٍ ۖ فَارْجِعِ الْبَصَرَ هَلْ تَرَىٰ مِن فُطُورٍ"
            ),
            romanUrduTranslation = "Bari barkat wala hai Woh jiske haath mein tamam badshahat hai aur Woh har cheez par qadir hai. Jisne maut aur zindagi ko paida kiya taake tumhein aazmaye ke tum mein se kaun behtar amal karta hai.",
            urduTranslation = "بڑی برکت والا ہے وہ جس کے ہاتھ میں ساری بادشاہت ہے اور وہ ہر چیز پر قادر ہے۔ جس نے موت اور زندگی کو پیدا کیا تاکہ تمہیں آزمائے کہ تم میں سے کس کے عمل سب سے اچھے ہیں۔",
            englishTranslation = "Blessed is He in whose hand is dominion, and He is over all things competent — He who created death and life to test you as to which of you is best in deed.",
            reflectionNote = "Tirmidhi 2890: Nabi ﷺ har raat Surah Al-Mulk ki tilawat farmate the.",
            fallbackAudioUrls = (5242..5271).map { "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$it.mp3" },
            recommendedSeconds = 180
        ),
        SurahTilawat(
            id = "ikhlas_muawwidhat",
            title = "Teen Qul (112, 113, 114)",
            subtitle = "Raat ki hifazat · 3 martaba parhna Sunnat",
            surahNumber = 112,
            ayahKeys = listOf(
                "112:1", "112:2", "112:3", "112:4",
                "113:1", "113:2", "113:3", "113:4", "113:5",
                "114:1", "114:2", "114:3", "114:4", "114:5", "114:6"
            ),
            arabicLines = listOf(
                "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
                "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ",
                "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ"
            ),
            romanUrduTranslation = "Keh dijiye: Allah ek hai, Allah be-niyaz hai. Na Usne kisi ko jana, na Woh kisi se jana gaya.\n\nMain subah ke Rab ki panah maangta hoon har us cheez ke shar se jo Usne paida ki, aur andheri raat ke shar se.\n\nMain logon ke Rab, Badshah aur Ma'bood ki panah maangta hoon waswasa daalne wale shaitan ke shar se.",
            urduTranslation = "کہہ دیجئے: اللہ ایک ہے، اللہ بے نیاز ہے۔ میں صبح کے رب کی پناہ مانگتا ہوں ہر مخلوق کے شر سے اور اندھیری رات کے شر سے۔ اور میں لوگوں کے رب کی پناہ مانگتا ہوں وسوسہ ڈالنے والے شیطان کے شر سے۔",
            englishTranslation = "Say: He is Allah, Who is One. Allah, the Eternal Refuge.\n\nI seek refuge in the Lord of daybreak from the evil of what He created.\n\nI seek refuge in the Lord of mankind from the evil of the retreating whisperer.",
            reflectionNote = "Bukhari 5017: Sone se pehle 3 Qul parh kar haathon mein phoonk maarein aur jism par haath pherein — 3 martaba.",
            fallbackAudioUrls = (6222..6236).map { "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$it.mp3" },
            recommendedSeconds = 120
        ),
        SurahTilawat(
            id = "baqarah_kursi_end",
            title = "Ayat-ul-Kursi & Baqarah 285-286",
            subtitle = "Raat bhar Allah ki hifazat aur maafi",
            surahNumber = 2,
            ayahKeys = listOf("2:255", "2:285", "2:286"),
            arabicLines = listOf(
                "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
                "آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ وَقَالُوا سَمِعْنَا وَأَطَعْنَا غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ",
                "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا ۚ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا"
            ),
            romanUrduTranslation = "Allah woh hai jiske siwa koi ma'bood nahi, woh zinda aur sab ko qaim rakhne wala hai. Uski Kursi aasmano aur zameen ko ghere hue hai.\n\nAllah kisi jaan par uski taqat se zyada bojh nahi daalta. Aye hamare Rab! Humse darguzar farma, humein bakhsh de aur hum par reham farma.",
            urduTranslation = "اللہ کے سوا کوئی معبود نہیں، وہ زندہ اور قائم رکھنے والا ہے۔ اللہ کسی جان پر اس کی طاقت سے زیادہ بوجھ نہیں ڈالتا۔ اے ہمارے رب! ہمیں معاف فرما، بخش دے اور ہم پر رحم فرما۔",
            englishTranslation = "Allah — there is no deity except Him, the Ever-Living, the Sustainer of existence. Allah does not charge a soul except within its capacity. Pardon us, forgive us, and have mercy upon us.",
            reflectionNote = "Bukhari 2311 & 5009: Sone se pehle Ayat-ul-Kursi aur Surah Al-Baqarah ki aakhri do ayatein subah tak Allah ki panah mein rakhti hain.",
            fallbackAudioUrls = listOf(
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/262.mp3",
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/292.mp3",
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/293.mp3"
            ),
            recommendedSeconds = 120
        ),
        SurahTilawat(
            id = "surah_kafirun",
            title = "Surah Al-Kafirun (109:1–6)",
            subtitle = "Shirk se bara'at aur imaan ki hifazat",
            surahNumber = 109,
            ayahKeys = (1..6).map { "109:$it" },
            arabicLines = listOf(
                "قُلْ يَا أَيُّهَا الْكَافِرُونَ ۝ لَا أَعْبُدُ مَا تَعْبُدُونَ ۝ وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ",
                "وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ ۝ وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ ۝ لَكُمْ دِينُكُمْ وَلِيَ دِينِ"
            ),
            romanUrduTranslation = "Keh dijiye: Aye kafiro! Main unki ibadat nahi karta jinki tum ibadat karte ho. Tumhare liye tumhara deen aur mere liye mera deen.",
            urduTranslation = "کہہ دیجئے: اے کافرو! میں ان کی عبادت نہیں کرتا جن کی تم عبادت کرتے ہو۔ تمہارے لیے تمہارا دین ہے اور میرے لیے میرا دین ہے۔",
            englishTranslation = "Say: O disbelievers, I do not worship what you worship. For you is your religion, and for me is my religion.",
            reflectionNote = "Nabi ﷺ ne Hazrat Nawfal (RA) ko sone se pehle Surah Al-Kafirun parh kar sone ki hidayat farmayi.",
            fallbackAudioUrls = (6208..6213).map { "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$it.mp3" },
            recommendedSeconds = 90
        ),
        SurahTilawat(
            id = "duha_sharh",
            title = "Surah Ad-Duha & Ash-Sharh",
            subtitle = "Mayoosi se nijaat aur dil ka sukoon",
            surahNumber = 93,
            ayahKeys = (1..11).map { "93:$it" } + (1..8).map { "94:$it" },
            arabicLines = listOf(
                "وَالضُّحَىٰ ۝ وَاللَّيْلِ إِذَا سَجَىٰ ۝ مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ ۝ وَلَلْآخِرَةُ خَيْرٌ لَّكَ مِنَ الْأُولَىٰ",
                "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ ۝ وَوَضَعْنَا عَنكَ وِزْرَكَ ۝ فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا"
            ),
            romanUrduTranslation = "Chasht ki qasam aur raat ki jab woh chha jaye! Tumhare Rab ne na tumhein chhora hai aur na Woh naraz hua hai. Aur aakhirat tumhare liye duniya se behtar hai.\n\nKya Humne tumhara seena nahi khol diya aur tum par se bojh nahi utar diya? Pas beshak mushkil ke saath aasani hai.",
            urduTranslation = "چاشت کے وقت کی قسم اور رات کی جب وہ چھا جائے! آپ کے رب نے نہ آپ کو چھوڑا ہے اور نہ وہ ناراض ہوا ہے۔ اور بیشک مشکل کے ساتھ آسانی ہے۔",
            englishTranslation = "By the morning brightness, and by the night when it covers with darkness, your Lord has not taken leave of you, nor has He detested you. Indeed, with hardship will be ease.",
            reflectionNote = "Jab dil toota hua ho ya mayoosi mehsoos ho to Surah Ad-Duha yaad dilati hai ke Allah saath hai.",
            fallbackAudioUrls = emptyList(),
            recommendedSeconds = 120
        ),
        SurahTilawat(
            id = "surah_asr_taubah",
            title = "Surah Az-Zumar 39:53 & Al-Asr",
            subtitle = "Rehmat ki umeed aur waqt ki qadar",
            surahNumber = 103,
            ayahKeys = listOf("39:53", "103:1", "103:2", "103:3"),
            arabicLines = listOf(
                "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا",
                "وَالْعَصْرِ ۝ إِنَّ الْإِنسَانَ لَفِي خُسْرٍ ۝ إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ"
            ),
            romanUrduTranslation = "Aye Mere bando jinhon ne apni jaanon par zyadati ki hai, Allah ki rehmat se mayoos na ho! Beshak Allah tamam gunah bakhsh deta hai.\n\nZamane ki qasam! Beshak insaan nuqsan mein hai, siwaye un logon ke jo imaan laye, nek amal kiye, aur haq wa sabr ki wasiyat ki.",
            urduTranslation = "اے میرے بندو! اللہ کی رحمت سے ناامید نہ ہو، بیشک اللہ تمام گناہ معاف فرما دیتا ہے۔ زمانے کی قسم! بیشک انسان خسارے میں ہے سوائے ان کے جو ایمان لائے اور نیک عمل کیے۔",
            englishTranslation = "O My servants who have transgressed against themselves, do not despair of the mercy of Allah. Indeed, Allah forgives all sins. By time, mankind is in loss except those who believe and do righteous deeds.",
            reflectionNote = "Har raat sone se pehle taubah aur kal ki behtari ka naya azm karein.",
            fallbackAudioUrls = emptyList(),
            recommendedSeconds = 120
        )
    )
}

fun todayStr(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Calendar.getInstance().time)
}

fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

fun calculateAgeFromDob(dobStr: String, fallbackBirthYear: Int, referenceDateStr: String = todayStr()): Int {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val dob = Calendar.getInstance().apply { time = sdf.parse(dobStr) ?: throw IllegalArgumentException() }
        val ref = Calendar.getInstance().apply { time = sdf.parse(referenceDateStr) ?: Calendar.getInstance().time }
        var age = ref.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
        if (ref.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) {
            age -= 1
        }
        max(1, age)
    } catch (_: Exception) {
        val refYear = referenceDateStr.take(4).toIntOrNull() ?: currentYear()
        max(1, refYear - fallbackBirthYear)
    }
}

fun daysBetween(startDateStr: String, endDateStr: String): Int {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val start = sdf.parse(startDateStr) ?: return 0
        val end = sdf.parse(endDateStr) ?: return 0
        val diffMillis = end.time - start.time
        (diffMillis / (1000L * 60L * 60L * 24L)).toInt()
    } catch (_: Exception) {
        0
    }
}

fun computeLifeStats(profile: Profile, today: String = todayStr()): LifeStats {
    val age = calculateAgeFromDob(profile.dateOfBirth, profile.birthYear, today)
    val expected = max(age + 1, profile.expectedLife)
    val challengeDaysElapsed = max(0, daysBetween(profile.challengeStart, today))
    val day = challengeDaysElapsed + 1
    val wasted = age.coerceAtMost(expected)
    val remaining = max(0, expected - wasted)
    val dozakhPct = (wasted.toFloat() / expected.toFloat()) * 100f
    val jannatPct = (remaining.toFloat() / expected.toFloat()) * 100f
    return LifeStats(
        age = age,
        wasted = wasted,
        remaining = remaining,
        day = day,
        dozakhPct = dozakhPct.coerceIn(0f, 100f),
        jannatPct = jannatPct.coerceIn(0f, 100f)
    )
}

fun relapseFreeDays(profile: Profile, today: String = todayStr()): Int {
    val reference = profile.lastRelapse?.takeIf { it.isNotBlank() } ?: profile.challengeStart
    return max(0, daysBetween(reference, today))
}

fun buildExcelCsv(profile: Profile, entries: List<DailyEntry>): String {
    fun esc(value: String): String {
        val cleaned = value.replace("\"", "\"\"").replace("\n", " ")
        return "\"$cleaned\""
    }

    val header = listOf(
        "Challenge Day",
        "Challenge Start Date",
        "Name",
        "Email",
        "Date of Birth",
        "Daily Progress %",
        "Current Age",
        "Estimated Life",
        "Years Wasted",
        "Years Left",
        "% Life Remaining",
        "Relapse Count",
        "Religion",
        "Triggers",
        "Zikar",
        "Astagfirullah",
        "Challenge Completed",
        "Satisfied With Your Self Today",
        "Did You Remember Allah",
        "Any Good Thing You Did Today",
        "Motivation For Your Self",
        "Entry Date",
        "Jannat Wish %",
        "Avoid Dozakh %",
        "Night Tilawat Seconds"
    ).joinToString(",")

    val rows = if (entries.isEmpty()) {
        val stats = computeLifeStats(profile)
        listOf(
            listOf(
                stats.day.toString(),
                profile.challengeStart,
                profile.name,
                profile.email,
                profile.dateOfBirth,
                "0%",
                stats.age.toString(),
                profile.expectedLife.toString(),
                stats.wasted.toString(),
                stats.remaining.toString(),
                String.format(Locale.US, "%.2f", stats.jannatPct),
                profile.relapseCount.toString(),
                profile.religion,
                "",
                "",
                "0",
                "false",
                "",
                "",
                "",
                profile.motivations.firstOrNull().orEmpty(),
                todayStr(),
                "0",
                "0",
                "0"
            ).joinToString(",") { esc(it) }
        )
    } else {
        entries.map { entry ->
            val stats = computeLifeStats(profile, entry.date)
            listOf(
                entry.challengeDay.toString(),
                profile.challengeStart,
                profile.name,
                profile.email,
                profile.dateOfBirth,
                "${entry.dailyProgressPercent()}%",
                stats.age.toString(),
                profile.expectedLife.toString(),
                stats.wasted.toString(),
                stats.remaining.toString(),
                String.format(Locale.US, "%.2f", stats.jannatPct),
                profile.relapseCount.toString(),
                profile.religion,
                entry.trigger,
                "${entry.selectedZikr} (${entry.tasbihCount}/${entry.tasbihTarget})",
                entry.astagfirullahCount.toString(),
                (entry.nightDone == "yes" || entry.challengeCompleted).toString(),
                entry.satisfied,
                entry.rememberedAllah,
                entry.goodDeed,
                entry.motivation,
                entry.date,
                entry.jannatWish.toString(),
                entry.avoidDozakh.toString(),
                entry.listeningSeconds.toString()
            ).joinToString(",") { esc(it) }
        }
    }

    return buildString {
        appendLine(header)
        rows.forEach { appendLine(it) }
    }
}

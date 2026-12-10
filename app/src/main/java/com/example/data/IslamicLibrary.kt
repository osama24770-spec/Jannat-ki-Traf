package com.example.data

enum class QariVoice(
    val editionId: String,
    val displayName: String,
    val shortName: String
) {
    ALAFASY("ar.alafasy", "Qari Mishary Rashid Alafasy", "Alafasy"),
    ABDUL_BASIT("ar.abdulbasitmurattal", "Qari Abdul Basit (Murattal)", "Abdul Basit"),
    HUSARY("ar.husary", "Qari Mahmoud Al-Husary", "Al-Husary"),
    MINSHAWI("ar.minshawi", "Qari Siddiq Al-Minshawi", "Minshawi"),
    MAHER("ar.mahermuaiqly", "Qari Maher Al-Muaiqly", "Maher");

    companion object {
        fun fromId(id: String): QariVoice =
            entries.firstOrNull { it.editionId == id } ?: ALAFASY
    }
}

data class PanicDuaItem(
    val stepTitleUrdu: String,
    val arabic: String,
    val urdu: String,
    val referenceUrdu: String
)

object PanicDuas {
    val items: List<PanicDuaItem> = listOf(
        PanicDuaItem(
            stepTitleUrdu = "۱۔ نبی کریم ﷺ کی مسنون دعا",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى",
            urdu = "یا اللہ! میں تجھ سے ہدایت، تقویٰ، پاکدامنی اور بے نیازی مانگتا ہوں۔",
            referenceUrdu = "صحیح مسلم ٢٧٢١"
        ),
        PanicDuaItem(
            stepTitleUrdu = "۲۔ جب نفس قابو سے باہر محسوس ہو",
            arabic = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",
            urdu = "اے دلوں کو پھیرنے والے اللہ! میرے دل کو اپنے دین پر مضبوط رکھ۔",
            referenceUrdu = "سنن الترمذی"
        ),
        PanicDuaItem(
            stepTitleUrdu = "۳۔ اپنے الفاظ میں اللہ سے فریاد",
            arabic = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ",
            urdu = "یا اللہ! میں اس وقت کمزور ہوں۔ میرا نفس مجھے گناہ کی طرف کھینچ رہا ہے۔ یا اللہ، مجھے اس گناہ سے بچا لے۔ میرے اندر پاکدامنی پیدا فرما۔ مجھے اپنی نافرمانی سے بچا اور حلال راستے سے میری خواہش پوری فرما۔",
            referenceUrdu = "دل سے اللہ کی پناہ"
        )
    )
}

enum class HadithBook(
    val key: String,
    val displayName: String,
    val urduName: String,
    val apiEditionAra: String,
    val apiEditionUrd: String,
    val apiEditionEng: String,
    val approxMaxNumber: Int
) {
    BUKHARI(
        key = "bukhari",
        displayName = "Sahih al-Bukhari",
        urduName = "صحیح البخاری",
        apiEditionAra = "ara-bukhari",
        apiEditionUrd = "urd-bukhari",
        apiEditionEng = "eng-bukhari",
        approxMaxNumber = 7563
    ),
    MUSLIM(
        key = "muslim",
        displayName = "Sahih Muslim",
        urduName = "صحیح مسلم",
        apiEditionAra = "ara-muslim",
        apiEditionUrd = "urd-muslim",
        apiEditionEng = "eng-muslim",
        approxMaxNumber = 7450
    ),
    IBN_MAJAH(
        key = "ibnmajah",
        displayName = "Sunan Ibn Majah",
        urduName = "سنن ابن ماجہ",
        apiEditionAra = "ara-ibnmajah",
        apiEditionUrd = "urd-ibnmajah",
        apiEditionEng = "eng-ibnmajah",
        approxMaxNumber = 4341
    )
}

data class HadithItem(
    val book: HadithBook,
    val number: Int,
    val arabic: String,
    val urdu: String,
    val english: String
)

object CuratedHadiths {
    val fallbackByBook: Map<HadithBook, List<HadithItem>> = mapOf(
        HadithBook.BUKHARI to listOf(
            HadithItem(
                book = HadithBook.BUKHARI,
                number = 1,
                arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
                urdu = "تمام اعمال کا دارومدار نیتوں پر ہے، اور ہر شخص کو وہی ملے گا جس کی اس نے نیت کی۔",
                english = "The reward of deeds depends upon the intentions and every person will get the reward according to what he has intended."
            ),
            HadithItem(
                book = HadithBook.BUKHARI,
                number = 6309,
                arabic = "لَلَّهُ أَشَدُّ فَرَحًا بِتَوْبَةِ عَبْدِهِ حِينَ يَتُوبُ إِلَيْهِ",
                urdu = "اللہ تعالیٰ اپنے بندے کی توبہ سے اس سے بھی زیادہ خوش ہوتا ہے جتنا تم میں سے کوئی اپنی کھوئی ہوئی سواری پا کر خوش ہوتا ہے۔",
                english = "Allah is more pleased with the repentance of His servant than anyone of you is pleased with finding his lost camel."
            ),
            HadithItem(
                book = HadithBook.BUKHARI,
                number = 6407,
                arabic = "مَثَلُ الَّذِي يَذْكُرُ رَبَّهُ وَالَّذِي لاَ يَذْكُرُ رَبَّهُ مَثَلُ الْحَيِّ وَالْمَيِّتِ",
                urdu = "اپنے رب کا ذکر کرنے والے اور نہ کرنے والے کی مثال زندہ اور مردہ جیسی ہے۔",
                english = "The example of the one who remembers his Lord in comparison to the one who does not remember his Lord is that of a living creature compared to a dead one."
            )
        ),
        HadithBook.MUSLIM to listOf(
            HadithItem(
                book = HadithBook.MUSLIM,
                number = 2721,
                arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى",
                urdu = "یا اللہ! میں تجھ سے ہدایت، تقویٰ، پاکدامنی اور بے نیازی مانگتا ہوں۔",
                english = "O Allah! Indeed I ask You for guidance, piety, chastity, and self-sufficiency."
            ),
            HadithItem(
                book = HadithBook.MUSLIM,
                number = 2749,
                arabic = "وَالَّذِي نَفْسِي بِيَدِهِ لَوْ لَمْ تُذْنِبُوا لَذَهَبَ اللَّهُ بِكُمْ وَلَجَاءَ بِقَوْمٍ يُذْنِبُونَ فَيَسْتَغْفِرُونَ اللَّهَ فَيَغْفِرُ لَهُمْ",
                urdu = "اس ذات کی قسم جس کے ہاتھ میں میری جان ہے، اگر تم گناہ نہ کرو تو اللہ تمہیں لے جا کر ایسی قوم کو لے آئے جو گناہ کرے پھر معافی مانگے اور اللہ انہیں معاف فرما دے۔",
                english = "By Him in Whose hand is my life, if you were not to commit sin, Allah would sweep you out of existence and replace you by those who sin, ask forgiveness from Allah, and He would pardon them."
            ),
            HadithItem(
                book = HadithBook.MUSLIM,
                number = 2999,
                arabic = "عَجَبًا لِأَمْرِ الْمُؤْمِنِ إِنَّ أَمْرَهُ كُلَّهُ خَيْرٌ",
                urdu = "مومن کا معاملہ عجیب ہے، اس کے ہر حال میں اس کے لیے خیر ہی خیر ہے۔",
                english = "Strange are the ways of a believer for there is good in every affair of his."
            )
        ),
        HadithBook.IBN_MAJAH to listOf(
            HadithItem(
                book = HadithBook.IBN_MAJAH,
                number = 4250,
                arabic = "التَّائِبُ مِنَ الذَّنْبِ كَمَنْ لاَ ذَنْبَ لَهُ",
                urdu = "گناہ سے سچی توبہ کرنے والا ایسا ہے جیسے اس نے گناہ کیا ہی نہ ہو۔",
                english = "The one who repents from sin is like one who did not sin."
            ),
            HadithItem(
                book = HadithBook.IBN_MAJAH,
                number = 4251,
                arabic = "كُلُّ بَنِي آدَمَ خَطَّاءٌ وَخَيْرُ الْخَطَّائِينَ التَّوَّابُونَ",
                urdu = "ہر انسان خطا کار ہے اور بہترین خطا کار وہ ہیں جو کثرت سے توبہ کرتے ہیں۔",
                english = "Every son of Adam commits sin, and the best of those who sin are those who repent."
            ),
            HadithItem(
                book = HadithBook.IBN_MAJAH,
                number = 3846,
                arabic = "سَلُوا اللَّهَ الْعَفْوَ وَالْعَافِيَةَ",
                urdu = "اللہ سے معافی اور عافیت مانگو۔",
                english = "Ask Allah for pardon and well-being."
            )
        )
    )
}

data class SurahMeta(
    val number: Int,
    val englishName: String,
    val arabicName: String,
    val ayahCount: Int
)

object QuranDirectory {
    const val TOTAL_QURAN_AYAHS = 6236

    val all114Surahs: List<SurahMeta> = listOf(
        SurahMeta(1, "Al-Fatihah", "الفاتحة", 7),
        SurahMeta(2, "Al-Baqarah", "البقرة", 286),
        SurahMeta(3, "Aal-E-Imran", "آل عمران", 200),
        SurahMeta(4, "An-Nisa", "النساء", 176),
        SurahMeta(5, "Al-Ma'idah", "المائدة", 120),
        SurahMeta(6, "Al-An'am", "الأنعام", 165),
        SurahMeta(7, "Al-A'raf", "الأعراف", 206),
        SurahMeta(8, "Al-Anfal", "الأنفال", 75),
        SurahMeta(9, "At-Tawbah", "التوبة", 129),
        SurahMeta(10, "Yunus", "يونس", 109),
        SurahMeta(11, "Hud", "هود", 123),
        SurahMeta(12, "Yusuf", "يوسف", 111),
        SurahMeta(13, "Ar-Ra'd", "الرعد", 43),
        SurahMeta(14, "Ibrahim", "إبراهيم", 52),
        SurahMeta(15, "Al-Hijr", "الحجر", 99),
        SurahMeta(16, "An-Nahl", "النحل", 128),
        SurahMeta(17, "Al-Isra", "الإسراء", 111),
        SurahMeta(18, "Al-Kahf", "الكهف", 110),
        SurahMeta(19, "Maryam", "مريم", 98),
        SurahMeta(20, "Taha", "طه", 135),
        SurahMeta(21, "Al-Anbiya", "الأنبياء", 112),
        SurahMeta(22, "Al-Hajj", "الحج", 78),
        SurahMeta(23, "Al-Mu'minun", "المؤمنون", 118),
        SurahMeta(24, "An-Nur", "النور", 64),
        SurahMeta(25, "Al-Furqan", "الفرقان", 77),
        SurahMeta(26, "Ash-Shu'ara", "الشعراء", 227),
        SurahMeta(27, "An-Naml", "النمل", 93),
        SurahMeta(28, "Al-Qasas", "القصص", 88),
        SurahMeta(29, "Al-Ankabut", "العنكبوت", 69),
        SurahMeta(30, "Ar-Rum", "الروم", 60),
        SurahMeta(31, "Luqman", "لقمان", 34),
        SurahMeta(32, "As-Sajdah", "السجدة", 30),
        SurahMeta(33, "Al-Ahzab", "الأحزاب", 73),
        SurahMeta(34, "Saba", "سبإ", 54),
        SurahMeta(35, "Fatir", "فاطر", 45),
        SurahMeta(36, "Ya-Sin", "يس", 83),
        SurahMeta(37, "As-Saffat", "الصافات", 182),
        SurahMeta(38, "Sad", "ص", 88),
        SurahMeta(39, "Az-Zumar", "الزمر", 75),
        SurahMeta(40, "Ghafir", "غافر", 85),
        SurahMeta(41, "Fussilat", "فصلت", 54),
        SurahMeta(42, "Ash-Shura", "الشورى", 53),
        SurahMeta(43, "Az-Zukhruf", "الزخرف", 89),
        SurahMeta(44, "Ad-Dukhan", "الدخان", 59),
        SurahMeta(45, "Al-Jathiyah", "الجاثية", 37),
        SurahMeta(46, "Al-Ahqaf", "الأحقاف", 35),
        SurahMeta(47, "Muhammad", "محمد", 38),
        SurahMeta(48, "Al-Fath", "الفتح", 29),
        SurahMeta(49, "Al-Hujurat", "الحجرات", 18),
        SurahMeta(50, "Qaf", "ق", 45),
        SurahMeta(51, "Adh-Dhariyat", "الذاريات", 60),
        SurahMeta(52, "At-Tur", "الطور", 49),
        SurahMeta(53, "An-Najm", "النجم", 62),
        SurahMeta(54, "Al-Qamar", "القمر", 55),
        SurahMeta(55, "Ar-Rahman", "الرحمن", 78),
        SurahMeta(56, "Al-Waqi'ah", "الواقعة", 96),
        SurahMeta(57, "Al-Hadid", "الحديد", 29),
        SurahMeta(58, "Al-Mujadila", "المجادلة", 22),
        SurahMeta(59, "Al-Hashr", "الحشر", 24),
        SurahMeta(60, "Al-Mumtahanah", "الممتحنة", 13),
        SurahMeta(61, "As-Saff", "الصف", 14),
        SurahMeta(62, "Al-Jumu'ah", "الجمعة", 11),
        SurahMeta(63, "Al-Munafiqun", "المنافقون", 11),
        SurahMeta(64, "At-Taghabun", "التغابن", 18),
        SurahMeta(65, "At-Talaq", "الطلاق", 12),
        SurahMeta(66, "At-Tahrim", "التحريم", 12),
        SurahMeta(67, "Al-Mulk", "الملك", 30),
        SurahMeta(68, "Al-Qalam", "القلم", 52),
        SurahMeta(69, "Al-Haqqah", "الحاقة", 52),
        SurahMeta(70, "Al-Ma'arij", "المعارج", 44),
        SurahMeta(71, "Nuh", "نوح", 28),
        SurahMeta(72, "Al-Jinn", "الجن", 28),
        SurahMeta(73, "Al-Muzzammil", "المزمل", 20),
        SurahMeta(74, "Al-Muddaththir", "المدثر", 56),
        SurahMeta(75, "Al-Qiyamah", "القيامة", 40),
        SurahMeta(76, "Al-Insan", "الإنسان", 31),
        SurahMeta(77, "Al-Mursalat", "المرسلات", 50),
        SurahMeta(78, "An-Naba", "النبأ", 40),
        SurahMeta(79, "An-Nazi'at", "النازعات", 46),
        SurahMeta(80, "Abasa", "عبس", 42),
        SurahMeta(81, "At-Takwir", "التكوير", 29),
        SurahMeta(82, "Al-Infitar", "الانفطار", 19),
        SurahMeta(83, "Al-Mutaffifin", "المطففين", 36),
        SurahMeta(84, "Al-Inshiqaq", "الانشقاق", 25),
        SurahMeta(85, "Al-Buruj", "البروج", 22),
        SurahMeta(86, "At-Tariq", "الطارق", 17),
        SurahMeta(87, "Al-A'la", "الأعلى", 19),
        SurahMeta(88, "Al-Ghashiyah", "الغاشية", 26),
        SurahMeta(89, "Al-Fajr", "الفجر", 30),
        SurahMeta(90, "Al-Balad", "البلد", 20),
        SurahMeta(91, "Ash-Shams", "الشمس", 15),
        SurahMeta(92, "Al-Layl", "الليل", 21),
        SurahMeta(93, "Ad-Duha", "الضحى", 11),
        SurahMeta(94, "Ash-Sharh", "الشرح", 8),
        SurahMeta(95, "At-Tin", "التين", 8),
        SurahMeta(96, "Al-Alaq", "العلق", 19),
        SurahMeta(97, "Al-Qadr", "القدر", 5),
        SurahMeta(98, "Al-Bayyinah", "البينة", 8),
        SurahMeta(99, "Az-Zalzalah", "الزلزلة", 8),
        SurahMeta(100, "Al-Adiyat", "العاديات", 11),
        SurahMeta(101, "Al-Qari'ah", "القارعة", 11),
        SurahMeta(102, "At-Takathur", "التكاثر", 8),
        SurahMeta(103, "Al-Asr", "العصر", 3),
        SurahMeta(104, "Al-Humazah", "الهمزة", 9),
        SurahMeta(105, "Al-Fil", "الفيل", 5),
        SurahMeta(106, "Quraysh", "قريش", 4),
        SurahMeta(107, "Al-Ma'un", "الماعون", 7),
        SurahMeta(108, "Al-Kawthar", "الكوثر", 3),
        SurahMeta(109, "Al-Kafirun", "الكافرون", 6),
        SurahMeta(110, "An-Nasr", "النصر", 3),
        SurahMeta(111, "Al-Masad", "المسد", 5),
        SurahMeta(112, "Al-Ikhlas", "الإخلاص", 4),
        SurahMeta(113, "Al-Falaq", "الفلق", 5),
        SurahMeta(114, "An-Nas", "الناس", 6)
    )
}

data class CompleteQuranPassage(
    val id: String,
    val reference: String,
    val title: String,
    val ayahKeys: List<String>,
    val arabic: String,
    val urdu: String,
    val romanUrdu: String,
    val english: String
) {
    fun toVerseGuidance(directAudioUrl: String? = null): VerseGuidance = VerseGuidance(
        ayahRef = ayahKeys.firstOrNull().orEmpty(),
        reference = reference,
        arabic = arabic,
        urdu = urdu,
        romanUrdu = romanUrdu,
        english = english,
        directAudioUrl = directAudioUrl,
        isHadith = false
    )
}

object CompleteQuranPassages {
    val items: List<CompleteQuranPassage> = listOf(
        CompleteQuranPassage(
            id = "zumar_53_54",
            reference = "Surah Az-Zumar 39:53–54",
            title = "Allah Ki Rehmat Aur Taubah Ka Mukammal Paigham",
            ayahKeys = listOf("39:53", "39:54"),
            arabic = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا ۚ إِنَّهُ هُوَ الْغَفُورُ الرَّحِيمُ ۝ وَأَنِيبُوا إِلَىٰ رَبِّكُمْ وَأَسْلِمُوا لَهُ مِن قَبْلِ أَن يَأْتِيَكُمُ الْعَذَابُ ثُمَّ لَا تُنصَرُونَ",
            urdu = "کہہ دیجئے: اے میرے بندو جنہوں نے اپنی جانوں پر زیادتی کی ہے! اللہ کی رحمت سے ناامید نہ ہو، بیشک اللہ تمام گناہ معاف فرما دیتا ہے، وہی بڑا بخشنے والا نہایت رحم والا ہے۔ اور اپنے رب کی طرف رجوع کرو اور اس کے فرمانبردار بن جاؤ۔",
            romanUrdu = "Keh dijiye: Aye Mere bando jinhon ne apni jaanon par zyadati ki hai, Allah ki rehmat se mayoos na ho! Beshak Allah tamam gunah bakhsh deta hai. Aur apne Rab ki taraf rujoo karo aur Uske farmabardar ban jao.",
            english = "Say, 'O My servants who have transgressed against themselves, do not despair of the mercy of Allah. Indeed, Allah forgives all sins. Indeed, it is He who is the Forgiving, the Merciful.' And return in repentance to your Lord and submit to Him."
        ),
        CompleteQuranPassage(
            id = "nur_30_31",
            reference = "Surah An-Nur 24:30–31",
            title = "Nazar Ki Hifazat Aur Paakdamni Ka Hukm",
            ayahKeys = listOf("24:30", "24:31"),
            arabic = "قُل لِّلْمُؤْمِنِينَ يَغُضُّوا مِنْ أَبْصَارِهِمْ وَيَحْفَظُوا فُرُوجَهُمْ ۚ ذَٰلِكَ أَزْكَىٰ لَهُمْ ۗ إِنَّ اللَّهَ خَبِيرٌ بِمَا يَصْنَعُونَ ۝ وَتُوبُوا إِلَى اللَّهِ جَمِيعًا أَيُّهَ الْمُؤْمِنُونَ لَعَلَّكُمْ تُفْلِحُونَ",
            urdu = "مومن مردوں سے کہہ دیجئے کہ اپنی نگاہیں نیچی رکھیں اور اپنی شرمگاہوں کی حفاظت کریں، یہی ان کے لیے زیادہ پاکیزگی ہے۔ بیشک اللہ خوب جانتا ہے جو وہ کرتے ہیں۔ اور اے مومنو! تم سب اللہ کے حضور توبہ کرو تاکہ تم فلاح پاؤ۔",
            romanUrdu = "Momin mardon se keh dijiye ke apni nigahein neechi rakhein aur apni paakdamni ki hifazat karein — yahi unke liye sab se zyada pakeezgi hai. Aur aye imaan walo, sab mil kar Allah se taubah karo taake tum kamyab ho jao.",
            english = "Tell the believing men to lower their gaze and guard their private parts; that is purer for them. Indeed, Allah is Aware of what they do. And turn to Allah in repentance, all of you, O believers, that you might succeed."
        ),
        CompleteQuranPassage(
            id = "naziat_40_41",
            reference = "Surah An-Nazi'at 79:40–41",
            title = "Nafs Ko Rokne Walon Ke Liye Jannat",
            ayahKeys = listOf("79:40", "79:41"),
            arabic = "وَأَمَّا مَنْ خَافَ مَقَامَ رَبِّهِ وَنَهَى النَّفْسَ عَنِ الْهَوَىٰ ۝ فَإِنَّ الْجَنَّةَ هِيَ الْمَأْوَىٰ",
            urdu = "اور جو شخص اپنے رب کے سامنے کھڑے ہونے سے ڈرا اور اس نے اپنے نفس کو بری خواہش سے روکا، تو بیشک جنت ہی اس کا ٹھکانا ہے۔",
            romanUrdu = "Aur jo shakhs apne Rab ke samne khare hone se dara aur apne nafs ko buri khwahish se roka — to beshak Jannat hi uska thikana hai.",
            english = "But as for he who feared the position of his Lord and prevented the soul from unlawful inclination, then indeed, Paradise will be his refuge."
        ),
        CompleteQuranPassage(
            id = "duha_3_5",
            reference = "Surah Ad-Duha 93:3–5",
            title = "Rab Ne Tumhein Akela Nahi Chhora",
            ayahKeys = listOf("93:3", "93:4", "93:5"),
            arabic = "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ ۝ وَلَلْآخِرَةُ خَيْرٌ لَّكَ مِنَ الْأُولَىٰ ۝ وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ",
            urdu = "آپ کے رب نے نہ آپ کو چھوڑا ہے اور نہ وہ ناراض ہوا ہے۔ اور یقیناً آخرت آپ کے لیے دنیا سے بہتر ہے، اور عنقریب آپ کا رب آپ کو اتنا عطا فرمائے گا کہ آپ راضی ہو جائیں گے۔",
            romanUrdu = "Tumhare Rab ne na tumhein chhora hai aur na Woh naraz hua hai. Aakhirat tumhare liye duniya se behtar hai, aur anqareeb tumhara Rab tumhein itna ata farmayega ke tum khush ho jaoge.",
            english = "Your Lord has not taken leave of you, nor has He detested you. And the Hereafter is better for you than the first life. And your Lord is going to give you, and you will be satisfied."
        ),
        CompleteQuranPassage(
            id = "sharh_5_8",
            reference = "Surah Ash-Sharh 94:5–8",
            title = "Har Mushkil Ke Baad Aasani Aur Rab Ki Taraf Rujoo",
            ayahKeys = listOf("94:5", "94:6", "94:7", "94:8"),
            arabic = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ فَإِذَا فَرَغْتَ فَانصَبْ ۝ وَإِلَىٰ رَبِّكَ فَارْغَب",
            urdu = "پس بیشک مشکل کے ساتھ آسانی ہے، بیشک ہر تنگی کے ساتھ کشادگی ہے۔ پس جب تم فارغ ہو تو عبادت میں محنت کرو اور اپنے رب ہی کی طرف رغبت رکھو۔",
            romanUrdu = "Pas beshak mushkil ke saath aasani hai, beshak har tangi ke saath aasani hai. Jab kaam se farigh ho to Allah ki ibadat mein lag jao aur apne Rab hi se lau lagao.",
            english = "For indeed, with hardship will be ease. Indeed, with hardship will be ease. So when you have finished your duties, stand up for worship, and to your Lord direct your longing."
        ),
        CompleteQuranPassage(
            id = "imran_133_136",
            reference = "Surah Aal-E-Imran 3:133–136",
            title = "Gunah Ke Baad Foran Istighfar Aur Jannat Ki Basharat",
            ayahKeys = listOf("3:133", "3:135", "3:136"),
            arabic = "وَسَارِعُوا إِلَىٰ مَغْفِرَةٍ مِّن رَّبِّكُمْ وَجَنَّةٍ عَرْضُهَا السَّمَاوَاتُ وَالْأَرْضُ أُعِدَّتْ لِلْمُتَّقِينَ ۝ وَالَّذِينَ إِذَا فَعَلُوا فَاحِشَةً أَوْ ظَلَمُوا أَنفُسَهُمْ ذَكَرُوا اللَّهَ فَاسْتَغْفَرُوا لِذُنُوبِهِمْ ۝ أُولَٰئِكَ جَزَاؤُهُم مَّغْفِرَةٌ مِّن رَّبِّهِمْ وَجَنَّاتٌ تَجْرِي مِن تَحْتِهَا الْأَنْهَارُ",
            urdu = "اپنے رب کی مغفرت اور اس جنت کی طرف دوڑو جس کی وسعت آسمانوں اور زمین کے برابر ہے، جو متقیوں کے لیے تیار کی گئی ہے۔ اور وہ لوگ جب کوئی بے حیائی یا اپنی جان پر ظلم کر بیٹھتے ہیں تو فوراً اللہ کو یاد کرتے اور معافی مانگتے ہیں، انہی کا بدلہ رب کی بخشش اور جنت کے باغات ہیں۔",
            romanUrdu = "Apne Rab ki bakhshish aur us Jannat ki taraf tezi se barho jo muttaqiyon ke liye tayyar hai. Jo log gunah kar baithne par fauran Allah ko yaad karke maafi maangte hain — unka inaam Rab ki maghfirat aur hamesha ki Jannat hai.",
            english = "And hasten to forgiveness from your Lord and a garden as wide as the heavens and earth, prepared for the righteous — those who, when they commit an immorality or wrong themselves, remember Allah and seek forgiveness. Their reward is forgiveness and Gardens beneath which rivers flow."
        ),
        CompleteQuranPassage(
            id = "baqarah_152_153",
            reference = "Surah Al-Baqarah 2:152–153",
            title = "Zikr, Shukr, Sabr Aur Namaz Se Allah Ki Madad",
            ayahKeys = listOf("2:152", "2:153"),
            arabic = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ ۝ يَا أَيُّهَا الَّذِينَ آمَنُوا اسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ ۚ إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
            urdu = "پس تم مجھے یاد کرو میں تمہیں یاد کروں گا، اور میرا شکر ادا کرو اور ناشکری نہ کرو۔ اے ایمان والو! صبر اور نماز کے ذریعے مدد مانگو، بیشک اللہ صبر کرنے والوں کے ساتھ ہے۔",
            romanUrdu = "Pas tum Mujhe yaad karo, Main tumhein yaad karunga aur Mera shukr ada karo. Aye imaan walo! Sabr aur namaz se madad hasil karo — beshak Allah sabr karne walon ke saath hai.",
            english = "So remember Me; I will remember you. And be grateful to Me and do not deny Me. O you who have believed, seek help through patience and prayer. Indeed, Allah is with the patient."
        ),
        CompleteQuranPassage(
            id = "baqarah_285_286",
            reference = "Surah Al-Baqarah 2:286",
            title = "Allah Kisi Par Taqat Se Zyada Bojh Nahi Daalta",
            ayahKeys = listOf("2:286"),
            arabic = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا ۚ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا",
            urdu = "اللہ کسی جان پر اس کی طاقت سے زیادہ ذمہ داری نہیں ڈالتا۔ اے ہمارے رب! اگر ہم بھول جائیں یا خطا کر بیٹھیں تو ہماری گرفت نہ فرما، اور ہم سے درگزر فرما، ہمیں بخش دے اور ہم پر رحم فرما۔",
            romanUrdu = "Allah kisi jaan par uski himmat se zyada bojh nahi daalta. Aye hamare Rab! Agar hum bhool jayein ya khata karein to humein maaf farma, bakhsh de aur hum par reham farma.",
            english = "Allah does not charge a soul except with that within its capacity. Our Lord, do not impose blame upon us if we forget or make a mistake. Pardon us and forgive us and have mercy upon us."
        ),
        CompleteQuranPassage(
            id = "rad_28_29",
            reference = "Surah Ar-Ra'd 13:28–29",
            title = "Dil Ka Sukoon Aur Nek Logon Ka Thikana",
            ayahKeys = listOf("13:28", "13:29"),
            arabic = "الَّذِينَ آمَنُوا وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ اللَّهِ ۗ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ۝ الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ طُوبَىٰ لَهُمْ وَحُسْنُ مَآبٍ",
            urdu = "وہ لوگ جو ایمان لائے اور ان کے دل اللہ کے ذکر سے مطمئن ہوتے ہیں، خبردار! اللہ کے ذکر ہی سے دلوں کو اطمینان نصیب ہوتا ہے۔ جو لوگ ایمان لائے اور نیک عمل کیے ان کے لیے خوشحالی اور بہترین ٹھکانا ہے۔",
            romanUrdu = "Khabardar! Allah ke zikr hi se dilon ko sukoon milta hai. Jo log imaan laye aur nek amal kiye, unke liye khushhali aur behtareen thikana (Jannat) hai.",
            english = "Those who have believed and whose hearts are assured by the remembrance of Allah. Unquestionably, by the remembrance of Allah hearts are assured. Those who have believed and done righteous deeds — a good state is theirs and a sweet return."
        ),
        CompleteQuranPassage(
            id = "muminun_1_5",
            reference = "Surah Al-Mu'minun 23:1–5",
            title = "Kamyab Mominon Ki Sifaat: Namaz Aur Paakdamni",
            ayahKeys = listOf("23:1", "23:2", "23:3", "23:5"),
            arabic = "قَدْ أَفْلَحَ الْمُؤْمِنُونَ ۝ الَّذِينَ هُمْ فِي صَلَاتِهِمْ خَاشِعُونَ ۝ وَالَّذِينَ هُمْ عَنِ اللَّغْوِ مُعْرِضُونَ ۝ وَالَّذِينَ هُمْ لِفُرُوجِهِمْ حَافِظُونَ",
            urdu = "یقیناً ایمان والے کامیاب ہو گئے: جو اپنی نمازوں میں خشوع کرتے ہیں، جو فضول کاموں سے دور رہتے ہیں، اور جو اپنی شرمگاہوں (پاکدامنی) کی حفاظت کرتے ہیں۔",
            romanUrdu = "Beshak woh imaan wale kamyab ho gaye jo apni namaz mein khushu rakhte hain, fazool baaton se bachte hain, aur apni paakdamni ki hifazat karte hain.",
            english = "Certainly will the believers have succeeded: They who are during their prayer humbly submissive, and they who turn away from ill speech, and they who guard their chastity."
        ),
        CompleteQuranPassage(
            id = "furqan_68_70",
            reference = "Surah Al-Furqan 25:70–71",
            title = "Taubah Se Gunah Nekiyon Mein Badal Jate Hain",
            ayahKeys = listOf("25:70", "25:71"),
            arabic = "إِلَّا مَن تَابَ وَآمَنَ وَعَمِلَ عَمَلًا صَالِحًا فَأُولَٰئِكَ يُبَدِّلُ اللَّهُ سَيِّئَاتِهِمْ حَسَنَاتٍ ۗ وَكَانَ اللَّهُ غَفُورًا رَّحِيمًا ۝ وَمَن تَابَ وَعَمِلَ صَالِحًا فَإِنَّهُ يَتُوبُ إِلَى اللَّهِ مَتَابًا",
            urdu = "مگر جو شخص توبہ کرے، ایمان لائے اور نیک عمل کرے تو اللہ ایسے لوگوں کی برائیوں کو نیکیوں میں بدل دیتا ہے، اور اللہ بخشنے والا مہربان ہے۔",
            romanUrdu = "Magar jo shakhs sachi taubah kare, imaan laye aur nek amal kare — Allah unki buraiyon ko bhi nekiyoon mein badal deta hai! Aur Allah bara bakhshne wala meherban hai.",
            english = "Except for those who repent, believe and do righteous work. For them Allah will replace their evil deeds with good. And ever is Allah Forgiving and Merciful."
        ),
        CompleteQuranPassage(
            id = "talaq_2_3",
            reference = "Surah At-Talaq 65:2–3",
            title = "Taqwa Aur Tawakkul Se Mushkilat Ka Hal",
            ayahKeys = listOf("65:2", "65:3"),
            arabic = "وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا ۝ وَيَرْزُقْهُ مِنْ حَيْثُ لَا يَحْتَسِبُ ۚ وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ",
            urdu = "اور جو اللہ سے ڈرتا رہے تو اللہ اس کے لیے نکلنے کا راستہ بنا دیتا ہے اور اسے ایسی جگہ سے رزق دیتا ہے جہاں سے اسے گمان بھی نہ ہو۔ اور جو اللہ پر بھروسہ کرے تو اللہ اسے کافی ہے۔",
            romanUrdu = "Aur jo Allah ka taqwa ikhtiyar kare, Allah uske liye har mushkil se nikalne ka rasta bana deta hai, aur jo Allah par bharosa kare to Allah uske liye kaafi hai.",
            english = "And whoever fears Allah — He will make for him a way out and will provide for him from where he does not expect. And whoever relies upon Allah — then He is sufficient for him."
        ),
        CompleteQuranPassage(
            id = "ankabut_69_45",
            reference = "Surah Al-Ankabut 29:45 & 29:69",
            title = "Namaz Burai Se Rokti Hai Aur Mujahada Hidayat Deta Hai",
            ayahKeys = listOf("29:45", "29:69"),
            arabic = "إِنَّ الصَّلَاةَ تَنْهَىٰ عَنِ الْفَحْشَاءِ وَالْمُنكَرِ ۗ وَلَذِكْرُ اللَّهِ أَكْبَرُ ۝ وَالَّذِينَ جَاهَدُوا فِينَا لَنَهْدِيَنَّهُمْ سُبُلَنَا ۚ وَإِنَّ اللَّهَ لَمَعَ الْمُحْسِنِينَ",
            urdu = "بیشک نماز بے حیائی اور برائی سے روکتی ہے، اور اللہ کا ذکر سب سے بڑا ہے۔ اور جو لوگ ہماری راہ میں کوشش (مجاہدہ) کرتے ہیں ہم انہیں ضرور اپنے راستے دکھا دیتے ہیں۔",
            romanUrdu = "Beshak namaz be-hayai aur har burai se rokti hai, aur Allah ka zikr sab se bara hai. Aur jo log Hamari raah mein koshish karte hain Hum unhein zaroor seedha rasta dikhate hain.",
            english = "Indeed, prayer prohibits immorality and wrongdoing, and the remembrance of Allah is greater. And those who strive for Us — We will surely guide them to Our ways."
        ),
        CompleteQuranPassage(
            id = "nahl_96_97",
            reference = "Surah An-Nahl 16:96–97",
            title = "Pakeeza Zindagi Aur Hamesha Ka Ajar",
            ayahKeys = listOf("16:96", "16:97"),
            arabic = "مَا عِندَكُمْ يَنفَدُ ۖ وَمَا عِندَ اللَّهِ بَاقٍ ۗ وَلَنَجْزِيَنَّ الَّذِينَ صَبَرُوا أَجْرَهُم بِأَحْسَنِ مَا كَانُوا يَعْمَلُونَ ۝ مَنْ عَمِلَ صَالِحًا مِّن ذَكَرٍ أَوْ أُنثَىٰ وَهُوَ مُؤْمِنٌ فَلَنُحْيِيَنَّهُ حَيَاةً طَيِّبَةً",
            urdu = "جو تمہارے پاس ہے وہ ختم ہونے والا ہے اور جو اللہ کے پاس ہے وہ باقی رہنے والا ہے۔ اور صبر کرنے والوں کو ہم بہترین اجر ضرور دیں گے۔ جو ایمان کی حالت میں نیک عمل کرے گا ہم اسے پاکیزہ زندگی عطا فرمائیں گے۔",
            romanUrdu = "Jo duniya mein hai woh fana hone wala hai aur jo Allah ke paas hai woh hamesha baqi hai. Jo imaan ke saath nek amal karega Hum use pakeeza zindagi aur behtareen ajar ata farmayenge.",
            english = "Whatever you have will end, but what Allah has is lasting. Whoever does righteousness, whether male or female, while being a believer — We will surely cause them to live a good, pure life."
        ),
        CompleteQuranPassage(
            id = "asr_1_3",
            reference = "Surah Al-Asr 103:1–3",
            title = "Waqt Ki Qasam — Kamyabi Ka Mukammal Nuskha",
            ayahKeys = listOf("103:1", "103:2", "103:3"),
            arabic = "وَالْعَصْرِ ۝ إِنَّ الْإِنسَانَ لَفِي خُسْرٍ ۝ إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ",
            urdu = "زمانے کی قسم! بیشک انسان خسارے میں ہے، سوائے ان لوگوں کے جو ایمان لائے، نیک عمل کرتے رہے، اور ایک دوسرے کو حق کی نصیحت اور صبر کی تلقین کرتے رہے۔",
            romanUrdu = "Zamane ki qasam! Beshak insaan nuqsan mein hai — siwaye un logon ke jo imaan laye, nek amal kiye, aur haq wa sabr ki wasiyat ki.",
            english = "By time, indeed, mankind is in loss — except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience."
        ),
        CompleteQuranPassage(
            id = "baqarah_186",
            reference = "Surah Al-Baqarah 2:186",
            title = "Allah Apne Bande Ke Bohat Qareeb Hai",
            ayahKeys = listOf("2:186"),
            arabic = "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ ۖ فَلْيَسْتَجِيبُوا لِي وَلْيُؤْمِنُوا بِي لَعَلَّهُمْ يَرْشُدُونَ",
            urdu = "اور جب میرے بندے آپ سے میرے متعلق پوچھیں تو (فرما دیجئے) میں بالکل قریب ہوں، جب کوئی پکارنے والا مجھے پکارتا ہے تو میں اس کی دعا قبول کرتا ہوں۔",
            romanUrdu = "Jab Mere bande Aap se Mere baare mein poochein to Main bilkul qareeb hoon! Jab koi Mujhe pukarta hai Main uski dua qabool karta hoon — bas woh Meri baat maanein taake hidayat payein.",
            english = "And when My servants ask you concerning Me — indeed I am near. I respond to the invocation of the supplicant when he calls upon Me. So let them respond to Me and believe in Me that they may be rightly guided."
        )
    )
}

data class QuranicDuaItem(
    val id: Int,
    val category: String,
    val title: String,
    val reference: String,
    val ayahKeys: List<String>,
    val arabic: String,
    val romanUrdu: String,
    val urduMeaning: String,
    val note: String? = null
)

object MasnoonQuranDuas {
    val items: List<QuranicDuaItem> = listOf(
        QuranicDuaItem(
            id = 1,
            category = "Waswason se Hifazat",
            title = "Shaitani waswason se panah",
            reference = "Surah Al-Mu'minun 23:97–98",
            ayahKeys = listOf("23:97", "23:98"),
            arabic = "رَبِّ أَعُوذُ بِكَ مِنْ هَمَزَاتِ الشَّيَاطِينِ ۝ وَأَعُوذُ بِكَ رَبِّ أَنْ يَحْضُرُونِ",
            romanUrdu = "Rabbi a'udhu bika min hamazatish-shayateen. Wa a'udhu bika Rabbi an yahduroon.",
            urduMeaning = "اے میرے رب! میں شیطانوں کے وسوسوں اور ان کی موجودگی سے تیری پناہ مانگتا ہوں۔"
        ),
        QuranicDuaItem(
            id = 2,
            category = "Waswason se Hifazat",
            title = "Shaitan ke hamle se bachne ke liye",
            reference = "Surah Al-A'raf 7:200",
            ayahKeys = listOf("7:200"),
            arabic = "فَاسْتَعِذْ بِاللَّهِ ۚ إِنَّهُ سَمِيعٌ عَلِيمٌ",
            romanUrdu = "Fasta'idh billah, innahu samee'un aleem.",
            urduMeaning = "اللہ کی پناہ مانگو، بیشک وہ سننے اور جاننے والا ہے۔"
        ),
        QuranicDuaItem(
            id = 3,
            category = "Waswason se Hifazat",
            title = "Jinn aur insano ke waswason se panah",
            reference = "Surah An-Naas 114:1–6",
            ayahKeys = listOf("114:1", "114:2", "114:3", "114:4", "114:5", "114:6"),
            arabic = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ",
            romanUrdu = "Qul a'udhu bi Rabbin-naas, Malikin-naas, Ilahin-naas...",
            urduMeaning = "میں لوگوں کے رب کی پناہ مانگتا ہوں وسوسہ ڈالنے والے جن اور انسانوں کے شر سے۔",
            note = "Is surah ko mukammal parho. Is mein waswasa daalne wale jinn aur insano dono ka zikr hai."
        ),
        QuranicDuaItem(
            id = 4,
            category = "Waswason se Hifazat",
            title = "Shaitan ke chhu jane se bachne ke liye",
            reference = "Surah Al-A'raf 7:201",
            ayahKeys = listOf("7:201"),
            arabic = "إِنَّ الَّذِينَ اتَّقَوْا إِذَا مَسَّهُمْ طَائِفٌ مِّنَ الشَّيْطَانِ تَذَكَّرُوا فَإِذَا هُم مُّبْصِرُونَ",
            romanUrdu = "Innal-ladheena-ttaqu idha massahum ta'ifun minash-shaytani tadhakkaroo fa-idha hum mubsiroon.",
            urduMeaning = "جب متقی لوگوں کو شیطان کی طرف سے کوئی وسوسہ چھوتا ہے تو وہ اللہ کو یاد کرتے ہیں اور پھر انہیں حقیقت نظر آنے لگتی ہے۔"
        ),
        QuranicDuaItem(
            id = 5,
            category = "Nafs aur Shahwat par Qaboo",
            title = "Nafs ko buri khwahish se rokne ke liye",
            reference = "Surah An-Nazi'at 79:40–41",
            ayahKeys = listOf("79:40", "79:41"),
            arabic = "وَنَهَى النَّفْسَ عَنِ الْهَوَىٰ ۝ فَإِنَّ الْجَنَّةَ هِيَ الْمَأْوَىٰ",
            romanUrdu = "Wa naha an-nafsa anil-hawa, fa-innal-jannata hiyal-ma'wa.",
            urduMeaning = "جو اپنے نفس کو بری خواہش سے روکتا ہے اس کا ٹھکانا جنت ہے۔"
        ),
        QuranicDuaItem(
            id = 6,
            category = "Nafs aur Shahwat par Qaboo",
            title = "Apne gunahon ki maghfirat ke liye",
            reference = "Surah Al-A'raf 7:23",
            ayahKeys = listOf("7:23"),
            arabic = "رَبَّنَا ظَلَمْنَا أَنفُسَنَا وَإِن لَّمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ",
            romanUrdu = "Rabbana zalamna anfusana wa in lam taghfir lana wa tarhamna lanakoonanna minal-khasireen.",
            urduMeaning = "اے ہمارے رب! ہم نے اپنی جانوں پر ظلم کیا، اگر تو نے ہمیں معاف نہ کیا اور رحم نہ فرمایا تو ہم نقصان اٹھانے والوں میں ہو جائیں گے۔"
        ),
        QuranicDuaItem(
            id = 7,
            category = "Nafs aur Shahwat par Qaboo",
            title = "Apne dil ko tedha hone se bachane ke liye",
            reference = "Surah Aal-e-Imran 3:8",
            ayahKeys = listOf("3:8"),
            arabic = "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً",
            romanUrdu = "Rabbana la tuzigh quloobana ba'da idh hadaytana wa hab lana min ladunka rahmah.",
            urduMeaning = "اے ہمارے رب! ہدایت دینے کے بعد ہمارے دلوں کو ٹیڑھا نہ کرنا اور ہمیں اپنے پاس سے رحمت عطا فرما۔"
        ),
        QuranicDuaItem(
            id = 8,
            category = "Nafs aur Shahwat par Qaboo",
            title = "Apni paakdamni aur hifazat ke liye",
            reference = "Surah Al-Anbiya 21:89",
            ayahKeys = listOf("21:89"),
            arabic = "رَبِّ لَا تَذَرْنِي فَرْدًا وَأَنتَ خَيْرُ الْوَارِثِينَ",
            romanUrdu = "Rabbi la tadharni fardan wa Anta khayrul-waritheen.",
            urduMeaning = "اے میرے رب! مجھے اکیلا نہ چھوڑ اور تو سب سے بہتر وارث ہے۔"
        ),
        QuranicDuaItem(
            id = 9,
            category = "Nafs aur Shahwat par Qaboo",
            title = "Gunah se bachne aur Allah ki madad ke liye",
            reference = "Surah Yusuf 12:33",
            ayahKeys = listOf("12:33"),
            arabic = "رَبِّ السِّجْنُ أَحَبُّ إِلَيَّ مِمَّا يَدْعُونَنِي إِلَيْهِ",
            romanUrdu = "Rabbis-sijnu ahabbu ilayya mimma yad'oonani ilayh.",
            urduMeaning = "اے میرے رب! مجھے قید زیادہ پسند ہے اس گناہ سے جس کی طرف یہ مجھے بلاتے ہیں۔"
        ),
        QuranicDuaItem(
            id = 10,
            category = "Hidayat aur Dil ki Mazbooti",
            title = "Hidayat aur taqwa ke liye",
            reference = "Surah Al-Fatihah 1:6",
            ayahKeys = listOf("1:6"),
            arabic = "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
            romanUrdu = "Ihdinas-siratal-mustaqeem.",
            urduMeaning = "ہمیں سیدھے راستے پر چلا۔"
        ),
        QuranicDuaItem(
            id = 11,
            category = "Hidayat aur Dil ki Mazbooti",
            title = "Allah ki rehmat ke liye",
            reference = "Surah Al-Mu'minun 23:109",
            ayahKeys = listOf("23:109"),
            arabic = "رَبَّنَا آمَنَّا فَاغْفِرْ لَنَا وَارْحَمْنَا وَأَنتَ خَيْرُ الرَّاحِمِينَ",
            romanUrdu = "Rabbana amanna faghfir lana warhamna wa Anta khayrur-rahimeen.",
            urduMeaning = "اے ہمارے رب! ہم ایمان لے آئے، پس ہمیں معاف فرما اور ہم پر رحم کر اور تو سب سے بہتر رحم کرنے والا ہے۔"
        ),
        QuranicDuaItem(
            id = 12,
            category = "Hidayat aur Dil ki Mazbooti",
            title = "Duniya aur akhirat ki bhalai ke liye",
            reference = "Surah Al-Baqarah 2:201",
            ayahKeys = listOf("2:201"),
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            romanUrdu = "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina adhaban-nar.",
            urduMeaning = "اے ہمارے رب! ہمیں دنیا میں بھی بھلائی عطا فرما اور آخرت میں بھی بھلائی عطا فرما اور ہمیں آگ کے عذاب سے بچا۔"
        ),
        QuranicDuaItem(
            id = 13,
            category = "Hidayat aur Dil ki Mazbooti",
            title = "Apne ilm mein izafa ke liye",
            reference = "Surah Ta-Ha 20:114",
            ayahKeys = listOf("20:114"),
            arabic = "رَّبِّ زِدْنِي عِلْمًا",
            romanUrdu = "Rabbi zidni ilma.",
            urduMeaning = "اے میرے رب! میرے علم میں اضافہ فرما۔"
        ),
        QuranicDuaItem(
            id = 14,
            category = "Sabr aur Taqat",
            title = "Mushkil waqt mein Allah par bharosa",
            reference = "Surah Aal-e-Imran 3:173",
            ayahKeys = listOf("3:173"),
            arabic = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            romanUrdu = "Hasbunallahu wa ni'mal-wakeel.",
            urduMeaning = "ہمارے لیے اللہ کافی ہے اور وہ بہترین کارساز ہے۔"
        ),
        QuranicDuaItem(
            id = 15,
            category = "Sabr aur Taqat",
            title = "Allah se sabr aur mazbooti maangne ke liye",
            reference = "Surah Al-Baqarah 2:250",
            ayahKeys = listOf("2:250"),
            arabic = "رَبَّنَا أَفْرِغْ عَلَيْنَا صَبْرًا وَثَبِّتْ أَقْدَامَنَا",
            romanUrdu = "Rabbana afrigh alayna sabran wa thabbit aqdamana.",
            urduMeaning = "اے ہمارے رب! ہم پر صبر نازل فرما اور ہمارے قدم مضبوط کر دے۔"
        ),
        QuranicDuaItem(
            id = 16,
            category = "Rozana Ibadat aur Family",
            title = "Namaz ki pabandi ke liye",
            reference = "Surah Ibrahim 14:40",
            ayahKeys = listOf("14:40"),
            arabic = "رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِن ذُرِّيَّتِي",
            romanUrdu = "Rabbij'alni muqeemas-salati wa min dhurriyyati.",
            urduMeaning = "اے میرے رب! مجھے اور میری اولاد کو نماز قائم کرنے والا بنا دے۔"
        ),
        QuranicDuaItem(
            id = 17,
            category = "Rozana Ibadat aur Family",
            title = "Apne walidain ke liye",
            reference = "Surah Al-Isra 17:24",
            ayahKeys = listOf("17:24"),
            arabic = "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            romanUrdu = "Rabbir-hamhuma kama rabbayani sagheera.",
            urduMeaning = "اے میرے رب! ان دونوں پر رحم فرما جیسا کہ انہوں نے بچپن میں میری پرورش کی۔"
        ),
        QuranicDuaItem(
            id = 18,
            category = "Rozana Ibadat aur Family",
            title = "Apni aur walidain ki maghfirat ke liye",
            reference = "Surah Ibrahim 14:41",
            ayahKeys = listOf("14:41"),
            arabic = "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ",
            romanUrdu = "Rabbana-ghfir li wa liwalidayya wa lil-mu'mineena yawma yaqoomul-hisab.",
            urduMeaning = "اے ہمارے رب! مجھے، میرے والدین کو اور تمام مومنوں کو حساب کے دن بخش دے۔"
        ),
        QuranicDuaItem(
            id = 19,
            category = "Rozana Ibadat aur Family",
            title = "Nek zindagi aur nek family ke liye",
            reference = "Surah Al-Furqan 25:74",
            ayahKeys = listOf("25:74"),
            arabic = "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            romanUrdu = "Rabbana hab lana min azwajina wa dhurriyyatina qurrata a'yunin waj'alna lil-muttaqeena imama.",
            urduMeaning = "اے ہمارے رب! ہمیں ہماری بیویوں اور اولاد سے آنکھوں کی ٹھنڈک عطا فرما اور ہمیں متقی لوگوں کا امام بنا۔"
        ),
        QuranicDuaItem(
            id = 20,
            category = "Aakhri Taubah",
            title = "Apni jaan par zulm karne ke baad Allah ki taraf rujoo",
            reference = "Surah Al-Anbiya 21:87",
            ayahKeys = listOf("21:87"),
            arabic = "لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            romanUrdu = "La ilaha illa Anta Subhanaka inni kuntu minaz-zalimeen.",
            urduMeaning = "تیرے سوا کوئی معبود نہیں، تو پاک ہے، بیشک میں ہی قصوروار ہوں۔"
        )
    )

    fun pickRandomThree(): List<QuranicDuaItem> = items.shuffled().take(3)
}

data class ChastityHadith(
    val reference: String,
    val narrator: String,
    val basharatBadge: String,
    val arabic: String,
    val urdu: String,
    val romanUrdu: String,
    val english: String
)

object DailyChastityHadiths {
    val items: List<ChastityHadith> = listOf(
        ChastityHadith(
            reference = "Sahih al-Bukhari 6474",
            narrator = "Sahl ibn Sa'd (RA) · Farman-e-Nabi ﷺ",
            basharatBadge = "JANNAT KI ZAMANAT",
            arabic = "مَنْ يَضْمَنْ لِي مَا بَيْنَ لَحْيَيْهِ وَمَا بَيْنَ رِجْلَيْهِ أَضْمَنْ لَهُ الْجَنَّةَ",
            urdu = "رسول اللہ ﷺ نے فرمایا: جو شخص مجھے اپنی زبان اور اپنی شرمگاہ (پاکدامنی) کی ضمانت دے دے، میں اس کے لیے جنت کی ضمانت دیتا ہوں۔",
            romanUrdu = "Rasoolullah ﷺ ne farmaya: Jo shakhs Mujhe apni zuban aur apni sharmgah (paakdamni) ki zamanat de de, Main uske liye Jannat ki zamanat deta hoon.",
            english = "Whoever can guarantee me the chastity of what is between his two jawbones and what is between his two legs, I guarantee Paradise for him."
        ),
        ChastityHadith(
            reference = "Sahih al-Bukhari 660 & Muslim 1031",
            narrator = "Abu Hurairah (RA) · Arsh Ka Saya",
            basharatBadge = "ARSH-E-ILAHI KA SAYA",
            arabic = "سَبْعَةٌ يُظِلُّهُمُ اللَّهُ فِي ظِلِّهِ يَوْمَ لَا ظِلَّ إِلَّا ظِلُّهُ... وَرَجُلٌ دَعَتْهُ امْرَأَةٌ ذَاتُ مَنْصِبٍ وَجَمَالٍ فَقَالَ إِنِّي أَخَافُ اللَّهَ",
            urdu = "قیامت کے دن جب اللہ کے عرش کے سوا کوئی سایہ نہ ہوگا، اللہ ان خوش نصیبوں کو اپنے سائے میں جگہ دے گا جن میں سے ایک وہ جوان ہے جسے گناہ کی دعوت ملی تو اس نے کہا: میں اللہ سے ڈرتا ہوں۔",
            romanUrdu = "Qayamat ke din jab Arsh ke siwa koi saya na hoga, Allah unhein Apne saye mein rakhega jo shahwat ki dawat milne par kahe: Inni akhaful-lah (Main Allah se darta hoon).",
            english = "Seven will Allah shade under His shade on the Day when there is no shade except His... among them a man who declines temptation out of fear of Allah, saying: 'Indeed, I fear Allah.'"
        ),
        ChastityHadith(
            reference = "Musnad Ahmad · Al-Hakim (Sahih)",
            narrator = "Hudhaifah (RA) · Hadith-e-Qudsi",
            basharatBadge = "IMAAN KI HALAWAT",
            arabic = "النَّظْرَةُ سَهْمٌ مِنْ سِهَامِ إِبْلِيسَ مَسْمُومَةٌ فَمَنْ تَرَكَهَا مِنْ خَوْفِ اللَّهِ أَثَابَهُ اللَّهُ إِيمَانًا يَجِدُ حَلَاوَتَهُ فِي قَلْبِهِ",
            urdu = "حدیث قدسی: بدنگاہی ابلیس کے زہریلے تیروں میں سے ایک تیر ہے۔ جو شخص میرے خوف سے اسے چھوڑ دے گا، میں اسے ایسا ایمان عطا کروں گا جس کی مٹھاس وہ اپنے دل میں محسوس کرے گا۔",
            romanUrdu = "Allah Farmata hai: Bad-nigahi shaitan ke zehreele teeron mein se ek teer hai; jo Mere khauf se isay chhor dega Main use aisa Imaan dunga jiski mithas woh apne dil mein payega.",
            english = "The forbidden gaze is a poisoned arrow of Shaytan. Whoever abandons it out of fear of Allah, Allah grants him such faith whose sweetness he immediately feels in his heart."
        ),
        ChastityHadith(
            reference = "Sunan at-Tirmidhi 1669 & Musnad Ahmad",
            narrator = "Abu Umamah (RA) · Farman-e-Nabi ﷺ",
            basharatBadge = "QAYAMAT KA NOOR",
            arabic = "مَا مِنْ مُسْلِمٍ يَنْظُرُ إِلَى مَحَاسِنِ امْرَأَةٍ ثُمَّ يَغُضُّ بَصَرَهُ إِلَّا أَحْدَثَ اللَّهُ لَهُ عِبَادَةً يَجِدُ حَلَاوَتَهَا",
            urdu = "نبی کریم ﷺ نے فرمایا: جو مسلمان کسی غیر محرم پر نظر پڑنے کے فوراً بعد اپنی نگاہ نیچی کر لے، اللہ اس کے لیے ایسی عبادت پیدا فرما دیتا ہے جس کی لذت وہ اپنے دل میں پاتا ہے۔",
            romanUrdu = "Jo Musalman nazar parne par fauran apni nigah jhuka le, Allah uske liye aisi ibadat aur sukoon paida farmata hai jiski lazzat woh apne dil mein mehsoos karta hai.",
            english = "No Muslim glances at temptation and then lowers his gaze except that Allah creates for him an act of worship whose sweetness he tastes in his heart."
        ),
        ChastityHadith(
            reference = "Musnad Ahmad 23074 (Sahih)",
            narrator = "Nabi Kareem ﷺ · Pakeeza Badla",
            basharatBadge = "ALLAH KA BEHTAREEN BADLA",
            arabic = "إِنَّكَ لَنْ تَدَعَ شَيْئًا لِلَّهِ عَزَّ وَجَلَّ إِلَّا بَدَّلَكَ اللَّهُ بِهِ مَا هُوَ خَيْرٌ لَكَ مِنْهُ",
            urdu = "رسول اللہ ﷺ نے فرمایا: تم اللہ کی رضا کے لیے جو بھی گناہ یا خواہش چھوڑو گے، اللہ اس کے بدلے تمہیں اس سے کہیں بہتر عطا فرمائے گا۔",
            romanUrdu = "Tum Allah ke liye jo bhi buri khwahish ya gunah chhoroge, Allah uske badle tumhein usse kahin zyada behtareen cheez ata farmayega.",
            english = "You will never leave anything for the sake of Allah Almighty except that Allah will replace it for you with something far better."
        ),
        ChastityHadith(
            reference = "Sahih Muslim 1469 & Bukhari",
            narrator = "Abdullah ibn Mas'ud (RA) · Farman-e-Nabi ﷺ",
            basharatBadge = "PAAKDAMNI KA INAAM",
            arabic = "وَمَنْ يَسْتَعْفِفْ يُعِفَّهُ اللَّهُ، وَمَنْ يَسْتَغْنِ يُغْنِهِ اللَّهُ، وَمَنْ يَتَصَبَّرْ يُصَبِّرْهُ اللَّهُ",
            urdu = "نبی اکرم ﷺ نے فرمایا: جو پاکدامن رہنا چاہے اللہ اسے پاکدامنی عطا فرما دیتا ہے، اور جو صبر کی کوشش کرے اللہ اسے صبر کی طاقت دے دیتا ہے۔",
            romanUrdu = "Nabi Kareem ﷺ ne farmaya: Jo paakdamni chahta hai Allah use paakdamni ata farma deta hai, aur jo sabr ki koshish kare Allah use himmat aur sabr de deta hai.",
            english = "Whoever seeks chastity, Allah will make him chaste; whoever seeks contentment, Allah will make him self-sufficient; and whoever strives for patience, Allah will grant him patience."
        ),
        ChastityHadith(
            reference = "Sunan at-Tirmidhi 2517 (Hasan Sahih)",
            narrator = "Sahabi Hadith · Jahanam Se Nijat",
            basharatBadge = "DOZAKH KI AAG HARAM",
            arabic = "عَيْنَانِ لَا تَمَسُّهُمَا النَّارُ: عَيْنٌ بَكَتْ مِنْ خَشْيَةِ اللَّهِ، وَعَيْنٌ بَاتَتْ تَحْرُسُ فِي سَبِيلِ اللَّهِ",
            urdu = "رسول اللہ ﷺ نے فرمایا: دو آنکھوں کو جہنم کی آگ نہیں چھوئے گی: ایک وہ آنکھ جو اللہ کے خوف سے روئی، اور ایک وہ آنکھ جو اللہ کی راہ میں جاگ کر پہرہ دیتی رہی۔",
            romanUrdu = "Do aankhon ko Jahannam ki aag nahi chhuegi: ek woh aankh jo Allah ke khauf se royi, aur doosri jo Allah ki raah mein jaag kar nigrani karti rahi.",
            english = "Two eyes will never be touched by the Fire: an eye that wept out of fear of Allah, and an eye that kept watch in the path of Allah."
        ),
        ChastityHadith(
            reference = "Surah Al-Ahzab 33:35 & Sahih Muslim",
            narrator = "Allah Ka Wada · Maghfirat Aur Azeem Ajar",
            basharatBadge = "AZEEM MAGHFIRAT",
            arabic = "وَالْحَافِظِينَ فُرُوجَهُمْ وَالْحَافِظَاتِ وَالذَّاكِرِينَ اللَّهَ كَثِيرًا وَالذَّاكِرَاتِ أَعَدَّ اللَّهُ لَهُم مَّغْفِرَةً وَأَجْرًا عَظِيمًا",
            urdu = "اللہ کا وعدہ: اپنی شرمگاہوں (پاکدامنی) کی حفاظت کرنے والے مرد اور عورتیں اور کثرت سے اللہ کا ذکر کرنے والے — ان سب کے لیے اللہ نے بخشش اور بہت بڑا اجر تیار کر رکھا ہے۔",
            romanUrdu = "Allah Farmata hai: Apni paakdamni ki hifazat karne walon aur kasrat se Allah ka zikr karne walon ke liye Allah ne maghfirat aur bohot bara ajar tayyar kar rakha hai.",
            english = "Allah has promised: For the men and women who guard their chastity and remember Allah abundantly — Allah has prepared for them complete forgiveness and a tremendous reward."
        ),
        ChastityHadith(
            reference = "Sunan Ibn Majah 4250",
            narrator = "Abdullah ibn Mas'ud (RA) · Farman-e-Nabi ﷺ",
            basharatBadge = "GUNAHON SE PAAKI",
            arabic = "التَّائِبُ مِنَ الذَّنْبِ كَمَنْ لَا ذَنْبَ لَهُ",
            urdu = "رسول اللہ ﷺ نے فرمایا: گناہ اور شہوت سے سچی توبہ کرنے والا ایسا پاک صاف ہو جاتا ہے جیسے اس نے کبھی کوئی گناہ کیا ہی نہ ہو۔",
            romanUrdu = "Nabi Kareem ﷺ ne farmaya: Gunah se sachi taubah karne wala aisa paak ho jata hai jaise usne kabhi koi gunah kiya hi na ho.",
            english = "The one who sincerely repents from sin is just like one who has never committed sin at all."
        ),
        ChastityHadith(
            reference = "Sahih Muslim 2721",
            narrator = "Abdullah ibn Mas'ud (RA) · Masnoon Dua",
            basharatBadge = "NABAWI PAAKDAMNI DUA",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى",
            urdu = "نبی کریم ﷺ خود یہ دعا مانگتے تھے: یا اللہ! میں تجھ سے ہدایت، تقویٰ، پاکدامنی (شہوت سے حفاظت) اور دل کی بے نیازی مانگتا ہوں۔",
            romanUrdu = "Nabi Kareem ﷺ dua farmate: Ya Allah! Main Tujh se hidayat, taqwa, paakdamni aur be-niyazi maangta hoon.",
            english = "The Prophet ﷺ supplicated: O Allah, I ask You for guidance, piety, chastity (guarding from desires), and contentment."
        ),
        ChastityHadith(
            reference = "Musnad Ahmad · Al-Hakim (Hasan)",
            narrator = "Ubadah ibn as-Samit (RA) · Farman-e-Nabi ﷺ",
            basharatBadge = "JANNAT KE 8 DARWAZE",
            arabic = "اضْمَنُوا لِي سِتًّا مِنْ أَنْفُسِكُمْ أَضْمَنْ لَكُمُ الْجَنَّةَ: اصْدُقُوا إِذَا حَدَّثْتُمْ... وَاحْفَظُوا فُرُوجَكُمْ وَغُضُّوا أَبْصَارَكُمْ",
            urdu = "رسول اللہ ﷺ نے فرمایا: تم مجھے چھ باتوں کی ضمانت دو میں تمہیں جنت کی ضمانت دیتا ہوں: سچ بولو، وعدہ پورا کرو، امانت ادا کرو، اپنی شرمگاہ کی حفاظت کرو اور اپنی نگاہیں نیچی رکھو۔",
            romanUrdu = "Nabi ﷺ ne farmaya: Mujhe 6 baaton ki zamanat do Main tumhein Jannat ki zamanat deta hoon — un mein apni paakdamni ki hifazat aur nigahein neechi rakhna shamil hai.",
            english = "Guarantee me six things and I guarantee you Paradise: speak truth, fulfill promises, return trusts, guard your chastity, lower your gaze, and restrain your hands."
        ),
        ChastityHadith(
            reference = "Sahih Muslim 2999 & Bukhari 6309",
            narrator = "Suhaib (RA) & Anas (RA) · Rab Ki Khushi",
            basharatBadge = "ALLAH KI RAZA",
            arabic = "لَلَّهُ أَشَدُّ فَرَحًا بِتَوْبَةِ عَبْدِهِ حِينَ يَتُوبُ إِلَيْهِ",
            urdu = "نبی اکرم ﷺ نے فرمایا: جب بندہ خواہشات کو کچل کر اپنے رب کی طرف لوٹتا ہے تو اللہ تعالیٰ اس کی توبہ اور واپسی سے حد درجہ خوش ہوتا ہے۔",
            romanUrdu = "Jab banda nafsani khwahishat ko chhor kar Allah ki taraf rujoo karta hai to Allah uski waapsi aur taubah se be-had khush hota hai.",
            english = "Allah rejoices over the return and repentance of His servant more deeply than anyone can imagine."
        )
    )

    fun dailyIndexForDate(dateStr: String): Int {
        return try {
            val parts = dateStr.split("-")
            if (parts.size == 3) {
                val y = parts[0].toIntOrNull() ?: 2026
                val m = parts[1].toIntOrNull() ?: 1
                val d = parts[2].toIntOrNull() ?: 1
                ((y * 372) + (m * 31) + d).mod(items.size)
            } else 0
        } catch (_: Exception) {
            0
        }
    }

    fun dailyForDate(dateStr: String): ChastityHadith = items[dailyIndexForDate(dateStr)]
}

data class BedtimeSurahItem(
    val id: String,
    val title: String,
    val reference: String,
    val fazilatNote: String,
    val ayahKeys: List<String>,
    val arabic: String,
    val romanUrdu: String,
    val urdu: String,
    val english: String,
    val repeatTarget: Int = 1
)

object BedtimeSurahsLibrary {
    val items: List<BedtimeSurahItem> = listOf(
        BedtimeSurahItem(
            id = "surah_mulk",
            title = "Surah Al-Mulk (67:1–30)",
            reference = "Jami' at-Tirmidhi 2890 · Qabr Ki Hifazat",
            fazilatNote = "Nabi Kareem ﷺ rozana sone se pehle Surah Al-Mulk tilawat farmate the; yeh qabr ke azaab se hifazat aur shafa'at karti hai.",
            ayahKeys = (1..30).map { "67:$it" },
            arabic = "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ ۝ الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ الْعَزِيزُ الْغَفُورُ",
            romanUrdu = "Tabarakal-ladhi bi-yadihil-mulku wa huwa 'ala kulli shay'in qadeer. Alladhi khalaqal-mawta wal-hayata li-yabluwakum ayyukum ahsanu 'amala, wa huwal-'Azeezul-Ghafoor. (Mukammal Surah Al-Mulk 30 Ayaat Tilawat button se sunain.)",
            urdu = "بڑی برکت والا ہے وہ جس کے ہاتھ میں ساری بادشاہت ہے اور وہ ہر چیز پر قادر ہے۔ جس نے موت اور زندگی کو پیدا کیا تاکہ تمہیں آزمائے کہ تم میں سے کس کے عمل سب سے اچھے ہیں، اور وہ زبردست بخشنے والا ہے۔",
            english = "Blessed is He in whose hand is dominion, and He is over all things competent — He who created death and life to test you as to which of you is best in deed."
        ),
        BedtimeSurahItem(
            id = "ayat_ul_kursi",
            title = "Ayat-ul-Kursi — Surah Al-Baqarah 2:255",
            reference = "Sahih al-Bukhari 2311 · Subah Tak Hifazat",
            fazilatNote = "Rasool Allah ﷺ ne Ayat-ul-Kursi sone se pehle parhne ki fazilat ki tasdeeq farmayi. Isay parhne wale ke liye Allah ki taraf se hifazat hoti hai aur shaitan subah tak qareeb nahi aata.",
            ayahKeys = listOf("2:255"),
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            romanUrdu = "Allahu la ilaha illa Huwal-Hayyul-Qayyum. La ta'khudhuhu sinatun wa la nawm. Lahu ma fis-samawati wa ma fil-ard. Man dhal-ladhi yashfa'u 'indahu illa bi-idhnih. Ya'lamu ma bayna aydeehim wa ma khalfahum, wa la yuheetoona bi-shay'in min 'ilmihi illa bima sha'a. Wasi'a kursiyyuhus-samawati wal-ard, wa la ya'ooduhu hifzuhuma, wa Huwal-'Aliyyul-'Azeem.",
            urdu = "اللہ کے سوا کوئی معبود نہیں، وہ زندہ ہے، سب کو تھامنے والا ہے۔ اسے نہ اونگھ آتی ہے نہ نیند۔ آسمانوں اور زمین میں جو کچھ ہے سب اسی کا ہے۔ کون ہے جو اس کی اجازت کے بغیر اس کے ہاں سفارش کر سکے؟ وہ سب جانتا ہے جو ان کے آگے ہے اور جو ان کے پیچھے ہے، اور وہ اس کے علم میں سے کسی چیز کا احاطہ نہیں کر سکتے مگر جتنا وہ چاہے۔ اس کی کرسی نے آسمانوں اور زمین کو گھیر رکھا ہے، اور ان دونوں کی حفاظت اسے ذرا بھی نہیں تھکاتی، اور وہ بلند و عظیم ہے۔",
            english = "Allah — there is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great."
        ),
        BedtimeSurahItem(
            id = "baqarah_last_two",
            title = "Surah Al-Baqarah Ki Aakhri 2 Ayaat — 2:285–286",
            reference = "Sahih al-Bukhari 5009 · Raat Ke Liye Kaafi",
            fazilatNote = "Nabi ﷺ ne farmaya ke jo shakhs raat ko Surah Baqarah ki aakhri do ayaat parhe, woh uske liye har aafat aur shaitani shar se kaafi ho jayengi.",
            ayahKeys = listOf("2:285", "2:286"),
            arabic = "آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِ ۚ وَقَالُوا سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ ۝ لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا ۚ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِن قَبْلِنَا ۚ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ ۖ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا ۚ أَنتَ مَوْلَانَا فَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ",
            romanUrdu = "Amanar-Rasoolu bima unzila ilayhi mir-Rabbihi wal-mu'minoon. Kullun amana billahi wa mala'ikatihi wa kutubihi wa rusulih... La yukallifullahu nafsan illa wus'aha. Rabbana la tu'akhidhna in naseena aw akhta'na... Wa'fu 'anna waghfir lana warhamna, Anta mawlana fansurna 'alal-qawmil-kafireen.",
            urdu = "رسول ایمان لائے اس پر جو ان کے رب کی طرف سے ان پر نازل کیا گیا اور مومن بھی ایمان لائے؛ سب اللہ، اس کے فرشتوں، اس کی کتابوں اور اس کے رسولوں پر ایمان لائے۔ اور انہوں نے کہا ہم نے سنا اور اطاعت کی، اے ہمارے رب ہم تیری بخشش چاہتے ہیں اور تیری ہی طرف لوٹنا ہے۔ اللہ کسی جان پر اس کی طاقت سے زیادہ بوجھ نہیں ڈالتا۔ اے ہمارے رب! اگر ہم بھول جائیں یا خطا کر بیٹھیں تو ہماری گرفت نہ فرمانا، ہم سے درگزر فرما، ہمیں بخش دے اور ہم پر رحم فرما۔",
            english = "The Messenger has believed in what was revealed to him from his Lord, and so have the believers. Each has believed in Allah, His angels, His books, and His messengers... Allah does not charge a soul except with that within its capacity. Our Lord, do not impose blame upon us if we forget or make a mistake; pardon us, forgive us, and have mercy upon us."
        ),
        BedtimeSurahItem(
            id = "teen_qul_3x",
            title = "Teen Qul — Al-Ikhlas (112), Al-Falaq (113), An-Naas (114)",
            reference = "Sahih al-Bukhari 5017 · Har Ek 3 Martaba",
            fazilatNote = "Hazrat Aisha (RA) farmati hain ke Nabi ﷺ har raat bistar par dono haath jama karke unmein halki phoonk maarte, Teen Qul parhte, aur jism par haath pherte — yeh amal 3 martaba karte.",
            ayahKeys = (1..4).map { "112:$it" } + (1..5).map { "113:$it" } + (1..6).map { "114:$it" },
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ\n\nقُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ\n\nقُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ",
            romanUrdu = "1) Qul huwallahu ahad. Allahus-samad. Lam yalid wa lam yoolad. Wa lam yakul-lahu kufuwan ahad.\n2) Qul a'udhu bi Rabbil-falaq. Min sharri ma khalaq. Wa min sharri ghasiqin idha waqab. Wa min sharrin-naffathati fil-uqad. Wa min sharri hasidin idha hasad.\n3) Qul a'udhu bi Rabbin-naas. Malikin-naas. Ilahin-naas. Min sharril-waswasil-khannaas. Alladhi yuwaswisu fi sudoorin-naas. Minal-jinnati wan-naas.\n(Haathon par phoonk maar kar jism par pher lein — 3 martaba)",
            urdu = "۱۔ کہو اللہ ایک ہے، اللہ بے نیاز ہے، نہ اس کی کوئی اولاد ہے اور نہ وہ کسی کی اولاد ہے، اور کوئی اس کے برابر نہیں۔\n۲۔ میں صبح کے رب کی پناہ مانگتا ہوں ہر مخلوق کے شر سے، اندھیری رات کے شر سے، جادو کرنے والوں کے شر سے اور حسد کرنے والے کے شر سے۔\n۳۔ میں انسانوں کے رب، بادشاہ اور معبود کی پناہ مانگتا ہوں وسوسہ ڈالنے والے کے شر سے جو دلوں میں وسوسہ ڈالتا ہے، چاہے جن ہو یا انسان۔",
            english = "1. Say: He is Allah, Who is One, the Eternal Refuge. 2. I seek refuge in the Lord of daybreak from the evil of what He created. 3. I seek refuge in the Lord of mankind from the retreating whisperer among jinn and mankind. (Blow gently into hands and wipe over body 3 times.)",
            repeatTarget = 3
        ),
        BedtimeSurahItem(
            id = "surah_kafirun",
            title = "Surah Al-Kafirun (109:1–6)",
            reference = "Sunan Abi Dawud 5055 · Shirk Se Bara'at",
            fazilatNote = "Nabi ﷺ ne Hazrat Nawfal (RA) ko sone se pehle Surah Al-Kafirun parhne ki taleem di aur farmaya ke ise parh kar so jao, kyun ke ye shirk se bara'at hai.",
            ayahKeys = (1..6).map { "109:$it" },
            arabic = "قُلْ يَا أَيُّهَا الْكَافِرُونَ ۝ لَا أَعْبُدُ مَا تَعْبُدُونَ ۝ وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ ۝ وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ ۝ وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ ۝ لَكُمْ دِينُكُمْ وَلِيَ دِينِ",
            romanUrdu = "Qul ya ayyuhal-kafiroon. La a'budu ma ta'budoon. Wa la antum 'abidoona ma a'bud. Wa la ana 'abidum-ma 'abadtum. Wa la antum 'abidoona ma a'bud. Lakum deenukum wa liya deen.",
            urdu = "کہہ دیجئے: اے کافرو! میں ان کی عبادت نہیں کرتا جن کی تم عبادت کرتے ہو، اور نہ تم اس کی عبادت کرنے والے ہو جس کی میں عبادت کرتا ہوں۔ تمہارے لیے تمہارا دین ہے اور میرے لیے میرا دین ہے۔",
            english = "Say, 'O disbelievers, I do not worship what you worship. Nor are you worshippers of what I worship. For you is your religion, and for me is my religion.'"
        )
    )
}

data class BedtimeMasnoonDua(
    val id: Int,
    val title: String,
    val reference: String,
    val arabic: String,
    val romanUrdu: String,
    val meaningUrdu: String,
    val sunnahTip: String? = null
)

object BedtimeMasnoonDuas {
    val items: List<BedtimeMasnoonDua> = listOf(
        BedtimeMasnoonDua(
            id = 1,
            title = "Sone aur Jaagne ki Dua",
            reference = "Sahih al-Bukhari 6312",
            arabic = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            romanUrdu = "Bismika Allahumma amootu wa ahya.",
            meaningUrdu = "Ae Allah! Tere hi naam ke saath main sota hoon aur Tere hi naam ke saath zinda hota hoon."
        ),
        BedtimeMasnoonDua(
            id = 2,
            title = "Allah Ke Hawale Apne Aap Ko Karne Ki Dua",
            reference = "Sahih al-Bukhari 6311 · Sahih Muslim 2710 · Abi Dawud 5046",
            arabic = "اللَّهُمَّ أَسْلَمْتُ نَفْسِي إِلَيْكَ، وَفَوَّضْتُ أَمْرِي إِلَيْكَ، وَوَجَّهْتُ وَجْهِي إِلَيْكَ، وَأَلْجَأْتُ ظَهْرِي إِلَيْكَ، رَغْبَةً وَرَهْبَةً إِلَيْكَ، لَا مَلْجَأَ وَلَا مَنْجَا مِنْكَ إِلَّا إِلَيْكَ، آمَنْتُ بِكِتَابِكَ الَّذِي أَنْزَلْتَ، وَبِنَبِيِّكَ الَّذِي أَرْسَلْتَ",
            romanUrdu = "Allahumma aslamtu nafsi ilaika, wa fawwadtu amri ilaika, wa wajjahtu wajhi ilaika, wa alja'tu zahri ilaika, raghbatan wa rahbatan ilaika. La malja'a wa la manja minka illa ilaika. Aamantu bikitabikal-ladhi anzalta, wa binabiyyikal-ladhi arsalta.",
            meaningUrdu = "Ae Allah! Maine apne aap ko Tere hawale kar diya, apna maamla Tujhe sonp diya, apna chehra Teri taraf kar liya aur apni peeth Tere sahare laga di. Main Teri rehmat ki umeed aur Tere azaab ke khauf ke saath aisa karta hoon. Tere siwa koi panah aur nijaat ki jagah nahi. Main Teri nazil ki hui kitab aur Tere bheje hue Nabi par iman rakhta hoon.",
            sunnahTip = "Khaas Hidayat: Nabi ﷺ ne farmaya ke agar is dua ke baad us raat maut aa jaye to fitrat par maut hogi. Isay sone se pehle apne aakhri alfaaz banane ki koshish karein."
        ),
        BedtimeMasnoonDua(
            id = 3,
            title = "Bistar Par Letne Ki Dua",
            reference = "Sunan Abi Dawud 5050 · Sahih al-Bukhari 6320",
            arabic = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ، إِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ",
            romanUrdu = "Bismika Rabbi wada'tu janbi wa bika arfa'uhu. In amsakta nafsi farhamha, wa in arsaltaha fahfazha bima tahfazu bihi ibadakas-saliheen.",
            meaningUrdu = "Ae mere Rabb! Tere naam ke saath maine apna pehlu rakha aur Tere hi hukm se ise uthaoonga. Agar Tu meri jaan rok le to us par reham farma aur agar use wapas bhej de to uski hifazat farma, jis tarah Tu apne nek bandon ki hifazat karta hai."
        ),
        BedtimeMasnoonDua(
            id = 4,
            title = "Allah Ki Hifazat aur Qayamat Ke Azaab Se Panah",
            reference = "Sunan Abi Dawud 5045 · Jami' at-Tirmidhi 3398",
            arabic = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ",
            romanUrdu = "Allahumma qini adhaba-ka yawma tab'athu ibadak.",
            meaningUrdu = "Ae Allah! Jis din Tu apne bandon ko dobara uthayega, mujhe us din apne azaab se bacha lena.",
            sunnahTip = "Sunnat Tip: Is dua ko parhte waqt apna dahina haath dahine gaal ke neeche rakhna Sunnat se sabit hai (Jami' at-Tirmidhi 3398)."
        )
    )
}

data class BedtimeSunnahDeed(
    val stepNumber: Int,
    val title: String,
    val detail: String
)

object BedtimeSunnahDeeds {
    val items: List<BedtimeSunnahDeed> = listOf(
        BedtimeSunnahDeed(
            stepNumber = 1,
            title = "Sone se pehle Wuzu karna",
            detail = "Bilkul namaz ke wuzu ki tarah paak-saaf hokar bistar par aayein (Bukhari 247)."
        ),
        BedtimeSunnahDeed(
            stepNumber = 2,
            title = "Bistar ko 3 martaba jhaarna",
            detail = "Apne haath ya kapre ke andar wale hisse se bistar ko 3 dafa jhaar lein aur Bismillah parhein (Bukhari 6320)."
        ),
        BedtimeSunnahDeed(
            stepNumber = 3,
            title = "Dahini (Right) karwat par sona",
            detail = "Qibla ya dahini karwat let kar dahina haath gaal ke neeche rakhein (Bukhari 247, Tirmidhi 3398)."
        ),
        BedtimeSunnahDeed(
            stepNumber = 4,
            title = "Teen Qul parh kar jism par haath pherna (3x)",
            detail = "Surah Al-Ikhlas, Al-Falaq aur An-Naas parh kar haathon mein halki phoonk maarein aur jism par pherein — 3 martaba (Bukhari 5017)."
        ),
        BedtimeSunnahDeed(
            stepNumber = 5,
            title = "Allah ka zikr aur Masnoon Duaein parh kar sona",
            detail = "Tasbih-e-Fatima (33x SubhanAllah, 33x Alhamdulillah, 34x Allahu Akbar) aur sone ki duaein parhte hue so jayein."
        )
    )
}



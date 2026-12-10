package com.example.data

import android.content.Context

data class RuqyahPassageItem(
    val id: String,
    val title: LocalizedTriplet,
    val reference: String,
    val authenticityGrading: String,
    val arabic: String,
    val romanTransliteration: String,
    val urdu: String,
    val english: String,
    val virtue: LocalizedTriplet,
    val instructions: LocalizedTriplet,
    val ayahKeys: List<String>,
    val surahNumberToOpenFull: Int? = null,
    val repeatSuggestion: String = "1x–3x"
)

data class MasnoonHealingDua(
    val id: String,
    val title: LocalizedTriplet,
    val arabic: String,
    val romanTransliteration: String,
    val urdu: String,
    val english: String,
    val reference: String,
    val authenticityGrading: String,
    val practicalUse: LocalizedTriplet
)

data class RuqyahSituationGuide(
    val id: String,
    val title: LocalizedTriplet,
    val ayahRef: String,
    val arabic: String,
    val roman: String,
    val urdu: String,
    val english: String,
    val reflection: LocalizedTriplet,
    val actionSteps: LocalizedTriplet,
    val medicalNote: LocalizedTriplet? = null,
    val ayahKeys: List<String>
)

data class RuqyahRoutineStep(
    val id: String,
    val label: LocalizedTriplet,
    val timeHint: LocalizedTriplet
)

object RuqyahLibrary {
    val disclaimerBanner = LocalizedTriplet(
        en = "Islamic Balance: Authentic Ruqyah uses Quran and verified Prophetic Duas without superstition. Always pair spiritual healing with qualified doctors or licensed therapists for physical or medical addiction needs.",
        roman = "Islami Tawazun: Asal Ruqyah sirf Quran aur sahih Masnoon Duaon par mushtamil hai—kisi waham ya taveez-tamaim par nahi. Jismani ya shadeed aadat ke ilaj ke liye doctor aur mahir ki madad zaroor lein.",
        ur = "اسلامی اعتدال: مستند رقیہ صرف قرآن و مسنون دعاؤں سے علاجِ روحانی ہے۔ جسمانی بیماری یا شدید لت کے طبی علاج کے لیے مستند معالج سے رجوع کرنا عین سنت اور ضروری ہے۔"
    )

    val ruqyahPassages: List<RuqyahPassageItem> = listOf(
        RuqyahPassageItem(
            id = "ruqyah_fatihah",
            title = LocalizedTriplet(
                en = "Surah Al-Fatihah (Ash-Shifa)",
                roman = "Surah Al-Fatihah (Surah Ash-Shifa)",
                ur = "سورۃ الفاتحہ (سورۃ الشفاء)"
            ),
            reference = "Quran 1:1–7 · Sahih al-Bukhari 5736",
            authenticityGrading = "Sahih (Agreed Upon)",
            arabic = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ۝ الرَّحْمَٰنِ الرَّحِيمِ ۝ مَالِكِ يَوْمِ الدِّينِ ۝ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ۝ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ۝ صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
            romanTransliteration = "Bismillahir-Rahmanir-Rahim. Al-hamdu lillahi Rabbil-'alamin. Ar-Rahmanir-Rahim. Maliki yawmid-din. Iyyaka na'budu wa iyyaka nasta'in. Ihdinas-siratal-mustaqim. Siratalladhina an'amta 'alayhim ghayril-maghdubi 'alayhim wa lad-dallin.",
            urdu = "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔ سب تعریفیں اللہ کے لیے ہیں جو تمام جہانوں کا رب ہے۔ بڑا مہربان نہایت رحم والا۔ بدلے کے دن کا مالک۔ ہم تیری ہی عبادت کرتے ہیں اور تجھ ہی سے مدد مانگتے ہیں۔ ہمیں سیدھا راستہ دکھا۔ ان لوگوں کا راستہ جن پر تو نے انعام فرمایا، نہ کہ جن پر غضب ہوا اور نہ گمراہوں کا۔",
            english = "In the name of Allah, the Entirely Merciful, the Especially Merciful. All praise is due to Allah, Lord of the worlds—the Entirely Merciful, the Especially Merciful, Sovereign of the Day of Recompense. It is You we worship and You we ask for help. Guide us to the straight path—the path of those upon whom You have bestowed favor, not of those who have evoked Your anger or of those who are astray.",
            virtue = LocalizedTriplet(
                en = "In Sahih al-Bukhari (5736), a Companion recited Surah Al-Fatihah as Ruqyah over a sick tribal leader and Allah granted immediate relief; the Prophet ﷺ affirmed: 'How did you know it is a Ruqyah?'",
                roman = "Sahih Bukhari (5736) mein hai ke Sahabi ne Surah Al-Fatihah se dam kiya aur Allah ne shifa di, jis par Nabi ﷺ ne farmaya: 'Tumhein kaise pata chala ke yeh Ruqyah (shifa) hai?'",
                ur = "صحیح بخاری (5736) میں روایت ہے کہ صحابی نے سورۃ الفاتحہ پڑھ کر دم کیا تو اللہ نے شفا دی، اور نبی ﷺ نے تائید فرمائی کہ یہ رقیہ (دم) ہے۔"
            ),
            instructions = LocalizedTriplet(
                en = "Recite slowly with presence of heart—especially 'Iyyaka na'budu wa iyyaka nasta'in' (You alone we worship and ask for help). Repeat 3 or 7 times in odd numbers.",
                roman = "Dil ki haziri ke saath thehar thehar kar parhein, khaas tor par 'Iyyaka na'budu wa iyyaka nasta'in' par dhyan dein (3 ya 7 martaba).",
                ur = "دل کی توجہ اور یقین کے ساتھ پڑھیں—خصوصاً 'ایاک نعبد و ایاک نستعین' پر غور کریں اور طاق عدد (3 یا 7 بار) دہرائیں۔"
            ),
            ayahKeys = listOf("1:1", "1:2", "1:3", "1:4", "1:5", "1:6", "1:7"),
            repeatSuggestion = "1x / 3x / 7x"
        ),
        RuqyahPassageItem(
            id = "ruqyah_ayat_kursi",
            title = LocalizedTriplet(
                en = "Ayat-ul-Kursi (Protection Verse)",
                roman = "Ayat-ul-Kursi (Hifazat ki Azeem Ayat)",
                ur = "آیت الکرسی (تحفظ کی عظیم آیت)"
            ),
            reference = "Quran 2:255 · Sahih al-Bukhari 2311, 5010",
            authenticityGrading = "Sahih (Sahih al-Bukhari)",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            romanTransliteration = "Allahu la ilaha illa Huwal-Hayyul-Qayyum. La ta'khudhuhu sinatun wa la nawm. Lahu ma fis-samawati wa ma fil-ard. Man dhalladhi yashfa'u 'indahu illa bi-idhnih. Ya'lamu ma bayna aydihim wa ma khalfahum wa la yuhituna bi-shay'in min 'ilmihi illa bima sha'a. Wasi'a kursiyyuhus-samawati wal-ard, wa la ya'uduhu hifzuhuma wa Huwal-'Aliyyul-'Azim.",
            urdu = "اللہ، اس کے سوا کوئی معبود نہیں، زندہ اور سب کا تھامنے والا ہے۔ اسے نہ اونگھ آتی ہے نہ نیند۔ آسمانوں اور زمین کی ہر چیز اسی کی ہے۔ کون ہے جو اس کی اجازت کے بغیر اس کے ہاں سفارش کر سکے؟ وہ جانتا ہے جو ان کے آگے ہے اور جو ان کے پیچھے ہے، اور وہ اس کے علم میں سے کسی چیز کا احاطہ نہیں کر سکتے مگر جتنا وہ چاہے۔ اس کی کرسی آسمانوں اور زمین کو گھیرے ہوئے ہے، اور ان دونوں کی حفاظت اسے ذرا بھی نہیں تھکاتی، اور وہ بلند و عظیم ہے۔",
            english = "Allah—there is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
            virtue = LocalizedTriplet(
                en = "Authentic Hadith (Bukhari 2311): Whoever recites Ayat-ul-Kursi before sleeping has a guardian appointed from Allah, and Shaytan cannot come near until morning.",
                roman = "Sahih Bukhari (2311): Jo sote waqt Ayat-ul-Kursi parh le, Allah ki taraf se hifazat karne wala muqarrar rehta hai aur subah tak shaitan qareeb nahi aata.",
                ur = "صحیح بخاری (2311): جو شخص سوتے وقت آیت الکرسی پڑھ لے، اس پر اللہ کی طرف سے محافظ مقرر رہتا ہے اور صبح تک شیطان قریب نہیں آ سکتا۔"
            ),
            instructions = LocalizedTriplet(
                en = "Recite after every obligatory prayer (Sunan an-Nasa'i) and at bedtime with confidence in Allah's constant watchfulness.",
                roman = "Har farz namaz ke baad aur raat sote waqt parhein, is yaqeen ke saath ke Allah har lamha nigahban hai.",
                ur = "ہر فرض نماز کے بعد اور رات سوتے وقت اس یقین کے ساتھ پڑھیں کہ اللہ ہر حال میں نگہبان ہے۔"
            ),
            ayahKeys = listOf("2:255"),
            repeatSuggestion = "After each Salah & Night"
        ),
        RuqyahPassageItem(
            id = "ruqyah_three_quls",
            title = LocalizedTriplet(
                en = "Al-Mu'awwidhat (Surah 112, 113, 114)",
                roman = "Teeno Qul (Ikhlas, Falaq, Nas)",
                ur = "تینوں قل (سورۃ الاخلاص، الفلق، الناس)"
            ),
            reference = "Quran 112, 113, 114 · Sahih al-Bukhari 5017 & Abu Dawud 5082",
            authenticityGrading = "Sahih (Agreed Upon)",
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ ۝۝ قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ ۝۝ قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ",
            romanTransliteration = "Qul Huwallahu Ahad. Allahus-Samad. Lam yalid wa lam yulad, wa lam yakun lahu kufuwan ahad. Qul a'udhu bi-Rabbil-falaq, min sharri ma khalaq, wa min sharri ghasiqin idha waqab, wa min sharrin-naffathati fil-'uqad, wa min sharri hasidin idha hasad. Qul a'udhu bi-Rabbin-nas, Malikin-nas, Ilahin-nas, min sharril-waswasil-khannas, alladhi yuwaswisu fi sudurin-nas, minal-jinnati wan-nas.",
            urdu = "کہہ دیجیے وہ اللہ ایک ہے، بے نیاز ہے۔ نہ اس کی کوئی اولاد ہے اور نہ وہ کسی سے پیدا ہوا، اور کوئی اس کا ہمسر نہیں۔ ۝ کہہ دیجیے میں صبح کے رب کی پناہ مانگتا ہوں ہر مخلوق کے شر سے، اندھیری رات کے شر سے، گرہوں میں پھونکنے والیوں کے شر سے، اور حسد کرنے والے کے شر سے۔ ۝ کہہ دیجیے میں لوگوں کے رب، لوگوں کے بادشاہ، لوگوں کے معبود کی پناہ مانگتا ہوں، وسوسہ ڈالنے والے شیطان کے شر سے جو دلوں میں وسوسے ڈالتا ہے، جنوں میں سے ہو یا انسانوں میں سے۔",
            english = "Say: He is Allah, the One; Allah, the Eternal Refuge. He neither begets nor is born, nor is there to Him any equivalent. ۝ Say: I seek refuge in the Lord of daybreak from the evil of that which He created, the darkness when it settles, the blowers in knots, and the envier when he envies. ۝ Say: I seek refuge in the Lord of mankind, the Sovereign of mankind, the God of mankind, from the evil of the retreating whisperer who whispers into the breasts of mankind, from among the jinn and mankind.",
            virtue = LocalizedTriplet(
                en = "Sahih al-Bukhari (5017): Every night before sleeping, the Prophet ﷺ cupped his palms, recited Al-Ikhlas, Al-Falaq, and An-Nas, blew gently into his hands, and wiped them over his head, face, and body three times.",
                roman = "Sahih Bukhari (5017): Nabi ﷺ har raat sone se pehle teeno Qul parh kar hatheliyon par phoonk maarte aur jism par 3 martaba pherte.",
                ur = "صحیح بخاری (5017): نبی ﷺ ہر رات سونے سے پہلے تینوں قل پڑھ کر ہتھیلیوں پر دم فرماتے اور پورے جسم پر تین بار پھیرتے تھے۔"
            ),
            instructions = LocalizedTriplet(
                en = "Recite 3 times after Fajr, 3 times after Maghrib, and 3 times when entering bed (cupping hands and wiping head to body as Prophet ﷺ practiced).",
                roman = "Fajr aur Maghrib ke baad 3-3 martaba aur sote waqt hatheliyon par dam kar ke jism par pherein.",
                ur = "فجر اور مغرب کے بعد تین تین مرتبہ اور سوتے وقت ہتھیلیوں پر پھونک کر جسم پر پھیریں۔"
            ),
            ayahKeys = listOf(
                "112:1", "112:2", "112:3", "112:4",
                "113:1", "113:2", "113:3", "113:4", "113:5",
                "114:1", "114:2", "114:3", "114:4", "114:5", "114:6"
            ),
            repeatSuggestion = "3x Morning, Evening & Sleep"
        ),
        RuqyahPassageItem(
            id = "ruqyah_baqarah_last_two",
            title = LocalizedTriplet(
                en = "Last 2 Verses of Al-Baqarah (2:285–286)",
                roman = "Surah Al-Baqarah ki Aakhri 2 Aayaat",
                ur = "سورۃ البقرۃ کی آخری دو آیات (2:285–286)"
            ),
            reference = "Quran 2:285–286 · Sahih al-Bukhari 5009, Sahih Muslim 807",
            authenticityGrading = "Sahih (Agreed Upon)",
            arabic = "آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِّن رُّسُلِهِ ۚ وَقَالُوا سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ ۝ لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِن نَّسِينَا أَوْ أَخْطَأْنَا ۚ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِن قَبْلِنَا ۚ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ ۖ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا ۚ أَنتَ مَوْلَانَا فَانصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ",
            romanTransliteration = "Amanar-Rasulu bima unzila ilayhi min Rabbihi wal-mu'minun... La yukallifullahu nafsan illa wus'aha... Rabbana la tu'akhidhna in nasina aw akhta'na... wa'fu anna waghfir lana warhamna Anta Mawlana fansurna 'alal-qawmil-kafirin.",
            urdu = "رسول اور مومنین اس پر ایمان لائے جو رب کی طرف سے نازل ہوا، اور کہا ہم نے سنا اور اطاعت کی، اے رب تیری بخشش چاہتے ہیں۔ اللہ کسی جان پر اس کی طاقت سے زیادہ بوجھ نہیں ڈالتا۔ اے ہمارے رب! اگر ہم بھول جائیں یا خطا کر بیٹھیں تو ہمیں نہ پکڑ، ہم سے درگزر فرما، ہمیں بخش دے اور ہم پر رحم فرما۔",
            english = "The Messenger and the believers have faith in what was revealed to him from his Lord, saying 'We hear and we obey. Your forgiveness, our Lord, and to You is the final destination.' Allah does not charge a soul except within its capacity. Our Lord, do not impose blame upon us if we have forgotten or erred... pardon us and forgive us and have mercy upon us. You are our Protector.",
            virtue = LocalizedTriplet(
                en = "Sahih al-Bukhari (5009): 'Whoever recites the last two verses of Surah Al-Baqarah at night, they will suffice him (in protection and spiritual sufficiency).'",
                roman = "Sahih Bukhari (5009): Jo raat ko Surah Al-Baqarah ki aakhri do aayaat parh le, woh uski hifazat aur kifaayat ke liye kaafi ho jati hain.",
                ur = "صحیح بخاری (5009): جو شخص رات کے وقت سورۃ البقرۃ کی آخری دو آیات پڑھ لے، وہ اس کے تحفظ و کفایت کے لیے کافی ہو جاتی ہیں۔"
            ),
            instructions = LocalizedTriplet(
                en = "Recite every night before sleeping—especially when battling late-night temptation, guilt, or fear of relapse.",
                roman = "Har raat sone se pehle parhein—khaas tor par jab raat ki tanhai mein himmat kamzor lage.",
                ur = "ہر رات سونے سے قبل پڑھیں—بالخصوص جب تنہائی میں گناہ کا وسوسہ یا نفسانی کمزوری ستائے۔"
            ),
            ayahKeys = listOf("2:285", "2:286"),
            repeatSuggestion = "Every Night"
        ),
        RuqyahPassageItem(
            id = "ruqyah_quran_shifa",
            title = LocalizedTriplet(
                en = "Verses of Quranic Healing (10:57 & 17:82)",
                roman = "Dil ki Shifa ki Aayaat (Yunus 57 & Isra 82)",
                ur = "قرآنی شفاء و رحمت کی آیات (10:57، 17:82)"
            ),
            reference = "Quran 10:57 · Quran 17:82",
            authenticityGrading = "Quranic Text (Mutawatir)",
            arabic = "يَا أَيُّهَا النَّاسُ قَدْ جَاءَتْكُم مَّوْعِظَةٌ مِّن رَّبِّكُمْ وَشِفَاءٌ لِّمَا فِي الصُّدُورِ وَهُدًى وَرَحْمَةٌ لِّلْمُؤْمِنِينَ ۝ وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِّلْمُؤْمِنِينَ ۙ وَلَا يَزِيدُ الظَّالِمِينَ إِلَّا خَسَارًا",
            romanTransliteration = "Ya ayyuhan-nasu qad ja'atkum maw'izatun min Rabbikum wa shifa'un lima fis-suduri wa hudan wa rahmatun lil-mu'minin. Wa nunazzilu minal-Qur'ani ma huwa shifa'un wa rahmatun lil-mu'minin...",
            urdu = "اے لوگو! تمہارے پاس تمہارے رب کی طرف سے نصیحت اور سینوں (دلوں) کی بیماریوں کے لیے شفاء اور ایمان والوں کے لیے ہدایت و رحمت آ گئی ہے۔ اور ہم قرآن میں وہ چیز نازل کرتے ہیں جو ایمان والوں کے لیے شفاء اور رحمت ہے۔",
            english = "O mankind, there has come to you instruction from your Lord and healing for what is in the breasts, and guidance and mercy for the believers. And We send down of the Quran that which is healing and mercy for the believers.",
            virtue = LocalizedTriplet(
                en = "Allah explicitly names the Quran 'shifa'un lima fis-sudur'—healing for hidden wounds, restlessness, guilt, and spiritual disease inside the heart.",
                roman = "Allah khud Quran ko 'shifa'un lima fis-sudur' yaani seenon aur dilon ki beemariyon ki shifa farmata hai.",
                ur = "اللہ تعالیٰ نے خود قرآن کو 'شفاء لما فی الصدور' یعنی دلوں کے پوشیدہ امراض، بے چینی اور گناہوں کے داغوں کی شفاء قرار دیا ہے۔"
            ),
            instructions = LocalizedTriplet(
                en = "Listen calmly with translation when overwhelmed by shame or inner numbness.",
                roman = "Jab dil bhari ya be-sukoon ho to tarjuma ke saath sukoon se sunein aur ghaur karein.",
                ur = "جب دل بوجھل یا مضطرب ہو تو ترجمہ کے ساتھ اطمینان سے سنیں اور تدبر کریں۔"
            ),
            ayahKeys = listOf("10:57", "17:82"),
            repeatSuggestion = "Daily Reflection"
        ),
        RuqyahPassageItem(
            id = "ruqyah_full_baqarah",
            title = LocalizedTriplet(
                en = "Full Surah Al-Baqarah (Home Sanctuary)",
                roman = "Mukammal Surah Al-Baqarah (286 Aayaat)",
                ur = "مکمل سورۃ البقرۃ (گھر کی حفاظت و برکت)"
            ),
            reference = "Quran 2:1–286 · Sahih Muslim 780",
            authenticityGrading = "Sahih (Sahih Muslim 780)",
            arabic = "الم ۝ ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ",
            romanTransliteration = "Alif-Lam-Mim. Dhalikal-kitabu la rayba fih, hudal-lil-muttaqin... (Open Full 286-Ayah Reader)",
            urdu = "الم۔ یہ وہ عظیم کتاب ہے جس میں کوئی شک نہیں، پرہیزگاروں کے لیے ہدایت ہے۔ (مکمل 286 آیات سننے یا پڑھنے کے لیے بٹن دبائیں)",
            english = "Alif, Lam, Mim. This is the Book about which there is no doubt, a guidance for those conscious of Allah. Tap below to load and listen to the complete 286 ayahs in the Full Quran Player.",
            virtue = LocalizedTriplet(
                en = "Sahih Muslim (780): The Prophet ﷺ said: 'Do not turn your houses into graves; indeed Shaytan flees from the house in which Surah Al-Baqarah is recited.'",
                roman = "Sahih Muslim (780): Nabi ﷺ ne farmaya ke apne gharon ko qabristan na banao—jis ghar mein Surah Al-Baqarah parhi jaye wahan se shaitan bhaag jata hai.",
                ur = "صحیح مسلم (780): نبی ﷺ نے فرمایا کہ اپنے گھروں کو قبرستان نہ بناؤ؛ جس گھر میں سورۃ البقرۃ کی تلاوت کی جاتی ہے شیطان وہاں سے بھاگ جاتا ہے۔"
            ),
            instructions = LocalizedTriplet(
                en = "Tap 'Open Full Surah Al-Baqarah (286 Ayahs)' to stream the complete surah peacefully at home (in portions or continuously).",
                roman = "Ghar mein barkat aur sukoon ke liye 'Open Full Surah Al-Baqarah' par tap karein aur hisson mein ya mukammal sunein.",
                ur = "گھر میں برکت اور روحانی سکون کے لیے 'مکمل سورۃ البقرۃ' کھول کر آرام سے سنیں یا تلاوت کریں۔"
            ),
            ayahKeys = listOf("2:1", "2:2", "2:3", "2:4", "2:5"),
            surahNumberToOpenFull = 2,
            repeatSuggestion = "Every 3 Days / Weekly"
        )
    )

    val masnoonDuas: List<MasnoonHealingDua> = listOf(
        MasnoonHealingDua(
            id = "dua_pain_body",
            title = LocalizedTriplet(
                en = "Dua for Physical Pain (Place Hand & Recite)",
                roman = "Jismani Dard par Haath Rakh Kar Parhne ki Dua",
                ur = "جسم کے درد کی جگہ ہاتھ رکھ کر پڑھنے کی مسنون دعا"
            ),
            arabic = "بِسْمِ اللَّهِ (٣×) أَعُوذُ بِاللَّهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ (٧×)",
            romanTransliteration = "Bismillah (3 times). A'udhu billahi wa qudratihi min sharri ma ajidu wa uhadhir (7 times).",
            urdu = "اللہ کے نام سے (3 بار)۔ میں اللہ اور اس کی قدرت کی پناہ مانگتا ہوں اس تکلیف کے شر سے جو میں پاتا ہوں اور جس کا مجھے اندیشہ ہے (7 بار)۔",
            english = "In the name of Allah (3x). I seek refuge in Allah and His power from the evil of what I feel and what I fear (7x).",
            reference = "Sahih Muslim 2202",
            authenticityGrading = "Sahih (Sahih Muslim)",
            practicalUse = LocalizedTriplet(
                en = "Place your right hand gently on the area of physical pain alongside proper medical care.",
                roman = "Jahan dard ho wahan dayen haath ko rakh kar 3 baar Bismillah aur 7 baar yeh dua parhein.",
                ur = "درد کی جگہ پر دایاں ہاتھ رکھ کر 3 بار بسم اللہ اور 7 بار یہ دعا پڑھیں (اور ضروری طبی علاج بھی کرائیں)۔"
            )
        ),
        MasnoonHealingDua(
            id = "dua_rabban_nas",
            title = LocalizedTriplet(
                en = "General Shifa (Healing) Supplication",
                roman = "Shifa aur Sehat ki Azeem Masnoon Dua",
                ur = "ہر بیماری سے شفاء کی جامع مسنون دعا"
            ),
            arabic = "اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَاسَ، اشْفِهِ وَأَنْتَ الشَّافِي، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            romanTransliteration = "Allahumma Rabban-nas, adhhibil-ba's, ishfihi wa Antash-Shafi, la shifa'a illa shifa'uk, shifa'an la yughadiru saqama.",
            urdu = "اے اللہ، لوگوں کے رب! تکلیف دور فرما دے، شفاء عطا فرما، تو ہی شفاء دینے والا ہے، تیری شفاء کے سوا کوئی شفاء نہیں، ایسی شفاء دے جو کوئی بیماری باقی نہ چھوڑے۔",
            english = "O Allah, Lord of mankind, remove the affliction and heal, for You are the Healer; there is no healing except Your healing—a healing that leaves no illness behind.",
            reference = "Sahih al-Bukhari 5743 · Sahih Muslim 2191",
            authenticityGrading = "Sahih (Agreed Upon)",
            practicalUse = LocalizedTriplet(
                en = "Recite sincerely for yourself or an ill family member.",
                roman = "Apne liye ya ghar ke kisi bimar fard ke liye dil se parhein.",
                ur = "اپنے یا گھر کے کسی بیمار فرد کی صحت یابی کے لیے خلوص سے پڑھیں۔"
            )
        ),
        MasnoonHealingDua(
            id = "dua_hassan_hussain_protection",
            title = LocalizedTriplet(
                en = "Prophetic Protection for Family & Children",
                roman = "Bachon aur Khandan ki Hifazat ki Dua",
                ur = "اولاد اور گھر والوں کی حفاظت کی دعا"
            ),
            arabic = "أُعِيذُكَ بِكَلِمَاتِ اللَّهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ، وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ",
            romanTransliteration = "U'idhuka bi-kalimatillahit-tammati min kulli shaytanin wa hammah, wa min kulli 'aynin lammah.",
            urdu = "میں تمہیں اللہ کے کامل کلمات کی پناہ میں دیتا ہوں ہر شیطان، ہر زہریلی چیز اور ہر لگ جانے والی بری نظر سے۔",
            english = "I seek protection for you in the perfect words of Allah from every devil, every harmful creature, and every envious eye.",
            reference = "Sahih al-Bukhari 3371",
            authenticityGrading = "Sahih (Sahih al-Bukhari)",
            practicalUse = LocalizedTriplet(
                en = "Prophet Ibrahim (AS) and Prophet Muhammad ﷺ recited this over their children.",
                roman = "Nabi ﷺ Hazrat Hasan aur Husain par yeh dua parh kar dam farmate the.",
                ur = "نبی کریم ﷺ حضرت حسن و حسین رضی اللہ عنہما پر یہ دعا پڑھ کر دم فرمایا کرتے تھے۔"
            )
        ),
        MasnoonHealingDua(
            id = "dua_bismillah_la_yadurru",
            title = LocalizedTriplet(
                en = "Morning & Evening Protection Shield",
                roman = "Subah o Shaam Hifazat ki Dua (3x)",
                ur = "صبح و شام ہر نقصان سے تحفظ کی دعا (3 بار)"
            ),
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            romanTransliteration = "Bismillahilladhi la yadurru ma'asmihi shay'un fil-ardi wa la fis-sama'i wa Huwas-Sami'ul-'Alim.",
            urdu = "اس اللہ کے نام کے ساتھ جس کے نام کے ہوتے ہوئے زمین و آسمان کی کوئی چیز نقصان نہیں پہنچا سکتی، اور وہ خوب سننے والا جاننے والا ہے۔",
            english = "In the name of Allah, with whose name nothing on earth or in heaven can cause harm, and He is the All-Hearing, All-Knowing.",
            reference = "Sunan Abi Dawud 5088 · Jami at-Tirmidhi 3388",
            authenticityGrading = "Sahih (Graded Sahih by Al-Albani & Shu'ayb)",
            practicalUse = LocalizedTriplet(
                en = "Recite 3 times after Fajr and 3 times after Asr/Maghrib.",
                roman = "Fajr aur Maghrib ke baad 3-3 martaba pabandi se parhein.",
                ur = "فجر اور مغرب کے بعد پابندی سے تین تین بار پڑھیں۔"
            )
        ),
        MasnoonHealingDua(
            id = "dua_kalimat_tammat",
            title = LocalizedTriplet(
                en = "Seeking Refuge in Allah's Perfect Words",
                roman = "Har Jagah aur Safar Mein Aman ki Dua",
                ur = "ہر شر سے پناہ کی جامع دعا"
            ),
            arabic = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            romanTransliteration = "A'udhu bi-kalimatillahit-tammati min sharri ma khalaq.",
            urdu = "میں اللہ کے تمام کامل کلمات کی پناہ مانگتا ہوں ہر اس چیز کے شر سے جو اس نے پیدا کی۔",
            english = "I seek refuge in the perfect words of Allah from the evil of what He has created.",
            reference = "Sahih Muslim 2708",
            authenticityGrading = "Sahih (Sahih Muslim)",
            practicalUse = LocalizedTriplet(
                en = "Recite 3 times in the evening and whenever entering a new or lonely place.",
                roman = "Shaam ke waqt aur kisi nayi ya tanha jagah par jaane par 3 martaba parhein.",
                ur = "شام کے وقت یا کسی نئی و تنہا جگہ جاتے وقت تین بار پڑھیں۔"
            )
        ),
        MasnoonHealingDua(
            id = "dua_anxiety_sadness",
            title = LocalizedTriplet(
                en = "Dua to Lift Sadness, Anxiety & Distress",
                roman = "Gham aur Pareshani Door Karne ki Dua",
                ur = "غم، گھبراہٹ اور ذہنی بوجھ دور کرنے کی دعا"
            ),
            arabic = "اللَّهُمَّ إِنِّي عَبْدُكَ، ابْنُ عَبْدِكَ، ابْنُ أَمَتِكَ، نَاصِيَتِي بِيَدِكَ، مَاضٍ فِيَّ حُكْمُكَ، عَدْلٌ فِيَّ قَضَاؤُكَ، أَسْأَلُكَ بِكُلِّ اسْمٍ هُوَ لَكَ، سَمَّيْتَ بِهِ نَفْسَكَ، أَوْ أَنْزَلْتَهُ فِي كِتَابِكَ، أَوْ عَلَّمْتَهُ أَحَدًا مِنْ خَلْقِكَ، أَوِ اسْتَأْثَرْتَ بِهِ فِي عِلْمِ الْغَيْبِ عِنْدَكَ، أَنْ تَجْعَلَ الْقُرْآنَ رَبِيعَ قَلْبِي، وَنُورَ صَدْرِي، وَجِلَاءَ حُزْنِي، وَذَهَابَ هَمِّي",
            romanTransliteration = "Allahumma inni 'abduka, ibnu 'abdika, ibnu amatika, nasiyati bi-yadika... as'aluka bi-kullismin huwa laka... an taj'alal-Qur'ana rabi'a qalbi, wa nura sadri, wa jala'a huzni, wa dhahaba hammi.",
            urdu = "اے اللہ! میں تیرا بندہ ہوں... میں تجھ سے تیرے ہر اس نام کے واسطے سے سوال کرتا ہوں کہ تو قرآن کو میرے دل کی بہار، میرے سینے کا نور، میرے غم کا مداوا اور میری پریشانی دور کرنے کا ذریعہ بنا دے۔",
            english = "O Allah, I am Your servant... I ask You by every Name belonging to You that You make the Quran the spring of my heart, the light of my chest, the remover of my sorrow, and the departure of my distress.",
            reference = "Musnad Ahmad 3712",
            authenticityGrading = "Sahih (Graded Sahih by Al-Albani)",
            practicalUse = LocalizedTriplet(
                en = "Read slowly whenever anxiety, regret, or restlessness feels heavy.",
                roman = "Jab gham, pachtawa ya zehni dabao zyada ho to is dua par yaqeen se amal karein.",
                ur = "جب غم، ندامت یا ذہنی دباؤ بڑھ جائے تو سکون سے یہ دعا پڑھیں۔"
            )
        ),
        MasnoonHealingDua(
            id = "dua_sayyid_istighfar",
            title = LocalizedTriplet(
                en = "Sayyid-ul-Istighfar (Master Repentance Dua)",
                roman = "Sayyid-ul-Istighfar (Taubah aur Sukoon ki Sardari Dua)",
                ur = "سید الاستغفار (توبہ اور قلبی سکون کی سردار دعا)"
            ),
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي، فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            romanTransliteration = "Allahumma Anta Rabbi la ilaha illa Anta, khalaqtani wa ana 'abduka, wa ana 'ala 'ahdika wa wa'dika mastata'tu, a'udhu bika min sharri ma sana'tu, abu'u laka bi-ni'matika 'alayya, wa abu'u bi-dhanbi faghfir li fa-innahu la yaghfirudh-dhunuba illa Anta.",
            urdu = "اے اللہ تو میرا رب ہے، تیرے سوا کوئی معبود نہیں، تو نے مجھے پیدا کیا اور میں تیرا بندہ ہوں... میں اپنے گناہوں کا اقرار کرتا ہوں پس مجھے بخش دے کیونکہ تیرے سوا کوئی گناہ بخشنے والا نہیں۔",
            english = "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant... I seek refuge in You from the evil of what I have done. I acknowledge Your favors upon me and I acknowledge my sin, so forgive me, for none forgives sins except You.",
            reference = "Sahih al-Bukhari 6306",
            authenticityGrading = "Sahih (Sahih al-Bukhari)",
            practicalUse = LocalizedTriplet(
                en = "Recite with complete sincerity in the morning and evening, or immediately after repentance.",
                roman = "Subah o shaam ya taubah ke foran baad sachay dil se parhein.",
                ur = "صبح و شام یا توبہ کے فوراً بعد سچے دل کے ساتھ پڑھیں۔"
            )
        )
    )

    val situationGuides: List<RuqyahSituationGuide> = listOf(
        RuqyahSituationGuide(
            id = "ruqyah_sit_sexual_temptation",
            title = LocalizedTriplet("Sexual Temptation", "Jinsi Khwahish / Nafs ka Taqaza", "شہوانی تقاضا اور آزمائش"),
            ayahRef = "Quran 12:23 · Quran 24:30",
            arabic = "قَالَ مَعَاذَ اللَّهِ ۖ إِنَّهُ رَبِّي أَحْسَنَ مَثْوَايَ ۖ إِنَّهُ لَا يُفْلِحُ الظَّالِمُونَ",
            roman = "Qala Ma'adhAllahi innahu Rabbi ahsana mathwaya...",
            urdu = "یوسف (علیہ السلام) نے کہا: اللہ کی پناہ! اس نے مجھے عزت کا ٹھکانہ دیا ہے، بے شک ظالم فلاح نہیں پاتے۔",
            english = "He said, 'I seek the refuge of Allah! Indeed, He is my Lord who has made good my residence. Indeed, wrongdoers will not succeed.'",
            reflection = LocalizedTriplet(
                en = "Prophet Yusuf (AS) ran physically toward the door while crying 'Ma'adhAllah!' He did not debate temptation inside the room.",
                roman = "Hazrat Yusuf (AS) ne bahas nahi ki balki 'Ma'adhAllah' keh kar darwaze ki taraf daur lagayi.",
                ur = "حضرت یوسف علیہ السلام نے تنہائی میں بحث کے بجائے 'معاذ اللہ' کہہ کر دروازے کی طرف قدم بڑھا دیے۔"
            ),
            actionSteps = LocalizedTriplet(
                en = "1. Leave the private room immediately. 2. Perform cold wudu. 3. Walk outside or sit with family.",
                roman = "1. Fauran tanha kamra chhorein. 2. Thande pani se wuzu karein. 3. Ghar walon ke paas baithein.",
                ur = "1۔ فوراً تنہا کمرہ چھوڑیں۔ 2۔ ٹھنڈے پانی سے وضو کریں۔ 3۔ اہلِ خانہ میں آ جائیں۔"
            ),
            ayahKeys = listOf("12:23", "24:30")
        ),
        RuqyahSituationGuide(
            id = "ruqyah_sit_porn_urges",
            title = LocalizedTriplet("Pornography Urges", "Ghalat Videos / Screen Urge", "نامناسب مواد دیکھنے کا تقاضا"),
            ayahRef = "Quran 24:30 · Quran 96:14",
            arabic = "أَلَمْ يَعْلَم بِأَنَّ اللَّهَ يَرَىٰ ۝ قُل لِّلْمُؤْمِنِينَ يَغُضُّوا مِنْ أَبْصَارِهِمْ وَيَحْفَظُوا فُرُوجَهُمْ",
            roman = "Alam ya'lam bi-annAllaha yara. Qul lil-mu'minina yaghuddu min absarihim...",
            urdu = "کیا وہ نہیں جانتا کہ اللہ دیکھ رہا ہے؟ مومن مردوں سے کہہ دیجیے کہ اپنی نگاہیں نیچی رکھیں اور اپنی شرمگاہوں کی حفاظت کریں۔",
            english = "Does he not know that Allah sees? Tell the believing men to lower their gaze and guard their modesty.",
            reflection = LocalizedTriplet(
                en = "Urges spike and collapse within minutes if you cut off screen access and change physical posture.",
                roman = "Agar screen band kar ke jagah badal di jaye to urge chand minute mein toot jati hai.",
                ur = "اگر اسکرین فوراً بند کر کے جگہ بدل دی جائے تو نفس کا دباؤ چند منٹ میں کمزور پڑ جاتا ہے۔"
            ),
            actionSteps = LocalizedTriplet(
                en = "1. Lock phone/put it in another room for 15 minutes. 2. Play Surah Al-Mulk or 3 Quls audio. 3. Pray 2 rakat sunnah.",
                roman = "1. Phone doosre kamre mein rakhein. 2. 3 Qul ki tilawat lagayein. 3. 2 rakat namaz parhein.",
                ur = "1۔ فون فوراً دوسرے کمرے میں رکھیں۔ 2۔ تینوں قل کی تلاوت سنیں۔ 3۔ دو رکعت نفل پڑھیں۔"
            ),
            ayahKeys = listOf("96:14", "24:30")
        ),
        RuqyahSituationGuide(
            id = "ruqyah_sit_smoking",
            title = LocalizedTriplet("Smoking Cravings", "Cigarette / Vape ki Talab", "تمباکو نوشی اور ویپ کی طلب"),
            ayahRef = "Quran 2:195 · Quran 7:157",
            arabic = "وَلَا تُلْقُوا بِأَيْدِيكُمْ إِلَى التَّهْلُكَةِ ۛ وَأَحْسِنُوا ۛ إِنَّ اللَّهَ يُحِبُّ الْمُحْسِنِينَ",
            roman = "Wa la tulqu bi-aydikum ilat-tahlukati wa ahsinu...",
            urdu = "اور اپنے ہاتھوں خود کو ہلاکت میں نہ ڈالو اور احسان کا راستہ اختیار کرو۔",
            english = "And do not throw yourselves into destruction with your own hands, and do good; indeed Allah loves the doers of good.",
            reflection = LocalizedTriplet(
                en = "Your body and breath are an Amanah (trust) from Allah. Protecting your lungs honors the life Allah gave you.",
                roman = "Aapka jism Allah ki amanat hai—saans aur sehat bachana shukar-guzari hai.",
                ur = "آپ کا جسم اور سانس اللہ کی امانت ہیں—صحت کی حفاظت کرنا شکر گزاری ہے۔"
            ),
            actionSteps = LocalizedTriplet(
                en = "1. Drink a full glass of water slowly. 2. Take 10 deep breaths while reciting SubhanAllah. 3. Consult a physician for cessation support.",
                roman = "1. Ek glass pani piyein. 2. 10 gehre saans aur zikr karein. 3. Zaroorat ho to doctor se ilaj poochein.",
                ur = "1۔ ایک گلاس پانی پئیں۔ 2۔ دس گہرے سانس اور ذکر کریں۔ 3۔ ڈاکٹر سے ترکِ تمباکو میں مدد لیں۔"
            ),
            medicalNote = LocalizedTriplet(
                en = "Nicotine cravings also respond well to medical cessation guidance—speak with a doctor.",
                roman = "Doctor ki madad se nicotine chhorna kahin aasan hota hai.",
                ur = "طبی مشورہ نکوٹین کی طلب پر قابو پانے میں مؤثر مددگار ہے۔"
            ),
            ayahKeys = listOf("2:195", "7:157")
        ),
        RuqyahSituationGuide(
            id = "ruqyah_sit_drugs",
            title = LocalizedTriplet("Drug Recovery Support", "Nasha Chhorne ka Sahara", "منشیات سے نجات اور علاج"),
            ayahRef = "Quran 5:90 · Quran 39:53",
            arabic = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ",
            roman = "Qul ya 'ibadiyalladhina asrafu 'ala anfusihim la taqnatu min rahmatillah...",
            urdu = "کہہ دیجیے اے میرے بندو جنہوں نے اپنی جانوں پر زیادتی کی ہے، اللہ کی رحمت سے ناامید نہ ہو جاؤ۔",
            english = "Say, 'O My servants who have transgressed against themselves, do not despair of the mercy of Allah.'",
            reflection = LocalizedTriplet(
                en = "Allah loves those who repent and purify themselves. Healing body and soul together is both courageous and honorable.",
                roman = "Allah taubah aur pakeezgi chahne walon se muhabbat karta hai—ilaj karwana bahaduri hai.",
                ur = "اللہ توبہ اور پاکیزگی اختیار کرنے والوں سے محبت فرماتا ہے—علاج کروانا کمزوری نہیں بہادری ہے۔"
            ),
            actionSteps = LocalizedTriplet(
                en = "1. Do not isolate during cravings or withdrawal. 2. Call a trusted relative or sponsor. 3. Recite Ayat-ul-Kursi & seek medical care.",
                roman = "1. Talab ke waqt akele na rahein. 2. Ghar ke bharosemand fard se baat karein. 3. Doctor aur Ruqyah saath lein.",
                ur = "1۔ طلب کے وقت تنہا نہ رہیں۔ 2۔ قابلِ اعتماد رشتہ دار کو بتائیں۔ 3۔ ذکر کے ساتھ طبی مدد لیں۔"
            ),
            medicalNote = LocalizedTriplet(
                en = "IMPORTANT: Substance withdrawal can be medically dangerous. Always seek professional hospital/doctor care alongside spiritual Ruqyah.",
                roman = "AHAM: Nashay ka withdrawal jismani tor par khatarnak ho sakta hai—hospital ya doctor ki nigrani zaroori hai.",
                ur = "اہم ہدایت: منشیات چھوڑنے کا مرحلہ طبی نگرانی کا متقاضی ہو سکتا ہے—روحانی دعاؤں کے ساتھ مستند ڈاکٹر سے ضرور رجوع کریں۔"
            ),
            ayahKeys = listOf("39:53", "5:90")
        ),
        RuqyahSituationGuide(
            id = "ruqyah_sit_gambling",
            title = LocalizedTriplet("Gambling & Betting Urges", "Jua / Betting ki Talab", "جوا اور سٹے بازی کی لت"),
            ayahRef = "Quran 5:90–91 · Quran 65:2–3",
            arabic = "وَمَن يَتَّقِ اللَّهَ يَجْعَل لَّهُ مَخْرَجًا ۝ وَيَرْزُقْهُ مِنْ حَيْثُ لَا يَحْتَسِبُ",
            roman = "Wa man yattaqillaha yaj'al lahu makhraja, wa yarzuqhu min haythu la yahtasib.",
            urdu = "اور جو اللہ سے ڈرتا ہے، اللہ اس کے لیے نکلنے کا راستہ بنا دیتا ہے اور اسے وہاں سے رزق دیتا ہے جہاں سے اس کا گمان بھی نہیں ہوتا۔",
            english = "And whoever fears Allah—He will make for him a way out and provide for him from where he does not expect.",
            reflection = LocalizedTriplet(
                en = "Chasing losses with another bet deepens harm; trusting Allah's halal provision brings barakah even in small earnings.",
                roman = "Nuqsan poora karne ke liye dobara jua khelna gadda gehra karta hai; halal rozi mein barkat hai.",
                ur = "نقصان پورا کرنے کے لیے دوبارہ جوا کھیلنا نقصان کو مزید گہرا کرتا ہے؛ حلال رزق میں برکت اور سکون ہے۔"
            ),
            actionSteps = LocalizedTriplet(
                en = "1. Uninstall betting apps & block financial triggers. 2. Hand financial accountability to a trusted family member. 3. Recite Istighfar for barakah.",
                roman = "1. Betting apps delete karein. 2. Paisa ghar ke kisi bharosemand fard ke hawale karein. 3. Halal rozi par bharosa rakhein.",
                ur = "1۔ بیٹنگ ایپس فوراً حذف کریں۔ 2۔ مالی نگرانی کسی قابلِ اعتماد فرد کے ساتھ بانٹیں۔ 3۔ رزقِ حلال پر توکل کریں۔"
            ),
            ayahKeys = listOf("65:2", "65:3", "5:90")
        ),
        RuqyahSituationGuide(
            id = "ruqyah_sit_anger",
            title = LocalizedTriplet("Anger & Frustration", "Gussa aur Chirchirapan", "غصہ اور اشتعال پر قابو"),
            ayahRef = "Quran 3:134 · Sahih al-Bukhari 6116",
            arabic = "وَالْكَاظِمِينَ الْغَيْظَ وَالْعَافِينَ عَنِ النَّاسِ ۗ وَاللَّهُ يُحِبُّ الْمُحْسِنِينَ",
            roman = "Wal-kaziminal-ghayza wal-'afina 'anin-nas, wallahu yuhibbul-muhsinin.",
            urdu = "اور غصہ پی جانے والے اور لوگوں کو معاف کرنے والے، اور اللہ احسان کرنے والوں سے محبت کرتا ہے۔",
            english = "...those who restrain anger and pardon people—and Allah loves the doers of good.",
            reflection = LocalizedTriplet(
                en = "The Prophet ﷺ taught: say 'A'udhu billahi minash-shaytanir-rajim', stay silent, sit down if standing, and perform cool wudu.",
                roman = "Nabi ﷺ ne sikhaya: A'udhu billah parhein, khamosh rahein, baith jayein aur thande pani se wuzu karein.",
                ur = "نبی ﷺ کی تعلیم: اعوذ باللہ پڑھیں، خاموش ہو جائیں، کھڑے ہوں تو بیٹھ جائیں اور ٹھنڈے پانی سے وضو کریں۔"
            ),
            actionSteps = LocalizedTriplet(
                en = "1. Say A'udhu billahi minash-shaytanir-rajim. 2. Do not reply for 2 minutes. 3. Drink cold water and change rooms.",
                roman = "1. A'udhu billah parhein. 2. 2 minute khamosh rahein. 3. Thanda pani pi kar jagah badlein.",
                ur = "1۔ اعوذ باللہ پڑھیں۔ 2۔ دو منٹ تک کوئی جواب نہ دیں۔ 3۔ پانی پئیں اور جگہ بدل لیں۔"
            ),
            ayahKeys = listOf("3:134", "41:34")
        ),
        RuqyahSituationGuide(
            id = "ruqyah_sit_sadness",
            title = LocalizedTriplet("Sadness & Heavy Grief", "Gham aur Dil ki Udasii", "غم اور دل کی اداسی"),
            ayahRef = "Quran 12:86 · Quran 94:5–6",
            arabic = "إِنَّمَا أَشْكُو بَثِّي وَحُزْنِي إِلَى اللَّهِ وَأَعْلَمُ مِنَ اللَّهِ مَا لَا تَعْلَمُونَ",
            roman = "Innama ashku baththi wa huzni ilAllahi wa a'lamu minAllahi ma la ta'lamun.",
            urdu = "میں تو اپنی بے قراری اور غم کی شکایت صرف اللہ ہی سے کرتا ہوں اور میں اللہ کی طرف سے وہ جانتا ہوں جو تم نہیں جانتے۔",
            english = "I only complain of my suffering and my grief to Allah, and I know from Allah that which you do not know.",
            reflection = LocalizedTriplet(
                en = "Even Prophets wept—turning sorrow into private conversation (Munajat) with Allah instead of destructive coping.",
                roman = "Nabi Yaqub (AS) ne apna dard ghalat rahon ke bajaye Allah ke saamne dua bana kar rakha.",
                ur = "حضرت یعقوب علیہ السلام نے اپنا تمام دکھ غلط راستوں کے بجائے اللہ کے حضور مناجات بنا کر پیش کیا۔"
            ),
            actionSteps = LocalizedTriplet(
                en = "1. Recite Musnad Ahmad 3712 (Allahumma inni 'abduka...). 2. Talk openly with someone caring. 3. See a counselor if prolonged.",
                roman = "1. Gham door karne ki masnoon dua parhein. 2. Kisi hamdard se baat karein. 3. Zaroorat par mashwara lein.",
                ur = "1۔ مسنون دعائے غم پڑھیں۔ 2۔ کسی ہمدرد عزیز سے دل کا حال کہیں۔ 3۔ طویل اداسی میں ماہر سے مشورہ کریں۔"
            ),
            ayahKeys = listOf("12:86", "94:5", "94:6")
        ),
        RuqyahSituationGuide(
            id = "ruqyah_sit_loneliness",
            title = LocalizedTriplet("Loneliness", "Tanhai ka Ehsaas", "تنہائی کا احساس"),
            ayahRef = "Quran 50:16 · Quran 2:186",
            arabic = "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ",
            roman = "Wa idha sa'alaka 'ibadi 'anni fa-inni Qarib, ujibu da'watad-da'i idha da'an.",
            urdu = "اور جب میرے بندے آپ سے میرے متعلق پوچھیں تو (فرما دیجیے) میں قریب ہوں، دعا مانگنے والے کی دعا قبول کرتا ہوں۔",
            english = "And when My servants ask you concerning Me—indeed I am near. I respond to the invocation of the supplicant when he calls upon Me.",
            reflection = LocalizedTriplet(
                en = "Loneliness often triggers relapse because the heart seeks warmth. You are never unseen or unloved when you call on Al-Qarib.",
                roman = "Tanhai mein dil sahara maangta hai—Al-Qarib se baat karna dil bhar deta hai.",
                ur = "تنہائی میں دل سہارا تلاش کرتا ہے—'القریب' سے مناجات دل کے خلا کو پُر کر دیتی ہے۔"
            ),
            actionSteps = LocalizedTriplet(
                en = "1. Pray in congregation at the masjid or join family in the living room. 2. Listen to calm Quran recitation. 3. Call your parents or a good friend.",
                roman = "1. Masjid ya ghar walon ke saath waqt guzarein. 2. Tilawat sunein. 3. Walidain ya nek dost ko call karein.",
                ur = "1۔ مسجد یا اہلِ خانہ میں بیٹھیں۔ 2۔ پرسکون تلاوت سنیں۔ 3۔ والدین یا کسی نیک دوست کو فون کریں۔"
            ),
            ayahKeys = listOf("2:186", "50:16")
        ),
        RuqyahSituationGuide(
            id = "ruqyah_sit_guilt",
            title = LocalizedTriplet("Guilt & Repentance", "Nadamat aur Taubah", "ندامت اور توبہ کا راستہ"),
            ayahRef = "Quran 25:70 · Quran 66:8",
            arabic = "إِلَّا مَن تَابَ وَآمَنَ وَعَمِلَ عَمَلًا صَالِحًا فَأُولَٰئِكَ يُبَدِّلُ اللَّهُ سَيِّئَاتِهِمْ حَسَنَاتٍ",
            roman = "Illa man taba wa amana wa 'amila 'amalan salihan fa-ula'ika yubaddilullahu sayyi'atihim hasanat.",
            urdu = "مگر جس نے توبہ کی، ایمان لایا اور نیک عمل کیا تو اللہ ان کی برائیوں کو نیکیوں سے بدل دے گا۔",
            english = "Except for those who repent, believe, and do righteous work—for them Allah will replace their evil deeds with good.",
            reflection = LocalizedTriplet(
                en = "Self-hatred comes from Shaytan so you quit trying; sincere regret leads straight to Wudu, two rakats of Taubah, and wiping the slate clean.",
                roman = "Khud se nafrat shaitan dalta hai taake aap koshish chhor dein; sachchi nadamat wuzu aur taubah ki taraf le jati hai.",
                ur = "مایوسی اور خود نفرت شیطان ڈالتا ہے تاکہ آپ توبہ چھوڑ دیں؛ سچی ندامت وضو اور دو رکعت نمازِ توبہ کی طرف لے جاتی ہے۔"
            ),
            actionSteps = LocalizedTriplet(
                en = "1. Recite Sayyid-ul-Istighfar. 2. Pray 2 Rakat Salatul-Tawbah. 3. Give small charity today to erase guilt through action.",
                roman = "1. Sayyid-ul-Istighfar parhein. 2. 2 Rakat Namaz-e-Taubah parhein. 3. Aaj chhota sa sadqa karein.",
                ur = "1۔ سید الاستغفار پڑھیں۔ 2۔ دو رکعت صلوٰۃ التوبہ ادا کریں۔ 3۔ آج کوئی چھوٹا سا صدقہ دیں۔"
            ),
            ayahKeys = listOf("25:70", "66:8")
        ),
        RuqyahSituationGuide(
            id = "ruqyah_sit_hopelessness",
            title = LocalizedTriplet("Hopelessness & Despair", "Mayoosi aur Na-Ummeedi", "مایوسی اور ناامیدی کا علاج"),
            ayahRef = "Quran 12:87 · Quran 93:3",
            arabic = "وَلَا تَيْأَسُوا مِن رَّوْحِ اللَّهِ ۖ إِنَّهُ لَا يَيْأَسُ مِن رَّوْحِ اللَّهِ إِلَّا الْقَوْمُ الْكَافِرُونَ",
            roman = "Wa la tay'asu min rawhillah, innahu la yay'asu min rawhillahi illal-qawmul-kafirun.",
            urdu = "اور اللہ کی رحمت سے ناامید نہ ہو جاؤ، بے شک اللہ کی رحمت سے صرف منکر لوگ ہی ناامید ہوتے ہیں۔",
            english = "And despair not of relief from Allah. Indeed, no one despairs of relief from Allah except the disbelieving people.",
            reflection = LocalizedTriplet(
                en = "Every sunrise in Surah Ad-Duha guarantees your Lord has not abandoned you. Starting again after a hundred falls is still victory.",
                roman = "Surah Ad-Duha yaad dilati hai ke aapke Rabb ne aapko chhora nahi—sau bar gir kar bhi dubara uthna jeet hai.",
                ur = "سورۃ الضحیٰ یاد دلاتی ہے کہ آپ کے رب نے آپ کو نہیں چھوڑا—سو بار گر کر بھی دوبارہ اٹھنا ہی کامیابی ہے۔"
            ),
            actionSteps = LocalizedTriplet(
                en = "1. Recite Surah Ad-Duha (93) and Surah Ash-Sharh (94). 2. Write down 3 mercies Allah blessed you with today. 3. Seek medical care if depression persists.",
                roman = "1. Surah Ad-Duha parhein. 2. Aaj ki 3 nematein likhein. 3. Agar musalsal udasii ho to doctor se milein.",
                ur = "1۔ سورۃ الضحیٰ پڑھیں۔ 2۔ آج کی تین نعمتیں لکھیں۔ 3۔ مستقل اداسی پر ماہرِ نفسیات سے مشورہ کریں۔"
            ),
            ayahKeys = listOf("12:87", "93:3", "93:4")
        ),
        RuqyahSituationGuide(
            id = "ruqyah_sit_self_control",
            title = LocalizedTriplet("Weak Self-Control", "Nafs Par Qabu ki Kami", "نفس پر قابو اور عزم کی کمزوری"),
            ayahRef = "Quran 79:40–41 · Quran 29:69",
            arabic = "وَأَمَّا مَنْ خَافَ مَقَامَ رَبِّهِ وَنَهَى النَّفْسَ عَنِ الْهَوَىٰ ۝ فَإِنَّ الْجَنَّةَ هِيَ الْمَأْوَىٰ",
            roman = "Wa amma man khafa maqama Rabbihi wa nahan-nafsa 'anil-hawa, fa-innal-Jannata hiyal-ma'wa.",
            urdu = "اور جو اپنے رب کے سامنے کھڑے ہونے سے ڈرا اور نفس کو خواہش سے روکا، تو بے شک جنت ہی اس کا ٹھکانہ ہے۔",
            english = "But as for he who feared the position of his Lord and prevented his soul from unlawful inclination—then indeed, Paradise will be his refuge.",
            reflection = LocalizedTriplet(
                en = "Self-control is built like a muscle: each tiny refusal—delaying one click, turning off one video—earns Jannah reward.",
                roman = "Qabu ek warzish ki tarah barhta hai: ek click rokna, ek raat mehfooz guzarna sab Jannat ke qadam hain.",
                ur = "نفس پر قابو مشق سے مضبوط ہوتا ہے: ایک غلط کلک سے رک جانا اور ایک رات پاک گزارنا جنت کی طرف قدم ہے۔"
            ),
            actionSteps = LocalizedTriplet(
                en = "1. Remove triggers before nighttime (charge phone outside bed). 2. Fast Mondays/Thursdays if able. 3. Keep daily Azkar steady.",
                roman = "1. Phone raat ko bistar se door rakhein. 2. Mumkin ho to nafli roza rakhein. 3. Subah o shaam azkar karein.",
                ur = "1۔ رات کو فون بستر سے دور چارج کریں۔ 2۔ استطاعت ہو تو نفل روزہ رکھیں۔ 3۔ صبح و شام کے اذکار پابندی سے کریں۔"
            ),
            ayahKeys = listOf("79:40", "79:41", "29:69")
        ),
        RuqyahSituationGuide(
            id = "ruqyah_sit_spiritual_weakness",
            title = LocalizedTriplet("Spiritual Weakness", "Imaan ki Kamzori aur Susti", "ایمانی کمزوری اور عبادت میں سستی"),
            ayahRef = "Quran 13:28 · Quran 57:16",
            arabic = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ۝ أَلَمْ يَأْنِ لِلَّذِينَ آمَنُوا أَن تَخْشَعَ قُلُوبُهُمْ لِذِكْرِ اللَّهِ",
            roman = "Ala bi-dhikrillahi tatma'innul-qulub...",
            urdu = "خبردار! اللہ ہی کے ذکر سے دلوں کو اطمینان نصیب ہوتا ہے۔ کیا ایمان والوں کے لیے ابھی وہ وقت نہیں آیا کہ ان کے دل اللہ کے ذکر سے پگھل جائیں؟",
            english = "Unquestionably, by the remembrance of Allah hearts are assured. Has the time not come for those who have believed that their hearts should become humbly submissive at the remembrance of Allah?",
            reflection = LocalizedTriplet(
                en = "Iman rises and dips naturally. Do not wait to 'feel spiritual'—stand for prayer even if dry, and Allah softens the heart.",
                roman = "Imaan kam zyada hota rehta hai—jazbaat ka intezar na karein, namaz mein khare ho jayein.",
                ur = "ایمان میں اتار چڑھاؤ فطری ہے—جذبات جاگنے کا انتظار نہ کریں، نماز میں کھڑے ہو جائیں اللہ دل کو نرم فرما دے گا۔"
            ),
            actionSteps = LocalizedTriplet(
                en = "1. Start with one unhurried Fajr or Isha prayer. 2. Listen to 5 minutes of Ruqyah & reflection. 3. Sit with righteous companions this week.",
                roman = "1. Ek namaz itminan se parhein. 2. 5 minute Quran tilawat sunein. 3. Nek logon ke saath baithein.",
                ur = "1۔ ایک نماز اطمینان و خشوع سے پڑھیں۔ 2۔ پانچ منٹ قرآنِ کریم سنیں۔ 3۔ نیک صحبت میں وقت گزاریں۔"
            ),
            ayahKeys = listOf("13:28", "57:16")
        )
    )

    val dailyRoutineSteps: List<RuqyahRoutineStep> = listOf(
        RuqyahRoutineStep(
            id = "routine_morning_quls",
            label = LocalizedTriplet("3 Quls (3x) + Bismillahilladhi la yadurru (3x)", "Subah 3 Qul (3x) aur Hifazat ki Dua (3x)", "صبح کے اذکار: تینوں قل (3 بار) اور مسنون دعائے حفاظت"),
            timeHint = LocalizedTriplet("After Fajr", "Fajr ke baad", "فجر کے بعد")
        ),
        RuqyahRoutineStep(
            id = "routine_kursi_salah",
            label = LocalizedTriplet("Ayat-ul-Kursi after Obligatory Prayers", "Farz Namazon ke baad Ayat-ul-Kursi", "فرض نمازوں کے بعد آیت الکرسی"),
            timeHint = LocalizedTriplet("After each Salah", "Har Namaz ke baad", "ہر نماز کے بعد")
        ),
        RuqyahRoutineStep(
            id = "routine_fatihah_healing",
            label = LocalizedTriplet("Surah Al-Fatihah with Reflection (3x / 7x)", "Surah Al-Fatihah dil se parhna", "سورۃ الفاتحہ تدبر و شفاء کی نیت سے"),
            timeHint = LocalizedTriplet("Any quiet moment", "Kisi bhi sukoon ke waqt", "سکون کے وقت")
        ),
        RuqyahRoutineStep(
            id = "routine_evening_duas",
            label = LocalizedTriplet("Evening Masnoon Healing & Anxiety Duas", "Shaam ki Masnoon Shifa aur Sukoon Duain", "شام کی مسنون دعائیں اور سید الاستغفار"),
            timeHint = LocalizedTriplet("After Asr / Maghrib", "Asr / Maghrib ke baad", "عصر یا مغرب کے بعد")
        ),
        RuqyahRoutineStep(
            id = "routine_night_baqarah",
            label = LocalizedTriplet("Night Shield: 2:285–286 + Ayat-ul-Kursi + Wipe Body", "Raat ki Hifazat: Baqarah 2:285–286 aur 3 Qul dam", "رات کی حفاظت: البقرۃ کی آخری 2 آیات اور 3 قل کا دم"),
            timeHint = LocalizedTriplet("Before Sleep", "Sone se pehle", "سونے سے پہلے")
        )
    )
}

object RuqyahPrefsStore {
    private const val PREFS_NAME = "ruqyah_healing_prefs"
    private const val KEY_FAVORITES = "ruqyah_favorite_ids"
    private const val KEY_ROUTINE_DONE = "ruqyah_routine_done"

    fun getFavoriteIds(context: Context): Set<String> =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getStringSet(KEY_FAVORITES, emptySet())
            ?.toSet()
            ?: emptySet()

    fun toggleFavorite(context: Context, id: String): Set<String> {
        val current = getFavoriteIds(context).toMutableSet()
        if (!current.add(id)) current.remove(id)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_FAVORITES, current)
            .apply()
        return current
    }

    fun getRoutineDoneIds(context: Context): Set<String> =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getStringSet(KEY_ROUTINE_DONE, emptySet())
            ?.toSet()
            ?: emptySet()

    fun toggleRoutineStep(context: Context, id: String): Set<String> {
        val current = getRoutineDoneIds(context).toMutableSet()
        if (!current.add(id)) current.remove(id)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_ROUTINE_DONE, current)
            .apply()
        return current
    }
}

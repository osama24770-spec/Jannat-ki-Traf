package com.example.data

import android.content.Context
import androidx.annotation.DrawableRes
import com.example.R
import java.time.LocalDate
import kotlin.math.abs
import org.json.JSONArray
import org.json.JSONObject

data class LocalizedTriplet(
    val en: String,
    val roman: String,
    val ur: String
) {
    fun get(language: AppLanguage): String = when (language) {
        AppLanguage.URDU, AppLanguage.ARABIC -> ur
        AppLanguage.ROMAN_URDU -> roman
        AppLanguage.ENGLISH, AppLanguage.SPANISH, AppLanguage.HINDI -> en
    }
}

enum class StoryFaithGroup(val rawKey: String, val label: LocalizedTriplet) {
    MUSLIM(
        "muslim",
        LocalizedTriplet("Muslim Personalities", "Muslim Shakhsiyat", "مسلم شخصیات")
    ),
    NON_MUSLIM(
        "non_muslim",
        LocalizedTriplet("Non-Muslim Personalities", "Ghair-Muslim Shakhsiyat", "غیر مسلم شخصیات")
    );

    companion object {
        fun fromRaw(raw: String): StoryFaithGroup =
            if (raw.equals("muslim", ignoreCase = true)) MUSLIM else NON_MUSLIM
    }
}

enum class StoryEra(val rawKey: String, val label: LocalizedTriplet) {
    HISTORICAL(
        "historical",
        LocalizedTriplet("Historical", "Tareekhi", "تاریخی")
    ),
    MODERN(
        "modern",
        LocalizedTriplet("Modern", "Jadid Daur", "جدید دور")
    );

    companion object {
        fun fromRaw(raw: String): StoryEra =
            if (raw.equals("historical", ignoreCase = true)) HISTORICAL else MODERN
    }
}

enum class ComebackCategory(val rawKey: String, val label: LocalizedTriplet) {
    ADDICTION_RECOVERY(
        "addiction_recovery",
        LocalizedTriplet("Addiction Recovery", "Aadat se Nijat", "لت سے بحالی")
    ),
    REPENTANCE_REDEMPTION(
        "repentance_redemption",
        LocalizedTriplet("Repentance & Redemption", "Taubah aur Islah", "توبہ و اصلاح")
    ),
    FAITH_TRANSFORMATION(
        "faith_transformation",
        LocalizedTriplet("Faith Transformation", "Imaan ki Roshni", "تبدیلیٔ ایمان")
    ),
    FAILURE_TO_SUCCESS(
        "failure_to_success",
        LocalizedTriplet("Failure to Success", "Nakami se Kamyabi", "ناکامی سے کامیابی")
    ),
    LIFE_CHALLENGES(
        "life_challenges",
        LocalizedTriplet("Life Challenges", "Zindagi ki Aazmaish", "زندگی کی آزمائشیں")
    );

    companion object {
        fun fromRaw(raw: String): ComebackCategory =
            entries.firstOrNull { it.rawKey.equals(raw, ignoreCase = true) } ?: LIFE_CHALLENGES
    }
}

data class ComebackQuote(
    val quoteText: LocalizedTriplet,
    val attribution: String
)

data class ComebackStoryPerson(
    val id: String,
    val name: String,
    val subtitle: LocalizedTriplet,
    val sobrietyMilestone: LocalizedTriplet,
    val imageUrl: String,
    val monogram: String,
    val shortBio: LocalizedTriplet,
    val documentedHistory: LocalizedTriplet,
    val recoveryJourney: LocalizedTriplet,
    val whatTheyLearned: LocalizedTriplet,
    val verifiedQuotes: List<ComebackQuote>,
    val originalTakeaway: LocalizedTriplet,
    val sourceReferences: String,
    val faithGroup: StoryFaithGroup = StoryFaithGroup.NON_MUSLIM,
    val category: ComebackCategory = ComebackCategory.ADDICTION_RECOVERY,
    val era: StoryEra = StoryEra.MODERN,
    val historicalArtworkKey: String = "",
    val authenticityLabel: String = "Documented Public Biography",
    val earlyLife: LocalizedTriplet? = null,
    val turningPoint: LocalizedTriplet? = null,
    val whatChanged: LocalizedTriplet? = null,
    val achievements: LocalizedTriplet? = null,
    val fiveLessons: List<LocalizedTriplet> = emptyList()
) {
    @DrawableRes
    fun historicalDrawableRes(): Int? = when (historicalArtworkKey) {
        "sanctuary" -> R.drawable.img_hist_sahaba_sanctuary_1796886497447
        "manuscript" -> R.drawable.img_hist_scholar_manuscript_1796886499379
        "desert_dawn" -> R.drawable.img_hist_desert_dawn_1796886499430
        "mosque_dome" -> R.drawable.img_hist_mosque_dome_1796886499511
        else -> null
    }
}

data class FightingForChapter(
    val number: Int,
    val id: String,
    val titleEn: String,
    val titleLocalized: LocalizedTriplet,
    val headline: LocalizedTriplet,
    val reflection: LocalizedTriplet,
    val anchorPromise: LocalizedTriplet,
    @DrawableRes val backgroundImageRes: Int
)

object ComebackStoriesRepository {
    private const val ASSET_FILE = "comeback_stories_100.json"
    @Volatile
    private var cachedStories: List<ComebackStoryPerson>? = null

    fun loadStories(context: Context): List<ComebackStoryPerson> {
        cachedStories?.let { return it }
        synchronized(this) {
            cachedStories?.let { return it }
            val parsed = runCatching {
                context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }.let(::parseStoriesJson)
            }.getOrNull().orEmpty()
            val resolved = if (parsed.size >= 4) parsed else ComebackStoriesLibrary.stories
            cachedStories = resolved
            return resolved
        }
    }

    internal fun parseStoriesJson(rawJson: String): List<ComebackStoryPerson> {
        val array = JSONArray(rawJson)
        val result = ArrayList<ComebackStoryPerson>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val quotesArr = obj.optJSONArray("quotes") ?: JSONArray()
            val quotes = buildList {
                for (qIdx in 0 until quotesArr.length()) {
                    val qObj = quotesArr.getJSONObject(qIdx)
                    add(
                        ComebackQuote(
                            quoteText = qObj.getJSONObject("quoteText").toTriplet(),
                            attribution = qObj.optString("attribution")
                        )
                    )
                }
            }
            val lessonsArr = obj.optJSONArray("fiveLessons") ?: JSONArray()
            val lessons = buildList {
                for (lIdx in 0 until lessonsArr.length()) {
                    add(lessonsArr.getJSONObject(lIdx).toTriplet())
                }
            }
            result.add(
                ComebackStoryPerson(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    subtitle = obj.getJSONObject("subtitle").toTriplet(),
                    sobrietyMilestone = obj.getJSONObject("milestone").toTriplet(),
                    imageUrl = obj.optString("imageUrl"),
                    monogram = obj.optString("monogram", "CS"),
                    shortBio = obj.getJSONObject("shortIntro").toTriplet(),
                    documentedHistory = obj.getJSONObject("majorStruggles").toTriplet(),
                    recoveryJourney = obj.getJSONObject("transformationJourney").toTriplet(),
                    whatTheyLearned = lessons.firstOrNull() ?: obj.getJSONObject("takeaway").toTriplet(),
                    verifiedQuotes = quotes,
                    originalTakeaway = obj.getJSONObject("takeaway").toTriplet(),
                    sourceReferences = obj.optString("sources"),
                    faithGroup = StoryFaithGroup.fromRaw(obj.optString("faithGroup")),
                    category = ComebackCategory.fromRaw(obj.optString("category")),
                    era = StoryEra.fromRaw(obj.optString("era")),
                    historicalArtworkKey = obj.optString("historicalArtworkKey"),
                    authenticityLabel = obj.optString("authenticityLabel"),
                    earlyLife = obj.optJSONObject("earlyLife")?.toTriplet(),
                    turningPoint = obj.optJSONObject("turningPoint")?.toTriplet(),
                    whatChanged = obj.optJSONObject("whatChanged")?.toTriplet(),
                    achievements = obj.optJSONObject("achievements")?.toTriplet(),
                    fiveLessons = lessons
                )
            )
        }
        return result
    }

    private fun JSONObject.toTriplet(): LocalizedTriplet = LocalizedTriplet(
        en = optString("en"),
        roman = optString("roman"),
        ur = optString("ur")
    )

    fun dailyFeatured(
        stories: List<ComebackStoryPerson>,
        dateIso: String = LocalDate.now().toString()
    ): ComebackStoryPerson? {
        if (stories.isEmpty()) return null
        val seed = abs(dateIso.hashCode())
        return stories[seed % stories.size]
    }

    fun relatedStories(
        story: ComebackStoryPerson,
        allStories: List<ComebackStoryPerson>,
        limit: Int = 3
    ): List<ComebackStoryPerson> {
        return allStories
            .asSequence()
            .filter { it.id != story.id }
            .sortedByDescending { candidate ->
                var score = 0
                if (candidate.category == story.category) score += 3
                if (candidate.faithGroup == story.faithGroup) score += 2
                if (candidate.era == story.era) score += 1
                score
            }
            .take(limit)
            .toList()
    }
}

object ComebackProgressStore {
    private const val PREFS_NAME = "comeback_stories_prefs"
    private const val KEY_FAVORITES = "favorite_story_ids"
    private const val PREFIX_PROGRESS = "story_progress_"

    fun getFavoriteIds(context: Context): Set<String> =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getStringSet(KEY_FAVORITES, emptySet())
            ?.toSet()
            ?: emptySet()

    fun toggleFavorite(context: Context, storyId: String): Set<String> {
        val current = getFavoriteIds(context).toMutableSet()
        if (!current.add(storyId)) current.remove(storyId)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_FAVORITES, current)
            .apply()
        return current
    }

    fun getAllProgress(context: Context): Map<String, Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val out = mutableMapOf<String, Int>()
        prefs.all.forEach { (k, v) ->
            if (k.startsWith(PREFIX_PROGRESS) && v is Int) {
                out[k.removePrefix(PREFIX_PROGRESS)] = v.coerceIn(0, 100)
            }
        }
        return out
    }

    fun saveProgress(context: Context, storyId: String, percent: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val clamped = percent.coerceIn(0, 100)
        val prev = prefs.getInt(PREFIX_PROGRESS + storyId, 0)
        if (clamped > prev) {
            prefs.edit().putInt(PREFIX_PROGRESS + storyId, clamped).apply()
        }
    }
}

object ComebackStoriesLibrary {
    val featureName = LocalizedTriplet(
        en = "THE COMEBACK STORIES",
        roman = "THE COMEBACK STORIES",
        ur = "واپسی کی سچی کہانیاں (Comeback Stories)"
    )

    val tagline = LocalizedTriplet(
        en = "They struggled. They changed. They rebuilt their lives.",
        roman = "Unhon ne mushkil waqt dekha, khud ko badla, aur apni zindagi dubara taameer ki.",
        ur = "انہوں نے جدوجہد کی، خود کو بدلا، اور اپنی زندگی دوبارہ تعمیر کی۔"
    )

    val quoteDisclaimer = LocalizedTriplet(
        en = "Authentic documented public statements are separated clearly from original app takeaways.",
        roman = "Asal public bayanat aur app ka motivational paigham alag alag dikhaye gaye hain.",
        ur = "مستند عوامی بیانات اور ایپ کا تحریکی پیغام الگ الگ واضح طور پر درج کیے گئے ہیں۔"
    )

    val stories: List<ComebackStoryPerson> = listOf(
        ComebackStoryPerson(
            id = "eminem",
            name = "Eminem",
            subtitle = LocalizedTriplet(
                en = "Marshall Bruce Mathers III · Musician & Producer",
                roman = "Marshall Bruce Mathers III · Musician aur Producer",
                ur = "مارشل بروس میتھرز سوم · موسیقار و پروڈیوسر"
            ),
            sobrietyMilestone = LocalizedTriplet(
                en = "Sober since April 2008",
                roman = "April 2008 se Sober (16+ saal)",
                ur = "اپریل 2008 سے نشے سے پاک زندگی"
            ),
            imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/0/0f/Eminem_2021_Color_Corrected.jpg/330px-Eminem_2021_Color_Corrected.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            monogram = "EM",
            shortBio = LocalizedTriplet(
                en = "Globally acclaimed American rapper, songwriter, and record producer who built one of modern music's most disciplined recovery chapters after stepping away at the height of fame to save his life.",
                roman = "Mashhoor American rapper aur music producer jinhon ne shohrat ke uruj par apni sehat aur khandan ke liye naya sabar bhara safar shuru kiya.",
                ur = "عالمی شہرت یافتہ امریکی ریپر اور پروڈیوسر جنہوں نے شہرت کے عروج پر اپنی جان اور خاندان بچانے کے لیے منظم بحالی کا سفر شروع کیا۔"
            ),
            documentedHistory = LocalizedTriplet(
                en = "Publicly spoke in interviews and documentaries about developing severe dependence on prescription sleeping and pain medications (such as Ambien, Vicodin, and Valium), culminating in a near-fatal accidental overdose in December 2007.",
                roman = "Unhon ne khul kar bataya ke neend aur dard ki prescription dawaon ki buri aadat ne December 2007 mein unki jaan ko khatre mein daal diya tha.",
                ur = "انہوں نے عوامی انٹرویوز میں بیان کیا کہ نیند اور درد کی نسخہ جاتی ادویات پر شدید انحصار کے باعث دسمبر 2007 میں ان کی جان خطرے میں پڑ گئی تھی۔"
            ),
            recoveryJourney = LocalizedTriplet(
                en = "Entered long-term recovery in April 2008, committed to structured daily exercise, honest therapy, creative focus, and reaching out by phone to Elton John—who already walked decades of sobriety—for mentorship.",
                roman = "April 2008 mein unhon ne musalsal warzish, ilaj, aur Elton John se phone par rahnumai lekar apni paak-saaf zindagi ki buniyad rakhi.",
                ur = "اپریل 2008 میں انہوں نے روزانہ ورزش، علاج، تخلیقی توجہ اور ایلٹن جان سے رہنمائی حاصل کر کے طویل المدتی بحالی کا آغاز کیا۔"
            ),
            whatTheyLearned = LocalizedTriplet(
                en = "Watching home videos of missed milestones with his daughter Hailie taught him that addiction quietly steals irreplaceable family time, and that asking a trusted mentor for help makes endurance possible.",
                roman = "Apni beti Hailie ke bachpan ke guzre lamhaat dekh kar unhein ehsaas hua ke buri aadat keemti khandani waqt chura leti hai aur madad maangna kamzori nahi.",
                ur = "اپنی بیٹی ہیلی کے گزرے لمحات کی ویڈیوز دیکھ کر انہیں احساس ہوا کہ بری عادت خاندان کے قیمتی لمحات چرا لیتی ہے اور مدد مانگنا ہی اصل ہمت ہے۔"
            ),
            verifiedQuotes = listOf(
                ComebackQuote(
                    quoteText = LocalizedTriplet(
                        en = "\"The amount of guilt that I felt, I cried when I saw it because I was like, 'Oh my God, I missed that.'... Do you want to miss everything? If you can't do it for yourself... then at least do it for them.\"",
                        roman = "\"Mujhe itna pachtawa hua ke main ro para... Kya tum sab kuch khona chahte ho? Agar apne liye nahi kar sakte to kam az kam apne pyaron ke liye badal jao.\"",
                        ur = "\"مجھے اس قدر پشیمانی ہوئی کہ میں رو پڑا... کیا تم سب کچھ کھو دینا چاہتے ہو؟ اگر اپنے لیے نہیں کر سکتے تو کم از کم اپنے پیاروں کے لیے بدل جاؤ۔\""
                    ),
                    attribution = "Eminem — on missing moments with his daughter (STANS documentary / recovery interviews)"
                ),
                ComebackQuote(
                    quoteText = LocalizedTriplet(
                        en = "\"When I first wanted to get sober, I called him, because he's somebody in the business who can relate to the lifestyle and how hectic things can be.\"",
                        roman = "\"Jab main pehli baar buri aadat chhorna chahta tha to maine Elton John ko call ki kyunke woh is duniya ke dabao ko samajhte the.\"",
                        ur = "\"جب میں نے پہلی بار نئی زندگی شروع کرنے کا ارادہ کیا تو میں نے ایلٹن جان کو فون کیا، کیونکہ وہ اس طرزِ زندگی کے دباؤ کو سمجھتے تھے۔\""
                    ),
                    attribution = "Eminem — speaking on calling Elton John for sobriety support"
                )
            ),
            originalTakeaway = LocalizedTriplet(
                en = "Original Takeaway: You may not be able to rewrite yesterday, but staying clean today protects every memory your family is waiting to share with you tomorrow.",
                roman = "Original Takeaway: Kal jo guzar gaya woh wapas nahi aata, magar aaj ka mazboot faisla aane wale kal ke har khandani lamhe ko mehfooz kar leta hai.",
                ur = "تحریکی سبق: گزرا ہوا کل واپس نہیں آتا، لیکن آج کا مضبوط فیصلہ آنے والے کل کے ہر خاندانی لمحے کو محفوظ بنا دیتا ہے۔"
            ),
            sourceReferences = "Sources: Eminem recovery interviews (Complex, Men's Journal); STANS documentary (2025); New York Times recovery feature."
        ),
        ComebackStoryPerson(
            id = "elton_john",
            name = "Elton John",
            subtitle = LocalizedTriplet(
                en = "Sir Elton Hercules John · Pianist, Singer & Philanthropist",
                roman = "Sir Elton Hercules John · Musician aur Mentor",
                ur = "سر ایلٹن ہرکولیس جان · گلوکار، پیانوسٹ اور فلاحی رہنما"
            ),
            sobrietyMilestone = LocalizedTriplet(
                en = "Sober since July 1990 (34+ years)",
                roman = "July 1990 se Sober (34+ saal)",
                ur = "جولائی 1990 سے 34 سال سے زائد پاک زندگی"
            ),
            imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/6/61/EltonDocBFILFF101024_%284_of_17%29_%28cropped%29.jpg/330px-EltonDocBFILFF101024_%284_of_17%29_%28cropped%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            monogram = "EJ",
            shortBio = LocalizedTriplet(
                en = "Legendary British musician and humanitarian who rebuilt his personal life after decades of public fame, becoming a devoted father and a steady sponsor for others fighting addiction.",
                roman = "Mashhoor Bartanwi musician jinhon ne shohrat ke saath aane wali uljhanon se nikal kar ek khushhal khandani zindagi aur doosron ki madad ka mission apnaya.",
                ur = "معروف برطانوی موسیقار اور سماجی رہنما جنہوں نے اپنی ذاتی زندگی کو دوبارہ سنوارا، مضبوط خاندانی زندگی بسائی اور دوسروں کے لیے سہارا بنے۔"
            ),
            documentedHistory = LocalizedTriplet(
                en = "Publicly chronicled in his memoir and interviews how alcohol and cocaine addiction dominated his 1970s and 1980s behind the scenes despite massive concert success.",
                roman = "Unhon ne apni kitab 'Me' aur bayanat mein khul kar likha ke 1970 aur 1980 ki dahai mein sharab aur cocaine ki aadat ne unhein androoni tor par tabah kar rakha tha.",
                ur = "انہوں نے اپنی سوانح حیات اور انٹرویوز میں کھل کر بیان کیا کہ 1970 اور 1980 کی دہائی میں شراب اور کوکین کی لت نے ان کی نجی زندگی کو شدید متاثر کیا۔"
            ),
            recoveryJourney = LocalizedTriplet(
                en = "Entered inpatient rehabilitation in July 1990, embraced daily recovery accountability, built a loving family home with spouse David Furnish and their two sons, and mentored peers including Eminem.",
                roman = "July 1990 mein ilaj karwane ke baad unhon ne musalsal sabit-qadmi se 34+ saal guzare, khandan basaya, aur Eminem samet kai logon ki rahnumai ki.",
                ur = "جولائی 1990 میں علاج کروانے کے بعد انہوں نے مستقل مزاجی سے 34 سال سے زائد صاف زندگی گزاری، گھر بسایا اور کئی افراد کی رہنمائی کی۔"
            ),
            whatTheyLearned = LocalizedTriplet(
                en = "True change begins the moment pride breaks and a person asks sincerely for help—and true joy comes from service rather than chasing applause.",
                roman = "Asal tabdeeli us waqt shuru hoti hai jab takabbur toot kar insaan sachai se madad maange, aur asli sukoon doosron ke kaam aane mein hai.",
                ur = "اصل تبدیلی اس لمحے شروع ہوتی ہے جب تکبر ٹوٹے اور انسان سچائی سے مدد مانگے، اور حقیقی خوشی دوسروں کی خدمت میں ہے۔"
            ),
            verifiedQuotes = listOf(
                ComebackQuote(
                    quoteText = LocalizedTriplet(
                        en = "\"I finally summoned up the courage to say three words that would change my life: 'I need help.'\"",
                        roman = "\"Aakhirkar maine woh teen alfaz kehne ki himmat jutayi jinhon ne meri zindagi badal di: 'Mujhe madad chahiye.'\"",
                        ur = "\"آخرکار میں نے وہ تین الفاظ کہنے کی ہمت جمع کر لی جنہوں نے میری زندگی بدل دی: 'مجھے مدد چاہیے۔'\""
                    ),
                    attribution = "Elton John — Memoir 'Me' & public sobriety reflections (1990 milestone)"
                ),
                ComebackQuote(
                    quoteText = LocalizedTriplet(
                        en = "\"I'm there if people want my help. If people ask for help you can tell them where they should go, but there is no point advising someone if they don't want to do it.\"",
                        roman = "\"Agar koi sach mein madad chahta hai to main hazir hoon; jo khud badalna chahe usey sahi rasta dikhaya ja sakta hai.\"",
                        ur = "\"اگر کوئی مدد چاہے تو میں حاضر ہوں؛ جو شخص خود بدلنے کا ارادہ کرے اسے صحیح سمت دکھائی جا سکتی ہے۔\""
                    ),
                    attribution = "Elton John — On sponsoring others in recovery"
                )
            ),
            originalTakeaway = LocalizedTriplet(
                en = "Original Takeaway: Admitting you cannot carry the struggle alone is never defeat—it is the exact turning point where dignity returns.",
                roman = "Original Takeaway: Yeh maan lena ke mujhe madad ki zaroorat hai haar nahi, balki izzat aur nayi zindagi ki pehli seedhi hai.",
                ur = "تحریکی سبق: یہ تسلیم کر لینا کہ مجھے مدد کی ضرورت ہے شکست نہیں، بلکہ عزت اور نئی زندگی کی پہلی سیڑھی ہے۔"
            ),
            sourceReferences = "Sources: Elton John official autobiography 'Me' (2019); Variety & BBC sobriety anniversary interviews."
        ),
        ComebackStoryPerson(
            id = "jamie_lee_curtis",
            name = "Jamie Lee Curtis",
            subtitle = LocalizedTriplet(
                en = "Academy Award-Winning Actress & Author",
                roman = "Oscar-Winning Actress aur Musannifa",
                ur = "آسکر یافتہ اداکارہ اور مصنفہ"
            ),
            sobrietyMilestone = LocalizedTriplet(
                en = "Sober since February 1999 (25+ years)",
                roman = "February 1999 se Sober (25+ saal)",
                ur = "فروری 1999 سے 25 سال سے زائد مستحکم بحالی"
            ),
            imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/b/ba/2025_Jamie_Lee_Curtis_%28cropped%29.jpg/330px-2025_Jamie_Lee_Curtis_%28cropped%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            monogram = "JLC",
            shortBio = LocalizedTriplet(
                en = "Award-winning American actress and children's author who walked away from a decade of hidden prescription dependence to protect her family and break a multi-generational cycle.",
                roman = "Mashhoor American actress jinhon ne 10 saal ki chhupi hui prescription dawaon ki aadat ko chhor kar apne khandan ke liye ek nayi misaal qaim ki.",
                ur = "معروف امریکی اداکارہ جنہوں نے دس سالہ خفیہ ادویاتی لت کو ترک کر کے اپنے خاندان کے لیے صحت مندی کی نئی روایت قائم کی۔"
            ),
            documentedHistory = LocalizedTriplet(
                en = "Openly discussed developing a ten-year secret addiction to prescribed opioid painkillers and alcohol after routine surgery in 1989, while watching addiction harm generations of her own relatives including her father Tony Curtis and half-brother Nicholas.",
                roman = "1989 mein ek mamooli operation ke baad unhein dard ki prescription goliyaon (opioids) ki 10 saal lambi chhupi aadat lag gayi, jabke unke walid aur bhai bhi is aazmaish ka shikar rahe.",
                ur = "1989 میں ایک سرجری کے بعد وہ دس سال تک خفیہ طور پر درد کش اوپیوئڈ ادویات کے انحصار میں مبتلا رہیں، جبکہ ان کے خاندان میں بھی یہ مسئلہ نسلوں سے موجود تھا۔"
            ),
            recoveryJourney = LocalizedTriplet(
                en = "Chose complete transparency in February 1999 by attending her first recovery meeting, staying clean for over 25 years, raising her children in honesty, and speaking candidly to remove shame from seeking help.",
                roman = "February 1999 mein unhon ne chhupna chhorkar madad li, 25+ saal se saaf zindagi guzari, aur logon ko bataya ke sharm aur chhupao ko tod kar hi shifa milti hai.",
                ur = "فروری 1999 میں انہوں نے رازداری توڑ کر بحالی کا سفر شروع کیا، 25 سال سے زائد استقامت دکھائی اور دوسروں کے لیے حوصلے کی آواز بنیں۔"
            ),
            whatTheyLearned = LocalizedTriplet(
                en = "Secrecy feeds compulsion, while choosing recovery—above career awards, status, or comfort—can stop a painful cycle before it reaches the next generation.",
                roman = "Chhupao buri aadat ko paalta hai, jabke sachai aur khandan ke liye khud ko badalna naslon ke dard ko rok sakta hai.",
                ur = "رازداری بری عادت کو بڑھاتی ہے، جبکہ سچائی اور استقامت آنے والی نسلوں کو اس دردناک چکر سے بچا سکتی ہے۔"
            ),
            verifiedQuotes = listOf(
                ComebackQuote(
                    quoteText = LocalizedTriplet(
                        en = "\"I'm breaking the cycle that has basically destroyed the lives of generations in my family.\"",
                        roman = "\"Main us silsile ko tod rahi hoon jisne mere khandan ki kai naslon ki zindagiyon ko tabah kiya tha.\"",
                        ur = "\"میں اس سلسلے کو توڑ رہی ہوں جس نے بنیادی طور پر میرے خاندان کی کئی نسلوں کی زندگیاں تباہ کر دی تھیں۔\""
                    ),
                    attribution = "Jamie Lee Curtis — People Magazine / Variety interview on family recovery"
                ),
                ComebackQuote(
                    quoteText = LocalizedTriplet(
                        en = "\"Getting sober remains my single greatest accomplishment... bigger than my husband, bigger than both of my children and bigger than any work, success, failure. Anything.\"",
                        roman = "\"Apni buri aadat par qabu pana meri zindagi ki sab se badi kamyabi hai—har shohrat aur har award se badi.\"",
                        ur = "\"نشے سے نجات پانا میری زندگی کی سب سے بڑی کامیابی ہے... ہر کام، کامیابی یا ناکامی سے بڑھ کر۔\""
                    ),
                    attribution = "Jamie Lee Curtis — People Magazine (2021)"
                )
            ),
            originalTakeaway = LocalizedTriplet(
                en = "Original Takeaway: You have the power to be the turning point in your family story—the one who chose healing so future generations inherit strength.",
                roman = "Original Takeaway: Aap apne khandan ki kahani ka woh roshan mor ban sakte hain jahan se burai rukti hai aur mazbooti shuru hoti hai.",
                ur = "تحریکی سبق: آپ اپنے خاندان کی کہانی کا وہ روشن موڑ بن سکتے ہیں جہاں سے کمزوری رکتی ہے اور آنے والی نسلوں کو مضبوطی ملتی ہے۔"
            ),
            sourceReferences = "Sources: People Magazine (2018 & 2021 features); Variety Recovery Issue; MSNBC Morning Joe interview."
        ),
        ComebackStoryPerson(
            id = "robert_downey_jr",
            name = "Robert Downey Jr.",
            subtitle = LocalizedTriplet(
                en = "Academy Award-Winning Actor & Producer",
                roman = "Oscar-Winning Adakar aur Producer",
                ur = "آسکر یافتہ اداکار اور پروڈیوسر"
            ),
            sobrietyMilestone = LocalizedTriplet(
                en = "Sober since July 2003 (21+ years)",
                roman = "July 2003 se Sober (21+ saal)",
                ur = "جولائی 2003 سے 21 سال سے زائد پاک زندگی"
            ),
            imageUrl = "https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a9/RobertDowneyJr-byPhilipRomano7_%28cropped%29.jpg/330px-RobertDowneyJr-byPhilipRomano7_%28cropped%29.jpg?utm_source=en.wikipedia.org&utm_campaign=api&utm_content=thumbnail",
            monogram = "RDJ",
            shortBio = LocalizedTriplet(
                en = "American actor whose career collapsed publicly in the late 1990s before rebuilding his life through discipline, marriage, and unwavering commitment into an Academy Award-winning comeback.",
                roman = "Mashhoor American actor jinka career 1990s ke aakhir mein bikhar gaya tha, magar unhon ne mazboot irade aur biwi ke saath se tareekhi wapsi ki.",
                ur = "معروف امریکی اداکار جن کا کیریئر 1990 کی دہائی کے آخر میں بکھر گیا تھا، مگر نظم و ضبط اور شریکِ حیات کے ساتھ سے انہوں نے شاندار واپسی کی۔"
            ),
            documentedHistory = LocalizedTriplet(
                en = "Faced repeated substance addiction, rehab stays, and legal trouble from 1996 through 2001 that left studios unwilling to insure his films.",
                roman = "1996 se 2001 ke darmiyan nashay aur qanooni masail ke sabab film industry ne un par bharosa karna chhor diya tha.",
                ur = "1996 سے 2001 کے درمیان منشیات کے انحصار اور قانونی مسائل کے باعث فلمی صنعت نے ان پر اعتماد کھو دیا تھا۔"
            ),
            recoveryJourney = LocalizedTriplet(
                en = "Committed to clean living in July 2003, anchored by martial arts (Wing Chun), structured therapy, and the firm boundary of producer Susan Levin—whom he married in 2005—who made clear she would build a future with him only if he stayed clean.",
                roman = "July 2003 mein unhon ne therapy, martial arts aur apni biwi Susan Levin ke mazboot bharose aur saaf shart par amal karte hue nai zindagi apnai.",
                ur = "جولائی 2003 میں انہوں نے علاج، مارشل آرٹس کے نظم و ضبط اور اپنی شریکِ حیات سوزن لیون کے مضبوط تعاون اور واضح اصول کے تحت نئی زندگی اپنائی۔"
            ),
            whatTheyLearned = LocalizedTriplet(
                en = "Knowing what is wrong is never enough on its own—transformation starts the day you firmly decide to leave old habits behind and honor those who stand by your better self.",
                roman = "Sirf ghalat ko samajhna kafi nahi; asal badlao us din aata hai jab insaan pakka faisla kar le aur wafa karne walon ki qadar kare.",
                ur = "صرف غلطی کو جان لینا کافی نہیں؛ حقیقی تبدیلی اس دن آتی ہے جب انسان پختہ فیصلہ کر لے اور مخلص ساتھیوں کی قدر کرے۔"
            ),
            verifiedQuotes = listOf(
                ComebackQuote(
                    quoteText = LocalizedTriplet(
                        en = "\"It's really not that difficult to overcome these seemingly ghastly problems... What's hard is to decide.\"",
                        roman = "\"In mushkil masail par qabu pana itna na-mumkin nahi hota... Mushkil sirf sacha faisla karna hota hai.\"",
                        ur = "\"ان بظاہر خوفناک مسائل پر قابو پانا اتنا مشکل نہیں ہوتا... اصل مشکل سچا فیصلہ کرنا ہوتا ہے۔\""
                    ),
                    attribution = "Robert Downey Jr. — The Oprah Winfrey Show (November 2004)"
                )
            ),
            originalTakeaway = LocalizedTriplet(
                en = "Original Takeaway: Even if your credibility feels broken today, quiet consistency and honoring your family's trust can rebuild an entire life.",
                roman = "Original Takeaway: Chahe aaj bharosa toot gaya ho, rozana ki khamosh sabit-qadmi aur wafa poori zindagi ko phir se izzat de sakti hai.",
                ur = "تحریکی سبق: اگر آج اعتماد ٹوٹا ہوا محسوس ہو تب بھی روزمرہ کی خاموش استقامت اور وفاداری پوری زندگی کو دوبارہ سنوار سکتی ہے۔"
            ),
            sourceReferences = "Sources: The Oprah Winfrey Show (Nov 2004); Vanity Fair & The Hollywood Reporter interviews on sobriety and marriage."
        )
    )
}

object FightingForLibrary {
    val featureName = LocalizedTriplet(
        en = "WHAT ARE YOU FIGHTING FOR?",
        roman = "AAP KIS KE LIYE LAR RAHE HAIN?",
        ur = "آپ کس کے لیے یہ جنگ لڑ رہے ہیں؟"
    )

    val tagline = LocalizedTriplet(
        en = "Remember the life you want to build.",
        roman = "Us khoobsurat zindagi ko yaad karein jo aap banana chahte hain.",
        ur = "اس زندگی کو یاد رکھیں جسے آپ تعمیر کرنا چاہتے ہیں۔"
    )

    val finalHeadline1 = LocalizedTriplet(
        en = "YOUR PAST DOES NOT DEFINE YOU.",
        roman = "AAPKA MAZI AAPKI PEHCHAN NAHI HAI.",
        ur = "آپ کا ماضی آپ کی پہچان نہیں ہے۔"
    )

    val finalHeadline2 = LocalizedTriplet(
        en = "YOUR NEXT DECISION MATTERS.",
        roman = "AAPKA AGLA FAISLA SAB SE AHAM HAI.",
        ur = "آپ کا اگلا فیصلہ سب سے زیادہ اہم ہے۔"
    )

    val finalCtaLabel = LocalizedTriplet(
        en = "START BUILDING YOUR FUTURE",
        roman = "APNA MUSTAQBIL BANANA SHURU KAREIN",
        ur = "اپنا مستقبل تعمیر کرنا شروع کریں"
    )

    val chapters: List<FightingForChapter> = listOf(
        FightingForChapter(
            number = 1,
            id = "parents",
            titleEn = "YOUR PARENTS",
            titleLocalized = LocalizedTriplet(
                en = "YOUR PARENTS",
                roman = "AAPKE WALIDAIN",
                ur = "آپ کے والدین"
            ),
            headline = LocalizedTriplet(
                en = "They carried quiet prayers for your peace.",
                roman = "Unhon ne hamesha aapke sukoon aur izzat ki duain maangi.",
                ur = "انہوں نے ہمیشہ آپ کے سکون اور عزت کے لیے خاموش دعائیں مانگیں۔"
            ),
            reflection = LocalizedTriplet(
                en = "Every steady day you choose integrity is a quiet gift back to the hands that raised you. You fight not out of fear, but to stand tall beside them with a clear heart, gentle patience, and honest gratitude.",
                roman = "Har woh din jab aap paak-damni aur sachai chunte hain, aapke maa baap ki duaon ka jawab banta hai—taake aap khule dil, narm lehje aur sukoon ke saath unke sahara ban sakein.",
                ur = "ہر وہ دن جب آپ پاکیزگی اور سچائی کو چنتے ہیں، اپنے والدین کی دعاؤں کا خوبصورت جواب ہوتا ہے—تاکہ آپ صاف دل اور وقار کے ساتھ ان کا سہارا بن سکیں۔"
            ),
            anchorPromise = LocalizedTriplet(
                en = "Build a life whose peace makes their hearts rest easy.",
                roman = "Aisi paak zindagi banayein jise dekh kar unke dilon ko sukoon mile.",
                ur = "ایسی پاکیزہ زندگی بنائیں جسے دیکھ کر ان کے دلوں کو راحت ملے۔"
            ),
            backgroundImageRes = R.drawable.img_fyf_parents_1796644643540
        ),
        FightingForChapter(
            number = 2,
            id = "future_wife",
            titleEn = "YOUR FUTURE WIFE",
            titleLocalized = LocalizedTriplet(
                en = "YOUR FUTURE WIFE",
                roman = "AAPKI SHAREEK-E-HAYAT",
                ur = "آپ کی مستقبل کی شریکِ حیات"
            ),
            headline = LocalizedTriplet(
                en = "Loyalty begins long before the nikah.",
                roman = "Wafa aur izzat ki buniyad aaj ki niyat se rakhi jaati hai.",
                ur = "وفاداری اور احترام کی بنیاد نکاح سے بہت پہلے آج رکھی جاتی ہے۔"
            ),
            reflection = LocalizedTriplet(
                en = "Guarding your gaze and your quiet moments today prepares you to offer real emotional presence, affection, and undivided respect tomorrow—building a marriage grounded in trust, modesty, and mercy.",
                roman = "Aaj apni nazar aur tanhai ki hifazat karna aapko kal ek aisa shauhar aur saathi banata hai jo poori tawajjo, mohabbat aur sachai de sakta hai.",
                ur = "آج اپنی نگاہ اور تنہائی کی حفاظت کرنا آپ کو کل ایک ایسا مخلص ساتھی بناتا ہے جو پورے اعتماد، وقار اور محبت کے ساتھ گھر بسا سکے۔"
            ),
            anchorPromise = LocalizedTriplet(
                en = "Save your heart and presence for the home Allah will bless you with.",
                roman = "Apna dil aur tawajjo us halal ghar ke liye mehfooz rakhein.",
                ur = "اپنے دل اور توجہ کو اس حلال رشتے کے لیے محفوظ رکھیں جو اللہ عطا فرمائے گا۔"
            ),
            backgroundImageRes = R.drawable.img_fyf_future_wife_1796644643494
        ),
        FightingForChapter(
            number = 3,
            id = "children",
            titleEn = "YOUR CHILDREN",
            titleLocalized = LocalizedTriplet(
                en = "YOUR CHILDREN",
                roman = "AAPKI AULAD",
                ur = "آپ کی اولاد"
            ),
            headline = LocalizedTriplet(
                en = "Be the steadiness they look up to.",
                roman = "Woh mazboot misaal banein jise dekh kar woh seekhein.",
                ur = "وہ مضبوط اور پُرسکون مثال بنیں جسے دیکھ کر وہ بڑا ہونا سیکھیں۔"
            ),
            reflection = LocalizedTriplet(
                en = "Children learn emotional safety from the calm and character of their home. Every temptation you overcome today shapes a future parent who is attentive, patient, spiritually grounded, and genuinely present.",
                roman = "Bachon ko sab se bada tahaffuz ghar ke sukoon aur kirdar se milta hai. Aaj ka har qabu aapko kal ek meherban, hazir-dimagh aur mazboot walid banata hai.",
                ur = "بچوں کو سب سے بڑا تحفظ گھر کے سکون اور کردار سے ملتا ہے۔ آج کی ہر استقامت کل آپ کو ایک متوجہ، صابر اور مضبوط والد بناتی ہے۔"
            ),
            anchorPromise = LocalizedTriplet(
                en = "Give the next generation strength instead of hidden scars.",
                roman = "Aane wali nasal ko chhupi uljhanon ke bajaye mazbooti dein.",
                ur = "آنے والی نسل کو کمزوری نہیں بلکہ ایمان اور استقامت کی میراث دیں۔"
            ),
            backgroundImageRes = R.drawable.img_fyf_children_1796644643663
        ),
        FightingForChapter(
            number = 4,
            id = "family",
            titleEn = "YOUR FAMILY",
            titleLocalized = LocalizedTriplet(
                en = "YOUR FAMILY",
                roman = "AAPKA KHANDAN",
                ur = "آپ کا خاندان"
            ),
            headline = LocalizedTriplet(
                en = "Show up with warmth, not distance.",
                roman = "Chhupao aur doori chhorkar muhabbat ke saath hazir rahein.",
                ur = "فاصلے اور پردہ داری کے بجائے خلوص اور محبت کے ساتھ شریک رہیں۔"
            ),
            reflection = LocalizedTriplet(
                en = "Real connection thrives when nothing in private forces you to pull away from the dinner table. Living cleanly lets you speak openly, laugh freely, and be the reliable anchor your family counts on.",
                roman = "Jab tanhai mein koi sharmindagi na ho to ghar ki mehfilon mein dil khul kar lagta hai. Paak zindagi aapko khandan ka sachcha sahara banati hai.",
                ur = "جب تنہائی میں کوئی بوجھ نہ ہو تو خاندان کے ساتھ بیٹھنا خوشگوار ہوتا ہے۔ پاکیزہ زندگی آپ کو گھر کا قابلِ اعتماد سہارا بناتی ہے۔"
            ),
            anchorPromise = LocalizedTriplet(
                en = "Choose closeness and honesty at every family table.",
                roman = "Har khandani lamhe mein sachai aur qurbat ko chunein.",
                ur = "ہر خاندانی لمحے میں سچائی اور قربت کو منتخب کریں۔"
            ),
            backgroundImageRes = R.drawable.img_fyf_family_home_1796644644952
        ),
        FightingForChapter(
            number = 5,
            id = "dreams",
            titleEn = "YOUR DREAMS",
            titleLocalized = LocalizedTriplet(
                en = "YOUR DREAMS",
                roman = "AAPKE KHAWAB AUR MAQSAD",
                ur = "آپ کے خواب اور مقاصد"
            ),
            headline = LocalizedTriplet(
                en = "Reclaim the focus meant for your purpose.",
                roman = "Woh zehni tawajjo wapas lein jo aapke maqsad ke liye bani hai.",
                ur = "وہ ذہنی یکسوئی واپس حاصل کریں جو آپ کے عظیم مقاصد کے لیے بنی ہے۔"
            ),
            reflection = LocalizedTriplet(
                en = "Hours once scattered on mindless screens can become mastery of a craft, sincere worship, career growth, and meaningful goals blessed with barakah and energy.",
                roman = "Jo ghante be-maqsad screens par zaya hote the, wahi waqt aapke ilm, hunar, rozi mein barkat aur baday maqasid ko haqeeqat bana sakta hai.",
                ur = "جو قیمتی گھنٹے بے مقصد اسکرین پر ضائع ہوتے تھے، وہی وقت آپ کے علم، ہنر، رزق میں برکت اور مقاصد کی تکمیل کا ذریعہ بن سکتا ہے۔"
            ),
            anchorPromise = LocalizedTriplet(
                en = "Trade fleeting pixels for lasting achievements.",
                roman = "Chand lamhon ki behkawat ko hamesha rehne wali kamyabi se badal dein.",
                ur = "چند لمحوں کی بھٹک کو دیرپا کامیابی اور برکت سے بدل دیں۔"
            ),
            backgroundImageRes = R.drawable.img_fyf_dreams_self_1796644644238
        ),
        FightingForChapter(
            number = 6,
            id = "yourself",
            titleEn = "YOURSELF",
            titleLocalized = LocalizedTriplet(
                en = "YOURSELF",
                roman = "KHUD AAPKI APNI ZAAT",
                ur = "آپ کی اپنی ذات اور ضمیر"
            ),
            headline = LocalizedTriplet(
                en = "You deserve peace when no one is watching.",
                roman = "Aap us androoni sukoon ke haqdar hain jab koi dekh nahi raha hota.",
                ur = "آپ اس اندرونی سکون کے حقدار ہیں جب تنہائی میں کوئی نہیں دیکھ رہا ہوتا۔"
            ),
            reflection = LocalizedTriplet(
                en = "Look ahead to standing in salah with an unburdened heart, waking up rested without regret, and knowing that Allah sees your quiet struggle—and loves the servant who turns back to Him.",
                roman = "Us lamhe ko mehsoos karein jab aap halkay dil ke saath namaz mein khare hon aur subah baghair kisi pachtawe ke uthein—kyunke Allah aapki is khamosh koshish ko dekh raha hai.",
                ur = "اس لمحے کو محسوس کریں جب آپ ہلکے دل کے ساتھ نماز میں کھڑے ہوں اور پشیمانی کے بغیر بیدار ہوں—کیونکہ اللہ آپ کی اس خاموش جدوجہد کو دیکھ رہا ہے۔"
            ),
            anchorPromise = LocalizedTriplet(
                en = "Become someone whose private moments honor your Creator.",
                roman = "Woh insaan banein jiski tanhai uske Rabb ko razi kare.",
                ur = "ایسا انسان بنیں جس کی تنہائی اس کے رب کو راضی کرنے والی ہو۔"
            ),
            backgroundImageRes = R.drawable.img_fyf_dreams_self_1796644644238
        )
    )
}

object FutureLetterCopy {
    val featureTitle = LocalizedTriplet(
        en = "LETTER TO MY FUTURE FAMILY",
        roman = "MERE MUSTAQBIL KE KHANDAN KE NAAM KHAT",
        ur = "میرے مستقبل کے خاندان کے نام خط"
    )

    val featureSubtitle = LocalizedTriplet(
        en = "Private letters to your future self & family, commitments, and urge-time reminders.",
        roman = "Khud ko aur apne aane wale khandan ko private khat likhein, waday save karein, aur mushkil waqt mein parhein.",
        ur = "اپنی آنے والی ذات اور خاندان کے نام نجی خطوط، ذاتی عہد، اور آزمائش کے وقت حوصلہ۔"
    )

    val privacyNote = LocalizedTriplet(
        en = "100% Private Sanctuary · Stored securely on your device only.",
        roman = "100% Private · Yeh khat sirf aapke apne phone mein mehfooz rehte hain.",
        ur = "مکمل رازداری · آپ کے خطوط صرف آپ کے اپنے موبائل میں محفوظ رہتے ہیں۔"
    )

    val defaultCommitmentsEn = listOf(
        "I will step away from the screen for 5 minutes when an urge rises.",
        "I will guard my gaze in public and in private.",
        "I will keep my phone outside the bedroom at night.",
        "I will protect my peace so my future family feels safe with me.",
        "I will turn to wudu, istighfar, and Quran before reacting to stress."
    )

    val defaultCommitmentsRoman = listOf(
        "Jab urge aaye to 5 minute ke liye phone chhor kar bahar ya wuzu ke liye jaunga.",
        "Tanhai aur mehfil dono mein apni nazar ki hifazat karunga.",
        "Raat sote waqt phone bistar se door rakhunga.",
        "Apna sukoon aur izzat mehfooz rakhunga taake mera khandan mujh par bharosa kare.",
        "Thakan ya ghabrahat mein pehle Astagfirullah aur Quran ki taraf rujoo karunga."
    )

    val defaultCommitmentsUrdu = listOf(
        "جب نفس کا تقاضا بڑھے تو فوراً پانچ منٹ کے لیے فون چھوڑ کر وضو یا چہل قدمی کروں گا۔",
        "تنہائی اور محفل دونوں میں اپنی نگاہ کی حفاظت کروں گا۔",
        "رات سوتے وقت موبائل بستر سے دور رکھوں گا۔",
        "اپنے مستقبل کے خاندان کے لیے کردار اور سکون کی حفاظت کروں گا۔",
        "پریشانی یا تنہائی میں فوراً استغفار اور قرآنِ کریم کی طرف رجوع کروں گا۔"
    )

    fun defaultCommitments(language: AppLanguage): List<String> = when (language) {
        AppLanguage.URDU, AppLanguage.ARABIC -> defaultCommitmentsUrdu
        AppLanguage.ROMAN_URDU -> defaultCommitmentsRoman
        else -> defaultCommitmentsEn
    }

    val starterSelfPrompt = LocalizedTriplet(
        en = "Dear Future Self,\nI am fighting for peace in your heart today. Remember why we stopped trading whole nights for moments that left us tired. Stay steady, make wudu, and walk into tomorrow proud.",
        roman = "Mere Aane Wale Kal Ki Zaat,\nAaj main aapke dil ke sukoon ke liye lar raha hoon. Yaad rakhna humne chhoti khwahishon ke badle apna sakoon bechna kyun band kiya. Sabit-qadam rehna.",
        ur = "میری آنے والی ذات کے نام،\nآج میں آپ کے دل کے سکون کے لیے یہ جدوجہد کر رہا ہوں۔ یاد رکھنا ہم نے چند لمحوں کے بدلے اپنا سکون کھونا کیوں چھوڑا۔ استقامت سے ڈٹے رہنا۔"
    )

    val starterFamilyPrompt = LocalizedTriplet(
        en = "Dear Future Wife & Children,\nEven before we share a home, I am protecting my heart, habits, and character so I can be present, gentle, honest, and trustworthy for you.",
        roman = "Mere Mustaqbil Ke Khandan Ke Naam,\nHamare ek saath ghar basane se pehle hi main apna dil, aadatein aur waqt mehfooz kar raha hoon taake main aapke liye ek sachcha aur pur-sukoon sahara ban sakoon.",
        ur = "میرے مستقبل کے شریکِ حیات اور بچوں کے نام،\nہمارے ایک گھر میں جمع ہونے سے پہلے ہی میں اپنے دل، عادات اور وقت کی حفاظت کر رہا ہوں تاکہ آپ کے لیے ایک سچا، مہربان اور مضبوط سہارا بن سکوں۔"
    )
}

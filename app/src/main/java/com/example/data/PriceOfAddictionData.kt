package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class StoryAtmosphereStyle {
    NEURAL_RINGS,
    DRIFTING_SAND,
    RAIN_GLASS,
    RISE_GRID,
    MIRROR_SHARDS,
    CIRCADIAN_WAVE,
    LEDGER_SPARKS,
    SACRED_RAY,
    HORIZON_STAR,
    DUAL_PATH
}

data class AddictionChapter(
    val number: Int,
    val code: String,
    val title: String,
    val headline: String,
    val impactDescription: String,
    val urduReflection: String,
    val silentLosses: List<String>,
    val scientificInsight: String,
    val sourceCitation: String,
    @DrawableRes val backgroundImageRes: Int,
    val accentCyan: Color,
    val accentViolet: Color,
    val atmosphere: StoryAtmosphereStyle,
    val comparisonLeftTitle: String? = null,
    val comparisonLeftBody: String? = null,
    val comparisonRightTitle: String? = null,
    val comparisonRightBody: String? = null
)

object PriceOfAddictionLibrary {

    const val FEATURE_NAME = "THE PRICE OF ADDICTION"
    const val TAGLINE = "What addiction silently takes away from your life."

    const val FINAL_HEADLINE = "YOU HAVE SEEN WHAT IT CAN TAKE AWAY."
    const val FINAL_SUBHEAD = "NOW IT'S TIME TO TAKE YOUR LIFE BACK."
    const val FINAL_COMPASSION_NOTE =
        "Remember: a relapse or struggle never means you are broken or worthless. Change happens through honest awareness, structured habits, patience, and returning to Allah's mercy — one day at a time."

    val chapters: List<AddictionChapter> = listOf(
        AddictionChapter(
            number = 1,
            code = "CHAPTER 01",
            title = "YOUR MIND",
            headline = "IT DOESN'T TAKE EVERYTHING AWAY IN ONE DAY.",
            impactDescription =
                "Compulsive urges slowly crowd out quiet mental space. Concentration fractures mid-task, emotional steadiness fades, and true mental peace feels harder to hold onto.",
            urduReflection =
                "بار بار کی بے قابو عادت ذہن کی یکسوئی، جذباتی سکون اور دل کے اطمینان کو آہستہ آہستہ بکھیر دیتی ہے۔",
            silentLosses = listOf("Deep Focus", "Mental Peace", "Emotional Steadiness"),
            scientificInsight =
                "Unlike ordinary, healthy sexuality, compulsive sexual behavior disorder involves repetitive urges and difficulty regulating attention under stress — often intensifying anxiety rather than relieving it.",
            sourceCitation = "Source: World Health Organization (WHO), ICD-11 (6C72); NIH / NIDA",
            backgroundImageRes = R.drawable.img_poa_mind_focus,
            accentCyan = Color(0xFF00F0FF),
            accentViolet = Color(0xFF8B5CF6),
            atmosphere = StoryAtmosphereStyle.NEURAL_RINGS
        ),
        AddictionChapter(
            number = 2,
            code = "CHAPTER 02",
            title = "YOUR TIME",
            headline = "HOURS DISAPPEAR BEFORE YOU EVEN NOTICE.",
            impactDescription =
                "Minutes meant for rest, learning, or worship stretch into late-night spirals. Procrastination quietly steals tomorrow's energy and leaves important responsibilities unfinished.",
            urduReflection =
                "جو وقت عبادت، علم اور ذمہ داریوں کے لیے تھا، وہ تاخیر اور بے مقصد مصروفیت میں خاموشی سے کھو جاتا ہے۔",
            silentLosses = listOf("Unclaimed Mornings", "Delayed Duties", "Present Moments"),
            scientificInsight =
                "Clinicians note that compulsive habit loops rely on immediate mood-escape triggers that repeatedly displace planned priorities and long-term commitments.",
            sourceCitation = "Source: American Psychiatric Association (APA); WHO ICD-11 (6C72)",
            backgroundImageRes = R.drawable.img_poa_time_drift,
            accentCyan = Color(0xFF22D3EE),
            accentViolet = Color(0xFFA78BFA),
            atmosphere = StoryAtmosphereStyle.DRIFTING_SAND
        ),
        AddictionChapter(
            number = 3,
            code = "CHAPTER 03",
            title = "YOUR RELATIONSHIPS",
            headline = "CONNECTION FADES WHEN SECRECY GROWS.",
            impactDescription =
                "Hiding repetitive struggles often brings emotional isolation. Even around family or loved ones, guilt creates invisible distance, reduced emotional presence, and strain on trust.",
            urduReflection =
                "راز داری اور اندرونی جھجک انسان کو اپنوں سے دور کر دیتی ہے، اور رشتوں میں اعتماد و قربت کمزور پڑنے لگتی ہے۔",
            silentLosses = listOf("Emotional Presence", "Honest Trust", "Warm Belonging"),
            scientificInsight =
                "Research on compulsive sexual behavior shows secrecy and distress — rather than sexuality itself — can erode relational openness, empathy, and intimacy.",
            sourceCitation = "Source: Kraus et al., World Psychiatry (WHO Collaborative Study)",
            backgroundImageRes = R.drawable.img_poa_isolation_rain,
            accentCyan = Color(0xFF38BDF8),
            accentViolet = Color(0xFFC084FC),
            atmosphere = StoryAtmosphereStyle.RAIN_GLASS
        ),
        AddictionChapter(
            number = 4,
            code = "CHAPTER 04",
            title = "YOUR CAREER",
            headline = "EXCELLENCE NEEDS UNDIVIDED ENERGY.",
            impactDescription =
                "Late-night exhaustion and scattered attention carry straight into work and studies. Ambitious projects get postponed while average performance starts feeling normal.",
            urduReflection =
                "بکھری ہوئی توجہ اور تھکاوٹ آپ کے پیشہ ورانہ معیار، محنت اور آگے بڑھنے کے حوصلے کو مدھم کر دیتی ہے۔",
            silentLosses = listOf("Deep Craft", "Sharp Execution", "Career Momentum"),
            scientificInsight =
                "Neuroscience research links chronic cue-driven habits to heightened stress reactivity and weaker sustained executive follow-through on complex work goals.",
            sourceCitation = "Source: NIH / NIDA; American Psychological Association (APA)",
            backgroundImageRes = R.drawable.img_poa_mind_focus,
            accentCyan = Color(0xFF00F0FF),
            accentViolet = Color(0xFF6366F1),
            atmosphere = StoryAtmosphereStyle.RISE_GRID
        ),
        AddictionChapter(
            number = 5,
            code = "CHAPTER 05",
            title = "YOUR SELF-RESPECT",
            headline = "YOU WERE MADE FOR MORE THAN REPEATING THE SAME CYCLE.",
            impactDescription =
                "Breaking promises to yourself hurts deeply. Guilt and shame whisper that you will never change — yet a slip is only a moment to learn, never proof that you are worthless.",
            urduReflection =
                "اپنے ہی وعدوں کے ٹوٹنے سے دل پر بوجھ آتا ہے، مگر یاد رکھیں: لغزش کا مطلب یہ نہیں کہ آپ ناکام یا بے وقعت ہو گئے۔",
            silentLosses = listOf("Self-Trust", "Quiet Confidence", "Inner Dignity"),
            scientificInsight =
                "Behavioral studies show harsh self-shaming often triggers stronger urge cycles, whereas self-compassion paired with structured accountability builds lasting restraint.",
            sourceCitation = "Source: APA Journal of Counseling Psychology; WHO ICD-11 Clinical Guidance",
            backgroundImageRes = R.drawable.img_poa_isolation_rain,
            accentCyan = Color(0xFF67E8F9),
            accentViolet = Color(0xFF9333EA),
            atmosphere = StoryAtmosphereStyle.MIRROR_SHARDS
        ),
        AddictionChapter(
            number = 6,
            code = "CHAPTER 06",
            title = "YOUR PHYSICAL WELLBEING",
            headline = "LATE NIGHTS STEAL TOMORROW'S CLARITY.",
            impactDescription =
                "While normal sexual behavior does not physically damage the body, compulsive late-night screen habits disrupt deep sleep, encourage inactivity, and push aside healthy daily routines.",
            urduReflection =
                "دیر رات جاگنے اور اسکرین کی لت نیند کے قدرتی نظام، جسمانی چستی اور صحت مند معمولات کو متاثر کرتی ہے۔",
            silentLosses = listOf("Restorative Sleep", "Morning Vitality", "Healthy Routine"),
            scientificInsight =
                "Evidence shows ordinary sexual behavior does not cause permanent physical harm or infertility; the real physical toll of compulsion stems from lost sleep, sedentariness, and neglected self-care.",
            sourceCitation = "Source: American Academy of Sleep Medicine (AASM); WHO",
            backgroundImageRes = R.drawable.img_poa_time_drift,
            accentCyan = Color(0xFF06B6D4),
            accentViolet = Color(0xFF8B5CF6),
            atmosphere = StoryAtmosphereStyle.CIRCADIAN_WAVE
        ),
        AddictionChapter(
            number = 7,
            code = "CHAPTER 07",
            title = "YOUR FINANCIAL LIFE",
            headline = "SMALL IMPULSES BUILD QUIET REGRET.",
            impactDescription =
                "Compulsive habits frequently spill into paid subscriptions, impulsive spending, missed work hours, or mounting debt that steals away financial peace of mind.",
            urduReflection =
                "بے قابو خواہشات بعض اوقات غیر ضروری اخراجات، قرض اور معاشی بے سکونی کا سبب بن جاتی ہیں۔",
            silentLosses = listOf("Planned Savings", "Clear Priorities", "Financial Calm"),
            scientificInsight =
                "WHO diagnostic criteria for CSBD specifically highlight persisting in repetitive behavior despite real-world consequences, including financial strain and occupational disruption.",
            sourceCitation = "Source: World Health Organization (WHO), ICD-11 (6C72)",
            backgroundImageRes = R.drawable.img_poa_time_drift,
            accentCyan = Color(0xFF00F0FF),
            accentViolet = Color(0xFF7C3AED),
            atmosphere = StoryAtmosphereStyle.LEDGER_SPARKS
        ),
        AddictionChapter(
            number = 8,
            code = "CHAPTER 08",
            title = "YOUR SPIRITUAL LIFE",
            headline = "THE HEART LONGS FOR CONSISTENCY WITH ALLAH.",
            impactDescription =
                "Living in conflict with your deepest faith values weighs on the soul. Salah starts feeling rushed, dua feels hesitant — even though Allah's door of mercy never closes.",
            urduReflection =
                "ایمان اور روزمرہ عمل کا تضاد روح کو بوجھل کر دیتا ہے، حالانکہ اللہ کی رحمت کا دروازہ ہمیشہ کھلا رہتا ہے۔",
            silentLosses = listOf("Khushu in Salah", "Value Alignment", "Spiritual Light"),
            scientificInsight =
                "Clinical psychology recognizes 'moral incongruence' — distress caused when habits clash with core faith values — and affirms that aligning daily choices with values restores wellbeing.",
            sourceCitation = "Source: Grubbs et al., Archives of Sexual Behavior / APA",
            backgroundImageRes = R.drawable.img_poa_dawn_sanctuary,
            accentCyan = Color(0xFF2DD4BF),
            accentViolet = Color(0xFFA78BFA),
            atmosphere = StoryAtmosphereStyle.SACRED_RAY
        ),
        AddictionChapter(
            number = 9,
            code = "CHAPTER 09",
            title = "YOUR DREAMS",
            headline = "YOUR DREAMS DESERVE MORE THAN YOUR LEFTOVER TIME.",
            impactDescription =
                "Great goals rarely vanish all at once — they get postponed bit by bit whenever fleeting comfort comes before long-term purpose and quiet daily effort.",
            urduReflection =
                "بڑے خواب یکدم ختم نہیں ہوتے؛ وہ تب پیچھے رہ جاتے ہیں جب عارضی تسکین کو مستقل مقصد پر ترجیح ملتی رہے۔",
            silentLosses = listOf("Bold Ambitions", "Missed Chances", "Creative Drive"),
            scientificInsight =
                "Behavioral economics shows short-term reward discounting can pull attention away from deeply meaningful long-range goals unless clear environment cues are rebuilt.",
            sourceCitation = "Source: NIH / National Institute of Mental Health; APA",
            backgroundImageRes = R.drawable.img_poa_dawn_sanctuary,
            accentCyan = Color(0xFF00F0FF),
            accentViolet = Color(0xFF8B5CF6),
            atmosphere = StoryAtmosphereStyle.HORIZON_STAR
        ),
        AddictionChapter(
            number = 10,
            code = "CHAPTER 10",
            title = "YOUR FUTURE",
            headline = "YOUR FUTURE IS WORTH FIGHTING FOR.",
            impactDescription =
                "Every choice today quietly votes for the life waiting ahead. Two contrasting futures stand open before you right now.",
            urduReflection =
                "آج کا ہر فیصلہ آنے والے کل کی سمت طے کرتا ہے۔ آپ کے سامنے دو بالکل مختلف راستے موجود ہیں۔",
            silentLosses = listOf("Intentional Living", "Clean Conscience", "Lasting Purpose"),
            scientificInsight =
                "Recovery outcomes across behavioral health demonstrate that consistent environment design, trigger awareness, and purposeful routines steadily restore self-regulation over time.",
            sourceCitation = "Source: WHO ICD-11 Recovery Framework; NIDA Behavioral Principles",
            backgroundImageRes = R.drawable.img_poa_two_futures,
            accentCyan = Color(0xFF00F0FF),
            accentViolet = Color(0xFFA78BFA),
            atmosphere = StoryAtmosphereStyle.DUAL_PATH,
            comparisonLeftTitle = "IF THE CYCLE RULES",
            comparisonLeftBody = "Drifted nights · Scattered focus · Secret regret · Delayed dreams",
            comparisonRightTitle = "IF YOU REGAIN CONTROL",
            comparisonRightBody = "Steadfast Salah · Clear mind · Honest pride · Purposeful future"
        )
    )
}

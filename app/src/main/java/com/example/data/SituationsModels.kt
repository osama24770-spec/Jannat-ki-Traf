package com.example.data

enum class SituationCategoryGroup(val key: String) {
    SPIRITUAL("spiritual"),
    EMOTIONAL("emotional"),
    LIFE("life"),
    GROWTH("growth");

    fun localizedTitle(lang: AppLanguage): String = when (this) {
        SPIRITUAL -> when (lang) {
            AppLanguage.ENGLISH -> "Spiritual Struggles"
            AppLanguage.URDU -> "روحانی آزمائشیں"
            AppLanguage.ARABIC -> "الابتلاءات الروحية"
            AppLanguage.SPANISH -> "Luchas Espirituales"
            AppLanguage.HINDI -> "रूहानी संघर्ष"
            AppLanguage.ROMAN_URDU -> "Roohani Aazmaishein"
        }
        EMOTIONAL -> when (lang) {
            AppLanguage.ENGLISH -> "Emotional Struggles"
            AppLanguage.URDU -> "جذباتی کیفیات"
            AppLanguage.ARABIC -> "المشاعر والهموم"
            AppLanguage.SPANISH -> "Luchas Emocionales"
            AppLanguage.HINDI -> "भावनात्मक चुनौतियाँ"
            AppLanguage.ROMAN_URDU -> "Jazbati Kaifiyat"
        }
        LIFE -> when (lang) {
            AppLanguage.ENGLISH -> "Life Challenges"
            AppLanguage.URDU -> "زندگی کی مشکلات"
            AppLanguage.ARABIC -> "تحديات الحياة"
            AppLanguage.SPANISH -> "Desafíos de la Vida"
            AppLanguage.HINDI -> "जीवन की चुनौतियाँ"
            AppLanguage.ROMAN_URDU -> "Zindagi Ki Mushkilat"
        }
        GROWTH -> when (lang) {
            AppLanguage.ENGLISH -> "Spiritual Growth"
            AppLanguage.URDU -> "ایمانی ترقی"
            AppLanguage.ARABIC -> "النمو الإيماني"
            AppLanguage.SPANISH -> "Crecimiento Espiritual"
            AppLanguage.HINDI -> "आध्यात्मिक उन्नति"
            AppLanguage.ROMAN_URDU -> "Imani Taraqqi"
        }
    }
}

data class RelatedVerseItem(
    val ayahRef: String,
    val reference: String,
    val arabic: String,
    val meaning: String
)

data class RelatedDuaItem(
    val title: String,
    val arabic: String,
    val roman: String,
    val meaning: String,
    val sourceRef: String,
    val isQuranicDua: Boolean
)

data class SituationItem(
    val id: String,
    val group: SituationCategoryGroup,
    val titleEnglish: String,
    val titleRomanUrdu: String,
    val titleUrdu: String,
    val titleArabic: String,
    val titleSpanish: String,
    val titleHindi: String,
    val primaryAyahRef: String,
    val primaryReference: String,
    val primaryArabic: String,
    val primaryRoman: String,
    val primaryTranslationEn: String,
    val primaryTranslationUr: String,
    val understanding: String,
    val doSteps: List<String>,
    val avoidSteps: List<String>,
    val lesson: String,
    val relatedVerses: List<RelatedVerseItem>,
    val relatedDuas: List<RelatedDuaItem>,
    val dailyAction: String,
    val isEmergencySensitive: Boolean = false
) {
    fun localizedTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> titleEnglish
        AppLanguage.ROMAN_URDU -> titleRomanUrdu
        AppLanguage.URDU -> titleUrdu
        AppLanguage.ARABIC -> titleArabic
        AppLanguage.SPANISH -> titleSpanish
        AppLanguage.HINDI -> titleHindi
    }

    fun localizedPrimaryMeaning(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> primaryTranslationUr
        AppLanguage.ARABIC -> primaryArabic
        else -> primaryTranslationEn
    }
}

object SituationsLibrary {
    val allSituations: List<SituationItem> by lazy {
        spiritualAndEmotionalSituations + lifeAndGrowthSituations
    }

    fun byGroup(group: SituationCategoryGroup): List<SituationItem> =
        allSituations.filter { it.group == group }

    fun findById(id: String): SituationItem? =
        allSituations.firstOrNull { it.id == id }

    fun searchLocal(query: String): List<SituationItem> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return allSituations
        return allSituations.filter { s ->
            q in s.titleEnglish.lowercase() ||
                q in s.titleRomanUrdu.lowercase() ||
                q in s.titleUrdu ||
                q in s.titleArabic ||
                q in s.titleSpanish.lowercase() ||
                q in s.titleHindi ||
                q in s.understanding.lowercase() ||
                q in s.primaryReference.lowercase()
        }
    }

    fun pickSurpriseGuidance(excludeId: String? = null): SituationItem {
        val pool = allSituations.filter { it.id != excludeId }
        return (if (pool.isNotEmpty()) pool else allSituations).random()
    }
}

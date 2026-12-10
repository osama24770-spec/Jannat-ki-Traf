package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.random.Random

const val HUMAN_URDU_AUDIO_EDITION = "ur.khan"
const val HUMAN_ENGLISH_AUDIO_EDITION = "en.walk"

data class SurahAyahItem(
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabic: String,
    val urdu: String,
    val english: String,
    val audioUrl: String?,
    val urduAudioUrl: String? = null,
    val englishAudioUrl: String? = null
)

data class AyahAudioBundle(
    val globalNumber: Int,
    val arabicUrl: String?,
    val urduUrl: String?,
    val englishUrl: String?,
    val verseGuidance: VerseGuidance? = null
)

data class FullSurahContent(
    val meta: SurahMeta,
    val ayahs: List<SurahAyahItem>
)

data class TrackAudioItem(
    val url: String,
    val roleLabel: String
)

fun buildMultiLanguageTrackQueue(
    tracks: List<Triple<String?, String?, String?>>,
    audioMode: TilawatAudioMode
): List<TrackAudioItem> = buildList {
    when (audioMode) {
        TilawatAudioMode.ONLY_ARABIC -> {
            tracks.forEach { (ar, _, _) ->
                ar?.takeIf { it.isNotBlank() }?.let { add(TrackAudioItem(it, "Arabic Ayah")) }
            }
        }
        TilawatAudioMode.ARABIC_AND_URDU -> {
            // Sequential per-ayah order: Ayah 1 Arabic completes -> Ayah 1 Urdu Translation -> Ayah 2 Arabic -> Ayah 2 Urdu ...
            tracks.forEach { (ar, ur, _) ->
                ar?.takeIf { it.isNotBlank() }?.let { add(TrackAudioItem(it, "Arabic Ayah")) }
                ur?.takeIf { it.isNotBlank() }?.let { add(TrackAudioItem(it, "Urdu Translation")) }
            }
        }
        TilawatAudioMode.ARABIC_AND_ENGLISH -> {
            // Sequential per-ayah order: Ayah 1 Arabic completes -> Ayah 1 English Translation -> Ayah 2 Arabic -> Ayah 2 English ...
            tracks.forEach { (ar, _, en) ->
                ar?.takeIf { it.isNotBlank() }?.let { add(TrackAudioItem(it, "Arabic Ayah")) }
                en?.takeIf { it.isNotBlank() }?.let { add(TrackAudioItem(it, "English Translation")) }
            }
        }
        TilawatAudioMode.URDU_ONLY -> {
            tracks.forEach { (ar, ur, _) ->
                val chosen = ur?.takeIf { it.isNotBlank() }
                if (chosen != null) {
                    add(TrackAudioItem(chosen, "Urdu Translation"))
                } else {
                    ar?.takeIf { it.isNotBlank() }?.let { add(TrackAudioItem(it, "Arabic Ayah")) }
                }
            }
        }
        TilawatAudioMode.ENGLISH_ONLY -> {
            tracks.forEach { (ar, _, en) ->
                val chosen = en?.takeIf { it.isNotBlank() }
                if (chosen != null) {
                    add(TrackAudioItem(chosen, "English Translation"))
                } else {
                    ar?.takeIf { it.isNotBlank() }?.let { add(TrackAudioItem(it, "Arabic Ayah")) }
                }
            }
        }
    }
}

/**
 * Pure helper mapping resolved per-ayah URLs into an ordered playback queue matching [audioMode].
 */
fun buildMultiLanguagePlaylist(
    tracks: List<Triple<String?, String?, String?>>,
    audioMode: TilawatAudioMode
): List<String> = buildMultiLanguageTrackQueue(tracks, audioMode).map { it.url }

fun buildSurahAyahsTrackQueue(
    ayahs: List<SurahAyahItem>,
    audioMode: TilawatAudioMode
): List<TrackAudioItem> = buildMultiLanguageTrackQueue(
    tracks = ayahs.map { item ->
        val urUrl = item.urduAudioUrl ?: if (item.globalNumber > 0) {
            "https://cdn.islamic.network/quran/audio/64/$HUMAN_URDU_AUDIO_EDITION/${item.globalNumber}.mp3"
        } else null
        val enUrl = item.englishAudioUrl ?: if (item.globalNumber > 0) {
            "https://cdn.islamic.network/quran/audio/192/$HUMAN_ENGLISH_AUDIO_EDITION/${item.globalNumber}.mp3"
        } else null
        Triple(item.audioUrl, urUrl, enUrl)
    },
    audioMode = audioMode
)

fun buildSurahAyahsPlaylist(
    ayahs: List<SurahAyahItem>,
    audioMode: TilawatAudioMode
): List<String> = buildSurahAyahsTrackQueue(ayahs, audioMode).map { it.url }

class QuranApiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val verseCache = mutableMapOf<String, AyahAudioBundle>()

    /**
     * Fetches a coherent 3-to-4 consecutive Ayah passage from a random Surah across the Holy Quran
     * with Arabic (Uthmani), Urdu (Jalandhry), English (Sahih), and selected Qari multi-track audio.
     */
    suspend fun fetchRandomQuranVerse(qariEdition: String = QariVoice.ALAFASY.editionId): VerseGuidance? {
        val meta = QuranDirectory.all114Surahs.random()
        val fullSurah = fetchFullSurah(meta.number, qariEdition).getOrNull() ?: return null
        val ayahs = fullSurah.ayahs
        if (ayahs.size < 3) return null

        val desiredCount = if (ayahs.size >= 4 && meta.ayahCount <= 25) 4 else 3
        val startIdx = if (ayahs.size == desiredCount) 0 else Random.nextInt(0, ayahs.size - desiredCount + 1)
        val slice = ayahs.subList(startIdx, startIdx + desiredCount)

        val firstNum = slice.first().numberInSurah
        val lastNum = slice.last().numberInSurah
        val keys = slice.map { "${meta.number}:${it.numberInSurah}" }
        val urls = slice.mapNotNull { it.audioUrl }

        return VerseGuidance(
            ayahRef = "${meta.number}:$firstNum-$lastNum",
            reference = "Surah ${meta.englishName} ${meta.number}:$firstNum–$lastNum",
            arabic = slice.joinToString(" ۝ ") { it.arabic.trim() },
            urdu = slice.joinToString(" ") { it.urdu.trim() }.ifBlank { slice.joinToString(" ") { it.english.trim() } },
            romanUrdu = slice.joinToString(" ") { it.english.trim() },
            english = slice.joinToString(" ") { it.english.trim() },
            directAudioUrl = urls.firstOrNull(),
            isHadith = false,
            ayahKeys = keys,
            audioUrls = urls
        )
    }

    /**
     * Fetches a live Quranic verse + Urdu/English translations + real human Qari, human Urdu (ur.khan),
     * and human English (en.walk) MP3 audio URLs from api.alquran.cloud.
     */
    suspend fun fetchVerseAudioBundle(
        ayahRef: String,
        fallback: VerseGuidance? = null,
        qariEdition: String = QariVoice.ALAFASY.editionId
    ): AyahAudioBundle? {
        if (ayahRef.isBlank()) return null
        val cacheKey = "$ayahRef|$qariEdition"
        verseCache[cacheKey]?.let { return it }

        return withContext(Dispatchers.IO) {
            try {
                val url =
                    "https://api.alquran.cloud/v1/ayah/$ayahRef/editions/quran-uthmani,ur.jalandhry,en.sahih,$qariEdition,$HUMAN_URDU_AUDIO_EDITION,$HUMAN_ENGLISH_AUDIO_EDITION"
                val request = Request.Builder().url(url).build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@withContext null
                    val body = response.body?.string() ?: return@withContext null
                    val data = JSONObject(body).optJSONArray("data") ?: return@withContext null
                    if (data.length() < 4) return@withContext null

                    val uthmani = data.getJSONObject(0)
                    val urduObj = data.getJSONObject(1)
                    val engObj = data.getJSONObject(2)
                    val qariObj = data.getJSONObject(3)
                    val urduAudioObj = data.optJSONObject(4)
                    val engAudioObj = data.optJSONObject(5)

                    val surahName = uthmani.optJSONObject("surah")?.optString("englishName") ?: "Quran"
                    val surahNum = uthmani.optJSONObject("surah")?.optInt("number") ?: 0
                    val ayahNum = uthmani.optInt("numberInSurah", 0)
                    val globalNum = uthmani.optInt("number", 0)

                    val arabicAudioUrl = qariObj.optString("audio", "").takeIf { it.startsWith("http") }
                        ?: if (globalNum > 0) "https://cdn.islamic.network/quran/audio/128/$qariEdition/$globalNum.mp3" else null
                    val urduAudioUrl = urduAudioObj?.optString("audio", "")?.takeIf { it.startsWith("http") }
                        ?: if (globalNum > 0) "https://cdn.islamic.network/quran/audio/64/$HUMAN_URDU_AUDIO_EDITION/$globalNum.mp3" else null
                    val engAudioUrl = engAudioObj?.optString("audio", "")?.takeIf { it.startsWith("http") }
                        ?: if (globalNum > 0) "https://cdn.islamic.network/quran/audio/192/$HUMAN_ENGLISH_AUDIO_EDITION/$globalNum.mp3" else null

                    val refKey = if (surahNum > 0 && ayahNum > 0) "$surahNum:$ayahNum" else ayahRef
                    val fetched = VerseGuidance(
                        ayahRef = refKey,
                        reference = if (surahNum > 0) "Surah $surahName $surahNum:$ayahNum" else (fallback?.reference ?: ayahRef),
                        arabic = uthmani.optString("text", fallback?.arabic.orEmpty()),
                        urdu = urduObj.optString("text", fallback?.urdu.orEmpty()),
                        romanUrdu = fallback?.romanUrdu ?: urduObj.optString("text", ""),
                        english = engObj.optString("text", fallback?.english.orEmpty()),
                        directAudioUrl = arabicAudioUrl ?: fallback?.directAudioUrl,
                        isHadith = false
                    )
                    val bundle = AyahAudioBundle(
                        globalNumber = globalNum,
                        arabicUrl = arabicAudioUrl,
                        urduUrl = urduAudioUrl,
                        englishUrl = engAudioUrl,
                        verseGuidance = fetched
                    )
                    verseCache[cacheKey] = bundle
                    bundle
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    suspend fun fetchVerseWithAudio(
        ayahRef: String,
        fallback: VerseGuidance? = null,
        qariEdition: String = QariVoice.ALAFASY.editionId
    ): VerseGuidance? {
        return fetchVerseAudioBundle(ayahRef, fallback, qariEdition)?.verseGuidance ?: fallback
    }

    /**
     * Fetches any complete Surah (1..114) with Arabic, Urdu, English, and human multi-language MP3 URLs.
     */
    suspend fun fetchFullSurah(
        surahNumber: Int,
        qariEdition: String = QariVoice.ALAFASY.editionId
    ): Result<FullSurahContent> = withContext(Dispatchers.IO) {
        runCatching {
            val meta = QuranDirectory.all114Surahs.first { it.number == surahNumber }
            val url =
                "https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,ur.jalandhry,en.sahih,$qariEdition"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("Quran server status: ${response.code}")
                }
                val body = response.body?.string() ?: throw IllegalStateException("Empty Quran response")
                val data = JSONObject(body).getJSONArray("data")
                val uthmaniAyahs = data.getJSONObject(0).getJSONArray("ayahs")
                val urduAyahs = data.getJSONObject(1).getJSONArray("ayahs")
                val engAyahs = data.getJSONObject(2).getJSONArray("ayahs")
                val audioAyahs = data.getJSONObject(3).getJSONArray("ayahs")

                val list = buildList {
                    for (i in 0 until uthmaniAyahs.length()) {
                        val u = uthmaniAyahs.getJSONObject(i)
                        val ur = urduAyahs.optJSONObject(i)
                        val en = engAyahs.optJSONObject(i)
                        val au = audioAyahs.optJSONObject(i)
                        val globalNum = u.optInt("number", 0)
                        val audioUrl = au?.optString("audio", "")?.takeIf { it.startsWith("http") }
                            ?: if (globalNum > 0) "https://cdn.islamic.network/quran/audio/128/$qariEdition/$globalNum.mp3" else null
                        val urAudioUrl = if (globalNum > 0) {
                            "https://cdn.islamic.network/quran/audio/64/$HUMAN_URDU_AUDIO_EDITION/$globalNum.mp3"
                        } else null
                        val enAudioUrl = if (globalNum > 0) {
                            "https://cdn.islamic.network/quran/audio/192/$HUMAN_ENGLISH_AUDIO_EDITION/$globalNum.mp3"
                        } else null
                        add(
                            SurahAyahItem(
                                numberInSurah = u.optInt("numberInSurah", i + 1),
                                globalNumber = globalNum,
                                arabic = u.optString("text", ""),
                                urdu = ur?.optString("text", "").orEmpty(),
                                english = en?.optString("text", "").orEmpty(),
                                audioUrl = audioUrl,
                                urduAudioUrl = urAudioUrl,
                                englishAudioUrl = enAudioUrl
                            )
                        )
                    }
                }
                FullSurahContent(meta = meta, ayahs = list)
            }
        }
    }

    /**
     * Fetches a live random Hadith from Sahih al-Bukhari, Sahih Muslim, or Sunan Ibn Majah
     * with Arabic + Urdu + English via fawazahmed0/hadith-api, falling back cleanly if offline.
     */
    suspend fun fetchRandomHadith(book: HadithBook): HadithItem {
        val fallbackPool = CuratedHadiths.fallbackByBook[book].orEmpty()
        val fallback = fallbackPool.randomOrNull() ?: HadithItem(
            book = book,
            number = 1,
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ",
            urdu = "اعمال کا دارومدار نیتوں پر ہے۔",
            english = "Deeds are judged by intentions."
        )
        return withContext(Dispatchers.IO) {
            try {
                val number = Random.nextInt(1, book.approxMaxNumber)
                fun fetchSingle(edition: String): String? {
                    val req = Request.Builder()
                        .url("https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/$edition/$number.min.json")
                        .build()
                    return client.newCall(req).execute().use { res ->
                        if (!res.isSuccessful) return@use null
                        val arr = JSONObject(res.body?.string() ?: return@use null).optJSONArray("hadiths")
                        arr?.optJSONObject(0)?.optString("text")?.takeIf { it.isNotBlank() }
                    }
                }

                val urduText = fetchSingle(book.apiEditionUrd)
                val araText = fetchSingle(book.apiEditionAra)
                val engText = fetchSingle(book.apiEditionEng)

                if (urduText != null || engText != null) {
                    HadithItem(
                        book = book,
                        number = number,
                        arabic = araText ?: fallback.arabic,
                        urdu = urduText ?: engText ?: fallback.urdu,
                        english = engText ?: urduText ?: fallback.english
                    )
                } else {
                    fallback
                }
            } catch (_: Exception) {
                fallback
            }
        }
    }

    /**
     * Resolves real human Qari / Urdu / English MP3 tracks + role labels in parallel for a list of "surah:ayah" keys
     * respecting sequential per-ayah ordering for [TilawatAudioMode].
     */
    suspend fun resolveAudioTrackQueue(
        ayahKeys: List<String>,
        fallbackUrls: List<String> = emptyList(),
        qariEdition: String = QariVoice.ALAFASY.editionId,
        audioMode: TilawatAudioMode = TilawatAudioMode.ARABIC_AND_URDU
    ): List<TrackAudioItem> = coroutineScope {
        if (ayahKeys.isEmpty()) {
            val fallbackTriples = fallbackUrls.map { arabicUrl ->
                val globalId = extractGlobalAyahId(arabicUrl)
                val ur = globalId?.let { "https://cdn.islamic.network/quran/audio/64/$HUMAN_URDU_AUDIO_EDITION/$it.mp3" }
                val en = globalId?.let { "https://cdn.islamic.network/quran/audio/192/$HUMAN_ENGLISH_AUDIO_EDITION/$it.mp3" }
                Triple(arabicUrl, ur, en)
            }
            return@coroutineScope buildMultiLanguageTrackQueue(fallbackTriples, audioMode)
        }
        val deferred = ayahKeys.map { key ->
            async {
                fetchVerseAudioBundle(key, null, qariEdition)
            }
        }
        val bundles = deferred.mapNotNull { it.await() }
        val resolved = buildMultiLanguageTrackQueue(
            tracks = bundles.map { Triple(it.arabicUrl, it.urduUrl, it.englishUrl) },
            audioMode = audioMode
        )
        if (resolved.isNotEmpty()) {
            resolved
        } else {
            val fallbackTriples = fallbackUrls.map { arabicUrl ->
                val globalId = extractGlobalAyahId(arabicUrl)
                val ur = globalId?.let { "https://cdn.islamic.network/quran/audio/64/$HUMAN_URDU_AUDIO_EDITION/$it.mp3" }
                val en = globalId?.let { "https://cdn.islamic.network/quran/audio/192/$HUMAN_ENGLISH_AUDIO_EDITION/$it.mp3" }
                Triple(arabicUrl, ur, en)
            }
            buildMultiLanguageTrackQueue(fallbackTriples, audioMode).ifEmpty {
                fallbackUrls.map { TrackAudioItem(it, "Arabic Ayah") }
            }
        }
    }

    suspend fun resolveAudioPlaylist(
        ayahKeys: List<String>,
        fallbackUrls: List<String> = emptyList(),
        qariEdition: String = QariVoice.ALAFASY.editionId,
        audioMode: TilawatAudioMode = TilawatAudioMode.ARABIC_AND_URDU
    ): List<String> = resolveAudioTrackQueue(ayahKeys, fallbackUrls, qariEdition, audioMode).map { it.url }

    /**
     * Resolves Qari / Urdu / English MP3 URLs for a 3-Dua panic bundle alongside a trackIndex -> duaIndex map.
     * Plays Arabic Ayah then its translation per Ayah sequentially.
     */
    suspend fun resolvePanicDuasAudio(
        duas: List<QuranicDuaItem>,
        qariEdition: String = QariVoice.ALAFASY.editionId,
        audioMode: TilawatAudioMode = TilawatAudioMode.ARABIC_AND_URDU
    ): Pair<List<String>, List<Int>> = coroutineScope {
        val jobsByDua = duas.map { dua ->
            dua.ayahKeys.map { key ->
                async {
                    fetchVerseAudioBundle(key, null, qariEdition)
                }
            }
        }

        val urls = mutableListOf<String>()
        val trackToDua = mutableListOf<Int>()
        jobsByDua.forEachIndexed { duaIdx, jobs ->
            val bundles = jobs.mapNotNull { it.await() }
            if (bundles.isNotEmpty()) {
                val trackUrls = buildMultiLanguagePlaylist(
                    tracks = bundles.map { Triple(it.arabicUrl, it.urduUrl, it.englishUrl) },
                    audioMode = audioMode
                )
                trackUrls.forEach { u ->
                    urls.add(u)
                    trackToDua.add(duaIdx)
                }
            }
        }
        urls to trackToDua
    }

    private fun extractGlobalAyahId(url: String): Int? =
        url.substringAfterLast('/').substringBefore('.').toIntOrNull()
}

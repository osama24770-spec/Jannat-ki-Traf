package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class SpiritualGuidance(
    val title: String,
    val message: String,
    val actionStep: String,
    val verseReference: String,
    val isAiGenerated: Boolean = true
)

data class AiSituationSearchMatch(
    val matchedSituationIds: List<String>,
    val reflection: String,
    val immediateAction: String
)

interface SpiritualAiRepository {
    suspend fun getGuidanceResult(
        userName: String,
        trigger: String,
        jannatWish: Int,
        language: AppLanguage
    ): Result<SpiritualGuidance>

    suspend fun searchSituationsWithAi(
        userFeeling: String,
        candidateSummaries: List<Pair<String, String>>,
        language: AppLanguage
    ): Result<AiSituationSearchMatch>
}

private const val AI_TAG = "SpiritualAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class FirebaseAiGuidanceRepository : SpiritualAiRepository {

    private val guidanceSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short uplifting spiritual title in requested language"),
            "message" to Schema.string(description = "Warm compassionate guidance grounded in Quranic morals, without issuing religious rulings"),
            "actionStep" to Schema.string(description = "Concrete immediate positive habit step"),
            "verseReference" to Schema.string(description = "Verified Surah:Ayah reference such as Surah Az-Zumar 39:53")
        )
    )

    private val situationSearchSchema = Schema.obj(
        properties = mapOf(
            "matchedIds" to Schema.array(
                items = Schema.string(),
                description = "1 to 3 exact situation IDs chosen strictly from the candidate list"
            ),
            "reflection" to Schema.string(
                description = "Compassionate AI reflection in the user's selected language without fabricating Quran Arabic or issuing fatwas"
            ),
            "immediateAction" to Schema.string(
                description = "Gentle immediate practical step for peace and self-control"
            )
        )
    )

    private val guidanceInstruction = content {
        text(
            "You are a gentle, compassionate Islamic spiritual reflection companion for an accountability and Quranic guidance app. " +
                "Never issue fatwas or legal religious rulings; remind the user to consult a qualified scholar for religious rulings. " +
                "Never invent or fabricate Arabic Quran verses. Always cite only authentic well-known Surah:Ayah references."
        )
    }

    private val searchInstruction = content {
        text(
            "You help match a user's emotional or spiritual struggle to verified curated categories from the provided list ONLY. " +
                "Return ONLY IDs present in the candidate list. Offer a brief, compassionate reflection in the requested language without " +
                "inventing Quranic Arabic text or issuing fatwas (advise consulting a qualified scholar for specific religious rulings)."
        )
    }

    private fun buildGuidanceModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = guidanceInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = guidanceSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun buildSituationModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = searchInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = situationSearchSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryGuidanceModel by lazy {
        buildGuidanceModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackGuidanceModel by lazy {
        buildGuidanceModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val primarySituationModel by lazy {
        buildSituationModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackSituationModel by lazy {
        buildSituationModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(AI_TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    override suspend fun getGuidanceResult(
        userName: String,
        trigger: String,
        jannatWish: Int,
        language: AppLanguage
    ): Result<SpiritualGuidance> {
        val displayName = userName.ifBlank { "Dost" }
        val cleanTrigger = trigger.ifBlank { "Daily spiritual steadfastness" }
        val prompt = """
            Respond strictly in ${language.displayName} (${language.code}).
            User name: $displayName
            Current trigger/state: $cleanTrigger
            Current resolve score toward Jannat: $jannatWish%
            Provide warm spiritual encouragement, one practical next step, and one relevant authentic Surah:Ayah reference.
        """.trimIndent()

        return try {
            val rawJson = runWithFallback(primaryGuidanceModel, fallbackGuidanceModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("AI returned an empty response."))
            }
            val json = JSONObject(rawJson)
            Result.success(
                SpiritualGuidance(
                    title = json.optString("title", "Allah's Mercy & Steadfastness"),
                    message = json.optString("message", ""),
                    actionStep = json.optString("actionStep", ""),
                    verseReference = json.optString("verseReference", "Surah Az-Zumar 39:53"),
                    isAiGenerated = true
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Guidance generation timed out", e)
            Result.failure(IllegalStateException("Request timed out. Please check your connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Guidance generation failed", e)
            Result.failure(e)
        }
    }

    override suspend fun searchSituationsWithAi(
        userFeeling: String,
        candidateSummaries: List<Pair<String, String>>,
        language: AppLanguage
    ): Result<AiSituationSearchMatch> {
        val cleanQuery = userFeeling.trim()
        if (cleanQuery.isBlank()) {
            return Result.failure(IllegalArgumentException("Please describe what you are going through."))
        }
        val validIds = candidateSummaries.map { it.first }.toSet()
        val catalogText = candidateSummaries.joinToString("\n") { (id, title) -> "- $id: $title" }
        val prompt = """
            Respond strictly in ${language.displayName} (${language.code}).
            User wrote: "$cleanQuery"
            Choose the 1 to 3 best matching IDs strictly from this list:
            $catalogText
        """.trimIndent()

        return try {
            val rawJson = runWithFallback(primarySituationModel, fallbackSituationModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("AI search returned an empty response."))
            }
            val json = JSONObject(rawJson)
            val idsArray = json.optJSONArray("matchedIds")
            val matched = buildList {
                if (idsArray != null) {
                    for (i in 0 until idsArray.length()) {
                        val candidate = idsArray.optString(i).trim()
                        if (candidate in validIds && candidate !in this) add(candidate)
                    }
                }
            }
            Result.success(
                AiSituationSearchMatch(
                    matchedSituationIds = matched,
                    reflection = json.optString("reflection", ""),
                    immediateAction = json.optString("immediateAction", "")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Situation smart search timed out", e)
            Result.failure(IllegalStateException("Search timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Situation smart search failed", e)
            Result.failure(e)
        }
    }
}

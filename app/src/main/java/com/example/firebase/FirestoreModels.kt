package com.example.firebase

import android.util.Log
import androidx.annotation.Keep
import com.example.data.DailyEntry
import com.example.data.Profile
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = runCatching { FirebaseAuth.getInstance() }.getOrNull()
    val currentUser = auth?.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

fun sanitizeFirestoreDocId(raw: String): String {
    val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
    return cleaned.take(120).ifBlank { "item" }
}

@Keep
@IgnoreExtraProperties
data class FirestoreProfileDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val dateOfBirth: String = "1997-07-17",
    val birthYear: Int = 1997,
    val expectedLife: Int = 65,
    val religion: String = "Islam",
    val challengeStart: String = "",
    val lastRelapse: String? = null,
    val relapseCount: Int = 0,
    val bestStreakDays: Int = 0,
    val attemptCount: Int = 1,
    val streakStartMillis: Long = 0L,
    val sleepTime: String = "22:30",
    val remindersEnabled: Boolean = true,
    val setupComplete: Boolean = false,
    val hasSeenTour: Boolean = false,
    val language: String = "roman",
    val themeMode: String = "dark",
    val selectedQari: String = "ar.alafasy",
    val azkar: List<String> = emptyList(),
    val motivations: List<String> = emptyList(),
    val customTriggers: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): Profile = Profile(
        id = 1,
        name = name.take(80),
        email = email.take(160),
        dateOfBirth = dateOfBirth.ifBlank { "1997-07-17" },
        birthYear = birthYear.coerceIn(1900, 2100),
        expectedLife = expectedLife.coerceIn(1, 150),
        religion = religion.ifBlank { "Islam" },
        challengeStart = challengeStart,
        lastRelapse = lastRelapse?.takeIf { it.isNotBlank() },
        relapseCount = relapseCount.coerceAtLeast(0),
        bestStreakDays = bestStreakDays.coerceAtLeast(0),
        attemptCount = attemptCount.coerceAtLeast(1),
        streakStartMillis = streakStartMillis.coerceAtLeast(0L),
        sleepTime = sleepTime.ifBlank { "22:30" },
        remindersEnabled = remindersEnabled,
        setupComplete = setupComplete,
        hasSeenTour = hasSeenTour,
        language = language.takeIf { it in setOf("roman", "en", "ur", "ar", "es", "hi") } ?: "roman",
        themeMode = if (themeMode == "bright") "bright" else "dark",
        selectedQari = selectedQari.ifBlank { "ar.alafasy" },
        azkar = azkar.ifEmpty { Profile.DEFAULT_AZKAR },
        motivations = motivations.ifEmpty { Profile.DEFAULT_MOTIVATIONS },
        customTriggers = customTriggers.ifEmpty { Profile.DEFAULT_TRIGGERS }
    )
}

fun Profile.toFirestoreCreateMap(uid: String): Map<String, Any> {
    val raw = mutableMapOf<String, Any?>(
        "userId" to uid,
        "name" to name.trim().take(80),
        "email" to email.trim().take(160),
        "dateOfBirth" to dateOfBirth.trim().take(20),
        "birthYear" to birthYear.coerceIn(1900, 2100),
        "expectedLife" to expectedLife.coerceIn(1, 150),
        "religion" to religion.trim().ifBlank { "Islam" }.take(40),
        "challengeStart" to challengeStart.trim().take(20),
        "lastRelapse" to lastRelapse?.trim()?.takeIf { it.isNotEmpty() }?.take(20),
        "relapseCount" to relapseCount.coerceIn(0, 100000),
        "bestStreakDays" to bestStreakDays.coerceIn(0, 100000),
        "attemptCount" to attemptCount.coerceIn(1, 100000),
        "streakStartMillis" to streakStartMillis.coerceAtLeast(0L),
        "sleepTime" to sleepTime.trim().take(16),
        "remindersEnabled" to remindersEnabled,
        "setupComplete" to setupComplete,
        "hasSeenTour" to hasSeenTour,
        "language" to (language.takeIf { it in setOf("roman", "en", "ur", "ar", "es", "hi") } ?: "roman"),
        "themeMode" to if (themeMode == "bright") "bright" else "dark",
        "selectedQari" to selectedQari.ifBlank { "ar.alafasy" }.take(64),
        "azkar" to azkar.take(50).map { it.take(100) },
        "motivations" to motivations.take(50).map { it.take(300) },
        "customTriggers" to customTriggers.take(50).map { it.take(100) },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
    @Suppress("UNCHECKED_CAST")
    return raw.filterValues { it != null } as Map<String, Any>
}

fun Profile.toFirestoreUpdateMap(): Map<String, Any> {
    val base = toFirestoreCreateMap("placeholder").toMutableMap()
    base.remove("userId")
    base.remove("createdAt")
    return base
}

@Keep
@IgnoreExtraProperties
data class FirestoreDailyEntryDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val date: String = "",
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
    val checkInSlots: List<String> = emptyList(),
    val challengeCompleted: Boolean = false,
    val nightDone: String? = null,
    val listeningSeconds: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): DailyEntry = DailyEntry(
        date = date.ifBlank { id },
        challengeDay = challengeDay.coerceAtLeast(1),
        goodDeed = goodDeed,
        jannatWish = jannatWish.coerceIn(0, 100),
        avoidDozakh = avoidDozakh.coerceIn(0, 100),
        dozakh = dozakh,
        satisfied = satisfied,
        rememberedAllah = rememberedAllah,
        rememberAllahOption = rememberAllahOption,
        trigger = trigger,
        motivation = motivation,
        selectedZikr = selectedZikr,
        tasbihTarget = tasbihTarget.coerceAtLeast(1),
        completedAzkar = completedAzkar,
        tasbihCount = tasbihCount.coerceAtLeast(0),
        astagfirullahCount = astagfirullahCount.coerceAtLeast(0),
        checkInSlots = checkInSlots,
        challengeCompleted = challengeCompleted,
        nightDone = nightDone?.takeIf { it == "yes" || it == "no" },
        listeningSeconds = listeningSeconds.coerceAtLeast(0)
    )
}

fun DailyEntry.toFirestoreCreateMap(uid: String): Map<String, Any> {
    val cleanNightDone = nightDone?.takeIf { it == "yes" || it == "no" }
    val raw = mutableMapOf<String, Any?>(
        "userId" to uid,
        "date" to date.trim().take(20),
        "challengeDay" to challengeDay.coerceIn(1, 100000),
        "goodDeed" to goodDeed.take(500),
        "jannatWish" to jannatWish.coerceIn(0, 100),
        "avoidDozakh" to avoidDozakh.coerceIn(0, 100),
        "dozakh" to dozakh.take(60),
        "satisfied" to satisfied.take(300),
        "rememberedAllah" to rememberedAllah.take(300),
        "rememberAllahOption" to rememberAllahOption.take(40),
        "trigger" to trigger.take(300),
        "motivation" to motivation.take(500),
        "selectedZikr" to selectedZikr.take(80),
        "tasbihTarget" to tasbihTarget.coerceIn(1, 100000),
        "completedAzkar" to completedAzkar.take(50).map { it.take(100) },
        "tasbihCount" to tasbihCount.coerceIn(0, 1000000),
        "astagfirullahCount" to astagfirullahCount.coerceIn(0, 1000000),
        "checkInSlots" to checkInSlots.take(16).map { it.take(32) },
        "challengeCompleted" to challengeCompleted,
        "nightDone" to cleanNightDone,
        "listeningSeconds" to listeningSeconds.coerceIn(0, 1000000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
    @Suppress("UNCHECKED_CAST")
    return raw.filterValues { it != null } as Map<String, Any>
}

fun DailyEntry.toFirestoreUpdateMap(): Map<String, Any> {
    val base = toFirestoreCreateMap("placeholder").toMutableMap()
    base.remove("userId")
    base.remove("date")
    base.remove("createdAt")
    return base
}

@Keep
@IgnoreExtraProperties
data class FirestoreSavedVerseDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val ayahRef: String = "",
    val reference: String = "",
    val arabic: String = "",
    val translation: String = "",
    val situationId: String? = null,
    val bookmarked: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreExploredSituationDto(
    @DocumentId val id: String = "",
    val userId: String = "",
    val situationKey: String = "",
    val categoryGroup: String = "",
    val exploreCount: Int = 1,
    val emergencyUsed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

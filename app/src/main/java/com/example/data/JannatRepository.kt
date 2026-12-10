package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class JannatRepository(private val dao: JannatDao) {

    fun observeProfile(): Flow<Profile?> =
        dao.observeProfile().map { it?.toDomain() }

    fun observeEntries(): Flow<List<DailyEntry>> =
        dao.observeRecentEntries().map { list -> list.map { it.toDomain() } }

    fun observeSavedVerses(): Flow<List<SavedVerseRecord>> =
        dao.observeSavedVerses().map { list -> list.map { it.toDomain() } }

    fun observeExploredSituations(): Flow<List<ExploredSituationRecord>> =
        dao.observeExploredSituations().map { list -> list.map { it.toDomain() } }

    fun observePrivateLetters(): Flow<List<PrivateLetterRecord>> =
        dao.observePrivateLetters().map { list -> list.map { it.toDomain() } }

    suspend fun savePrivateLetter(letter: PrivateLetterRecord) {
        val cleaned = letter.copy(
            title = letter.title.trim(),
            content = letter.content.trim(),
            commitments = letter.commitments.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
            updatedAtMillis = System.currentTimeMillis()
        )
        dao.upsertPrivateLetter(cleaned.toEntity())
    }

    suspend fun deletePrivateLetter(letterId: String) {
        dao.deletePrivateLetter(letterId)
    }

    fun observeAddictionTrackers(): Flow<List<UserAddictionTracker>> =
        dao.observeAddictionTrackers().map { list -> list.map { it.toDomain() } }

    suspend fun saveAddictionTracker(tracker: UserAddictionTracker) {
        dao.upsertAddictionTracker(tracker.toEntity())
    }

    suspend fun saveAddictionTrackers(trackers: List<UserAddictionTracker>) {
        trackers.forEach { dao.upsertAddictionTracker(it.toEntity()) }
    }

    suspend fun deleteAddictionTracker(id: String) {
        dao.deleteAddictionTracker(id)
    }

    fun observePrivateJournal(): Flow<List<PrivateJournalEntry>> =
        dao.observePrivateJournal().map { list -> list.map { it.toDomain() } }

    suspend fun savePrivateJournalEntry(entry: PrivateJournalEntry) {
        val cleaned = entry.copy(
            title = entry.title.trim(),
            reflection = entry.reflection.trim(),
            gratitude = entry.gratitude.trim()
        )
        dao.upsertPrivateJournalEntry(cleaned.toEntity())
    }

    suspend fun deletePrivateJournalEntry(entryId: String) {
        dao.deletePrivateJournalEntry(entryId)
    }

    suspend fun wipeAllPersonalRecoveryData(): Profile {
        dao.clearEntries()
        dao.clearAddictionTrackers()
        dao.clearPrivateJournal()
        dao.clearPrivateLetters()
        dao.clearSavedVerses()
        dao.clearExploredSituations()
        val reset = Profile(setupComplete = false)
        dao.upsertProfile(reset.toEntity())
        return reset
    }

    suspend fun ensureDefaultProfile(): Profile {
        val existing = dao.getProfileOnce()
        if (existing != null) return existing.toDomain()
        val initial = Profile()
        dao.upsertProfile(initial.toEntity())
        return initial
    }

    suspend fun saveProfile(profile: Profile) {
        val cleaned = profile.copy(
            name = profile.name.trim(),
            email = profile.email.trim(),
            religion = profile.religion.trim().ifBlank { "Islam" },
            azkar = profile.azkar.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
            motivations = profile.motivations.map { it.trim() }.filter { it.isNotEmpty() }.distinct(),
            customTriggers = profile.customTriggers.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        )
        dao.upsertProfile(cleaned.toEntity())
    }

    suspend fun saveEntry(entry: DailyEntry) {
        dao.upsertEntry(entry.toEntity())
    }

    suspend fun saveEntries(entries: List<DailyEntry>) {
        entries.forEach { dao.upsertEntry(it.toEntity()) }
    }

    suspend fun toggleSavedVerse(record: SavedVerseRecord): Boolean {
        val existing = dao.getSavedVerseOnce(record.verseId)
        return if (existing != null) {
            dao.deleteSavedVerse(record.verseId)
            false
        } else {
            dao.upsertSavedVerse(record.toEntity())
            true
        }
    }

    suspend fun upsertSavedVerses(items: List<SavedVerseRecord>) {
        items.forEach { dao.upsertSavedVerse(it.toEntity()) }
    }

    suspend fun recordExploredSituation(
        situationId: String,
        categoryGroup: String,
        emergencyUsed: Boolean = false
    ): ExploredSituationRecord {
        val existing = dao.getExploredSituationOnce(situationId)
        val updated = ExploredSituationRecord(
            situationId = situationId,
            categoryGroup = categoryGroup,
            exploreCount = (existing?.exploreCount ?: 0) + 1,
            emergencyUsed = (existing?.emergencyUsed == true) || emergencyUsed,
            lastExploredMillis = System.currentTimeMillis()
        )
        dao.upsertExploredSituation(updated.toEntity())
        return updated
    }

    suspend fun upsertExploredSituations(items: List<ExploredSituationRecord>) {
        items.forEach { dao.upsertExploredSituation(it.toEntity()) }
    }

    suspend fun resetHistory() {
        dao.clearEntries()
    }

    suspend fun exportCsvSnapshot(): String {
        val profile = (dao.getProfileOnce()?.toDomain()) ?: Profile()
        val entries = dao.getAllEntriesOnce().map { it.toDomain() }
        return buildExcelCsv(profile, entries)
    }

    suspend fun exportBackupJson(): String {
        val profile = (dao.getProfileOnce()?.toDomain()) ?: Profile()
        val entries = dao.getAllEntriesOnce().map { it.toDomain() }
        val root = JSONObject()
        root.put("profile", JSONObject().apply {
            put("name", profile.name)
            put("email", profile.email)
            put("dateOfBirth", profile.dateOfBirth)
            put("birthYear", profile.birthYear)
            put("expectedLife", profile.expectedLife)
            put("religion", profile.religion)
            put("challengeStart", profile.challengeStart)
            put("lastRelapse", profile.lastRelapse ?: JSONObject.NULL)
            put("relapseCount", profile.relapseCount)
            put("bestStreakDays", profile.bestStreakDays)
            put("attemptCount", profile.attemptCount)
            put("streakStartMillis", profile.streakStartMillis)
            put("sleepTime", profile.sleepTime)
            put("remindersEnabled", profile.remindersEnabled)
            put("setupComplete", profile.setupComplete)
            put("hasSeenTour", profile.hasSeenTour)
            put("language", profile.language)
            put("themeMode", profile.themeMode)
            put("selectedQari", profile.selectedQari)
            put("tilawatAudioMode", profile.tilawatAudioMode)
            put("spiritualFocus", profile.spiritualFocus)
            put("reducedMotion", profile.reducedMotion)
            put("azkar", JSONArray(profile.azkar))
            put("motivations", JSONArray(profile.motivations))
            put("customTriggers", JSONArray(profile.customTriggers))
        })
        val entriesArr = JSONArray()
        entries.forEach { e ->
            entriesArr.put(JSONObject().apply {
                put("date", e.date)
                put("challengeDay", e.challengeDay)
                put("goodDeed", e.goodDeed)
                put("jannatWish", e.jannatWish)
                put("avoidDozakh", e.avoidDozakh)
                put("dozakh", e.dozakh)
                put("satisfied", e.satisfied)
                put("rememberedAllah", e.rememberedAllah)
                put("rememberAllahOption", e.rememberAllahOption)
                put("trigger", e.trigger)
                put("motivation", e.motivation)
                put("selectedZikr", e.selectedZikr)
                put("tasbihTarget", e.tasbihTarget)
                put("completedAzkar", JSONArray(e.completedAzkar))
                put("tasbihCount", e.tasbihCount)
                put("astagfirullahCount", e.astagfirullahCount)
                put("checkInSlots", JSONArray(e.checkInSlots))
                put("prayersCompleted", JSONArray(e.prayersCompleted))
                put("goodDeedsCompleted", JSONArray(e.goodDeedsCompleted))
                put("istighfarCount", e.istighfarCount)
                put("dhikrSessionCount", e.dhikrSessionCount)
                put("challengeCompleted", e.challengeCompleted)
                put("nightDone", e.nightDone ?: JSONObject.NULL)
                put("listeningSeconds", e.listeningSeconds)
            })
        }
        root.put("entries", entriesArr)
        val trackersArr = JSONArray()
        dao.getAllAddictionTrackersOnce().forEach { t ->
            trackersArr.put(JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("categoryGroup", t.categoryGroup)
                put("struggleLevel", t.struggleLevel)
                put("goalDays", t.goalDays)
                put("goalNote", t.goalNote)
                put("streakStartMillis", t.streakStartMillis)
                put("bestStreakDays", t.bestStreakDays)
                put("cleanCheckInDates", JSONArray(t.cleanCheckInDates))
                put("relapseCount", t.relapseCount)
                put("isCustom", t.isCustom)
                put("createdAtMillis", t.createdAtMillis)
            })
        }
        root.put("addictionTrackers", trackersArr)
        val journalArr = JSONArray()
        dao.getAllPrivateJournalOnce().forEach { j ->
            journalArr.put(JSONObject().apply {
                put("entryId", j.entryId)
                put("date", j.date)
                put("mood", j.mood)
                put("urgeIntensity", j.urgeIntensity)
                put("title", j.title)
                put("reflection", j.reflection)
                put("gratitude", j.gratitude)
                put("linkedAddictionId", j.linkedAddictionId ?: JSONObject.NULL)
                put("createdAtMillis", j.createdAtMillis)
            })
        }
        root.put("privateJournal", journalArr)
        val lettersArr = JSONArray()
        dao.getAllPrivateLettersOnce().forEach { letter ->
            lettersArr.put(JSONObject().apply {
                put("letterId", letter.letterId)
                put("recipientType", letter.recipientType)
                put("title", letter.title)
                put("content", letter.content)
                put("commitments", JSONArray(letter.commitments))
                put("updatedAtMillis", letter.updatedAtMillis)
                put("createdAtMillis", letter.createdAtMillis)
            })
        }
        root.put("privateLetters", lettersArr)
        return root.toString(2)
    }

    suspend fun importBackupJson(rawJson: String): Result<Int> = runCatching {
        val root = JSONObject(rawJson.trim())
        val pObj = root.getJSONObject("profile")
        val azkarArr = pObj.optJSONArray("azkar")
        val motArr = pObj.optJSONArray("motivations")
        val trigArr = pObj.optJSONArray("customTriggers")

        fun jsonArrayToList(arr: JSONArray?, fallback: List<String>): List<String> {
            if (arr == null) return fallback
            return buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }.ifEmpty { fallback }
        }

        val profile = Profile(
            id = 1,
            name = pObj.optString("name", ""),
            email = pObj.optString("email", ""),
            dateOfBirth = pObj.optString("dateOfBirth", "1997-07-17"),
            birthYear = pObj.optInt("birthYear", 1997),
            expectedLife = pObj.optInt("expectedLife", 65),
            religion = pObj.optString("religion", "Islam"),
            challengeStart = pObj.optString("challengeStart", todayStr()),
            lastRelapse = if (pObj.isNull("lastRelapse")) null else pObj.optString("lastRelapse"),
            relapseCount = pObj.optInt("relapseCount", 0),
            bestStreakDays = pObj.optInt("bestStreakDays", 0),
            attemptCount = pObj.optInt("attemptCount", 1),
            streakStartMillis = pObj.optLong("streakStartMillis", System.currentTimeMillis()),
            sleepTime = pObj.optString("sleepTime", "22:30"),
            remindersEnabled = pObj.optBoolean("remindersEnabled", true),
            setupComplete = pObj.optBoolean("setupComplete", true),
            hasSeenTour = pObj.optBoolean("hasSeenTour", true),
            language = pObj.optString("language", AppLanguage.ROMAN_URDU.code),
            themeMode = pObj.optString("themeMode", "dark"),
            selectedQari = pObj.optString("selectedQari", QariVoice.ALAFASY.editionId),
            tilawatAudioMode = pObj.optString("tilawatAudioMode", TilawatAudioMode.ARABIC_AND_URDU.code),
            spiritualFocus = pObj.optString("spiritualFocus", SpiritualFocus.PATIENCE_HOPE.key),
            reducedMotion = pObj.optBoolean("reducedMotion", false),
            azkar = jsonArrayToList(azkarArr, Profile.DEFAULT_AZKAR),
            motivations = jsonArrayToList(motArr, Profile.DEFAULT_MOTIVATIONS),
            customTriggers = jsonArrayToList(trigArr, Profile.DEFAULT_TRIGGERS)
        )
        saveProfile(profile)

        val entriesArr = root.optJSONArray("entries") ?: JSONArray()
        for (i in 0 until entriesArr.length()) {
            val eObj = entriesArr.getJSONObject(i)
            val entryDate = eObj.getString("date")
            val entry = DailyEntry(
                date = entryDate,
                challengeDay = eObj.optInt("challengeDay", computeLifeStats(profile, entryDate).day),
                goodDeed = eObj.optString("goodDeed", ""),
                jannatWish = eObj.optInt("jannatWish", 80),
                avoidDozakh = eObj.optInt("avoidDozakh", 80),
                dozakh = eObj.optString("dozakh", "Definitely No"),
                satisfied = eObj.optString("satisfied", ""),
                rememberedAllah = eObj.optString("rememberedAllah", ""),
                rememberAllahOption = eObj.optString("rememberAllahOption", ""),
                trigger = eObj.optString("trigger", ""),
                motivation = eObj.optString("motivation", ""),
                selectedZikr = eObj.optString("selectedZikr", "Astagfirullah"),
                tasbihTarget = eObj.optInt("tasbihTarget", 100),
                completedAzkar = jsonArrayToList(eObj.optJSONArray("completedAzkar"), emptyList()),
                tasbihCount = eObj.optInt("tasbihCount", 0),
                astagfirullahCount = eObj.optInt("astagfirullahCount", 0),
                checkInSlots = jsonArrayToList(eObj.optJSONArray("checkInSlots"), emptyList()),
                prayersCompleted = jsonArrayToList(eObj.optJSONArray("prayersCompleted"), emptyList()),
                goodDeedsCompleted = jsonArrayToList(eObj.optJSONArray("goodDeedsCompleted"), emptyList()),
                istighfarCount = eObj.optInt("istighfarCount", 0),
                dhikrSessionCount = eObj.optInt("dhikrSessionCount", 0),
                challengeCompleted = eObj.optBoolean("challengeCompleted", false),
                nightDone = if (eObj.isNull("nightDone")) null else eObj.optString("nightDone"),
                listeningSeconds = eObj.optInt("listeningSeconds", 0)
            )
            dao.upsertEntry(entry.toEntity())
        }
        val trackersArr = root.optJSONArray("addictionTrackers") ?: JSONArray()
        for (i in 0 until trackersArr.length()) {
            val tObj = trackersArr.getJSONObject(i)
            val tracker = UserAddictionTracker(
                id = tObj.optString("id", "tracker_$i"),
                title = tObj.optString("title", ""),
                categoryGroup = tObj.optString("categoryGroup", AddictionCategoryGroup.OTHER_HABITS.key),
                struggleLevel = tObj.optString("struggleLevel", StruggleLevel.MODERATE.key),
                goalDays = tObj.optInt("goalDays", 30),
                goalNote = tObj.optString("goalNote", ""),
                streakStartMillis = tObj.optLong("streakStartMillis", System.currentTimeMillis()),
                bestStreakDays = tObj.optInt("bestStreakDays", 0),
                cleanCheckInDates = jsonArrayToList(tObj.optJSONArray("cleanCheckInDates"), emptyList()),
                relapseCount = tObj.optInt("relapseCount", 0),
                isCustom = tObj.optBoolean("isCustom", false),
                createdAtMillis = tObj.optLong("createdAtMillis", System.currentTimeMillis())
            )
            dao.upsertAddictionTracker(tracker.toEntity())
        }
        val journalArr = root.optJSONArray("privateJournal") ?: JSONArray()
        for (i in 0 until journalArr.length()) {
            val jObj = journalArr.getJSONObject(i)
            val journal = PrivateJournalEntry(
                entryId = jObj.optString("entryId", "journal_$i"),
                date = jObj.optString("date", todayStr()),
                mood = jObj.optString("mood", "Steady"),
                urgeIntensity = jObj.optInt("urgeIntensity", 3),
                title = jObj.optString("title", ""),
                reflection = jObj.optString("reflection", ""),
                gratitude = jObj.optString("gratitude", ""),
                linkedAddictionId = if (jObj.isNull("linkedAddictionId")) null else jObj.optString("linkedAddictionId"),
                createdAtMillis = jObj.optLong("createdAtMillis", System.currentTimeMillis())
            )
            dao.upsertPrivateJournalEntry(journal.toEntity())
        }
        val lettersArr = root.optJSONArray("privateLetters") ?: JSONArray()
        for (i in 0 until lettersArr.length()) {
            val lObj = lettersArr.getJSONObject(i)
            val letter = PrivateLetterRecord(
                letterId = lObj.optString("letterId", "letter_$i"),
                recipientType = lObj.optString("recipientType", LetterRecipientType.FUTURE_SELF.key),
                title = lObj.optString("title", ""),
                content = lObj.optString("content", ""),
                commitments = jsonArrayToList(lObj.optJSONArray("commitments"), emptyList()),
                updatedAtMillis = lObj.optLong("updatedAtMillis", System.currentTimeMillis()),
                createdAtMillis = lObj.optLong("createdAtMillis", System.currentTimeMillis())
            )
            dao.upsertPrivateLetter(letter.toEntity())
        }
        entriesArr.length()
    }
}

private fun ProfileEntity.toDomain() = Profile(
    id = id,
    name = name,
    email = email,
    dateOfBirth = dateOfBirth,
    birthYear = birthYear,
    expectedLife = expectedLife,
    religion = religion,
    challengeStart = challengeStart,
    lastRelapse = lastRelapse,
    relapseCount = relapseCount,
    bestStreakDays = bestStreakDays,
    attemptCount = attemptCount,
    streakStartMillis = streakStartMillis,
    sleepTime = sleepTime,
    remindersEnabled = remindersEnabled,
    setupComplete = setupComplete,
    hasSeenTour = hasSeenTour,
    language = language,
    themeMode = themeMode,
    selectedQari = selectedQari,
    tilawatAudioMode = tilawatAudioMode,
    spiritualFocus = spiritualFocus,
    reducedMotion = reducedMotion,
    appLockEnabled = appLockEnabled,
    biometricUnlockEnabled = biometricUnlockEnabled,
    appLockPinHash = appLockPinHash,
    azkar = azkar,
    motivations = motivations,
    customTriggers = customTriggers
)

private fun Profile.toEntity() = ProfileEntity(
    id = id,
    name = name,
    email = email,
    dateOfBirth = dateOfBirth,
    birthYear = birthYear,
    expectedLife = expectedLife,
    religion = religion,
    challengeStart = challengeStart,
    lastRelapse = lastRelapse,
    relapseCount = relapseCount,
    bestStreakDays = bestStreakDays,
    attemptCount = attemptCount,
    streakStartMillis = streakStartMillis,
    sleepTime = sleepTime,
    remindersEnabled = remindersEnabled,
    setupComplete = setupComplete,
    hasSeenTour = hasSeenTour,
    language = language,
    themeMode = themeMode,
    selectedQari = selectedQari,
    tilawatAudioMode = tilawatAudioMode,
    spiritualFocus = spiritualFocus,
    reducedMotion = reducedMotion,
    appLockEnabled = appLockEnabled,
    biometricUnlockEnabled = biometricUnlockEnabled,
    appLockPinHash = appLockPinHash,
    azkar = azkar,
    motivations = motivations,
    customTriggers = customTriggers
)

private fun DailyEntryEntity.toDomain() = DailyEntry(
    date = date,
    challengeDay = challengeDay,
    goodDeed = goodDeed,
    jannatWish = jannatWish,
    avoidDozakh = avoidDozakh,
    dozakh = dozakh,
    satisfied = satisfied,
    rememberedAllah = rememberedAllah,
    rememberAllahOption = rememberAllahOption,
    trigger = trigger,
    motivation = motivation,
    selectedZikr = selectedZikr,
    tasbihTarget = tasbihTarget,
    completedAzkar = completedAzkar,
    tasbihCount = tasbihCount,
    astagfirullahCount = astagfirullahCount,
    checkInSlots = checkInSlots,
    prayersCompleted = prayersCompleted,
    goodDeedsCompleted = goodDeedsCompleted,
    istighfarCount = istighfarCount,
    dhikrSessionCount = dhikrSessionCount,
    challengeCompleted = challengeCompleted,
    nightDone = nightDone,
    listeningSeconds = listeningSeconds
)

private fun DailyEntry.toEntity() = DailyEntryEntity(
    date = date,
    challengeDay = challengeDay,
    goodDeed = goodDeed,
    jannatWish = jannatWish,
    avoidDozakh = avoidDozakh,
    dozakh = dozakh,
    satisfied = satisfied,
    rememberedAllah = rememberedAllah,
    rememberAllahOption = rememberAllahOption,
    trigger = trigger,
    motivation = motivation,
    selectedZikr = selectedZikr,
    tasbihTarget = tasbihTarget,
    completedAzkar = completedAzkar,
    tasbihCount = tasbihCount,
    astagfirullahCount = astagfirullahCount,
    checkInSlots = checkInSlots,
    prayersCompleted = prayersCompleted,
    goodDeedsCompleted = goodDeedsCompleted,
    istighfarCount = istighfarCount,
    dhikrSessionCount = dhikrSessionCount,
    challengeCompleted = challengeCompleted,
    nightDone = nightDone,
    listeningSeconds = listeningSeconds
)

private fun SavedVerseEntity.toDomain() = SavedVerseRecord(
    verseId = verseId,
    ayahRef = ayahRef,
    reference = reference,
    arabic = arabic,
    translation = translation,
    situationId = situationId,
    savedAtMillis = savedAtMillis
)

private fun SavedVerseRecord.toEntity() = SavedVerseEntity(
    verseId = verseId,
    ayahRef = ayahRef,
    reference = reference,
    arabic = arabic,
    translation = translation,
    situationId = situationId,
    savedAtMillis = savedAtMillis
)

private fun ExploredSituationEntity.toDomain() = ExploredSituationRecord(
    situationId = situationId,
    categoryGroup = categoryGroup,
    exploreCount = exploreCount,
    emergencyUsed = emergencyUsed,
    lastExploredMillis = lastExploredMillis
)

private fun ExploredSituationRecord.toEntity() = ExploredSituationEntity(
    situationId = situationId,
    categoryGroup = categoryGroup,
    exploreCount = exploreCount,
    emergencyUsed = emergencyUsed,
    lastExploredMillis = lastExploredMillis
)

private fun PrivateLetterEntity.toDomain() = PrivateLetterRecord(
    letterId = letterId,
    recipientType = recipientType,
    title = title,
    content = content,
    commitments = commitments,
    updatedAtMillis = updatedAtMillis,
    createdAtMillis = createdAtMillis
)

private fun PrivateLetterRecord.toEntity() = PrivateLetterEntity(
    letterId = letterId,
    recipientType = recipientType,
    title = title,
    content = content,
    commitments = commitments,
    updatedAtMillis = updatedAtMillis,
    createdAtMillis = createdAtMillis
)

private fun AddictionTrackerEntity.toDomain() = UserAddictionTracker(
    id = id,
    title = title,
    categoryGroup = categoryGroup,
    struggleLevel = struggleLevel,
    goalDays = goalDays,
    goalNote = goalNote,
    streakStartMillis = streakStartMillis,
    bestStreakDays = bestStreakDays,
    cleanCheckInDates = cleanCheckInDates,
    relapseCount = relapseCount,
    isCustom = isCustom,
    createdAtMillis = createdAtMillis
)

private fun UserAddictionTracker.toEntity() = AddictionTrackerEntity(
    id = id,
    title = title,
    categoryGroup = categoryGroup,
    struggleLevel = struggleLevel,
    goalDays = goalDays,
    goalNote = goalNote,
    streakStartMillis = streakStartMillis,
    bestStreakDays = bestStreakDays,
    cleanCheckInDates = cleanCheckInDates,
    relapseCount = relapseCount,
    isCustom = isCustom,
    createdAtMillis = createdAtMillis
)

private fun PrivateJournalEntity.toDomain() = PrivateJournalEntry(
    entryId = entryId,
    date = date,
    mood = mood,
    urgeIntensity = urgeIntensity,
    title = title,
    reflection = reflection,
    gratitude = gratitude,
    linkedAddictionId = linkedAddictionId,
    createdAtMillis = createdAtMillis
)

private fun PrivateJournalEntry.toEntity() = PrivateJournalEntity(
    entryId = entryId,
    date = date,
    mood = mood,
    urgeIntensity = urgeIntensity,
    title = title,
    reflection = reflection,
    gratitude = gratitude,
    linkedAddictionId = linkedAddictionId,
    createdAtMillis = createdAtMillis
)

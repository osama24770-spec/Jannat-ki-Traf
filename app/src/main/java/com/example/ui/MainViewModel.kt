package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.QuranAudioPlayer
import com.example.data.AddictionCatalog
import com.example.data.AddictionCatalogItem
import com.example.data.AppLanguage
import com.example.data.CompleteQuranPassage
import com.example.data.CompleteQuranPassages
import com.example.data.CuratedHadiths
import com.example.data.DailyEntry
import com.example.data.ExploredSituationRecord
import com.example.data.FirebaseAiGuidanceRepository
import com.example.data.FullSurahContent
import com.example.data.HadithBook
import com.example.data.HadithItem
import com.example.data.JannatDatabase
import com.example.data.JannatRepository
import com.example.data.MasnoonQuranDuas
import com.example.data.MilestoneCelebrations
import com.example.data.PinSecurityHelper
import com.example.data.PrivateJournalEntry
import com.example.data.PrivateLetterRecord
import com.example.data.Profile
import com.example.data.QariVoice
import com.example.data.QuranApiService
import com.example.data.QuranicDuaItem
import com.example.data.SavedVerseRecord
import com.example.data.SituationCategoryGroup
import com.example.data.SituationsLibrary
import com.example.data.SpiritualAiRepository
import com.example.data.SpiritualGuidance
import com.example.data.SpiritualVerses
import com.example.data.StruggleLevel
import com.example.data.SurahAyahItem
import com.example.data.SurahTilawat
import com.example.data.TilawatAudioMode
import com.example.data.UserAddictionTracker
import com.example.data.VerseGuidance
import com.example.data.buildSurahAyahsTrackQueue
import com.example.data.computeLifeStats
import com.example.data.relapseFreeDays
import com.example.data.todayStr
import com.example.firebase.FirestoreSyncRepository
import com.example.firebase.GoogleAuthHelper
import com.example.notifications.ReminderScheduler
import com.example.ui.screens.AiSituationSearchUiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.random.Random

enum class AppTab(val routeKey: String, val label: String) {
    HOME("home", "Home"),
    QURAN("quran", "Quran"),
    SITUATIONS("situations", "Situations"),
    CHECKIN("checkin", "Aaj"),
    NIGHT("night", "Raat"),
    HISTORY("history", "Record"),
    SETTINGS("settings", "Settings")
}

data class MilestoneBannerData(
    val milestoneTitle: String,
    val trackerTitle: String,
    val days: Int
)

private data class PersistentState(
    val profile: Profile?,
    val entries: List<DailyEntry>,
    val today: String,
    val activeTab: AppTab,
    val sessionUnlocked: Boolean
)

private data class SituationsPersistenceState(
    val savedVerses: List<SavedVerseRecord>,
    val exploredSituations: List<ExploredSituationRecord>,
    val searchState: AiSituationSearchUiState,
    val privateLetters: List<PrivateLetterRecord>,
    val addictionTrackers: List<UserAddictionTracker> = emptyList(),
    val journalEntries: List<PrivateJournalEntry> = emptyList()
)

private data class CoachAuthState(
    val feedback: String?,
    val aiGuidance: SpiritualGuidance?,
    val aiGuidanceError: String?,
    val isAiLoading: Boolean,
    val signedInEmail: String?,
    val isAuthLoading: Boolean
)

private data class LibraryUiState(
    val showWelcomePopup: Boolean = true,
    val showPanicDua: Boolean = false,
    val showDaily100Popup: Boolean = false,
    val showPriceOfAddiction: Boolean = false,
    val showComebackStories: Boolean = false,
    val showFightingFor: Boolean = false,
    val showFutureLetters: Boolean = false,
    val showAddictionHub: Boolean = false,
    val showSpiritualHub: Boolean = false,
    val showPrivateJournal: Boolean = false,
    val showRuqyahHealing: Boolean = false,
    val activeMilestoneCelebration: MilestoneBannerData? = null,
    val welcomePassage: CompleteQuranPassage = CompleteQuranPassages.items.first(),
    val dailyVerse: VerseGuidance = SpiritualVerses.dailyMotivations.first(),
    val panicDuasBundle: List<QuranicDuaItem> = MasnoonQuranDuas.items.take(3),
    val panicDuaTrackMap: List<Int> = emptyList(),
    val panicSessionId: Long = 0L,
    val selectedHadithBook: HadithBook = HadithBook.BUKHARI,
    val currentHadith: HadithItem = CuratedHadiths.fallbackByBook[HadithBook.BUKHARI]!!.first(),
    val isHadithLoading: Boolean = false,
    val selectedSurahNumber: Int = 1,
    val surahContent: FullSurahContent? = null,
    val isSurahLoading: Boolean = false
)

data class MainUiState(
    val isLoaded: Boolean = false,
    val profile: Profile = Profile(),
    val entries: List<DailyEntry> = emptyList(),
    val today: String = todayStr(),
    val activeTab: AppTab = AppTab.HOME,
    val isAppLocked: Boolean = false,
    val feedbackMessage: String? = null,
    val aiGuidance: SpiritualGuidance? = null,
    val aiGuidanceError: String? = null,
    val isAiLoading: Boolean = false,
    val signedInEmail: String? = null,
    val isAuthLoading: Boolean = false,
    val savedVerses: List<SavedVerseRecord> = emptyList(),
    val exploredSituations: List<ExploredSituationRecord> = emptyList(),
    val privateLetters: List<PrivateLetterRecord> = emptyList(),
    val addictionTrackers: List<UserAddictionTracker> = emptyList(),
    val journalEntries: List<PrivateJournalEntry> = emptyList(),
    val aiSituationSearchState: AiSituationSearchUiState = AiSituationSearchUiState.Idle,
    val showStartupMercyDialog: Boolean = true,
    val showPanicDuaDialog: Boolean = false,
    val showDaily100Congratulation: Boolean = false,
    val showPriceOfAddiction: Boolean = false,
    val showComebackStories: Boolean = false,
    val showFightingFor: Boolean = false,
    val showFutureLetters: Boolean = false,
    val showAddictionHub: Boolean = false,
    val showSpiritualHub: Boolean = false,
    val showPrivateJournal: Boolean = false,
    val showRuqyahHealing: Boolean = false,
    val activeMilestoneCelebration: MilestoneBannerData? = null,
    val welcomePassage: CompleteQuranPassage = CompleteQuranPassages.items.first(),
    val dailyVerse: VerseGuidance = SpiritualVerses.dailyMotivations.first(),
    val panicDuasBundle: List<QuranicDuaItem> = MasnoonQuranDuas.items.take(3),
    val panicDuaTrackMap: List<Int> = emptyList(),
    val panicSessionId: Long = 0L,
    val selectedHadithBook: HadithBook = HadithBook.BUKHARI,
    val currentHadith: HadithItem = CuratedHadiths.fallbackByBook[HadithBook.BUKHARI]!!.first(),
    val isHadithLoading: Boolean = false,
    val selectedSurahNumber: Int = 1,
    val surahContent: FullSurahContent? = null,
    val isSurahLoading: Boolean = false,
    val audioState: AudioPlaybackState = AudioPlaybackState()
) {
    val todayEntry: DailyEntry?
        get() = entries.firstOrNull { it.date == today }
}

class MainViewModel(
    private val repository: JannatRepository,
    private val aiRepository: SpiritualAiRepository,
    private val quranApiService: QuranApiService,
    private val audioPlayer: QuranAudioPlayer,
    private val firestoreSync: FirestoreSyncRepository?,
    private val appContext: Context
) : ViewModel() {

    private val _today = MutableStateFlow(todayStr())
    private val _activeTab = MutableStateFlow(AppTab.HOME)
    private val _sessionUnlocked = MutableStateFlow(false)
    private val _feedback = MutableStateFlow<String?>(null)
    private val _aiGuidance = MutableStateFlow<SpiritualGuidance?>(null)
    private val _aiGuidanceError = MutableStateFlow<String?>(null)
    private val _isAiLoading = MutableStateFlow(false)
    private val _signedInEmail = MutableStateFlow<String?>(null)
    private val _isAuthLoading = MutableStateFlow(false)
    private val _aiSituationSearchState = MutableStateFlow<AiSituationSearchUiState>(AiSituationSearchUiState.Idle)
    private val _libraryState = MutableStateFlow(
        LibraryUiState(
            welcomePassage = CompleteQuranPassages.items.random(),
            dailyVerse = SpiritualVerses.dailyMotivations.random(),
            panicDuasBundle = MasnoonQuranDuas.pickRandomThree()
        )
    )

    private var remoteSyncJob: Job? = null
    private var audioResolveJob: Job? = null
    private var activeSurahLoadJob: Job? = null
    private var audioRequestSeq: Long = 0L
    private var pendingAudioTag: String? = null
    private var latestAudioModeOverride: TilawatAudioMode? = null
    private var latestQariOverride: String? = null
    private var hasAutoPlayedOnLaunch: Boolean = false

    private fun effectiveAudioMode(profile: Profile): TilawatAudioMode =
        latestAudioModeOverride ?: profile.audioMode

    private fun effectiveQari(profile: Profile): String =
        latestQariOverride ?: profile.selectedQari

    private fun cancelPendingAudioAndStop() {
        audioRequestSeq += 1L
        audioResolveJob?.cancel()
        audioResolveJob = null
        pendingAudioTag = null
        audioPlayer.stop()
    }

    private fun isTagActiveOrPending(tag: String): Boolean {
        val current = audioPlayer.state.value
        return pendingAudioTag == tag ||
            ((current.isPlaying || current.isBuffering) && current.activeTag == tag)
    }

    private val persistentFlow = combine(
        repository.observeProfile(),
        repository.observeEntries(),
        _today,
        _activeTab,
        _sessionUnlocked
    ) { profile, entries, today, tab, unlocked ->
        PersistentState(profile, entries, today, tab, unlocked)
    }

    private val situationsFlow = combine(
        repository.observeSavedVerses(),
        repository.observeExploredSituations(),
        _aiSituationSearchState,
        repository.observePrivateLetters()
    ) { saved, explored, searchState, letters ->
        SituationsPersistenceState(saved, explored, searchState, letters)
    }.combine(repository.observeAddictionTrackers()) { sit, trackers ->
        sit.copy(addictionTrackers = trackers)
    }.combine(repository.observePrivateJournal()) { sit, journal ->
        sit.copy(journalEntries = journal)
    }

    private val coachFlow = combine(
        _feedback,
        _aiGuidance,
        _aiGuidanceError,
        _isAiLoading
    ) { feedback, guidance, guidanceErr, aiLoading ->
        CoachAuthState(
            feedback = feedback,
            aiGuidance = guidance,
            aiGuidanceError = guidanceErr,
            isAiLoading = aiLoading,
            signedInEmail = null,
            isAuthLoading = false
        )
    }.combine(_signedInEmail) { coach, email ->
        coach.copy(signedInEmail = email)
    }.combine(_isAuthLoading) { coach, loading ->
        coach.copy(isAuthLoading = loading)
    }

    val uiState: StateFlow<MainUiState> = combine(
        persistentFlow,
        situationsFlow,
        coachFlow,
        _libraryState,
        audioPlayer.state
    ) { persistent, sit, coach, lib, audio ->
        val resolvedProfile = persistent.profile ?: Profile()
        MainUiState(
            isLoaded = persistent.profile != null,
            profile = resolvedProfile,
            entries = persistent.entries,
            today = persistent.today,
            activeTab = persistent.activeTab,
            isAppLocked = persistent.profile != null &&
                resolvedProfile.setupComplete &&
                resolvedProfile.appLockEnabled &&
                !persistent.sessionUnlocked,
            feedbackMessage = coach.feedback,
            aiGuidance = coach.aiGuidance,
            aiGuidanceError = coach.aiGuidanceError,
            isAiLoading = coach.isAiLoading,
            signedInEmail = coach.signedInEmail,
            isAuthLoading = coach.isAuthLoading,
            savedVerses = sit.savedVerses,
            exploredSituations = sit.exploredSituations,
            privateLetters = sit.privateLetters,
            addictionTrackers = sit.addictionTrackers,
            journalEntries = sit.journalEntries,
            aiSituationSearchState = sit.searchState,
            showStartupMercyDialog = lib.showWelcomePopup,
            showPanicDuaDialog = lib.showPanicDua,
            showDaily100Congratulation = lib.showDaily100Popup,
            showPriceOfAddiction = lib.showPriceOfAddiction,
            showComebackStories = lib.showComebackStories,
            showFightingFor = lib.showFightingFor,
            showFutureLetters = lib.showFutureLetters,
            showAddictionHub = lib.showAddictionHub,
            showSpiritualHub = lib.showSpiritualHub,
            showPrivateJournal = lib.showPrivateJournal,
            showRuqyahHealing = lib.showRuqyahHealing,
            activeMilestoneCelebration = lib.activeMilestoneCelebration,
            welcomePassage = lib.welcomePassage,
            dailyVerse = lib.dailyVerse,
            panicDuasBundle = lib.panicDuasBundle,
            panicDuaTrackMap = lib.panicDuaTrackMap,
            panicSessionId = lib.panicSessionId,
            selectedHadithBook = lib.selectedHadithBook,
            currentHadith = lib.currentHadith,
            isHadithLoading = lib.isHadithLoading,
            selectedSurahNumber = lib.selectedSurahNumber,
            surahContent = lib.surahContent,
            isSurahLoading = lib.isSurahLoading,
            audioState = audio
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            val profile = repository.ensureDefaultProfile()
            ReminderScheduler.scheduleOrCancel(appContext, profile)
            openSurah(1, effectiveQari(profile))
            if (_libraryState.value.showWelcomePopup) {
                if (profile.setupComplete) {
                    autoPlayOpeningTilawatIfReady(profile)
                }
                refreshRandomWelcomeAndDaily(effectiveQari(profile), updateWelcome = false)
            } else {
                refreshRandomWelcomeAndDaily(effectiveQari(profile), updateWelcome = false)
                if (profile.setupComplete) {
                    autoPlayOpeningTilawatIfReady(profile)
                }
            }

            val existingUser = runCatching { Firebase.auth.currentUser }.getOrNull()
            if (existingUser != null) {
                onGoogleSignedIn(existingUser)
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                val latest = todayStr()
                if (_today.value != latest) {
                    _today.value = latest
                    refreshRandomWelcomeAndDaily(effectiveQari(uiState.value.profile), updateWelcome = false)
                }
            }
        }
    }

    private fun autoPlayOpeningTilawatIfReady(profile: Profile) {
        if (hasAutoPlayedOnLaunch || !profile.setupComplete) return
        val currentAudio = audioPlayer.state.value
        if (currentAudio.isPlaying || currentAudio.isBuffering || pendingAudioTag != null) return
        hasAutoPlayedOnLaunch = true
        val lib = _libraryState.value
        val keys = if (lib.showWelcomePopup) lib.welcomePassage.ayahKeys else lib.dailyVerse.ayahKeys
        val fallback = if (lib.showWelcomePopup) emptyList() else lib.dailyVerse.audioUrls
        val tag = if (lib.showWelcomePopup) "startup_mercy" else "daily_verse"
        val qari = effectiveQari(profile)
        val mode = effectiveAudioMode(profile)

        audioRequestSeq += 1L
        val seq = audioRequestSeq
        pendingAudioTag = tag
        audioResolveJob?.cancel()
        audioResolveJob = viewModelScope.launch {
            val queue = quranApiService.resolveAudioTrackQueue(
                ayahKeys = keys,
                fallbackUrls = fallback,
                qariEdition = qari,
                audioMode = mode
            )
            if (seq != audioRequestSeq) return@launch
            pendingAudioTag = null
            if (queue.isNotEmpty()) {
                audioPlayer.playUrls(
                    urls = queue.map { it.url },
                    tag = tag,
                    loop = false,
                    labels = queue.map { it.roleLabel }
                )
            }
        }
    }

    // ---- Google Sign-In & Cross-Device Cloud Sync ----

    fun connectGoogleAccount(activityContext: Context, credentialManager: CredentialManager?) {
        if (credentialManager == null) {
            _feedback.value = "Google Sign-In service is unavailable on this device."
            return
        }
        _isAuthLoading.value = true
        GoogleAuthHelper.launchInteractiveGoogleSignIn(
            context = activityContext,
            credentialManager = credentialManager,
            scope = viewModelScope,
            onAuthSuccess = { user ->
                onGoogleSignedIn(user)
            },
            onAuthCancelled = {
                _isAuthLoading.value = false
            },
            onAuthError = { msg ->
                _isAuthLoading.value = false
                _feedback.value = msg
            }
        )
    }

    fun onGoogleSignedIn(user: FirebaseUser) {
        val emailLabel = user.email ?: user.displayName ?: "Google Account"
        _signedInEmail.value = emailLabel
        _isAuthLoading.value = false

        val syncRepo = firestoreSync ?: return
        val uid = user.uid

        remoteSyncJob?.cancel()
        remoteSyncJob = viewModelScope.launch {
            val localProfile = repository.ensureDefaultProfile()
            if (localProfile.email.isBlank() && !user.email.isNullOrBlank()) {
                repository.saveProfile(localProfile.copy(email = user.email!!))
            }

            // Reconcile local & cloud once on login so switching phones restores records without wiping newer local progress
            syncRepo.fetchRemoteSnapshotOnce().onSuccess { remote ->
                val remoteProfile = remote.profile
                if (remoteProfile != null && remoteProfile.setupComplete && !localProfile.setupComplete) {
                    repository.saveProfile(
                        remoteProfile.copy(
                            tilawatAudioMode = localProfile.tilawatAudioMode,
                            spiritualFocus = localProfile.spiritualFocus,
                            reducedMotion = localProfile.reducedMotion,
                            appLockEnabled = localProfile.appLockEnabled,
                            biometricUnlockEnabled = localProfile.biometricUnlockEnabled,
                            appLockPinHash = localProfile.appLockPinHash
                        )
                    )
                } else if (remoteProfile == null || !remoteProfile.setupComplete) {
                    syncRepo.syncProfile(repository.ensureDefaultProfile())
                }
                if (remote.entries.isNotEmpty()) {
                    val existingByDate = repository.observeEntries().first().associateBy { it.date }
                    val mergedEntries = remote.entries.map { re ->
                        val le = existingByDate[re.date]
                        if (le != null) {
                            re.copy(
                                prayersCompleted = le.prayersCompleted,
                                goodDeedsCompleted = le.goodDeedsCompleted,
                                istighfarCount = maxOf(re.istighfarCount, le.istighfarCount),
                                dhikrSessionCount = maxOf(re.dhikrSessionCount, le.dhikrSessionCount)
                            )
                        } else re
                    }
                    repository.saveEntries(mergedEntries)
                }
                if (remote.savedVerses.isNotEmpty()) {
                    repository.upsertSavedVerses(remote.savedVerses)
                }
                if (remote.exploredSituations.isNotEmpty()) {
                    repository.upsertExploredSituations(remote.exploredSituations)
                }
                // Upload any local-only records that remote didn't have
                val remoteEntryDates = remote.entries.map { it.date }.toSet()
                repository.observeEntries().first().filter { it.date !in remoteEntryDates }.forEach { entry ->
                    syncRepo.syncDailyEntry(entry)
                }
                val remoteVerseIds = remote.savedVerses.map { it.verseId }.toSet()
                repository.observeSavedVerses().first().filter { it.verseId !in remoteVerseIds }.forEach { verse ->
                    syncRepo.syncSavedVerse(verse, bookmarked = true)
                }
            }

            // Live Firestore snapshot listeners strictly gated behind authenticated UID
            launch {
                syncRepo.observeRemoteProfile(uid)
                    .catch { /* logged inside repository */ }
                    .collect { remoteProfile ->
                        if (remoteProfile != null && remoteProfile.setupComplete) {
                            val currentLocal = repository.ensureDefaultProfile()
                            val merged = remoteProfile.copy(
                                tilawatAudioMode = currentLocal.tilawatAudioMode,
                                spiritualFocus = currentLocal.spiritualFocus,
                                reducedMotion = currentLocal.reducedMotion,
                                appLockEnabled = currentLocal.appLockEnabled,
                                biometricUnlockEnabled = currentLocal.biometricUnlockEnabled,
                                appLockPinHash = currentLocal.appLockPinHash
                            )
                            if (merged != currentLocal) {
                                repository.saveProfile(merged)
                            }
                        }
                    }
            }
            launch {
                syncRepo.observeRemoteEntries(uid)
                    .catch { }
                    .collect { remoteEntries ->
                        if (remoteEntries.isNotEmpty()) {
                            val existingByDate = repository.observeEntries().first().associateBy { it.date }
                            val mergedEntries = remoteEntries.map { re ->
                                val le = existingByDate[re.date]
                                if (le != null) {
                                    re.copy(
                                        prayersCompleted = le.prayersCompleted,
                                        goodDeedsCompleted = le.goodDeedsCompleted,
                                        istighfarCount = maxOf(re.istighfarCount, le.istighfarCount),
                                        dhikrSessionCount = maxOf(re.dhikrSessionCount, le.dhikrSessionCount)
                                    )
                                } else re
                            }
                            repository.saveEntries(mergedEntries)
                        }
                    }
            }
            launch {
                syncRepo.observeRemoteSavedVerses(uid)
                    .catch { }
                    .collect { remoteVerses ->
                        if (remoteVerses.isNotEmpty()) {
                            repository.upsertSavedVerses(remoteVerses)
                        }
                    }
            }
            launch {
                syncRepo.observeRemoteExploredSituations(uid)
                    .catch { }
                    .collect { remoteSituations ->
                        if (remoteSituations.isNotEmpty()) {
                            repository.upsertExploredSituations(remoteSituations)
                        }
                    }
            }
        }
    }

    fun syncCloudNow() {
        val syncRepo = firestoreSync ?: return
        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()
        if (uid == null) {
            _feedback.value = "Pehle Google Account connect karein."
            return
        }
        viewModelScope.launch {
            val profile = repository.ensureDefaultProfile()
            val res = syncRepo.syncProfile(profile)
            repository.observeEntries().first().forEach { syncRepo.syncDailyEntry(it) }
            repository.observeSavedVerses().first().forEach { syncRepo.syncSavedVerse(it, bookmarked = true) }
            repository.observeExploredSituations().first().forEach { syncRepo.syncExploredSituation(it) }
            _feedback.value = if (res.isSuccess) {
                "Tamam records cloud mein sync ho gaye!"
            } else {
                "Cloud sync fail: ${res.exceptionOrNull()?.localizedMessage ?: "Network error"}"
            }
        }
    }

    fun signOutGoogle(credentialManager: CredentialManager?) {
        if (credentialManager == null) {
            remoteSyncJob?.cancel()
            remoteSyncJob = null
            runCatching { Firebase.auth.signOut() }
            _signedInEmail.value = null
            return
        }
        _isAuthLoading.value = true
        GoogleAuthHelper.signOut(
            credentialManager = credentialManager,
            scope = viewModelScope,
            onBeforeAuthSignOut = {
                remoteSyncJob?.cancel()
                remoteSyncJob = null
            },
            onSignOutComplete = {
                _signedInEmail.value = null
                _isAuthLoading.value = false
                _feedback.value = "Account disconnected — local device storage active."
            }
        )
    }

    private fun mirrorProfileToCloud(profile: Profile) {
        val syncRepo = firestoreSync ?: return
        if (syncRepo.currentUserIdOrNull() != null) {
            viewModelScope.launch { syncRepo.syncProfile(profile) }
        }
    }

    private fun mirrorEntryToCloud(entry: DailyEntry) {
        val syncRepo = firestoreSync ?: return
        if (syncRepo.currentUserIdOrNull() != null) {
            viewModelScope.launch { syncRepo.syncDailyEntry(entry) }
        }
    }

    // ---- Welcome, Daily Verses, Quran & Hadith ----

    fun refreshRandomWelcomeAndDaily(
        qariEdition: String = effectiveQari(uiState.value.profile),
        updateWelcome: Boolean = false
    ) {
        viewModelScope.launch {
            val pickedPassage = if (updateWelcome) {
                CompleteQuranPassages.items[Random.nextInt(CompleteQuranPassages.items.size)]
            } else {
                null
            }
            val dFallback = SpiritualVerses.dailyMotivations[Random.nextInt(SpiritualVerses.dailyMotivations.size)]
            val randomDaily = quranApiService.fetchRandomQuranVerse(qariEdition) ?: dFallback
            val currentLib = _libraryState.value
            val canUpdateWelcome = pickedPassage != null && !isTagActiveOrPending("startup_mercy")
            val canUpdateDaily = !isTagActiveOrPending("daily_verse")
            _libraryState.value = currentLib.copy(
                welcomePassage = if (canUpdateWelcome) pickedPassage!! else currentLib.welcomePassage,
                dailyVerse = if (canUpdateDaily) randomDaily else currentLib.dailyVerse
            )
        }
    }

    fun fetchAnotherWelcomeVerse() {
        val currentId = _libraryState.value.welcomePassage.id
        val pool = CompleteQuranPassages.items.filter { it.id != currentId }
        val next = (if (pool.isNotEmpty()) pool else CompleteQuranPassages.items).random()
        if (isTagActiveOrPending("startup_mercy")) {
            cancelPendingAudioAndStop()
        }
        _libraryState.value = _libraryState.value.copy(welcomePassage = next)
    }

    fun playWelcomePassageAudio() {
        if (isTagActiveOrPending("startup_mercy")) {
            cancelPendingAudioAndStop()
            return
        }
        startWelcomePassageAudio(uiState.value.profile)
    }

    private fun startWelcomePassageAudio(profile: Profile) {
        val passage = _libraryState.value.welcomePassage
        val qari = effectiveQari(profile)
        val mode = effectiveAudioMode(profile)
        cancelPendingAudioAndStop()
        val seq = audioRequestSeq
        pendingAudioTag = "startup_mercy"
        audioResolveJob = viewModelScope.launch {
            val queue = quranApiService.resolveAudioTrackQueue(
                ayahKeys = passage.ayahKeys,
                fallbackUrls = emptyList(),
                qariEdition = qari,
                audioMode = mode
            )
            if (seq != audioRequestSeq) return@launch
            pendingAudioTag = null
            if (queue.isNotEmpty()) {
                audioPlayer.playUrls(
                    urls = queue.map { it.url },
                    tag = "startup_mercy",
                    loop = false,
                    labels = queue.map { it.roleLabel }
                )
            } else {
                _feedback.value = "Qari tilawat chalane ke liye internet connection zaroori hai."
            }
        }
    }

    fun nextDailyVerse() {
        val qari = effectiveQari(uiState.value.profile)
        if (isTagActiveOrPending("daily_verse")) {
            cancelPendingAudioAndStop()
        }
        viewModelScope.launch {
            val liveRandom = quranApiService.fetchRandomQuranVerse(qari)
                ?: SpiritualVerses.dailyMotivations.random()
            if (!isTagActiveOrPending("daily_verse")) {
                _libraryState.value = _libraryState.value.copy(dailyVerse = liveRandom)
            }
        }
    }

    fun dismissStartupMercyDialog() {
        _libraryState.value = _libraryState.value.copy(showWelcomePopup = false)
        if (isTagActiveOrPending("startup_mercy")) {
            cancelPendingAudioAndStop()
        }
    }

    fun markTourCompleted() {
        val current = uiState.value.profile
        if (current.hasSeenTour) return
        viewModelScope.launch {
            val updated = current.copy(hasSeenTour = true)
            repository.saveProfile(updated)
            mirrorProfileToCloud(updated)
        }
    }

    fun openPanicDuaDialog() {
        val pickedThree = MasnoonQuranDuas.pickRandomThree()
        val nextSession = _libraryState.value.panicSessionId + 1L
        _libraryState.value = _libraryState.value.copy(
            showPanicDua = true,
            panicDuasBundle = pickedThree,
            panicDuaTrackMap = emptyList(),
            panicSessionId = nextSession
        )
        startPanicThreeDuasRecitation(pickedThree)
    }

    fun openPanicFromExternal() {
        if (isTagActiveOrPending("startup_mercy")) {
            cancelPendingAudioAndStop()
        }
        val pickedThree = MasnoonQuranDuas.pickRandomThree()
        val nextSession = _libraryState.value.panicSessionId + 1L
        _libraryState.value = _libraryState.value.copy(
            showWelcomePopup = false,
            showPanicDua = true,
            panicDuasBundle = pickedThree,
            panicDuaTrackMap = emptyList(),
            panicSessionId = nextSession
        )
        startPanicThreeDuasRecitation(pickedThree)
    }

    fun replayPanicThreeRandomDuas(pickNewSet: Boolean = false) {
        val bundle = if (pickNewSet) MasnoonQuranDuas.pickRandomThree() else _libraryState.value.panicDuasBundle
        val nextSession = _libraryState.value.panicSessionId + 1L
        _libraryState.value = _libraryState.value.copy(
            panicDuasBundle = bundle,
            panicDuaTrackMap = emptyList(),
            panicSessionId = nextSession
        )
        startPanicThreeDuasRecitation(bundle)
    }

    private fun startPanicThreeDuasRecitation(bundle: List<QuranicDuaItem>) {
        val profile = uiState.value.profile
        val qari = effectiveQari(profile)
        val mode = effectiveAudioMode(profile)
        cancelPendingAudioAndStop()
        val seq = audioRequestSeq
        pendingAudioTag = "panic_auto_3_duas"
        audioResolveJob = viewModelScope.launch {
            val (urls, trackMap) = quranApiService.resolvePanicDuasAudio(
                duas = bundle,
                qariEdition = qari,
                audioMode = mode
            )
            if (seq != audioRequestSeq) return@launch
            pendingAudioTag = null
            _libraryState.value = _libraryState.value.copy(panicDuaTrackMap = trackMap)
            if (urls.isNotEmpty() && _libraryState.value.showPanicDua) {
                audioPlayer.playUrls(urls, tag = "panic_auto_3_duas", loop = false)
            } else if (_libraryState.value.showPanicDua) {
                _feedback.value = "Offline mode: Neeche 3 Masnoon Duas parhein — Qari audio ke liye internet check karein."
            }
        }
    }

    fun playSingleQuranicDua(dua: QuranicDuaItem) {
        val tag = "panic_single_${dua.id}"
        if (isTagActiveOrPending(tag)) {
            cancelPendingAudioAndStop()
            return
        }
        val profile = uiState.value.profile
        val qari = effectiveQari(profile)
        val mode = effectiveAudioMode(profile)
        cancelPendingAudioAndStop()
        val seq = audioRequestSeq
        pendingAudioTag = tag
        audioResolveJob = viewModelScope.launch {
            val queue = quranApiService.resolveAudioTrackQueue(
                ayahKeys = dua.ayahKeys,
                fallbackUrls = emptyList(),
                qariEdition = qari,
                audioMode = mode
            )
            if (seq != audioRequestSeq) return@launch
            pendingAudioTag = null
            if (queue.isNotEmpty()) {
                audioPlayer.playUrls(
                    urls = queue.map { it.url },
                    tag = tag,
                    loop = false,
                    labels = queue.map { it.roleLabel }
                )
            } else {
                _feedback.value = "Qari audio chalane ke liye internet connection zaroori hai."
            }
        }
    }

    fun dismissPanicDuaDialog() {
        _libraryState.value = _libraryState.value.copy(showPanicDua = false)
        val active = pendingAudioTag ?: audioPlayer.state.value.activeTag
        if (active.startsWith("panic_")) {
            cancelPendingAudioAndStop()
        }
    }

    fun dismissDaily100Popup() {
        _libraryState.value = _libraryState.value.copy(showDaily100Popup = false)
    }

    fun openPriceOfAddiction() {
        _libraryState.value = _libraryState.value.copy(showPriceOfAddiction = true)
    }

    fun dismissPriceOfAddiction() {
        _libraryState.value = _libraryState.value.copy(showPriceOfAddiction = false)
    }

    fun openComebackStories() {
        _libraryState.value = _libraryState.value.copy(showComebackStories = true)
    }

    fun dismissComebackStories() {
        _libraryState.value = _libraryState.value.copy(showComebackStories = false)
    }

    fun openFightingFor() {
        _libraryState.value = _libraryState.value.copy(showFightingFor = true)
    }

    fun dismissFightingFor() {
        _libraryState.value = _libraryState.value.copy(showFightingFor = false)
    }

    fun openFutureLetters() {
        _libraryState.value = _libraryState.value.copy(showFutureLetters = true)
    }

    fun dismissFutureLetters() {
        _libraryState.value = _libraryState.value.copy(showFutureLetters = false)
    }

    fun openAddictionHub() {
        _libraryState.value = _libraryState.value.copy(showAddictionHub = true)
    }

    fun dismissAddictionHub() {
        _libraryState.value = _libraryState.value.copy(showAddictionHub = false)
    }

    fun openSpiritualHub() {
        _libraryState.value = _libraryState.value.copy(showSpiritualHub = true)
    }

    fun dismissSpiritualHub() {
        _libraryState.value = _libraryState.value.copy(showSpiritualHub = false)
    }

    fun openPrivateJournal() {
        _libraryState.value = _libraryState.value.copy(showPrivateJournal = true)
    }

    fun dismissPrivateJournal() {
        _libraryState.value = _libraryState.value.copy(showPrivateJournal = false)
    }

    fun openRuqyahHealing() {
        _libraryState.value = _libraryState.value.copy(showRuqyahHealing = true)
    }

    fun dismissRuqyahHealing() {
        _libraryState.value = _libraryState.value.copy(showRuqyahHealing = false)
    }

    fun dismissMilestoneCelebration() {
        _libraryState.value = _libraryState.value.copy(activeMilestoneCelebration = null)
    }

    fun savePrivateLetter(letter: PrivateLetterRecord, feedbackMsg: String? = "Private letter saved securely!") {
        viewModelScope.launch {
            repository.savePrivateLetter(letter)
            if (!feedbackMsg.isNullOrBlank()) {
                _feedback.value = feedbackMsg
            }
        }
    }

    fun deletePrivateLetter(letterId: String) {
        viewModelScope.launch {
            repository.deletePrivateLetter(letterId)
            _feedback.value = "Letter removed."
        }
    }

    // ---- Onboarding, Multi-Addiction Trackers, Spiritual Growth, Journal & Privacy ----

    fun completeOnboardingWithTrackers(profile: Profile, trackers: List<UserAddictionTracker>) {
        viewModelScope.launch {
            val saved = profile.copy(setupComplete = true)
            repository.saveProfile(saved)
            if (trackers.isNotEmpty()) {
                repository.saveAddictionTrackers(trackers)
            }
            mirrorProfileToCloud(saved)
            ReminderScheduler.scheduleOrCancel(appContext, saved, todayNightDone = false)
            _libraryState.value = _libraryState.value.copy(showWelcomePopup = false)
            _feedback.value = "Personalized recovery dashboard ready!"
        }
    }

    fun toggleCatalogAddiction(
        item: AddictionCatalogItem,
        level: StruggleLevel,
        goalDays: Int
    ) {
        val current = uiState.value.addictionTrackers
        val existing = current.firstOrNull { it.id == item.id }
        viewModelScope.launch {
            if (existing != null) {
                repository.deleteAddictionTracker(item.id)
                _feedback.value = "${existing.title} removed from active list."
            } else {
                val created = AddictionCatalog.createTrackerFromCatalog(
                    item = item,
                    language = uiState.value.profile.appLanguage,
                    struggleLevel = level,
                    goalDays = goalDays
                )
                repository.saveAddictionTracker(created)
                _feedback.value = "${created.title} added to recovery dashboard."
            }
        }
    }

    fun addCustomAddiction(name: String, level: StruggleLevel, goalDays: Int) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            val tracker = AddictionCatalog.createCustomTracker(cleaned, level, goalDays)
            repository.saveAddictionTracker(tracker)
            _feedback.value = "${tracker.title} added."
        }
    }

    fun checkInAddictionCleanToday(trackerId: String) {
        val tracker = uiState.value.addictionTrackers.firstOrNull { it.id == trackerId } ?: return
        val todayDate = _today.value
        if (todayDate in tracker.cleanCheckInDates) return
        val updatedDates = (tracker.cleanCheckInDates + todayDate).distinct()
        val tempUpdated = tracker.copy(cleanCheckInDates = updatedDates)
        val cleanDays = tempUpdated.currentCleanDays()
        val finalTracker = tempUpdated.copy(
            bestStreakDays = max(tracker.bestStreakDays, cleanDays)
        )
        viewModelScope.launch {
            repository.saveAddictionTracker(finalTracker)
            if (MilestoneCelebrations.isMilestoneDay(cleanDays)) {
                _libraryState.value = _libraryState.value.copy(
                    activeMilestoneCelebration = MilestoneBannerData(
                        milestoneTitle = MilestoneCelebrations.milestoneTitle(cleanDays),
                        trackerTitle = finalTracker.title,
                        days = cleanDays
                    )
                )
            } else {
                _feedback.value = "${finalTracker.title}: Day $cleanDays clean recorded!"
            }
        }
    }

    fun resetAddictionSlip(trackerId: String) {
        val tracker = uiState.value.addictionTrackers.firstOrNull { it.id == trackerId } ?: return
        val preservedBest = max(tracker.bestStreakDays, tracker.currentCleanDays())
        val updated = tracker.copy(
            streakStartMillis = System.currentTimeMillis(),
            bestStreakDays = preservedBest,
            cleanCheckInDates = emptyList(),
            relapseCount = tracker.relapseCount + 1
        )
        viewModelScope.launch {
            repository.saveAddictionTracker(updated)
            _feedback.value = "${tracker.title} reset with Taubah. Other trackers remain safe."
        }
    }

    fun updateAddictionGoal(trackerId: String, goalDays: Int) {
        val tracker = uiState.value.addictionTrackers.firstOrNull { it.id == trackerId } ?: return
        viewModelScope.launch {
            repository.saveAddictionTracker(tracker.copy(goalDays = goalDays.coerceAtLeast(1)))
        }
    }

    fun deleteAddictionTracker(trackerId: String) {
        viewModelScope.launch {
            repository.deleteAddictionTracker(trackerId)
            _feedback.value = "Tracker removed."
        }
    }

    fun togglePrayerSlot(slotKey: String) {
        val currentState = uiState.value
        val todayDate = currentState.today
        val base = currentState.todayEntry ?: DailyEntry(date = todayDate)
        val updatedPrayers = if (slotKey in base.prayersCompleted) {
            base.prayersCompleted - slotKey
        } else {
            (base.prayersCompleted + slotKey).distinct()
        }
        val updated = base.copy(
            date = todayDate,
            prayersCompleted = updatedPrayers,
            challengeDay = computeLifeStats(currentState.profile, todayDate).day
        )
        viewModelScope.launch {
            repository.saveEntry(updated)
        }
    }

    fun toggleGoodDeed(deed: String) {
        val currentState = uiState.value
        val todayDate = currentState.today
        val base = currentState.todayEntry ?: DailyEntry(date = todayDate)
        val updatedDeeds = if (deed in base.goodDeedsCompleted) {
            base.goodDeedsCompleted - deed
        } else {
            (base.goodDeedsCompleted + deed).distinct()
        }
        val updated = base.copy(
            date = todayDate,
            goodDeedsCompleted = updatedDeeds,
            challengeDay = computeLifeStats(currentState.profile, todayDate).day
        )
        viewModelScope.launch {
            repository.saveEntry(updated)
        }
    }

    fun incrementIstighfar(delta: Int) {
        val currentState = uiState.value
        val todayDate = currentState.today
        val base = currentState.todayEntry ?: DailyEntry(date = todayDate)
        val nextIstighfar = base.istighfarCount + delta
        val nextAstag = base.astagfirullahCount + delta
        val nextSessions = if (delta >= 33) base.dhikrSessionCount + 1 else base.dhikrSessionCount
        val updated = base.copy(
            date = todayDate,
            istighfarCount = nextIstighfar,
            astagfirullahCount = nextAstag,
            dhikrSessionCount = nextSessions,
            challengeDay = computeLifeStats(currentState.profile, todayDate).day
        )
        viewModelScope.launch {
            repository.saveEntry(updated)
            mirrorEntryToCloud(updated)
        }
    }

    fun saveJournalEntry(entry: PrivateJournalEntry) {
        viewModelScope.launch {
            repository.savePrivateJournalEntry(entry)
            _feedback.value = "Private journal entry saved on this device."
        }
    }

    fun deleteJournalEntry(entryId: String) {
        viewModelScope.launch {
            repository.deletePrivateJournalEntry(entryId)
            _feedback.value = "Journal entry deleted."
        }
    }

    fun enablePinLock(pin: String, biometricEnabled: Boolean) {
        if (pin.length != 4 || !pin.all { it.isDigit() }) {
            _feedback.value = "Please enter a 4-digit numeric PIN."
            return
        }
        val hash = PinSecurityHelper.hashPin(pin)
        val current = uiState.value.profile
        _sessionUnlocked.value = true
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    appLockEnabled = true,
                    biometricUnlockEnabled = biometricEnabled,
                    appLockPinHash = hash
                )
            )
            _feedback.value = "App PIN lock enabled."
        }
    }

    fun disableAppLock() {
        val current = uiState.value.profile
        _sessionUnlocked.value = true
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    appLockEnabled = false,
                    biometricUnlockEnabled = false,
                    appLockPinHash = ""
                )
            )
            _feedback.value = "App lock disabled."
        }
    }

    fun setReducedMotion(enabled: Boolean) {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(current.copy(reducedMotion = enabled))
            _feedback.value = if (enabled) "Reduced Motion enabled." else "Full animations restored."
        }
    }

    fun unlockApp() {
        _sessionUnlocked.value = true
    }

    fun wipeAllPersonalRecoveryData() {
        cancelPendingAudioAndStop()
        viewModelScope.launch {
            val reset = repository.wipeAllPersonalRecoveryData()
            ReminderScheduler.scheduleOrCancel(appContext, reset)
            _sessionUnlocked.value = true
            _activeTab.value = AppTab.HOME
            _libraryState.value = _libraryState.value.copy(
                showAddictionHub = false,
                showSpiritualHub = false,
                showPrivateJournal = false,
                showFutureLetters = false,
                activeMilestoneCelebration = null
            )
            _feedback.value = "All personal recovery data has been permanently deleted."
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        audioPlayer.setPlaybackSpeed(speed)
    }

    fun setRepeatCurrentTrack(enabled: Boolean) {
        audioPlayer.setRepeatCurrentTrack(enabled)
    }

    fun setTilawatAudioMode(mode: TilawatAudioMode) {
        val current = uiState.value.profile
        latestAudioModeOverride = mode
        val activeTag = pendingAudioTag
            ?: audioPlayer.state.value.activeTag.takeIf {
                audioPlayer.state.value.isPlaying || audioPlayer.state.value.isBuffering
            }
        cancelPendingAudioAndStop()
        viewModelScope.launch {
            val updated = current.copy(tilawatAudioMode = mode.code)
            repository.saveProfile(updated)
            _feedback.value = "Tilawat Voice: ${mode.localizedLabel(updated.appLanguage)}"
            if (activeTag == "startup_mercy" && _libraryState.value.showWelcomePopup) {
                startWelcomePassageAudio(updated)
            }
        }
    }

    fun toggleThemeMode() {
        val current = uiState.value.profile
        val nextMode = if (current.isDarkTheme) "bright" else "dark"
        viewModelScope.launch {
            val updated = current.copy(themeMode = nextMode)
            repository.saveProfile(updated)
            mirrorProfileToCloud(updated)
            _feedback.value = if (nextMode == "bright") "Bright Mode chalu ho gaya" else "Dark Mode chalu ho gaya"
        }
    }

    fun setQariVoice(voice: QariVoice) {
        val current = uiState.value.profile
        latestQariOverride = voice.editionId
        cancelPendingAudioAndStop()
        viewModelScope.launch {
            val updated = current.copy(selectedQari = voice.editionId)
            repository.saveProfile(updated)
            mirrorProfileToCloud(updated)
            _feedback.value = "Qari tabdeel: ${voice.displayName}"
            openSurah(_libraryState.value.selectedSurahNumber, voice.editionId)
        }
    }

    fun openSurah(surahNumber: Int, qariEdition: String = effectiveQari(uiState.value.profile)) {
        activeSurahLoadJob?.cancel()
        activeSurahLoadJob = viewModelScope.launch {
            _libraryState.value = _libraryState.value.copy(
                selectedSurahNumber = surahNumber,
                isSurahLoading = true
            )
            val result = quranApiService.fetchFullSurah(surahNumber, qariEdition)
            _libraryState.value = _libraryState.value.copy(
                surahContent = result.getOrNull(),
                isSurahLoading = false
            )
            if (result.isFailure) {
                _feedback.value = "Mukammal Surah load karne ke liye internet check karein."
            }
        }
    }

    fun selectHadithBook(book: HadithBook) {
        val fallback = CuratedHadiths.fallbackByBook[book]?.firstOrNull()
            ?: _libraryState.value.currentHadith
        _libraryState.value = _libraryState.value.copy(
            selectedHadithBook = book,
            currentHadith = fallback
        )
        loadRandomHadith(book)
    }

    fun loadRandomHadith(book: HadithBook = _libraryState.value.selectedHadithBook) {
        viewModelScope.launch {
            _libraryState.value = _libraryState.value.copy(isHadithLoading = true)
            val hadith = quranApiService.fetchRandomHadith(book)
            _libraryState.value = _libraryState.value.copy(
                currentHadith = hadith,
                isHadithLoading = false
            )
        }
    }

    fun playVerseAudio(verse: VerseGuidance, tag: String) {
        if (isTagActiveOrPending(tag)) {
            cancelPendingAudioAndStop()
            return
        }
        val profile = uiState.value.profile
        val qari = effectiveQari(profile)
        val mode = effectiveAudioMode(profile)
        if (verse.ayahKeys.isEmpty() && verse.ayahRef.isBlank() && verse.directAudioUrl == null) {
            _feedback.value = "Is Hadith ka sirf matn aur tarjuma dastiyab hai."
            return
        }
        cancelPendingAudioAndStop()
        val seq = audioRequestSeq
        pendingAudioTag = tag
        audioResolveJob = viewModelScope.launch {
            val keys = when {
                verse.ayahKeys.isNotEmpty() -> verse.ayahKeys
                verse.ayahRef.contains(":") && !verse.ayahRef.contains("-") -> listOf(verse.ayahRef)
                else -> emptyList()
            }
            val fallbackUrls = verse.audioUrls.ifEmpty { listOfNotNull(verse.directAudioUrl) }
            val queue = when {
                keys.isNotEmpty() -> quranApiService.resolveAudioTrackQueue(
                    ayahKeys = keys,
                    fallbackUrls = fallbackUrls,
                    qariEdition = qari,
                    audioMode = mode
                )
                fallbackUrls.isNotEmpty() -> quranApiService.resolveAudioTrackQueue(
                    ayahKeys = emptyList(),
                    fallbackUrls = fallbackUrls,
                    qariEdition = qari,
                    audioMode = mode
                )
                verse.ayahRef.isNotBlank() -> {
                    val fetched = quranApiService.fetchVerseWithAudio(verse.ayahRef, verse, qari)
                    val fetchedUrl = fetched?.directAudioUrl ?: verse.directAudioUrl
                    if (fetchedUrl != null) {
                        quranApiService.resolveAudioTrackQueue(
                            ayahKeys = emptyList(),
                            fallbackUrls = listOf(fetchedUrl),
                            qariEdition = qari,
                            audioMode = mode
                        )
                    } else emptyList()
                }
                else -> emptyList()
            }
            if (seq != audioRequestSeq) return@launch
            pendingAudioTag = null
            if (queue.isNotEmpty()) {
                audioPlayer.playUrls(
                    urls = queue.map { it.url },
                    tag = tag,
                    loop = false,
                    labels = queue.map { it.roleLabel }
                )
            } else {
                _feedback.value = "Qari tilawat chalane ke liye internet connection zaroori hai."
            }
        }
    }

    fun playDirectUrls(
        urls: List<String>,
        tag: String,
        loop: Boolean = false,
        labels: List<String> = emptyList()
    ) {
        if (isTagActiveOrPending(tag)) {
            cancelPendingAudioAndStop()
            return
        }
        cancelPendingAudioAndStop()
        audioPlayer.playUrls(urls, tag = tag, loop = loop, labels = labels)
    }

    fun playSurahAyahsAudio(ayahs: List<SurahAyahItem>, tag: String) {
        val queue = buildSurahAyahsTrackQueue(ayahs, effectiveAudioMode(uiState.value.profile))
        playDirectUrls(queue.map { it.url }, tag = tag, loop = false, labels = queue.map { it.roleLabel })
    }

    fun playSingleAyahAudio(ayah: SurahAyahItem, tag: String) {
        val queue = buildSurahAyahsTrackQueue(listOf(ayah), effectiveAudioMode(uiState.value.profile))
        playDirectUrls(queue.map { it.url }, tag = tag, loop = false, labels = queue.map { it.roleLabel })
    }

    fun playRelapseRecoveryAudio() {
        val verse = SpiritualVerses.relapseRecoveryVerse
        playVerseAudio(verse, tag = "relapse_recovery")
    }

    fun playSurahAudio(surah: SurahTilawat, tag: String) {
        if (isTagActiveOrPending(tag)) {
            cancelPendingAudioAndStop()
            return
        }
        val profile = uiState.value.profile
        val qari = effectiveQari(profile)
        val mode = effectiveAudioMode(profile)
        cancelPendingAudioAndStop()
        val seq = audioRequestSeq
        pendingAudioTag = tag
        audioResolveJob = viewModelScope.launch {
            val queue = quranApiService.resolveAudioTrackQueue(
                ayahKeys = surah.ayahKeys,
                fallbackUrls = surah.fallbackAudioUrls,
                qariEdition = qari,
                audioMode = mode
            )
            if (seq != audioRequestSeq) return@launch
            pendingAudioTag = null
            if (queue.isNotEmpty()) {
                audioPlayer.playUrls(
                    urls = queue.map { it.url },
                    tag = tag,
                    loop = true,
                    labels = queue.map { it.roleLabel }
                )
            } else {
                _feedback.value = "Qari tilawat stream karne ke liye internet connection check karein."
            }
        }
    }

    fun playAyahKeysAudio(ayahKeys: List<String>, tag: String, loop: Boolean = false) {
        if (isTagActiveOrPending(tag)) {
            cancelPendingAudioAndStop()
            return
        }
        val profile = uiState.value.profile
        val qari = effectiveQari(profile)
        val mode = effectiveAudioMode(profile)
        cancelPendingAudioAndStop()
        val seq = audioRequestSeq
        pendingAudioTag = tag
        audioResolveJob = viewModelScope.launch {
            val queue = quranApiService.resolveAudioTrackQueue(
                ayahKeys = ayahKeys,
                fallbackUrls = emptyList(),
                qariEdition = qari,
                audioMode = mode
            )
            if (seq != audioRequestSeq) return@launch
            pendingAudioTag = null
            if (queue.isNotEmpty()) {
                audioPlayer.playUrls(
                    urls = queue.map { it.url },
                    tag = tag,
                    loop = loop,
                    labels = queue.map { it.roleLabel }
                )
            } else {
                _feedback.value = "Qari tilawat stream karne ke liye internet connection check karein."
            }
        }
    }

    fun stopAudio() {
        cancelPendingAudioAndStop()
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun selectTabByKey(key: String?) {
        val target = AppTab.entries.firstOrNull { it.routeKey == key } ?: return
        _activeTab.value = target
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    fun showFeedback(message: String) {
        _feedback.value = message
    }

    fun setLanguage(language: AppLanguage) {
        val current = uiState.value.profile
        viewModelScope.launch {
            val updated = current.copy(language = language.code)
            repository.saveProfile(updated)
            mirrorProfileToCloud(updated)
            _feedback.value = "Language: ${language.displayName}"
        }
    }

    fun saveProfile(profile: Profile, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            val saved = profile.copy(setupComplete = true)
            repository.saveProfile(saved)
            mirrorProfileToCloud(saved)
            val nightDoneToday = uiState.value.todayEntry?.nightDone != null
            ReminderScheduler.scheduleOrCancel(appContext, saved, nightDoneToday)
            _feedback.value = "Settings mehfooz ho gayin. Allah barkat de."
            onDone?.invoke()
        }
    }

    fun toggleDailyCheckInSlot(slot: String) {
        val currentState = uiState.value
        val todayDate = currentState.today
        val base = currentState.todayEntry ?: DailyEntry(date = todayDate)
        val prevPct = base.dailyProgressPercent()
        val updatedSlots = if (slot in base.checkInSlots) {
            base.checkInSlots - slot
        } else {
            (base.checkInSlots + slot).distinct()
        }
        val updated = base.copy(
            date = todayDate,
            checkInSlots = updatedSlots,
            challengeDay = computeLifeStats(currentState.profile, todayDate).day
        )
        viewModelScope.launch {
            repository.saveEntry(updated)
            mirrorEntryToCloud(updated)
            val nextPct = updated.dailyProgressPercent()
            if (prevPct < 100 && nextPct == 100) {
                _libraryState.value = _libraryState.value.copy(showDaily100Popup = true)
            }
        }
    }

    fun saveDailyEntry(entry: DailyEntry, feedback: String? = "Aaj ki progress mehfooz ho gayi!") {
        viewModelScope.launch {
            val profile = uiState.value.profile
            val prevPct = uiState.value.todayEntry?.dailyProgressPercent() ?: 0
            val dayNumber = computeLifeStats(profile, entry.date).day
            val updated = entry.copy(challengeDay = dayNumber)
            repository.saveEntry(updated)
            mirrorEntryToCloud(updated)
            if (feedback != null) {
                _feedback.value = feedback
            }
            if (prevPct < 100 && updated.dailyProgressPercent() == 100) {
                _libraryState.value = _libraryState.value.copy(showDaily100Popup = true)
            }
        }
    }

    fun completeNightTilawat(
        currentProfile: Profile,
        baseEntry: DailyEntry,
        heardSeconds: Int,
        relapseToday: Boolean,
        customRestartStart: String? = null,
        customRestartSleepTime: String? = null,
        customRestartMotivation: String? = null
    ) {
        viewModelScope.launch {
            val todayDate = _today.value
            val currentStreak = relapseFreeDays(currentProfile, todayDate)
            val updatedBest = max(currentProfile.bestStreakDays, currentStreak)

            val updatedProfile = if (relapseToday) {
                val updatedMotivations = if (!customRestartMotivation.isNullOrBlank()) {
                    listOf(customRestartMotivation.trim()) + currentProfile.motivations
                } else {
                    currentProfile.motivations
                }
                val restarted = currentProfile.copy(
                    challengeStart = customRestartStart?.takeIf { it.isNotBlank() } ?: todayDate,
                    lastRelapse = todayDate,
                    relapseCount = currentProfile.relapseCount + 1,
                    bestStreakDays = updatedBest,
                    attemptCount = currentProfile.attemptCount + 1,
                    streakStartMillis = System.currentTimeMillis(),
                    sleepTime = customRestartSleepTime?.takeIf { it.isNotBlank() } ?: currentProfile.sleepTime,
                    motivations = updatedMotivations.distinct()
                )
                repository.saveProfile(restarted)
                mirrorProfileToCloud(restarted)
                restarted
            } else {
                val boosted = currentProfile.copy(bestStreakDays = updatedBest)
                repository.saveProfile(boosted)
                mirrorProfileToCloud(boosted)
                boosted
            }

            val dayNumber = computeLifeStats(updatedProfile, todayDate).day
            val updatedEntry = baseEntry.copy(
                date = todayDate,
                challengeDay = dayNumber,
                nightDone = if (relapseToday) "no" else "yes",
                challengeCompleted = !relapseToday,
                listeningSeconds = heardSeconds
            )
            repository.saveEntry(updatedEntry)
            mirrorEntryToCloud(updatedEntry)
            ReminderScheduler.scheduleOrCancel(appContext, updatedProfile, todayNightDone = true)

            if (!relapseToday && updatedEntry.dailyProgressPercent() == 100) {
                _libraryState.value = _libraryState.value.copy(showDaily100Popup = true)
            }
            _feedback.value = if (relapseToday) {
                "${currentProfile.name}, Taubah aur nayi shuruat mehfooz hui. Allah himmat de!"
            } else {
                "${currentProfile.name}, aaj tumne Allah ko razi kar diya!"
            }
        }
    }

    // ---- Quran for Every Situation Bookmarks, Explored History & AI Search ----

    fun toggleSaveVerse(record: SavedVerseRecord) {
        viewModelScope.launch {
            val savedNow = repository.toggleSavedVerse(record)
            val syncRepo = firestoreSync
            if (syncRepo != null && syncRepo.currentUserIdOrNull() != null) {
                syncRepo.syncSavedVerse(record, bookmarked = savedNow)
            }
            _feedback.value = if (savedNow) "Ayat mehfooz ho gayi!" else "Bookmark hata diya gaya."
        }
    }

    fun recordSituationExplored(
        situationId: String,
        group: SituationCategoryGroup,
        emergencyUsed: Boolean
    ) {
        viewModelScope.launch {
            val updated = repository.recordExploredSituation(situationId, group.key, emergencyUsed)
            val syncRepo = firestoreSync
            if (syncRepo != null && syncRepo.currentUserIdOrNull() != null) {
                syncRepo.syncExploredSituation(updated)
            }
        }
    }

    fun searchSituationsWithAi(userFeeling: String) {
        val language = uiState.value.profile.appLanguage
        val candidates = SituationsLibrary.allSituations.map { it.id to it.localizedTitle(language) }
        viewModelScope.launch {
            _aiSituationSearchState.value = AiSituationSearchUiState.Loading
            val res = aiRepository.searchSituationsWithAi(
                userFeeling = userFeeling,
                candidateSummaries = candidates,
                language = language
            )
            _aiSituationSearchState.value = res.fold(
                onSuccess = { AiSituationSearchUiState.Success(it) },
                onFailure = { err ->
                    AiSituationSearchUiState.Error(
                        err.localizedMessage ?: "AI guidance could not be reached. Explore the categories below."
                    )
                }
            )
        }
    }

    fun clearSituationSearch() {
        _aiSituationSearchState.value = AiSituationSearchUiState.Idle
    }

    fun requestAiGuidance(trigger: String, jannatWish: Int) {
        val profile = uiState.value.profile
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiGuidanceError.value = null
            val result = aiRepository.getGuidanceResult(
                userName = profile.name,
                trigger = trigger,
                jannatWish = jannatWish,
                language = profile.appLanguage
            )
            result.onSuccess { guidance ->
                _aiGuidance.value = guidance
            }.onFailure { err ->
                _aiGuidanceError.value = err.localizedMessage ?: "AI reflection unavailable right now. Please try again."
            }
            _isAiLoading.value = false
        }
    }

    suspend fun getBackupJsonString(): String = repository.exportBackupJson()

    fun importBackupRawText(raw: String) {
        viewModelScope.launch {
            val result = repository.importBackupJson(raw)
            result.onSuccess { count ->
                _feedback.value = "Account progress restore ho gaya ($count din ke records)!"
            }.onFailure { err ->
                _feedback.value = "Restore fail: ${err.localizedMessage ?: "Invalid backup data"}"
            }
        }
    }

    fun exportCsvToUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val csv = repository.exportCsvSnapshot()
                withContext(Dispatchers.IO) {
                    appContext.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    }
                }
                _feedback.value = "Excel (.csv) file mehfooz ho gayi!"
            } catch (e: Exception) {
                _feedback.value = "Export failed: ${e.localizedMessage ?: "Unknown error"}"
            }
        }
    }

    fun exportJsonToUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val json = repository.exportBackupJson()
                withContext(Dispatchers.IO) {
                    appContext.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }
                _feedback.value = "Backup file save ho gayi — doosre phone par import kar sakte hain."
            } catch (e: Exception) {
                _feedback.value = "Backup failed: ${e.localizedMessage ?: "Unknown error"}"
            }
        }
    }

    fun importJsonFromUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val raw = withContext(Dispatchers.IO) {
                    appContext.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: throw IllegalStateException("File parhi nahi ja saki")
                }
                val result = repository.importBackupJson(raw)
                result.onSuccess { count ->
                    _feedback.value = "Backup restore ho gaya ($count din ke records)!"
                }.onFailure { err ->
                    _feedback.value = "Restore fail: ${err.localizedMessage}"
                }
            } catch (e: Exception) {
                _feedback.value = "Restore fail: ${e.localizedMessage ?: "Invalid file"}"
            }
        }
    }

    fun resetChallengeHistory() {
        viewModelScope.launch {
            repository.resetHistory()
            _feedback.value = "Tamam purana record saaf kar diya gaya."
        }
    }

    override fun onCleared() {
        remoteSyncJob?.cancel()
        activeSurahLoadJob?.cancel()
        cancelPendingAudioAndStop()
        super.onCleared()
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appCtx = context.applicationContext
            val dao = JannatDatabase.getInstance(appCtx).jannatDao()
            val firestoreSyncRepo = runCatching { FirestoreSyncRepository(appCtx) }.getOrNull()
            return MainViewModel(
                repository = JannatRepository(dao),
                aiRepository = FirebaseAiGuidanceRepository(),
                quranApiService = QuranApiService(),
                audioPlayer = QuranAudioPlayer(),
                firestoreSync = firestoreSyncRepo,
                appContext = appCtx
            ) as T
        }
    }
}

package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppCopy
import com.example.data.AppLanguage
import com.example.data.AppShareConfig
import com.example.data.DailyEntry
import com.example.data.Profile
import com.example.data.computeLifeStats
import com.example.data.localizedCopy
import com.example.firebase.GoogleAuthHelper
import com.example.firebase.configureAppCheck
import com.example.notifications.NightReminderReceiver
import com.example.notifications.PanicWidgetProvider
import com.example.security.AppLockOverlay
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.components.Daily100CongratulationDialog
import com.example.ui.components.FullScreenWelcomeOverlay
import com.example.ui.components.InteractiveAppTourDialog
import com.example.ui.components.IslamicPatternBackground
import com.example.ui.components.MilestoneCelebrationDialog
import com.example.ui.components.OnboardingWizard
import com.example.ui.components.OrnamentalDiamondDivider
import com.example.ui.components.PanicDuaDialog
import com.example.ui.components.PrayerFooter
import com.example.ui.screens.AddictionRecoveryHubScreen
import com.example.ui.screens.ComebackStoriesScreen
import com.example.ui.screens.DailyJourneySection
import com.example.ui.screens.FightingForStoryScreen
import com.example.ui.screens.FutureLetterScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IslamicSpiritualHubScreen
import com.example.ui.screens.NightScreen
import com.example.ui.screens.PriceOfAddictionScreen
import com.example.ui.screens.PrivateSanctuaryScreen
import com.example.ui.screens.QuranHadithScreen
import com.example.ui.screens.QuranHealingRuqyahScreen
import com.example.ui.screens.QuranSituationsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.JannatKiTarafTheme
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.PlayfairDisplayFontFamily
import java.util.Locale

class MainActivity : ComponentActivity() {

    private var targetTabState by mutableStateOf<String?>(null)
    private var externalPanicSeq by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure FirebaseApp & App Check BEFORE any Firebase.ai / Firestore / Auth usage
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        handleIntent(intent)

        setContent {
            JannatAppRoot(
                initialTargetTab = targetTabState,
                externalPanicSeq = externalPanicSeq
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val tab = intent?.getStringExtra(NightReminderReceiver.EXTRA_TARGET_TAB)
        if (!tab.isNullOrBlank()) {
            targetTabState = tab
        }
        val shouldOpenPanic = intent?.action == PanicWidgetProvider.ACTION_OPEN_PANIC ||
            intent?.getBooleanExtra(NightReminderReceiver.EXTRA_OPEN_PANIC, false) == true
        if (shouldOpenPanic) {
            externalPanicSeq += 1
        }
    }
}

@Composable
fun JannatAppRoot(
    initialTargetTab: String? = null,
    externalPanicSeq: Int = 0
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewModel: MainViewModel = viewModel(
        factory = remember(context) { MainViewModel.Factory(context) }
    )
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()
    val copy = localizedCopy(state.profile.appLanguage)
    val stats = computeLifeStats(state.profile, state.today)
    var showLanguageMenu by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (credentialManager != null) {
            GoogleAuthHelper.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = { user -> viewModel.onGoogleSignedIn(user) },
                onUnauthenticated = {}
            )
        }
    }

    LaunchedEffect(initialTargetTab) {
        if (initialTargetTab != null) {
            viewModel.selectTabByKey(initialTargetTab)
        }
    }

    LaunchedEffect(externalPanicSeq) {
        if (externalPanicSeq > 0) {
            viewModel.openPanicFromExternal()
        }
    }

    LaunchedEffect(state.feedbackMessage) {
        val message = state.feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearFeedback()
    }

    LaunchedEffect(state.activeTab, state.profile.setupComplete) {
        scrollState.scrollTo(0)
    }

    BackHandler(enabled = !state.isAppLocked && state.profile.setupComplete && state.activeTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
    }

    val appLayoutDirection = if (state.profile.appLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides appLayoutDirection) {
        JannatKiTarafTheme(darkTheme = state.profile.isDarkTheme) {
            val palette = LocalJannatPalette.current

            if (state.isLoaded && state.isAppLocked) {
                AppLockOverlay(
                    storedPinHash = state.profile.appLockPinHash,
                    biometricEnabled = state.profile.biometricUnlockEnabled,
                    onUnlocked = viewModel::unlockApp
                )
            } else {
            if (state.isLoaded && state.profile.setupComplete && !state.profile.hasSeenTour) {
                InteractiveAppTourDialog(
                    language = state.profile.appLanguage,
                    onDismissKnowsApp = viewModel::markTourCompleted,
                    onCompleteTour = viewModel::markTourCompleted
                )
            } else if (state.isLoaded && state.profile.setupComplete && state.showStartupMercyDialog) {
                FullScreenWelcomeOverlay(
                    passage = state.welcomePassage,
                    language = state.profile.appLanguage,
                    userName = state.profile.name,
                    challengeDay = stats.day,
                    selectedQari = state.profile.qariVoice,
                    selectedAudioMode = state.profile.audioMode,
                    playbackSpeed = state.audioState.playbackSpeed,
                    isAudioPlaying = state.audioState.isPlaying && state.audioState.activeTag == "startup_mercy",
                    isAudioBuffering = state.audioState.isBuffering && state.audioState.activeTag == "startup_mercy",
                    onSelectSpeed = viewModel::setPlaybackSpeed,
                    onSelectAudioMode = viewModel::setTilawatAudioMode,
                    onToggleAudio = viewModel::playWelcomePassageAudio,
                    onNewRandomPassage = viewModel::fetchAnotherWelcomeVerse,
                    onDismiss = viewModel::dismissStartupMercyDialog
                )
            }

            if (state.showPanicDuaDialog) {
                PanicDuaDialog(
                    duasBundle = state.panicDuasBundle,
                    trackToDuaMap = state.panicDuaTrackMap,
                    panicSessionId = state.panicSessionId,
                    audioState = state.audioState,
                    selectedQari = state.profile.qariVoice,
                    selectedAudioMode = state.profile.audioMode,
                    language = state.profile.appLanguage,
                    onReplayThreeRandom = viewModel::replayPanicThreeRandomDuas,
                    onPlaySingleDua = viewModel::playSingleQuranicDua,
                    onStopAudio = viewModel::stopAudio,
                    onSelectSpeed = viewModel::setPlaybackSpeed,
                    onSelectAudioMode = viewModel::setTilawatAudioMode,
                    onDismiss = viewModel::dismissPanicDuaDialog
                )
            }

            if (state.showDaily100Congratulation) {
                Daily100CongratulationDialog(
                    userName = state.profile.name,
                    challengeDay = stats.day,
                    onDismiss = viewModel::dismissDaily100Popup
                )
            }

            if (state.showPriceOfAddiction) {
                PriceOfAddictionScreen(
                    onClose = viewModel::dismissPriceOfAddiction,
                    onTakeBackControl = {
                        viewModel.dismissPriceOfAddiction()
                        viewModel.selectTab(AppTab.SITUATIONS)
                    },
                    onStartRecoveryJourney = {
                        viewModel.dismissPriceOfAddiction()
                        viewModel.selectTab(AppTab.CHECKIN)
                    }
                )
            }

            if (state.showComebackStories) {
                ComebackStoriesScreen(
                    language = state.profile.appLanguage,
                    onClose = viewModel::dismissComebackStories,
                    onOpenFightingFor = {
                        viewModel.dismissComebackStories()
                        viewModel.openFightingFor()
                    },
                    onOpenFutureLetter = {
                        viewModel.dismissComebackStories()
                        viewModel.openFutureLetters()
                    }
                )
            }

            if (state.showFightingFor) {
                FightingForStoryScreen(
                    language = state.profile.appLanguage,
                    onClose = viewModel::dismissFightingFor,
                    onStartBuildingFuture = {
                        viewModel.dismissFightingFor()
                        viewModel.selectTab(AppTab.CHECKIN)
                    },
                    onOpenFutureLetter = {
                        viewModel.dismissFightingFor()
                        viewModel.openFutureLetters()
                    }
                )
            }

            if (state.showFutureLetters) {
                FutureLetterScreen(
                    language = state.profile.appLanguage,
                    savedLetters = state.privateLetters,
                    onSaveLetter = { viewModel.savePrivateLetter(it) },
                    onDeleteLetter = viewModel::deletePrivateLetter,
                    onOpenPanicShield = {
                        viewModel.dismissFutureLetters()
                        viewModel.openPanicDuaDialog()
                    },
                    onClose = viewModel::dismissFutureLetters
                )
            }

            if (state.showAddictionHub) {
                AddictionRecoveryHubScreen(
                    language = state.profile.appLanguage,
                    trackers = state.addictionTrackers,
                    today = state.today,
                    onCheckInCleanToday = viewModel::checkInAddictionCleanToday,
                    onResetSlip = viewModel::resetAddictionSlip,
                    onUpdateGoalDays = viewModel::updateAddictionGoal,
                    onToggleCatalogItem = viewModel::toggleCatalogAddiction,
                    onAddCustomHabit = viewModel::addCustomAddiction,
                    onDeleteTracker = viewModel::deleteAddictionTracker,
                    onOpenPanicShield = {
                        viewModel.dismissAddictionHub()
                        viewModel.openPanicDuaDialog()
                    },
                    onClose = viewModel::dismissAddictionHub
                )
            }

            if (state.showSpiritualHub) {
                IslamicSpiritualHubScreen(
                    profile = state.profile,
                    todayEntry = state.todayEntry,
                    audioState = state.audioState,
                    onTogglePrayer = viewModel::togglePrayerSlot,
                    onToggleGoodDeed = viewModel::toggleGoodDeed,
                    onIncrementIstighfar = viewModel::incrementIstighfar,
                    onPlayVerseAudio = viewModel::playVerseAudio,
                    onOpenSituations = {
                        viewModel.dismissSpiritualHub()
                        viewModel.selectTab(AppTab.SITUATIONS)
                    },
                    onShowMessage = viewModel::showFeedback,
                    onClose = viewModel::dismissSpiritualHub
                )
            }

            if (state.showPrivateJournal) {
                PrivateSanctuaryScreen(
                    entries = state.journalEntries,
                    trackers = state.addictionTrackers,
                    onSaveEntry = viewModel::saveJournalEntry,
                    onDeleteEntry = viewModel::deleteJournalEntry,
                    onClose = viewModel::dismissPrivateJournal
                )
            }

            if (state.showRuqyahHealing) {
                QuranHealingRuqyahScreen(
                    language = state.profile.appLanguage,
                    selectedQari = state.profile.qariVoice,
                    selectedAudioMode = state.profile.audioMode,
                    audioState = state.audioState,
                    onSelectQari = viewModel::setQariVoice,
                    onSelectSpeed = viewModel::setPlaybackSpeed,
                    onSelectAudioMode = viewModel::setTilawatAudioMode,
                    onToggleRepeatTrack = viewModel::setRepeatCurrentTrack,
                    onPlayAyahKeys = { keys, tag -> viewModel.playAyahKeysAudio(keys, tag) },
                    onOpenFullSurahBaqarah = {
                        viewModel.dismissRuqyahHealing()
                        viewModel.selectTab(AppTab.QURAN)
                        viewModel.openSurah(2, state.profile.selectedQari)
                    },
                    onStopAudio = viewModel::stopAudio,
                    onClose = viewModel::dismissRuqyahHealing
                )
            }

            state.activeMilestoneCelebration?.let { milestone ->
                MilestoneCelebrationDialog(
                    title = milestone.milestoneTitle,
                    trackerTitle = milestone.trackerTitle,
                    days = milestone.days,
                    onDismiss = viewModel::dismissMilestoneCelebration
                )
            }

            IslamicPatternBackground {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    floatingActionButton = {
                        if (state.isLoaded && state.profile.setupComplete && state.activeTab == AppTab.HOME) {
                            ExtendedFloatingActionButton(
                                onClick = viewModel::openPanicDuaDialog,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = "Panic",
                                        tint = Color.White
                                    )
                                },
                                text = {
                                    Text(
                                        text = "Panic",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                },
                                containerColor = palette.crimsonAccent,
                                contentColor = Color.White,
                                modifier = Modifier.testTag("home_floating_panic_button")
                            )
                        }
                    },
                    bottomBar = {
                        if (state.isLoaded && state.profile.setupComplete) {
                            JannatBottomBar(
                                activeTab = state.activeTab,
                                copy = copy,
                                onSelectTab = viewModel::selectTab
                            )
                        }
                    }
                ) { innerPadding ->
                    if (!state.isLoaded) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = palette.goldAccent)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .fillMaxWidth()
                                    .verticalScroll(scrollState)
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Celestial Header: Ornate Serif Brand + Glowing Emerald Day Pill + Utility Actions
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = copy.appTitle,
                                                    fontFamily = PlayfairDisplayFontFamily,
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.goldAccent,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = palette.emeraldAccent.copy(alpha = 0.14f),
                                                    border = BorderStroke(1.dp, palette.emeraldAccent.copy(alpha = 0.7f)),
                                                    modifier = Modifier.testTag("topbar_day_badge_container")
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(6.dp)
                                                                .clip(CircleShape)
                                                                .background(palette.emeraldAccent)
                                                        )
                                                        Text(
                                                            text = String.format(Locale.US, "Day %02d", stats.day),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = palette.emeraldAccent,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            modifier = Modifier.testTag("topbar_day_badge")
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = copy.appSubtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    val ok = AppShareConfig.shareInvite(context, state.profile.appLanguage)
                                                    if (!ok) viewModel.showFeedback(AppShareConfig.SHARED_APP_URL)
                                                },
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .testTag("topbar_invite_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Share,
                                                    contentDescription = copy.inviteFriendLabel,
                                                    tint = palette.emeraldAccent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = viewModel::toggleThemeMode,
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .testTag("topbar_theme_toggle")
                                            ) {
                                                Icon(
                                                    imageVector = if (state.profile.isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                                    contentDescription = "Toggle Dark or Bright Mode",
                                                    tint = palette.goldAccent,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                            if (state.profile.setupComplete) {
                                                IconButton(
                                                    onClick = { viewModel.selectTab(AppTab.SETTINGS) },
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .testTag("topbar_settings_button")
                                                ) {
                                                    Icon(
                                                        imageVector = if (state.activeTab == AppTab.SETTINGS) Icons.Rounded.Settings else Icons.Outlined.Settings,
                                                        contentDescription = copy.tabSettings,
                                                        tint = if (state.activeTab == AppTab.SETTINGS) palette.emeraldAccent else palette.goldAccent,
                                                        modifier = Modifier.size(19.dp)
                                                    )
                                                }
                                            }
                                            Box {
                                                Surface(
                                                    onClick = { showLanguageMenu = true },
                                                    shape = RoundedCornerShape(50),
                                                    color = palette.cardElevatedBg,
                                                    border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.5f)),
                                                    modifier = Modifier.testTag("language_selector_pill")
                                                ) {
                                                    Text(
                                                        text = state.profile.appLanguage.displayName,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = palette.goldAccent,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                    )
                                                }
                                                DropdownMenu(
                                                    expanded = showLanguageMenu,
                                                    onDismissRequest = { showLanguageMenu = false }
                                                ) {
                                                    AppLanguage.entries.forEach { lang ->
                                                        DropdownMenuItem(
                                                            text = { Text(lang.displayName) },
                                                            onClick = {
                                                                showLanguageMenu = false
                                                                viewModel.setLanguage(lang)
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    OrnamentalDiamondDivider()
                                }

                                if (!state.profile.setupComplete) {
                                    OnboardingWizard(
                                        profile = state.profile,
                                        signedInEmail = state.signedInEmail,
                                        isAuthLoading = state.isAuthLoading,
                                        onLanguageSelected = viewModel::setLanguage,
                                        onConnectGoogle = {
                                            viewModel.connectGoogleAccount(context, credentialManager)
                                        },
                                        onCompleteOnboarding = { completed ->
                                            viewModel.saveProfile(completed)
                                            viewModel.dismissStartupMercyDialog()
                                        },
                                        onCompleteOnboardingWithTrackers = { completed, trackers ->
                                            viewModel.completeOnboardingWithTrackers(completed, trackers)
                                        }
                                    )
                                } else {
                                    when (state.activeTab) {
                                        AppTab.HOME -> HomeScreen(
                                            profile = state.profile,
                                            today = state.today,
                                            todayEntry = state.todayEntry,
                                            entries = state.entries,
                                            addictionTrackers = state.addictionTrackers,
                                            journalCount = state.journalEntries.size,
                                            dailyVerse = state.dailyVerse,
                                            audioState = state.audioState,
                                            onNextDailyVerse = viewModel::nextDailyVerse,
                                            onSelectQari = viewModel::setQariVoice,
                                            onSelectSpeed = viewModel::setPlaybackSpeed,
                                            onSelectAudioMode = viewModel::setTilawatAudioMode,
                                            onToggleVerseAudio = viewModel::playVerseAudio,
                                            onToggleCheckInSlot = viewModel::toggleDailyCheckInSlot,
                                            onSaveEntry = { entry, msg -> viewModel.saveDailyEntry(entry, msg) },
                                            onProceedToIntentions = { viewModel.selectTab(AppTab.CHECKIN) },
                                            onGoToNight = { viewModel.selectTab(AppTab.NIGHT) },
                                            onOpenRelapseRecovery = {
                                                viewModel.selectTab(AppTab.NIGHT)
                                                viewModel.playRelapseRecoveryAudio()
                                            },
                                            onOpenPanicDua = viewModel::openPanicDuaDialog,
                                            onOpenSituations = { viewModel.selectTab(AppTab.SITUATIONS) },
                                            onOpenPriceOfAddiction = viewModel::openPriceOfAddiction,
                                            onOpenComebackStories = viewModel::openComebackStories,
                                            onOpenFightingFor = viewModel::openFightingFor,
                                            onOpenFutureLetters = viewModel::openFutureLetters,
                                            onOpenAddictionHub = viewModel::openAddictionHub,
                                            onCheckInAddictionClean = viewModel::checkInAddictionCleanToday,
                                            onOpenSpiritualHub = viewModel::openSpiritualHub,
                                            onOpenPrivateJournal = viewModel::openPrivateJournal,
                                            onOpenRuqyahHealing = viewModel::openRuqyahHealing,
                                            onShowMessage = viewModel::showFeedback
                                        )

                                        AppTab.QURAN -> QuranHadithScreen(
                                            selectedQari = state.profile.qariVoice,
                                            language = state.profile.appLanguage,
                                            selectedSurahNumber = state.selectedSurahNumber,
                                            surahContent = state.surahContent,
                                            isSurahLoading = state.isSurahLoading,
                                            selectedHadithBook = state.selectedHadithBook,
                                            currentHadith = state.currentHadith,
                                            isHadithLoading = state.isHadithLoading,
                                            audioState = state.audioState,
                                            onSelectQari = viewModel::setQariVoice,
                                            onSelectSpeed = viewModel::setPlaybackSpeed,
                                            onSelectSurah = { num -> viewModel.openSurah(num, state.profile.selectedQari) },
                                            onPlaySurahAll = { ayahs, tag -> viewModel.playSurahAyahsAudio(ayahs, tag) },
                                            onPlaySingleUrl = { url, tag -> viewModel.playDirectUrls(listOf(url), tag) },
                                            onStopAudio = viewModel::stopAudio,
                                            onSelectHadithBook = viewModel::selectHadithBook,
                                            onLoadRandomHadith = viewModel::loadRandomHadith,
                                            selectedAudioMode = state.profile.audioMode,
                                            onSelectAudioMode = viewModel::setTilawatAudioMode,
                                            onPlaySingleAyah = viewModel::playSingleAyahAudio,
                                            onOpenRuqyahHealing = viewModel::openRuqyahHealing
                                        )

                                        AppTab.SITUATIONS -> QuranSituationsScreen(
                                            language = state.profile.appLanguage,
                                            selectedQari = state.profile.qariVoice,
                                            audioState = state.audioState,
                                            savedVerses = state.savedVerses,
                                            exploredSituations = state.exploredSituations,
                                            aiSearchState = state.aiSituationSearchState,
                                            onSmartSearch = viewModel::searchSituationsWithAi,
                                            onClearSearch = viewModel::clearSituationSearch,
                                            onSelectQari = viewModel::setQariVoice,
                                            onSelectSpeed = viewModel::setPlaybackSpeed,
                                            onPlayAyahKeys = { keys, tag -> viewModel.playAyahKeysAudio(keys, tag) },
                                            onStopAudio = viewModel::stopAudio,
                                            onToggleSaveVerse = viewModel::toggleSaveVerse,
                                            onMarkSituationExplored = viewModel::recordSituationExplored,
                                            onOpenRelapseRecovery = {
                                                viewModel.selectTab(AppTab.NIGHT)
                                                viewModel.playRelapseRecoveryAudio()
                                            },
                                            onShowMessage = viewModel::showFeedback,
                                            selectedAudioMode = state.profile.audioMode,
                                            onSelectAudioMode = viewModel::setTilawatAudioMode
                                        )

                                        AppTab.CHECKIN -> DailyJourneySection(
                                            profile = state.profile,
                                            entry = state.todayEntry,
                                            today = state.today,
                                            aiGuidance = state.aiGuidance,
                                            isAiLoading = state.isAiLoading,
                                            aiGuidanceError = state.aiGuidanceError,
                                            onAskAiGuidance = viewModel::requestAiGuidance,
                                            onSave = { entry -> viewModel.saveDailyEntry(entry) }
                                        )

                                        AppTab.NIGHT -> NightScreen(
                                            profile = state.profile,
                                            today = state.today,
                                            entry = state.todayEntry,
                                            audioState = state.audioState,
                                            onPlaySurahAudio = viewModel::playSurahAudio,
                                            onPlayVerseAudio = viewModel::playVerseAudio,
                                            onPlayAyahKeysAudio = { keys, tag -> viewModel.playAyahKeysAudio(keys, tag) },
                                            onSelectSpeed = viewModel::setPlaybackSpeed,
                                            onSelectAudioMode = viewModel::setTilawatAudioMode,
                                            onStopAudio = viewModel::stopAudio,
                                            onCompleteNight = { heardSeconds, relapseToday, customStart, customSleep, customMot ->
                                                viewModel.completeNightTilawat(
                                                    currentProfile = state.profile,
                                                    baseEntry = state.todayEntry ?: DailyEntry(date = state.today),
                                                    heardSeconds = heardSeconds,
                                                    relapseToday = relapseToday,
                                                    customRestartStart = customStart,
                                                    customRestartSleepTime = customSleep,
                                                    customRestartMotivation = customMot
                                                )
                                            }
                                        )

                                        AppTab.HISTORY -> HistoryScreen(
                                            entries = state.entries,
                                            language = state.profile.appLanguage,
                                            relapseCount = state.profile.relapseCount
                                        )

                                        AppTab.SETTINGS -> SettingsScreen(
                                            profile = state.profile,
                                            onboarding = false,
                                            signedInEmail = state.signedInEmail,
                                            isAuthLoading = state.isAuthLoading,
                                            onConnectGoogle = {
                                                viewModel.connectGoogleAccount(context, credentialManager)
                                            },
                                            onSyncNow = viewModel::syncCloudNow,
                                            onSignOut = { viewModel.signOutGoogle(credentialManager) },
                                            onSave = { updated -> viewModel.saveProfile(updated) },
                                            onResetHistory = viewModel::resetChallengeHistory,
                                            onExportCsv = viewModel::exportCsvToUri,
                                            onExportJson = viewModel::exportJsonToUri,
                                            onImportJson = viewModel::importJsonFromUri,
                                            onGetBackupJson = viewModel::getBackupJsonString,
                                            onImportBackupText = viewModel::importBackupRawText,
                                            onEnablePinLock = viewModel::enablePinLock,
                                            onDisableAppLock = viewModel::disableAppLock,
                                            onToggleReducedMotion = viewModel::setReducedMotion,
                                            onOpenPrivateJournal = viewModel::openPrivateJournal,
                                            onDeleteAllRecoveryData = viewModel::wipeAllPersonalRecoveryData,
                                            onShowMessage = viewModel::showFeedback
                                        )
                                    }
                                }

                                PrayerFooter(
                                    onCopiedEmail = {
                                        viewModel.showFeedback("Email copy ho gaya: osamaali270@gmail.com")
                                    }
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun JannatBottomBar(
    activeTab: AppTab,
    copy: AppCopy,
    onSelectTab: (AppTab) -> Unit
) {
    val palette = LocalJannatPalette.current
    val navTabs = listOf(
        AppTab.HOME,
        AppTab.QURAN,
        AppTab.SITUATIONS,
        AppTab.CHECKIN,
        AppTab.NIGHT,
        AppTab.HISTORY
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = if (palette.isDark) Color(0xEC06131A) else palette.cardBg.copy(alpha = 0.97f),
            border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.48f)),
            shadowElevation = if (palette.isDark) 0.dp else 6.dp,
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navTabs.forEach { tab ->
                    val selected = tab == activeTab
                    val (selectedIcon, unselectedIcon, localizedLabel) = when (tab) {
                        AppTab.HOME -> Triple(Icons.Rounded.Home, Icons.Outlined.Home, copy.tabHome)
                        AppTab.QURAN -> Triple(Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, copy.tabQuran)
                        AppTab.SITUATIONS -> Triple(Icons.Rounded.Spa, Icons.Outlined.Spa, copy.tabSituations)
                        AppTab.CHECKIN -> Triple(Icons.Rounded.EditNote, Icons.Outlined.EditNote, copy.tabCheckin)
                        AppTab.NIGHT -> Triple(Icons.Rounded.NightsStay, Icons.Outlined.NightsStay, copy.tabNight)
                        AppTab.HISTORY -> Triple(Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, copy.tabHistory)
                        AppTab.SETTINGS -> Triple(Icons.Rounded.Settings, Icons.Outlined.Settings, copy.tabSettings)
                    }
                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) {
                            if (palette.isDark) palette.emeraldAccent.copy(alpha = 0.16f) else palette.goldContainer
                        } else Color.Transparent,
                        border = if (selected) BorderStroke(1.dp, palette.emeraldAccent.copy(alpha = 0.65f)) else null,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_tab_${tab.routeKey}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = if (selected) selectedIcon else unselectedIcon,
                                contentDescription = localizedLabel,
                                tint = if (selected) palette.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = localizedLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (selected) palette.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 14.dp, height = 2.5.dp)
                                        .clip(CircleShape)
                                        .background(palette.emeraldAccent)
                                )
                            } else {
                                Spacer(modifier = Modifier.height(2.5.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun JannatOnboardingPreview() {
    JannatKiTarafTheme(darkTheme = true) {
        IslamicPatternBackground {
            Column(modifier = Modifier.padding(16.dp)) {
                OnboardingWizard(
                    profile = Profile(),
                    signedInEmail = null,
                    isAuthLoading = false,
                    onLanguageSelected = {},
                    onConnectGoogle = {},
                    onCompleteOnboarding = {}
                )
            }
        }
    }
}

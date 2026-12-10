package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.AppLanguage
import com.example.data.AppShareConfig
import com.example.data.ChastityHadith
import com.example.data.ComebackStoriesLibrary
import com.example.data.DailyChastityHadiths
import com.example.data.DailyEntry
import com.example.data.FightingForLibrary
import com.example.data.FutureLetterCopy
import com.example.data.Profile
import com.example.data.QariVoice
import com.example.data.RememberAllahOption
import com.example.data.SpiritualVerses
import com.example.data.TilawatAudioMode
import com.example.data.UserAddictionTracker
import com.example.data.VerseGuidance
import com.example.data.computeLifeStats
import com.example.data.localizedCopy
import com.example.data.relapseFreeDays
import com.example.notifications.NightReminderReceiver
import com.example.notifications.PanicWidgetProvider
import com.example.notifications.ReminderScheduler
import com.example.ui.components.AnimatedLifeGauge
import com.example.ui.components.AnimatedTasbihRing
import com.example.ui.components.CircularGlowBadgeIcon
import com.example.ui.components.DailyProgressReportCard
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.HabitAnalyticsInsightsCard
import com.example.ui.components.JannatSectionCard
import com.example.ui.components.LiveStreakHeroCard
import com.example.ui.components.OrnamentalDiamondDivider
import com.example.ui.components.PlaybackSpeedBar
import com.example.ui.components.TilawatAudioModeBar
import com.example.ui.components.VerseGuidanceCard
import com.example.ui.theme.AlabasterCream
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.MidnightEmerald
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    profile: Profile,
    today: String,
    todayEntry: DailyEntry?,
    entries: List<DailyEntry> = emptyList(),
    addictionTrackers: List<UserAddictionTracker> = emptyList(),
    journalCount: Int = 0,
    dailyVerse: VerseGuidance,
    audioState: AudioPlaybackState,
    onNextDailyVerse: () -> Unit,
    onSelectQari: (QariVoice) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onSelectAudioMode: (TilawatAudioMode) -> Unit = {},
    onToggleVerseAudio: (VerseGuidance, String) -> Unit,
    onToggleCheckInSlot: (String) -> Unit,
    onSaveEntry: (DailyEntry, String?) -> Unit,
    onProceedToIntentions: () -> Unit,
    onGoToNight: () -> Unit,
    onOpenRelapseRecovery: () -> Unit,
    onOpenPanicDua: () -> Unit,
    onOpenSituations: () -> Unit = {},
    onOpenPriceOfAddiction: () -> Unit = {},
    onOpenComebackStories: () -> Unit = {},
    onOpenFightingFor: () -> Unit = {},
    onOpenFutureLetters: () -> Unit = {},
    onOpenAddictionHub: () -> Unit = {},
    onCheckInAddictionClean: (String) -> Unit = {},
    onOpenSpiritualHub: () -> Unit = {},
    onOpenPrivateJournal: () -> Unit = {},
    onOpenRuqyahHealing: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val context = LocalContext.current
    val copy = localizedCopy(profile.appLanguage)
    val stats = computeLifeStats(profile, today)
    val cleanDays = relapseFreeDays(profile, today)
    val haptic = LocalHapticFeedback.current

    var hasNotifPerm by remember {
        mutableStateOf(NightReminderReceiver.hasNotificationPermission(context))
    }
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
        if (granted) {
            ReminderScheduler.scheduleOrCancel(context, profile, todayEntry?.nightDone != null)
        }
    }

    var selectedRememberOpt by remember(today, todayEntry?.rememberAllahOption) {
        mutableStateOf(
            RememberAllahOption.entries.firstOrNull { it.key == todayEntry?.rememberAllahOption }
        )
    }

    var selectedZikr by remember(today, todayEntry?.selectedZikr, profile.azkar) {
        mutableStateOf(
            todayEntry?.selectedZikr?.takeIf { it.isNotBlank() }
                ?: profile.azkar.firstOrNull()
                ?: "Astagfirullah"
        )
    }
    var tasbihTarget by remember(today, todayEntry?.tasbihTarget) {
        mutableIntStateOf(todayEntry?.tasbihTarget ?: 100)
    }
    var tasbihCount by remember(today, todayEntry?.tasbihCount) {
        mutableIntStateOf(todayEntry?.tasbihCount ?: 0)
    }
    var astagfirullahCount by remember(today, todayEntry?.astagfirullahCount) {
        mutableIntStateOf(todayEntry?.astagfirullahCount ?: 0)
    }
    var multipleZikarMode by remember { mutableStateOf(true) }
    var showJannatStepDialog by remember { mutableStateOf(false) }

    val dailyHadithBaseIdx = remember(today) { DailyChastityHadiths.dailyIndexForDate(today) }
    var hadithOffset by remember(today) { mutableIntStateOf(0) }
    val activeHadith = DailyChastityHadiths.items[
        (dailyHadithBaseIdx + hadithOffset).mod(DailyChastityHadiths.items.size)
    ]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Notification Permission Banner if not yet granted on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && profile.remindersEnabled && !hasNotifPerm) {
            JannatSectionCard(
                accentBorderColor = palette.goldAccent,
                containerColor = palette.goldContainer.copy(alpha = 0.85f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = palette.goldAccent
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rozana 12+ Quranic Notifications Band Hain",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.goldAccent
                        )
                        Text(
                            text = "Quran ki ayat aur raat ke alarm ke liye notification ki ijazat dein.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    OutlinedButton(
                        onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        border = BorderStroke(1.dp, palette.goldAccent)
                    ) {
                        Text("Ijazat Dein", style = MaterialTheme.typography.labelSmall, color = palette.goldAccent)
                    }
                }
            }
        }

        // 1. Live Animated Dual-Ring Streak Hero + Compact Panic Dua Pill
        LiveStreakHeroCard(
            profile = profile,
            challengeDay = stats.day,
            relapseFreeDays = cleanDays,
            onOpenRelapse = onOpenRelapseRecovery,
            onOpenPanic = onOpenPanicDua
        )

        // 3. Mockup #1 Daily Stats Strip (3 Glowing Circular Icon Cards)
        val completedAzkarCount = todayEntry?.completedAzkar?.size ?: 0
        val dailyPct = todayEntry?.dailyProgressPercent() ?: 0
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "✦ DAILY STATS",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.goldAccent,
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold
                )
                OrnamentalDiamondDivider(modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CelestialMiniStatCard(
                    icon = Icons.Rounded.AutoStories,
                    title = "AYAHS READ",
                    value = "${dailyVerse.ayahKeys.size.coerceAtLeast(3)}",
                    subtitle = "ACTIVE PASSAGE",
                    accent = palette.goldAccent,
                    modifier = Modifier.weight(1f)
                )
                CelestialMiniStatCard(
                    icon = Icons.Rounded.VolunteerActivism,
                    title = "AZKAAR DONE",
                    value = "$completedAzkarCount",
                    subtitle = "TODAY",
                    accent = palette.emeraldAccent,
                    modifier = Modifier.weight(1f)
                )
                CelestialMiniStatCard(
                    icon = Icons.Rounded.Star,
                    title = "DAILY GOAL",
                    value = "$dailyPct%",
                    subtitle = "TODAY",
                    accent = palette.tealAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3B. Multi-Addiction Recovery Dashboard Card & Islamic Spiritual / Private Journal Strip
        MultiAddictionDashboardCard(
            today = today,
            trackers = addictionTrackers,
            onCheckInClean = onCheckInAddictionClean,
            onOpenHub = onOpenAddictionHub
        )

        SpiritualAndJournalStrip(
            todayEntry = todayEntry,
            journalCount = journalCount,
            onOpenSpiritualHub = onOpenSpiritualHub,
            onOpenPrivateJournal = onOpenPrivateJournal
        )

        // 4. Daily Rotating Chastity Hadith & Basharat Banner
        DailyChastityHadithBanner(
            hadith = activeHadith,
            language = profile.appLanguage,
            onNextHadith = { hadithOffset += 1 }
        )

        // 4B. THE PRICE OF ADDICTION — Full-Screen Cinematic Vertical Story Experience Launcher
        PriceOfAddictionLauncherCard(
            onOpen = onOpenPriceOfAddiction
        )

        // 4C. THE COMEBACK STORIES — Real Verified Recovery Biographies & Quotes
        ComebackStoriesLauncherCard(
            language = profile.appLanguage,
            onOpen = onOpenComebackStories
        )

        // 4D. WHAT ARE YOU FIGHTING FOR? — Positive Future Cinematic Story Experience
        FightingForLauncherCard(
            language = profile.appLanguage,
            onOpen = onOpenFightingFor
        )

        // 4E. LETTER TO MY FUTURE FAMILY — Private Letters & Personal Commitments Sanctuary
        FutureLetterLauncherCard(
            language = profile.appLanguage,
            onOpen = onOpenFutureLetters
        )

        // 4F. QURANIC HEALING & RUQYAH — Authentic Healing Passages, 7 Sahih Duas & 12 Situations
        RuqyahHealingLauncherCard(
            language = profile.appLanguage,
            onOpen = onOpenRuqyahHealing
        )

        // 1A. Futuristic "Quran for Every Situation" & Invite a Friend Quick Launchers
        Surface(
            onClick = onOpenSituations,
            shape = RoundedCornerShape(20.dp),
            color = palette.cardElevatedBg,
            border = BorderStroke(1.2.dp, palette.goldAccent.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_open_situations_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                palette.tealContainer.copy(alpha = 0.7f),
                                palette.cardElevatedBg,
                                palette.goldContainer.copy(alpha = 0.5f)
                            )
                        )
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Spa,
                    contentDescription = null,
                    tint = palette.goldAccent,
                    modifier = Modifier.size(30.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = copy.situationsTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = copy.situationsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        OutlinedButton(
            onClick = {
                val ok = AppShareConfig.shareInvite(context, profile.appLanguage)
                if (!ok) onShowMessage(AppShareConfig.SHARED_APP_URL)
            },
            border = BorderStroke(1.dp, palette.emeraldAccent.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("home_invite_friend_button")
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, tint = palette.emeraldAccent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(copy.inviteFriendLabel, color = palette.emeraldAccent, fontWeight = FontWeight.Bold)
        }

        // 1B. Always-Available Mobile Home Screen Panic Widget & Lock-Screen Notification Shield
        JannatSectionCard(
            elevated = true,
            accentBorderColor = palette.crimsonAccent.copy(alpha = 0.5f),
            modifier = Modifier.testTag("home_pin_panic_widget_card")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = palette.crimsonAccent
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Phone Home Screen Panic Button (App Band Ho Tab Bhi)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Apne mobile ki Home Screen par widget add karein ya Notification Bar par hamesha mojood Panic Shield chalu rakhein.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val requested = PanicWidgetProvider.pinToHomeScreen(context)
                        onShowMessage(
                            if (requested) {
                                "Phone Home Screen par 'Panic Shield' widget add karein!"
                            } else {
                                "Mobile Home Screen par long-press karke Widgets -> Jannat Ki Taraf -> PANIC SHIELD add karein."
                            }
                        )
                    },
                    border = BorderStroke(1.dp, palette.crimsonAccent),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_pin_panic_widget_btn")
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, tint = palette.crimsonAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Home Widget", style = MaterialTheme.typography.labelSmall, color = palette.crimsonAccent)
                }
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPerm) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            val ok = NightReminderReceiver.showPersistentPanicShieldNotification(context, profile.name)
                            onShowMessage(
                                if (ok) "Always-On Panic Shield notification bar & lock screen par chalu hai!"
                                else "Notification ki ijazat chahiye."
                            )
                        }
                    },
                    border = BorderStroke(1.dp, palette.cobaltAccent),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_always_on_shield_btn")
                ) {
                    Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = palette.cobaltAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Always-On Bar", style = MaterialTheme.typography.labelSmall, color = palette.cobaltAccent)
                }
            }
        }

        // 2. Daily Progress Report (Morning -> Night 0% to 100%)
        DailyProgressReportCard(
            challengeDay = stats.day,
            entry = todayEntry,
            onToggleSlot = onToggleCheckInSlot,
            onGoToNight = onGoToNight
        )

        // 2B. Screenshot-inspired Habit Analytics Insights Card (Day / Week Bar Chart & Balance)
        HabitAnalyticsInsightsCard(
            challengeDay = stats.day,
            todayEntry = todayEntry,
            entries = entries,
            bestStreakDays = max(profile.bestStreakDays, cleanDays),
            attemptCount = profile.attemptCount,
            relapseCount = profile.relapseCount,
            totalAzkarCount = profile.azkar.size
        )

        // 3. Life Stats Grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    icon = Icons.Rounded.HourglassBottom,
                    label = copy.ageLabel,
                    value = "${stats.age}",
                    accent = palette.goldAccent,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Rounded.Favorite,
                    label = copy.expectedLifeLabel,
                    value = "${profile.expectedLife}",
                    accent = palette.emeraldAccent,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    icon = Icons.Rounded.Timeline,
                    label = copy.yearsWastedLabel,
                    value = "${stats.wasted} yrs",
                    accent = palette.crimsonAccent,
                    showSparkline = true,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Rounded.AutoAwesome,
                    label = copy.yearsLeftLabel,
                    value = "${stats.remaining} yrs",
                    accent = palette.tealAccent,
                    showSparkline = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    icon = Icons.Rounded.CalendarMonth,
                    label = copy.challengeDayLabel,
                    value = "Day ${stats.day} (${max(0, stats.day - 1)}d)",
                    accent = palette.goldAccent,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    icon = Icons.Rounded.Replay,
                    label = "Relapses",
                    value = "${profile.relapseCount}x",
                    accent = palette.violetAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Animated Circular Life Gauge
        JannatSectionCard(
            elevated = true,
            accentBorderColor = palette.tealAccent.copy(alpha = 0.6f)
        ) {
            AnimatedLifeGauge(
                wastedYears = stats.wasted,
                remainingYears = stats.remaining,
                dozakhPct = stats.dozakhPct,
                jannatPct = stats.jannatPct,
                wastedLabel = copy.dozakhNearPctLabel,
                remainingLabel = copy.jannatChancePctLabel,
                quoteText = copy.homeLifeQuote
            )
            Text(
                text = copy.accountNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = copy.expectedLifeExplanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                lineHeight = 18.sp,
                modifier = Modifier.testTag("home_expected_life_note")
            )
        }

        // 6. "Did You Remember Allah Today?"
        JannatSectionCard(accentBorderColor = palette.emeraldAccent.copy(alpha = 0.55f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolunteerActivism,
                    contentDescription = null,
                    tint = palette.goldAccent
                )
                Text(
                    text = copy.rememberAllahQuestion,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = listOf(
                    RememberAllahOption.REMEMBERED to copy.optRemembered,
                    RememberAllahOption.REMEMBER_NOW to copy.optRememberNow,
                    RememberAllahOption.REMEMBERED_AND_DUA to copy.optRememberedDua
                )
                options.forEach { (option, label) ->
                    val selected = selectedRememberOpt == option
                    Surface(
                        onClick = {
                            selectedRememberOpt = option
                            val base = todayEntry ?: DailyEntry(date = today)
                            onSaveEntry(
                                base.copy(
                                    date = today,
                                    rememberAllahOption = option.key,
                                    rememberedAllah = label
                                ),
                                null
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) palette.tealContainer else palette.cardBg,
                        border = BorderStroke(1.dp, if (selected) palette.emeraldAccent else palette.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("remember_opt_${option.key}")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (selected) palette.emeraldAccent else MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = selectedRememberOpt != null) {
                selectedRememberOpt?.let { opt ->
                    val matchedVerse = SpiritualVerses.verseForRememberOption(opt, stats.day)
                    VerseGuidanceCard(
                        verse = matchedVerse,
                        language = profile.appLanguage,
                        badgeTitle = "Allah ka Paigham",
                        accentColor = palette.emeraldAccent,
                        isAudioPlaying = audioState.isPlaying && audioState.activeTag == "remember_verse",
                        isAudioBuffering = audioState.isBuffering && audioState.activeTag == "remember_verse",
                        onToggleAudio = { onToggleVerseAudio(matchedVerse, "remember_verse") }
                    )
                }
            }
        }

        // 6B. Complete 3+ Consecutive Ayah Daily Quran Passage (Directly Above Tasbih Counter)
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("home_quran_passage_section")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${copy.dailyVerseTitle} (${profile.qariVoice.shortName})",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.goldAccent
                )
                OutlinedButton(
                    onClick = onNextDailyVerse,
                    border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.7f)),
                    modifier = Modifier.testTag("home_next_3ayah_passage_btn")
                ) {
                    Text("3+ Ayahs Badlein", style = MaterialTheme.typography.labelSmall, color = palette.goldAccent)
                }
            }
            VerseGuidanceCard(
                verse = dailyVerse,
                language = profile.appLanguage,
                accentColor = palette.goldAccent,
                backgroundImageRes = R.drawable.img_hero_crescent,
                isAudioPlaying = audioState.isPlaying && audioState.activeTag == "daily_verse",
                isAudioBuffering = audioState.isBuffering && audioState.activeTag == "daily_verse",
                onToggleAudio = { onToggleVerseAudio(dailyVerse, "daily_verse") }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QariVoice.entries.forEach { voice ->
                    FilterChip(
                        selected = profile.qariVoice == voice,
                        onClick = { onSelectQari(voice) },
                        label = { Text(voice.shortName, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.goldContainer,
                            selectedLabelColor = palette.goldAccent
                        )
                    )
                }
            }
            PlaybackSpeedBar(
                currentSpeed = audioState.playbackSpeed,
                onSelectSpeed = onSelectSpeed
            )
            TilawatAudioModeBar(
                currentMode = profile.audioMode,
                language = profile.appLanguage,
                onSelectMode = onSelectAudioMode
            )
        }

        // 7. Enhanced Animated Tasbih Counter with Multiple Zikar Support
        val completedAzkarList = todayEntry?.completedAzkar.orEmpty()
        JannatSectionCard(
            elevated = true,
            accentBorderColor = palette.goldAccent.copy(alpha = 0.65f),
            modifier = Modifier.testTag("home_tasbih_section_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = copy.tasbihTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldAccent
                    )
                    Text(
                        text = "Aaj ${completedAzkarList.size} Zikar Mukammal · Multiple Zikar Chunein",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.emeraldAccent
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterChip(
                        selected = multipleZikarMode,
                        onClick = { multipleZikarMode = !multipleZikarMode },
                        label = {
                            Text(
                                text = if (multipleZikarMode) "Multi-Zikr ✓" else "Single",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.tealContainer,
                            selectedLabelColor = palette.emeraldAccent
                        ),
                        modifier = Modifier.testTag("tasbih_multiple_zikar_toggle")
                    )
                    IconButton(
                        onClick = {
                            tasbihCount = 0
                            val base = todayEntry ?: DailyEntry(date = today)
                            onSaveEntry(base.copy(date = today, tasbihCount = 0), null)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Reset Tasbih",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                profile.azkar.forEach { zikr ->
                    val isDoneToday = zikr in completedAzkarList
                    FilterChip(
                        selected = selectedZikr == zikr,
                        onClick = {
                            selectedZikr = zikr
                            tasbihCount = 0
                        },
                        leadingIcon = if (isDoneToday) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = palette.emeraldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        label = { Text(zikr, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.goldContainer,
                            selectedLabelColor = palette.goldAccent
                        ),
                        modifier = Modifier.testTag("tasbih_zikr_chip_$zikr")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${copy.tasbihTargetLabel}:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                listOf(33, 100, 1000).forEach { tgt ->
                    FilterChip(
                        selected = tasbihTarget == tgt,
                        onClick = { tasbihTarget = tgt },
                        label = { Text("$tgt") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.tealContainer,
                            selectedLabelColor = palette.emeraldAccent
                        )
                    )
                }
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedTasbihRing(
                    count = tasbihCount,
                    target = tasbihTarget,
                    zikrName = selectedZikr,
                    onTapBead = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val nextCount = tasbihCount + 1
                        tasbihCount = nextCount
                        if (selectedZikr.contains("astag", ignoreCase = true)) {
                            astagfirullahCount += 1
                        }
                        val base = todayEntry ?: DailyEntry(date = today)
                        val updatedAzkar = if (nextCount >= tasbihTarget) {
                            (base.completedAzkar + selectedZikr).distinct()
                        } else {
                            base.completedAzkar
                        }
                        onSaveEntry(
                            base.copy(
                                date = today,
                                selectedZikr = selectedZikr,
                                tasbihTarget = tasbihTarget,
                                tasbihCount = nextCount,
                                astagfirullahCount = astagfirullahCount,
                                completedAzkar = updatedAzkar
                            ),
                            null
                        )
                        if (nextCount == tasbihTarget) {
                            showJannatStepDialog = true
                        }
                    }
                )
            }

            Text(
                text = "Tap the bead ring to recite · Astagfirullah: $astagfirullahCount · Completed Azkaar: ${completedAzkarList.size}/${profile.azkar.size}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Extra bottom padding so floating bottom nav & compact Panic FAB never overlap Tasbih card
        Spacer(modifier = Modifier.height(84.dp))
    }

    if (showJannatStepDialog) {
        val completedList = todayEntry?.completedAzkar.orEmpty()
        val nextIncompleteZikr = profile.azkar.firstOrNull { it != selectedZikr && it !in completedList }
            ?: profile.azkar.firstOrNull { it != selectedZikr }
            ?: selectedZikr

        AlertDialog(
            onDismissRequest = { showJannatStepDialog = false },
            containerColor = palette.cardElevatedBg,
            title = {
                Text(
                    text = "MashaAllah! $selectedZikr Mukammal!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.goldAccent
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = copy.tasbihCompleteTitle(profile.name.ifBlank { "Dost" }),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Aap mazeed doosre azkaar bhi mukammal kar sakte hain ya aglay marhale par barh sakte hain.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.emeraldAccent
                    )
                }
            },
            confirmButton = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (multipleZikarMode) {
                        OutlinedButton(
                            onClick = {
                                showJannatStepDialog = false
                                selectedZikr = nextIncompleteZikr
                                tasbihCount = 0
                                val base = todayEntry ?: DailyEntry(date = today)
                                onSaveEntry(
                                    base.copy(
                                        date = today,
                                        selectedZikr = nextIncompleteZikr,
                                        tasbihCount = 0
                                    ),
                                    "Ab '$nextIncompleteZikr' shuru karein (Multiple Zikar)"
                                )
                            },
                            border = BorderStroke(1.5.dp, palette.emeraldAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("tasbih_next_zikr_button")
                        ) {
                            Text(
                                text = "Doosra Zikr Chunein ($nextIncompleteZikr)",
                                color = palette.emeraldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    GoldPrimaryButton(
                        text = copy.tasbihCompleteYes,
                        onClick = {
                            showJannatStepDialog = false
                            onProceedToIntentions()
                        },
                        modifier = Modifier.testTag("jannat_step_yes_button")
                    )
                }
            }
        )
    }
}

@Composable
private fun DailyChastityHadithBanner(
    hadith: ChastityHadith,
    language: AppLanguage,
    onNextHadith: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "hadith_banner_shimmer")
    val borderGlow by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hadith_border_alpha"
    )

    Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, LuminousGold.copy(alpha = borderGlow)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_top_chastity_hadith_banner")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hadith_paradise_banner_1796550979395),
                contentDescription = "Jannat Paradise Islamic Hadith Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MidnightEmerald.copy(alpha = 0.72f),
                                MidnightEmerald.copy(alpha = 0.92f)
                            )
                        )
                    )
            )
            AnimatedContent(
                targetState = hadith,
                transitionSpec = {
                    (fadeIn(tween(300)) + scaleIn(initialScale = 0.97f)) togetherWith fadeOut(tween(180))
                },
                label = "hadith_banner_anim"
            ) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LuminousGold.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, LuminousGold)
                        ) {
                            Text(
                                text = "✦ ${item.basharatBadge}",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuminousGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            onClick = onNextHadith,
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.6f)),
                            modifier = Modifier.testTag("home_top_hadith_next_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Next Chastity Hadith",
                                    tint = LuminousGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Nayi Basharat",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuminousGold
                                )
                            }
                        }
                    }

                    Text(
                        text = "${item.narrator} · ${item.reference}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AlabasterCream.copy(alpha = 0.85f)
                    )

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = item.arabic,
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            lineHeight = 35.sp,
                            color = LuminousGold,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = item.urdu,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 25.sp,
                            color = AlabasterCream,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (language != AppLanguage.URDU && language != AppLanguage.ARABIC) {
                        Text(
                            text = when (language) {
                                AppLanguage.ENGLISH, AppLanguage.SPANISH -> item.english
                                else -> item.romanUrdu
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = AlabasterCream.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    showSparkline: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val sparkTransition = rememberInfiniteTransition(label = "stat_spark_$label")
    val sparkPhase by sparkTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stat_spark_phase"
    )
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = if (palette.isDark) 0.dp else 2.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularGlowBadgeIcon(
                    icon = icon,
                    accentColor = accent,
                    badgeSize = 36.dp,
                    iconSize = 18.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleLarge,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (showSparkline) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                ) {
                    val points = listOf(
                        0.0f to 0.85f,
                        0.18f to 0.62f,
                        0.36f to (0.70f - sparkPhase * 0.06f),
                        0.55f to 0.48f,
                        0.76f to (0.34f - sparkPhase * 0.05f),
                        1.0f to 0.14f
                    )
                    val linePath = Path()
                    val fillPath = Path()
                    points.forEachIndexed { index, (fx, fy) ->
                        val px = fx * size.width
                        val py = fy * size.height
                        if (index == 0) {
                            linePath.moveTo(px, py)
                            fillPath.moveTo(px, size.height)
                            fillPath.lineTo(px, py)
                        } else {
                            val (prevFx, prevFy) = points[index - 1]
                            val prevX = prevFx * size.width
                            val prevY = prevFy * size.height
                            val midX = (prevX + px) / 2f
                            linePath.cubicTo(midX, prevY, midX, py, px, py)
                            fillPath.cubicTo(midX, prevY, midX, py, px, py)
                        }
                    }
                    fillPath.lineTo(size.width, size.height)
                    fillPath.close()
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(accent.copy(alpha = 0.24f), Color.Transparent)
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = accent,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}

@Composable
private fun CelestialMiniStatCard(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardElevatedBg),
        border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.42f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CircularGlowBadgeIcon(
                icon = icon,
                accentColor = accent,
                badgeSize = 36.dp,
                iconSize = 18.dp
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.7.sp,
                maxLines = 1
            )
            Text(
                text = value,
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 24.sp,
                color = palette.goldAccent,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = palette.emeraldAccent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PriceOfAddictionLauncherCard(
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "poa_launcher_glow")
    val glowPulse by transition.animateFloat(
        initialValue = 0.48f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "poa_border_alpha"
    )
    val cyanAccent = Color(0xFF00F0FF)
    val violetAccent = Color(0xFFA78BFA)

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.horizontalGradient(
                listOf(cyanAccent.copy(alpha = glowPulse), violetAccent.copy(alpha = glowPulse))
            )
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_open_price_of_addiction_btn")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_poa_two_futures),
                contentDescription = "The Price of Addiction Stories",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF03050A).copy(alpha = 0.93f),
                                Color(0xFF081024).copy(alpha = 0.84f),
                                Color(0xFF03050A).copy(alpha = 0.68f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = cyanAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, cyanAccent.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "10 CINEMATIC STORIES · AUTO-SWIPE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = cyanAccent,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = com.example.data.PriceOfAddictionLibrary.FEATURE_NAME,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF8FAFC)
                    )
                    Text(
                        text = com.example.data.PriceOfAddictionLibrary.TAGLINE,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = cyanAccent.copy(alpha = 0.18f),
                    border = BorderStroke(1.2.dp, cyanAccent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = "Watch Stories",
                            tint = cyanAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Watch",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComebackStoriesLauncherCard(
    language: AppLanguage,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "cb_launcher_glow")
    val glowPulse by transition.animateFloat(
        initialValue = 0.50f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cb_border_alpha"
    )
    val goldAccent = Color(0xFFE6C27A)
    val emeraldAccent = Color(0xFF34D399)

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.horizontalGradient(
                listOf(goldAccent.copy(alpha = glowPulse), emeraldAccent.copy(alpha = glowPulse))
            )
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_open_comeback_stories_btn")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF060B18),
                            Color(0xFF101D36),
                            Color(0xFF0B2228)
                        )
                    )
                )
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = goldAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.72f))
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "100 سچی واپسی کی کہانیاں · 70 مسلم، 30 عالمی"
                            AppLanguage.ROMAN_URDU -> "100 REAL STORIES · 70 MUSLIM, 30 GLOBAL"
                            else -> "100 REAL STORIES · 70 MUSLIM & 30 GLOBAL"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = goldAccent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = ComebackStoriesLibrary.featureName.get(language),
                    fontFamily = PlayfairDisplayFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF8FAFC)
                )
                Text(
                    text = ComebackStoriesLibrary.tagline.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1)
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = goldAccent.copy(alpha = 0.18f),
                border = BorderStroke(1.2.dp, goldAccent)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Read Comeback Stories",
                        tint = goldAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "پڑھیں"
                            AppLanguage.ROMAN_URDU -> "Parhein"
                            else -> "Read"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FightingForLauncherCard(
    language: AppLanguage,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "fyf_launcher_glow")
    val glowPulse by transition.animateFloat(
        initialValue = 0.48f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fyf_border_alpha"
    )
    val emeraldAccent = Color(0xFF34D399)
    val cyanAccent = Color(0xFF00F0FF)

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.horizontalGradient(
                listOf(emeraldAccent.copy(alpha = glowPulse), cyanAccent.copy(alpha = glowPulse))
            )
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_open_fighting_for_btn")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_fyf_family_home_1796644644952),
                contentDescription = "What Are You Fighting For Stories",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF030712).copy(alpha = 0.94f),
                                Color(0xFF081A2B).copy(alpha = 0.85f),
                                Color(0xFF030712).copy(alpha = 0.68f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = emeraldAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, emeraldAccent.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.URDU -> "6 روشن ابواب · خودکار کہانی"
                                AppLanguage.ROMAN_URDU -> "6 FUTURE CHAPTERS · AUTO-SWIPE"
                                else -> "6 FUTURE CHAPTERS · AUTO-SWIPE"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = emeraldAccent,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = FightingForLibrary.featureName.get(language),
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF8FAFC)
                    )
                    Text(
                        text = FightingForLibrary.tagline.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = emeraldAccent.copy(alpha = 0.18f),
                    border = BorderStroke(1.2.dp, emeraldAccent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = "Watch What Are You Fighting For",
                            tint = emeraldAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = when (language) {
                                AppLanguage.URDU -> "دیکھیں"
                                AppLanguage.ROMAN_URDU -> "Dekhein"
                                else -> "Watch"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FutureLetterLauncherCard(
    language: AppLanguage,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cyanAccent = Color(0xFF00F0FF)
    val goldAccent = Color(0xFFE6C27A)

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.3.dp, goldAccent.copy(alpha = 0.62f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_open_future_letter_btn")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF060E1C),
                            Color(0xFF0E1B33),
                            Color(0xFF171429)
                        )
                    )
                )
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = cyanAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, cyanAccent.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "نجی خطوط اور ذاتی عہد"
                            AppLanguage.ROMAN_URDU -> "PRIVATE LETTERS & COMMITMENTS"
                            else -> "PRIVATE SANCTUARY · COMMITMENTS"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = cyanAccent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = FutureLetterCopy.featureTitle.get(language),
                    fontFamily = PlayfairDisplayFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF8FAFC)
                )
                Text(
                    text = FutureLetterCopy.featureSubtitle.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1)
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = goldAccent.copy(alpha = 0.16f),
                border = BorderStroke(1.2.dp, goldAccent)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = "Write Private Letter",
                        tint = goldAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "لکھیں"
                            AppLanguage.ROMAN_URDU -> "Likhein"
                            else -> "Write"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun RuqyahHealingLauncherCard(
    language: AppLanguage,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val emeraldAccent = Color(0xFF34D399)
    val goldAccent = Color(0xFFE6C27A)

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.4.dp, emeraldAccent.copy(alpha = 0.72f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_open_ruqyah_btn")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_ruqyah_hero_1796886498919),
                contentDescription = "Quranic Healing and Ruqyah",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF03110F).copy(alpha = 0.94f),
                                Color(0xFF071E1B).copy(alpha = 0.86f),
                                Color(0xFF03110F).copy(alpha = 0.68f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = emeraldAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, emeraldAccent.copy(alpha = 0.72f))
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.URDU -> "قرآنی شفاء · رقیہ، 7 دعائیں اور 12 کیفیات"
                                AppLanguage.ROMAN_URDU -> "QURANIC SHIFA · 7 SAHIH DUAS & RUQYAH"
                                else -> "QURANIC SHIFA · RUQYAH & 7 DUAS"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = emeraldAccent,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "قرآنی شفاء اور مسنون رقیہ"
                            AppLanguage.ROMAN_URDU -> "Quranic Healing & Ruqyah"
                            else -> "QURANIC HEALING & RUQYAH"
                        },
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF8FAFC)
                    )
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "آیت الکرسی، 3 قل، سورۃ البقرہ، مسنون دعائیں اور روحانی حفاظت"
                            AppLanguage.ROMAN_URDU -> "Ayat-ul-Kursi, 3 Quls, Surah Al-Baqarah, Sahih Duas & Daily Routine"
                            else -> "Authentic Quranic Ruqyah, Sahih Masnoon Duas & 12 life-situation guides."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = goldAccent.copy(alpha = 0.18f),
                    border = BorderStroke(1.2.dp, goldAccent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HealthAndSafety,
                            contentDescription = "Open Quranic Healing and Ruqyah",
                            tint = goldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = when (language) {
                                AppLanguage.URDU -> "کھولیں"
                                AppLanguage.ROMAN_URDU -> "Kholein"
                                else -> "Open"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiAddictionDashboardCard(
    today: String,
    trackers: List<UserAddictionTracker>,
    onCheckInClean: (String) -> Unit,
    onOpenHub: () -> Unit
) {
    val palette = LocalJannatPalette.current
    GlassmorphicCard(
        accentColor = palette.emeraldAccent,
        modifier = Modifier.testTag("home_multi_addiction_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.TrackChanges, null, tint = palette.goldAccent, modifier = Modifier.size(20.dp))
                Column {
                    Text(
                        text = "Personal Recovery Trackers",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (trackers.isEmpty()) "Add habits from Categories A–D or custom goals" else "${trackers.size} active habit tracker(s)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            OutlinedButton(
                onClick = onOpenHub,
                border = BorderStroke(1.dp, palette.goldAccent),
                modifier = Modifier.testTag("home_open_addiction_hub_btn")
            ) {
                Text(
                    text = if (trackers.isEmpty()) "Set Up" else "Manage",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.goldAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        trackers.take(3).forEach { tracker ->
            val checkedToday = today in tracker.cleanCheckInDates
            val days = tracker.currentCleanDays()
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.cardBg.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, if (checkedToday) palette.emeraldAccent.copy(alpha = 0.65f) else palette.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tracker.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$days / ${tracker.goalDays} clean days",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.emeraldAccent
                            )
                        }
                        Surface(
                            onClick = { if (!checkedToday) onCheckInClean(tracker.id) },
                            shape = RoundedCornerShape(50),
                            color = if (checkedToday) palette.tealContainer else palette.goldContainer,
                            border = BorderStroke(1.dp, if (checkedToday) palette.emeraldAccent else palette.goldAccent),
                            modifier = Modifier.testTag("home_tracker_clean_${tracker.id}")
                        ) {
                            Text(
                                text = if (checkedToday) "Clean ✓" else "Check Clean",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (checkedToday) palette.emeraldAccent else palette.goldAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { tracker.progressFraction() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = palette.emeraldAccent,
                        trackColor = palette.cardBorder
                    )
                }
            }
        }
    }
}

@Composable
private fun SpiritualAndJournalStrip(
    todayEntry: DailyEntry?,
    journalCount: Int,
    onOpenSpiritualHub: () -> Unit,
    onOpenPrivateJournal: () -> Unit
) {
    val palette = LocalJannatPalette.current
    val fardCount = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")
        .count { it in todayEntry?.prayersCompleted.orEmpty() }
    val istighfarCount = todayEntry?.istighfarCount ?: 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_spiritual_journal_strip"),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            onClick = onOpenSpiritualHub,
            shape = RoundedCornerShape(18.dp),
            color = palette.cardElevatedBg,
            border = BorderStroke(1.2.dp, palette.emeraldAccent.copy(alpha = 0.65f)),
            modifier = Modifier
                .weight(1f)
                .testTag("home_open_spiritual_hub_btn")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Mosque, null, tint = palette.emeraldAccent, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Islamic Growth",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Prayers $fardCount/5 · Istighfar $istighfarCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.emeraldAccent
                )
                Text(
                    text = "Salah, Duas, Seerah & Reminders",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            onClick = onOpenPrivateJournal,
            shape = RoundedCornerShape(18.dp),
            color = palette.cardElevatedBg,
            border = BorderStroke(1.2.dp, palette.goldAccent.copy(alpha = 0.65f)),
            modifier = Modifier
                .weight(1f)
                .testTag("home_open_private_journal_btn")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Lock, null, tint = palette.goldAccent, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Private Journal",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Saved: $journalCount entries",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.tealAccent
                )
                Text(
                    text = "Private device-only reflections",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}



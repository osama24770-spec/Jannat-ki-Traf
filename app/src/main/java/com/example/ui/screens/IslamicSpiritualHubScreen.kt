package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.AudioPlaybackState
import com.example.data.AppLanguage
import com.example.data.DailyEntry
import com.example.data.IslamicSpiritualLibrary
import com.example.data.PrayerSlot
import com.example.data.Profile
import com.example.data.SpiritualFocus
import com.example.data.SpiritualVerseTopic
import com.example.data.VerseGuidance
import com.example.notifications.NightReminderReceiver
import com.example.notifications.ReminderKind
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.VerseGuidanceCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.PlayfairDisplayFontFamily

private enum class SpiritualHubTab(val key: String, val label: String) {
    PRAYERS_DEEDS("prayers", "Prayers & Deeds"),
    QURAN_DUAS("quran_duas", "Quran & Duas"),
    SEERAH("seerah", "Seerah"),
    EDUCATION("education", "Articles"),
    REMINDERS("reminders", "Reminders")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IslamicSpiritualHubScreen(
    profile: Profile,
    todayEntry: DailyEntry?,
    audioState: AudioPlaybackState,
    onTogglePrayer: (String) -> Unit,
    onToggleGoodDeed: (String) -> Unit,
    onIncrementIstighfar: (Int) -> Unit,
    onPlayVerseAudio: (VerseGuidance, String) -> Unit,
    onOpenSituations: () -> Unit,
    onShowMessage: (String) -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalJannatPalette.current
    val context = LocalContext.current
    val language = profile.appLanguage
    val scrollState = rememberScrollState()
    var activeTab by remember { mutableStateOf(SpiritualHubTab.PRAYERS_DEEDS) }
    var selectedTopic by remember { mutableStateOf<SpiritualVerseTopic?>(null) }
    var sampleReminderIdx by remember { mutableIntStateOf(0) }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            NightReminderReceiver.showReminderNotification(
                context = context,
                userName = profile.name,
                kind = ReminderKind.SPIRITUAL_GROWTH,
                ayahIndex = sampleReminderIdx,
                spiritualFocusKey = profile.spiritualFocus
            )
            sampleReminderIdx += 1
            onShowMessage("Spiritual reminder notification sent!")
        } else {
            onShowMessage("Notification permission required to preview lock-screen alerts.")
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom)
                    )
                )
                .safeDrawingPadding()
                .testTag("islamic_spiritual_hub_screen"),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Islamic Spiritual Growth",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.goldAccent
                        )
                        Text(
                            text = "Salah, Istighfar, Quranic verses, Duas with transliteration, Seerah & daily reminders.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("spiritual_hub_close_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Spiritual Hub", tint = palette.goldAccent)
                    }
                }

                // Sub-tabs row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpiritualHubTab.entries.forEach { tab ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.goldContainer,
                                selectedLabelColor = palette.goldAccent
                            ),
                            modifier = Modifier.testTag("spiritual_tab_${tab.key}")
                        )
                    }
                }

                when (activeTab) {
                    SpiritualHubTab.PRAYERS_DEEDS -> {
                        val completedPrayers = todayEntry?.prayersCompleted.orEmpty()
                        val completedDeeds = todayEntry?.goodDeedsCompleted.orEmpty()
                        val fardCount = listOf("fajr", "dhuhr", "asr", "maghrib", "isha").count { it in completedPrayers }

                        GlassmorphicCard(accentColor = palette.emeraldAccent) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Mosque, null, tint = palette.emeraldAccent)
                                    Text(
                                        text = "Daily Prayer Tracker",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "$fardCount / 5 Fard",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.emeraldAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("spiritual_prayer_summary")
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PrayerSlot.entries.forEach { slot ->
                                    val done = slot.key in completedPrayers
                                    FilterChip(
                                        selected = done,
                                        onClick = { onTogglePrayer(slot.key) },
                                        leadingIcon = if (done) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = "Prayed",
                                                    tint = palette.emeraldAccent,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        } else null,
                                        label = { Text(slot.localizedLabel(language)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.tealContainer,
                                            selectedLabelColor = palette.emeraldAccent
                                        ),
                                        modifier = Modifier.testTag("prayer_slot_${slot.key}")
                                    )
                                }
                            }
                        }

                        // Istighfar & Dhikr Counters
                        GlassmorphicCard(accentColor = palette.goldAccent) {
                            val totalIstighfar = todayEntry?.istighfarCount ?: 0
                            val dhikrSessions = todayEntry?.dhikrSessionCount ?: 0
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Istighfar & Dhikr Counter",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Astagfirullah al-Azim wa atubu ilayh · Sessions: $dhikrSessions",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "$totalIstighfar",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = palette.emeraldAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("spiritual_istighfar_total")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(1, 33, 100).forEach { delta ->
                                    OutlinedButton(
                                        onClick = { onIncrementIstighfar(delta) },
                                        border = BorderStroke(1.dp, palette.goldAccent),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("istighfar_plus_$delta")
                                    ) {
                                        Text("+$delta", color = palette.goldAccent, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Daily Good Deeds Tracker
                        GlassmorphicCard(accentColor = palette.tealAccent) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.VolunteerActivism, null, tint = palette.tealAccent)
                                Text(
                                    text = "Daily Good Deeds (${completedDeeds.size}/${IslamicSpiritualLibrary.dailyGoodDeedsCatalog.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IslamicSpiritualLibrary.dailyGoodDeedsCatalog.forEachIndexed { idx, deed ->
                                val done = deed in completedDeeds
                                Surface(
                                    onClick = { onToggleGoodDeed(deed) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (done) palette.tealContainer else palette.cardBg,
                                    border = BorderStroke(1.dp, if (done) palette.emeraldAccent else palette.cardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("good_deed_item_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = if (done) palette.emeraldAccent else palette.cardBorder,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = deed,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (done) palette.emeraldAccent else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = if (done) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                onClose()
                                onOpenSituations()
                            },
                            border = BorderStroke(1.dp, palette.goldAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("spiritual_open_situations_btn")
                        ) {
                            Icon(Icons.Rounded.Spa, null, tint = palette.goldAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Explore Personalized Quran for 38 Situations", color = palette.goldAccent, fontWeight = FontWeight.Bold)
                        }
                    }

                    SpiritualHubTab.QURAN_DUAS -> {
                        Text(
                            text = "Categorized Quran Verses",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.goldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedTopic == null,
                                onClick = { selectedTopic = null },
                                label = { Text("All", style = MaterialTheme.typography.labelSmall) }
                            )
                            SpiritualVerseTopic.entries.forEach { topic ->
                                FilterChip(
                                    selected = selectedTopic == topic,
                                    onClick = { selectedTopic = topic },
                                    label = { Text(topic.localizedLabel(language), style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.tealContainer,
                                        selectedLabelColor = palette.emeraldAccent
                                    )
                                )
                            }
                        }

                        val filteredVerses = IslamicSpiritualLibrary.categorizedVerses.filter {
                            selectedTopic == null || it.topic == selectedTopic
                        }
                        filteredVerses.forEach { item ->
                            val tag = "spiritual_verse_${item.topic.name}"
                            VerseGuidanceCard(
                                verse = item.verse,
                                language = language,
                                badgeTitle = item.topic.localizedLabel(language),
                                accentColor = palette.emeraldAccent,
                                isAudioPlaying = audioState.isPlaying && audioState.activeTag == tag,
                                isAudioBuffering = audioState.isBuffering && audioState.activeTag == tag,
                                onToggleAudio = { onPlayVerseAudio(item.verse, tag) }
                            )
                        }

                        Text(
                            text = "Authentic Duas (Arabic · Transliteration · Meaning)",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.goldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        IslamicSpiritualLibrary.authenticDuas.forEach { dua ->
                            GlassmorphicCard(accentColor = palette.goldAccent) {
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU, AppLanguage.ARABIC -> dua.titleUrdu
                                        AppLanguage.ROMAN_URDU -> dua.titleRoman
                                        else -> dua.titleEn
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = dua.arabic,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 22.sp,
                                        lineHeight = 36.sp,
                                        color = palette.arabicInk,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Text(
                                    text = dua.transliteration,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic,
                                    color = palette.tealAccent
                                )
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU, AppLanguage.ARABIC -> dua.translationUrdu
                                        AppLanguage.ROMAN_URDU -> "${dua.translationUrdu}\n${dua.translationRoman}"
                                        else -> "${dua.translationUrdu}\n${dua.translationEn}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = dua.reference,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    SpiritualHubTab.SEERAH -> {
                        IslamicSpiritualLibrary.seerahLessons.forEach { lesson ->
                            GlassmorphicCard(accentColor = palette.emeraldAccent) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoStories, null, tint = palette.goldAccent, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = when (language) {
                                            AppLanguage.URDU, AppLanguage.ARABIC -> lesson.titleUrdu
                                            AppLanguage.ROMAN_URDU -> lesson.titleRoman
                                            else -> lesson.titleEn
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU, AppLanguage.ARABIC -> lesson.storySummaryUrdu
                                        AppLanguage.ROMAN_URDU -> lesson.storySummaryRoman
                                        else -> lesson.storySummaryEn
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 21.sp
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.tealContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Recovery Practice: ${lesson.recoveryTakeawayEn}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.emeraldAccent,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Text(
                                    text = "Source: ${lesson.sourceRef}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    SpiritualHubTab.EDUCATION -> {
                        IslamicSpiritualLibrary.educationalArticles.forEach { article ->
                            GlassmorphicCard(accentColor = palette.goldAccent) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = palette.goldContainer
                                ) {
                                    Text(
                                        text = article.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU, AppLanguage.ARABIC -> article.titleUrdu
                                        AppLanguage.ROMAN_URDU -> article.titleRoman
                                        else -> article.titleEn
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU, AppLanguage.ARABIC -> article.bodyUrdu
                                        AppLanguage.ROMAN_URDU -> article.bodyRoman
                                        else -> article.bodyEn
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 21.sp
                                )
                            }
                        }
                    }

                    SpiritualHubTab.REMINDERS -> {
                        val focus = SpiritualFocus.fromKey(profile.spiritualFocus)
                        GlassmorphicCard(accentColor = palette.tealAccent) {
                            Text(
                                text = "Rotating Daily Islamic Reminders",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.goldAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Notifications automatically rotate Quran verses, authentic Duas, prayer check-ins, Istighfar, good deeds, Seerah lessons & articles—without exposing sensitive habit details on your lock screen.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !NightReminderReceiver.hasNotificationPermission(context)
                                    ) {
                                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        val sent = NightReminderReceiver.showReminderNotification(
                                            context = context,
                                            userName = profile.name,
                                            kind = ReminderKind.SPIRITUAL_GROWTH,
                                            ayahIndex = sampleReminderIdx,
                                            spiritualFocusKey = profile.spiritualFocus
                                        )
                                        sampleReminderIdx += 1
                                        onShowMessage(
                                            if (sent) "Rotating spiritual reminder sent!"
                                            else "Enable notifications in system settings to preview."
                                        )
                                    }
                                },
                                border = BorderStroke(1.dp, palette.emeraldAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("spiritual_send_sample_reminder_btn")
                            ) {
                                Icon(Icons.Outlined.NotificationsActive, null, tint = palette.emeraldAccent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Send Sample Spiritual Reminder", color = palette.emeraldAccent, fontWeight = FontWeight.Bold)
                            }
                        }

                        (0 until 7).forEach { idx ->
                            val payload = IslamicSpiritualLibrary.dailyReminderPayload(idx, focus)
                            GlassmorphicCard(accentColor = palette.cardBorder) {
                                Text(
                                    text = payload.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = payload.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                GoldPrimaryButton(text = "Back to Dashboard", onClick = onClose)
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

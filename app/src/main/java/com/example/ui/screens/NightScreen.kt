package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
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
import com.example.data.BedtimeMasnoonDua
import com.example.data.BedtimeMasnoonDuas
import com.example.data.BedtimeSunnahDeeds
import com.example.data.BedtimeSurahItem
import com.example.data.BedtimeSurahsLibrary
import com.example.data.DailyEntry
import com.example.data.Profile
import com.example.data.SpiritualVerses
import com.example.data.SurahCatalog
import com.example.data.SurahTilawat
import com.example.data.TilawatAudioMode
import com.example.data.VerseGuidance
import com.example.data.localizedCopy
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.JannatSectionCard
import com.example.ui.components.OrnamentalDiamondDivider
import com.example.ui.components.PlaybackSpeedBar
import com.example.ui.components.SegmentedPillBar
import com.example.ui.components.TilawatAudioModeBar
import com.example.ui.components.VerseGuidanceCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.MidnightEmerald
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlinx.coroutines.delay

private enum class NightCheckChoice {
    UNDECIDED,
    PLEASED_ALLAH,
    SLIPPED_TAUBAH
}

private enum class BedtimeLibraryTab(val label: String) {
    SURAHS("Bedtime Surahs"),
    DUAS("Masnoon Duas"),
    SUNNAHS("5 Sunnahs")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NightScreen(
    profile: Profile,
    today: String,
    entry: DailyEntry?,
    audioState: AudioPlaybackState,
    onPlaySurahAudio: (SurahTilawat, String) -> Unit,
    onPlayVerseAudio: (VerseGuidance, String) -> Unit,
    onPlayAyahKeysAudio: (List<String>, String) -> Unit = { _, _ -> },
    onSelectSpeed: (Float) -> Unit,
    onSelectAudioMode: (TilawatAudioMode) -> Unit = {},
    onStopAudio: () -> Unit,
    onCompleteNight: (
        heardSeconds: Int,
        relapseToday: Boolean,
        customRestartStart: String?,
        customRestartSleepTime: String?,
        customRestartMotivation: String?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = com.example.ui.theme.LocalJannatPalette.current
    val copy = localizedCopy(profile.appLanguage)
    val userName = profile.name.ifBlank { "Dost" }
    val isNightDone = entry?.nightDone != null

    var nightChoice by remember(today) { mutableStateOf(NightCheckChoice.UNDECIDED) }
    var selectedSurahIndex by remember { mutableIntStateOf(SurahCatalog.items.indices.random()) }
    val selectedSurah = SurahCatalog.items[selectedSurahIndex]

    var customRestartStart by remember(today) { mutableStateOf(today) }
    var customRestartSleep by remember(profile.sleepTime) { mutableStateOf(profile.sleepTime) }
    var customRestartMotivation by remember { mutableStateOf("") }

    var timerRunning by remember { mutableStateOf(false) }
    var elapsedSeconds by remember(today) { mutableIntStateOf(entry?.listeningSeconds ?: 0) }
    var showReaderAnyway by remember { mutableStateOf(false) }

    val surahTag = "night_surah_${selectedSurah.id}_${profile.qariVoice.shortName}"
    val isSurahPlaying = audioState.isPlaying && audioState.activeTag == surahTag
    val isSurahBuffering = audioState.isBuffering && audioState.activeTag == surahTag

    DisposableEffect(Unit) {
        onDispose {
            onStopAudio()
        }
    }

    LaunchedEffect(timerRunning, selectedSurah.id) {
        while (timerRunning) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.goldAccent,
        unfocusedBorderColor = palette.cardBorder,
        focusedLabelColor = palette.goldAccent,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = palette.goldAccent
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sanctuary Lantern Hero Header (Mockup #3)
        Card(
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.2.dp, palette.goldAccent.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_tilawat_sanctuary),
                    contentDescription = "Night lantern and open Quran",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MidnightEmerald.copy(alpha = 0.30f),
                                    MidnightEmerald.copy(alpha = 0.90f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = copy.nightTitle,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = com.example.ui.theme.LuminousGold
                    )
                    Text(
                        text = copy.nightPrompt(userName),
                        style = MaterialTheme.typography.bodyMedium,
                        color = com.example.ui.theme.AlabasterCream
                    )
                    OrnamentalDiamondDivider()
                    Text(
                        text = "Qari: ${profile.qariVoice.shortName} · Sleep: ${profile.sleepTime} · Relapses: ${profile.relapseCount}x",
                        style = MaterialTheme.typography.labelMedium,
                        color = com.example.ui.theme.LuminousGold.copy(alpha = 0.92f)
                    )
                }
            }
        }

        // Bedtime Sunnah Surahs (incl. Surah Al-Mulk), 4 Masnoon Duas, and 5 Bedtime Sunnahs
        BedtimeNightProtectionSection(
            language = profile.appLanguage,
            audioState = audioState,
            selectedAudioMode = profile.audioMode,
            qariShortName = profile.qariVoice.shortName,
            onPlayAyahKeysAudio = onPlayAyahKeysAudio,
            onSelectSpeed = onSelectSpeed,
            onSelectAudioMode = onSelectAudioMode,
            onStopAudio = onStopAudio
        )

        if (isNightDone) {
            JannatSectionCard(
                elevated = true,
                accentBorderColor = palette.emeraldAccent.copy(alpha = 0.7f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NightsStay,
                        contentDescription = "Tilawat mukammal",
                        tint = palette.goldAccent,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = copy.nightDoneHeadline(userName),
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.goldAccent,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = copy.nightDoneSub,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    val note = if (entry.nightDone == "no") {
                        "Taubah ke baad nayi shuruat mehfooz hui (${entry.listeningSeconds}s Tilawat)."
                    } else {
                        "Aaj ki Tilawat mukammal (${entry.listeningSeconds}s). Shab bakhair."
                    }
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showReaderAnyway = !showReaderAnyway },
                            border = BorderStroke(1.dp, palette.cardBorder)
                        ) {
                            Text(
                                text = if (showReaderAnyway) "Tilawat chupayein" else "Mazeed Tilawat parhein",
                                color = palette.goldAccent
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                nightChoice = NightCheckChoice.SLIPPED_TAUBAH
                                timerRunning = true
                                showReaderAnyway = true
                                onPlayVerseAudio(SpiritualVerses.relapseRecoveryVerse, "relapse_recovery")
                            },
                            border = BorderStroke(1.dp, palette.crimsonAccent.copy(alpha = 0.65f))
                        ) {
                            Text("Relapse Recovery", color = palette.crimsonAccent)
                        }
                    }
                }
            }
        }

        // Step 1: Ask "Did you please Allah today?" before Tilawat
        if (!isNightDone && nightChoice == NightCheckChoice.UNDECIDED) {
            JannatSectionCard(elevated = true) {
                Text(
                    text = copy.didPleaseAllahQuestion(userName),
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.goldAccent
                )
                GoldPrimaryButton(
                    text = copy.yesAlhamdulillah,
                    onClick = {
                        nightChoice = NightCheckChoice.PLEASED_ALLAH
                        timerRunning = true
                    },
                    modifier = Modifier.testTag("night_pleased_allah_yes")
                )
                OutlinedButton(
                    onClick = {
                        nightChoice = NightCheckChoice.SLIPPED_TAUBAH
                        timerRunning = true
                        onPlayVerseAudio(SpiritualVerses.relapseRecoveryVerse, "relapse_recovery")
                    },
                    border = BorderStroke(1.dp, palette.crimsonAccent.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("night_slipped_taubah")
                ) {
                    Text(
                        text = copy.noRelapsed,
                        color = palette.crimsonAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // If user slipped: Play Surah Az-Zumar 39:53 Qari Audio + Urdu translation + Challenge Re-Customization
        AnimatedVisibility(visible = nightChoice == NightCheckChoice.SLIPPED_TAUBAH) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                VerseGuidanceCard(
                    verse = SpiritualVerses.relapseRecoveryVerse,
                    language = profile.appLanguage,
                    badgeTitle = "Taubah — Allah Tumhare Saath Hai",
                    accentColor = palette.crimsonAccent,
                    isAudioPlaying = audioState.isPlaying && audioState.activeTag == "relapse_recovery",
                    isAudioBuffering = audioState.isBuffering && audioState.activeTag == "relapse_recovery",
                    onToggleAudio = {
                        onPlayVerseAudio(SpiritualVerses.relapseRecoveryVerse, "relapse_recovery")
                    }
                )

                JannatSectionCard(
                    elevated = true,
                    accentBorderColor = palette.tealAccent.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "Naya Challenge Apne Hisab Se Set Karein",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldAccent
                    )
                    Text(
                        text = "Tilawat sunne ke baad aapka relapse count (${profile.relapseCount + 1}) darj hoga aur naya safar in settings se shuru hoga:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = customRestartStart,
                        onValueChange = { customRestartStart = it },
                        label = { Text("Nayi Challenge Start Date (yyyy-MM-dd)") },
                        colors = fieldColors,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customRestartSleep,
                        onValueChange = { customRestartSleep = it },
                        label = { Text("Sone ka waqt (HH:mm)") },
                        colors = fieldColors,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customRestartMotivation,
                        onValueChange = { customRestartMotivation = it },
                        label = { Text("Nayi Motivation (Optional)") },
                        placeholder = { Text("Masalan: Is baar sirf Allah ke liye mazboot rahoon ga") },
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Step 2: 2–3 Minute Random Quran Tilawat with Translation + Real Human Qari Audio
        AnimatedVisibility(visible = (!isNightDone && nightChoice != NightCheckChoice.UNDECIDED) || showReaderAnyway) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        SurahCatalog.items.forEachIndexed { idx, surah ->
                            FilterChip(
                                selected = selectedSurahIndex == idx,
                                onClick = {
                                    onStopAudio()
                                    selectedSurahIndex = idx
                                },
                                label = {
                                    Text(
                                        text = surah.title.substringBefore(" ("),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.goldContainer,
                                    selectedLabelColor = palette.goldAccent
                                )
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onStopAudio()
                            selectedSurahIndex = (selectedSurahIndex + 1) % SurahCatalog.items.size
                        },
                        border = BorderStroke(1.dp, palette.cardBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Random Surah",
                            tint = palette.goldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                JannatSectionCard(accentBorderColor = palette.tealAccent.copy(alpha = 0.6f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = null,
                            tint = palette.goldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = selectedSurah.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.goldAccent
                            )
                            Text(
                                text = selectedSurah.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Arabic text RTL
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.bgMid.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                selectedSurah.arabicLines.forEach { line ->
                                    Text(
                                        text = line,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 23.sp,
                                        lineHeight = 40.sp,
                                        color = palette.arabicInk,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Tarjuma:",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.goldAccent
                    )
                    if (profile.appLanguage != AppLanguage.ARABIC) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = selectedSurah.urduTranslation,
                                style = MaterialTheme.typography.bodyLarge,
                                lineHeight = 26.sp,
                                color = palette.emeraldAccent,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    if (profile.appLanguage != AppLanguage.URDU && profile.appLanguage != AppLanguage.ARABIC) {
                        val secondaryTranslation = when (profile.appLanguage) {
                            AppLanguage.ENGLISH, AppLanguage.SPANISH -> selectedSurah.englishTranslation
                            else -> selectedSurah.romanUrduTranslation
                        }
                        Text(
                            text = secondaryTranslation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (audioState.error != null) {
                        Text(
                            text = audioState.error,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.crimsonAccent
                        )
                    } else if (isSurahPlaying || isSurahBuffering) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = palette.tealContainer,
                            border = BorderStroke(1.dp, palette.emeraldAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isSurahBuffering) {
                                    "${profile.qariVoice.displayName} ki tilawat load ho rahi hai..."
                                } else {
                                    "${profile.qariVoice.shortName} Tilawat jari hai (Ayat ${audioState.currentTrackIndex + 1}/${audioState.totalTracks.coerceAtLeast(1)})"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.emeraldAccent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    // 2-3 Minute Tilawat Timer & Real Human Qari Audio Player
                    val target = selectedSurah.recommendedSeconds
                    val progress = (elapsedSeconds.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                    val remaining = (target - elapsedSeconds).coerceAtLeast(0)
                    val mins = remaining / 60
                    val secs = remaining % 60

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Tilawat & Tarjuma Timer (2–3 min)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (remaining > 0) "${mins}m ${secs}s left" else "Mukammal!",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (remaining == 0) palette.emeraldAccent else palette.goldAccent
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = if (remaining == 0) palette.emeraldAccent else palette.tealAccent,
                            trackColor = palette.cardBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )

                        PlaybackSpeedBar(
                            currentSpeed = audioState.playbackSpeed,
                            onSelectSpeed = onSelectSpeed
                        )

                        TilawatAudioModeBar(
                            currentMode = profile.audioMode,
                            language = profile.appLanguage,
                            onSelectMode = onSelectAudioMode
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { timerRunning = !timerRunning },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.cardElevatedBg,
                                    contentColor = palette.goldAccent
                                ),
                                border = BorderStroke(1.dp, palette.cardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("tilawat_timer_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (timerRunning) "Pause" else "Timer Shuru")
                            }

                            OutlinedButton(
                                onClick = {
                                    if (isSurahPlaying || isSurahBuffering) {
                                        onStopAudio()
                                    } else {
                                        timerRunning = true
                                        onPlaySurahAudio(selectedSurah, surahTag)
                                    }
                                },
                                border = BorderStroke(1.dp, palette.cardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("qari_tilawat_audio_button")
                            ) {
                                if (isSurahBuffering) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = palette.goldAccent,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isSurahPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Listen Qari Tilawat",
                                        tint = if (isSurahPlaying) palette.emeraldAccent else palette.goldAccent
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isSurahPlaying) "Stop Audio" else "Qari Tilawat",
                                    color = if (isSurahPlaying) palette.emeraldAccent else palette.goldAccent
                                )
                            }
                        }
                    }

                    if (!isNightDone || nightChoice == NightCheckChoice.SLIPPED_TAUBAH) {
                        GoldPrimaryButton(
                            text = if (nightChoice == NightCheckChoice.SLIPPED_TAUBAH) {
                                "Taubah Mehfooz Karein aur Naya Challenge Shuru Karein"
                            } else {
                                copy.completeTilawatBtn
                            },
                            onClick = {
                                onStopAudio()
                                timerRunning = false
                                val isRelapse = nightChoice == NightCheckChoice.SLIPPED_TAUBAH
                                onCompleteNight(
                                    elapsedSeconds.coerceAtLeast(15),
                                    isRelapse,
                                    if (isRelapse) customRestartStart else null,
                                    if (isRelapse) customRestartSleep else null,
                                    if (isRelapse) customRestartMotivation else null
                                )
                                nightChoice = NightCheckChoice.UNDECIDED
                            },
                            modifier = Modifier.testTag("complete_night_tilawat_button")
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(78.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BedtimeNightProtectionSection(
    language: AppLanguage,
    audioState: AudioPlaybackState,
    selectedAudioMode: TilawatAudioMode,
    qariShortName: String,
    onPlayAyahKeysAudio: (List<String>, String) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onSelectAudioMode: (TilawatAudioMode) -> Unit,
    onStopAudio: () -> Unit
) {
    val palette = LocalJannatPalette.current
    var activeTab by remember { mutableStateOf(BedtimeLibraryTab.SURAHS) }
    var bedtimeSurahIdx by remember { mutableIntStateOf(BedtimeSurahsLibrary.items.indices.random()) }
    var teenQulCount by remember { mutableIntStateOf(0) }
    var highlightedDuaIdx by remember { mutableIntStateOf(BedtimeMasnoonDuas.items.indices.random()) }
    var checkedSunnahSteps by remember { mutableStateOf(setOf<Int>()) }

    val activeSurah: BedtimeSurahItem = BedtimeSurahsLibrary.items[bedtimeSurahIdx]
    val surahTag = "bedtime_surah_${activeSurah.id}"
    val isBedtimeAudioPlaying = audioState.isPlaying && audioState.activeTag == surahTag
    val isBedtimeAudioBuffering = audioState.isBuffering && audioState.activeTag == surahTag

    JannatSectionCard(
        elevated = true,
        accentBorderColor = palette.cobaltAccent.copy(alpha = 0.55f),
        modifier = Modifier.testTag("night_bedtime_protection_section")
    ) {
        Text(
            text = "Sone Se Pehle Ki Hifazat (Surahs, Duas & Sunnahs)",
            style = MaterialTheme.typography.titleMedium,
            color = palette.goldAccent,
            fontWeight = FontWeight.Bold
        )

        SegmentedPillBar(
            options = BedtimeLibraryTab.entries.map { it to it.label },
            selected = activeTab,
            onSelect = { activeTab = it },
            testTagPrefix = "night_library_tab"
        )

        when (activeTab) {
            BedtimeLibraryTab.SURAHS -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onStopAudio()
                            val candidates = BedtimeSurahsLibrary.items.indices.filter { it != bedtimeSurahIdx }
                            bedtimeSurahIdx = candidates.randomOrNull() ?: 0
                        },
                        border = BorderStroke(1.dp, palette.goldAccent),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("night_random_bedtime_surah")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = palette.goldAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Random Surah", style = MaterialTheme.typography.labelSmall, color = palette.goldAccent)
                    }
                    OutlinedButton(
                        onClick = {
                            val randomIdx = BedtimeSurahsLibrary.items.indices.random()
                            bedtimeSurahIdx = randomIdx
                            val randomItem = BedtimeSurahsLibrary.items[randomIdx]
                            onPlayAyahKeysAudio(randomItem.ayahKeys, "bedtime_surah_${randomItem.id}")
                        },
                        border = BorderStroke(1.dp, palette.cobaltAccent),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("night_play_random_bedtime_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = palette.cobaltAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Play Random", style = MaterialTheme.typography.labelSmall, color = palette.cobaltAccent)
                    }
                }

                // 2-Column Rounded Dark-Glass Quick Access Grid matching Mockup #3
                Text(
                    text = "✦ QUICK ACCESS",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.goldAccent,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BedtimeSurahsLibrary.items.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { item ->
                                val idx = BedtimeSurahsLibrary.items.indexOf(item)
                                val selected = bedtimeSurahIdx == idx
                                Surface(
                                    onClick = {
                                        onStopAudio()
                                        bedtimeSurahIdx = idx
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) palette.emeraldAccent.copy(alpha = 0.16f) else palette.cardBg,
                                    border = BorderStroke(
                                        width = if (selected) 1.3.dp else 1.dp,
                                        color = if (selected) palette.emeraldAccent else palette.cardBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("bedtime_surah_chip_${item.id}")
                                ) {
                                    Text(
                                        text = item.title.substringBefore(" —").substringBefore(" ("),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) palette.emeraldAccent else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp)
                                    )
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.bgMid.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = activeSurah.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.goldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = activeSurah.reference,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.tealAccent
                        )
                        Text(
                            text = activeSurah.fazilatNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = activeSurah.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                lineHeight = 36.sp,
                                color = palette.arabicInk,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (language != AppLanguage.ARABIC) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = activeSurah.urdu,
                                    style = MaterialTheme.typography.bodyMedium,
                                    lineHeight = 25.sp,
                                    color = palette.emeraldAccent,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        if (language != AppLanguage.URDU && language != AppLanguage.ARABIC) {
                            val meaningText = when (language) {
                                AppLanguage.ENGLISH, AppLanguage.SPANISH -> activeSurah.english
                                else -> activeSurah.romanUrdu
                            }
                            Text(
                                text = meaningText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (activeSurah.repeatTarget > 1) {
                            Surface(
                                onClick = {
                                    teenQulCount = (teenQulCount + 1) % (activeSurah.repeatTarget + 1)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (teenQulCount >= activeSurah.repeatTarget) palette.tealContainer else palette.goldContainer,
                                border = BorderStroke(
                                    1.dp,
                                    if (teenQulCount >= activeSurah.repeatTarget) palette.emeraldAccent else palette.goldAccent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("night_teen_qul_counter")
                            ) {
                                Text(
                                    text = "Haath Phoonk & Hifazat Counter: $teenQulCount / ${activeSurah.repeatTarget} (Tap karein)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (teenQulCount >= activeSurah.repeatTarget) palette.emeraldAccent else palette.goldAccent,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        PlaybackSpeedBar(
                            currentSpeed = audioState.playbackSpeed,
                            onSelectSpeed = onSelectSpeed
                        )

                        TilawatAudioModeBar(
                            currentMode = selectedAudioMode,
                            language = language,
                            onSelectMode = onSelectAudioMode
                        )

                        OutlinedButton(
                            onClick = { onPlayAyahKeysAudio(activeSurah.ayahKeys, surahTag) },
                            border = BorderStroke(1.dp, if (isBedtimeAudioPlaying) palette.emeraldAccent else palette.goldAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("night_bedtime_surah_audio_btn")
                        ) {
                            if (isBedtimeAudioBuffering) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = palette.goldAccent,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (isBedtimeAudioPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = if (isBedtimeAudioPlaying) palette.emeraldAccent else palette.goldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isBedtimeAudioPlaying) "Audio Rokain ($qariShortName)" else "Tilawat Sunain ($qariShortName)",
                                color = if (isBedtimeAudioPlaying) palette.emeraldAccent else palette.goldAccent
                            )
                        }
                    }
                }
            }

            BedtimeLibraryTab.DUAS -> {
                OutlinedButton(
                    onClick = {
                        val candidates = BedtimeMasnoonDuas.items.indices.filter { it != highlightedDuaIdx }
                        highlightedDuaIdx = candidates.randomOrNull() ?: 0
                    },
                    border = BorderStroke(1.dp, palette.goldAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("night_random_bedtime_dua")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = palette.goldAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Random Masnoon Bedtime Dua Chunein", color = palette.goldAccent)
                }

                BedtimeMasnoonDuas.items.forEachIndexed { idx, dua ->
                    BedtimeMasnoonDuaCard(
                        dua = dua,
                        highlighted = idx == highlightedDuaIdx
                    )
                }
            }

            BedtimeLibraryTab.SUNNAHS -> {
                Text(
                    text = "Sone Ke 5 Masnoon Aamaal (${checkedSunnahSteps.size}/5 Mukammal)",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.emeraldAccent,
                    fontWeight = FontWeight.Bold
                )
                BedtimeSunnahDeeds.items.forEach { deed ->
                    val checked = deed.stepNumber in checkedSunnahSteps
                    Surface(
                        onClick = {
                            checkedSunnahSteps = if (checked) {
                                checkedSunnahSteps - deed.stepNumber
                            } else {
                                checkedSunnahSteps + deed.stepNumber
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (checked) palette.tealContainer else palette.cardBg,
                        border = BorderStroke(1.dp, if (checked) palette.emeraldAccent else palette.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bedtime_sunnah_step_${deed.stepNumber}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (checked) palette.emeraldAccent else palette.goldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${deed.stepNumber}. ${deed.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (checked) palette.emeraldAccent else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = deed.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BedtimeMasnoonDuaCard(
    dua: BedtimeMasnoonDua,
    highlighted: Boolean
) {
    val palette = LocalJannatPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) palette.cobaltContainer.copy(alpha = 0.45f) else palette.bgMid.copy(alpha = 0.8f),
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) palette.cobaltAccent else palette.cardBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${dua.id}. ${dua.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.goldAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (highlighted) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.cobaltAccent
                    ) {
                        Text(
                            text = "AAJ KI DUA",
                            style = MaterialTheme.typography.labelSmall,
                            color = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = dua.reference,
                style = MaterialTheme.typography.labelSmall,
                color = palette.tealAccent
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = dua.arabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    lineHeight = 36.sp,
                    color = palette.arabicInk,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = dua.meaningUrdu,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.emeraldAccent,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                text = dua.romanUrdu,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            if (!dua.sunnahTip.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.tealContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = dua.sunnahTip,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.emeraldAccent,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}


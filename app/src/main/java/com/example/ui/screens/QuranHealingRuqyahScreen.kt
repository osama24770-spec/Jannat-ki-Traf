package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.AppLanguage
import com.example.data.QariVoice
import com.example.data.RuqyahLibrary
import com.example.data.RuqyahPrefsStore
import com.example.data.TilawatAudioMode
import com.example.ui.components.OrnamentalDiamondDivider
import com.example.ui.components.PlaybackSpeedBar
import com.example.ui.components.TilawatAudioModeBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily

private val RqBgTop = Color(0xFF03110F)
private val RqBgMid = Color(0xFF071E1B)
private val RqCard = Color(0xFF0C2623)
private val RqGold = Color(0xFFE6C27A)
private val RqEmerald = Color(0xFF34D399)
private val RqTeal = Color(0xFF2DD4BF)
private val RqAmber = Color(0xFFFBBF24)
private val RqWhite = Color(0xFFF8FAFC)
private val RqMist = Color(0xFFCBD5E1)

private enum class RuqyahTab {
    RUQYAH, DUAS, SITUATIONS, ROUTINE
}

@Composable
fun QuranHealingRuqyahScreen(
    language: AppLanguage,
    selectedQari: QariVoice,
    selectedAudioMode: TilawatAudioMode,
    audioState: AudioPlaybackState,
    onSelectQari: (QariVoice) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onSelectAudioMode: (TilawatAudioMode) -> Unit,
    onToggleRepeatTrack: (Boolean) -> Unit,
    onPlayAyahKeys: (List<String>, String) -> Unit,
    onOpenFullSurahBaqarah: () -> Unit,
    onStopAudio: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(RuqyahTab.RUQYAH) }
    var favoriteIds by remember(context) { mutableStateOf(RuqyahPrefsStore.getFavoriteIds(context)) }
    var routineDoneIds by remember(context) { mutableStateOf(RuqyahPrefsStore.getRoutineDoneIds(context)) }

    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler { onClose() }

        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(RqBgTop, RqBgMid, RqBgTop)))
                    .safeDrawingPadding()
                    .testTag("ruqyah_healing_screen"),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = RqEmerald.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, RqEmerald.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "✦ SHIFA & SPIRITUAL PROTECTION",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = RqEmerald,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.URDU, AppLanguage.ARABIC -> "قرآنی شفاء اور مسنون رقیہ"
                                    AppLanguage.ROMAN_URDU -> "QURANIC HEALING & RUQYAH"
                                    else -> "QURANIC HEALING & RUQYAH"
                                },
                                fontFamily = PlayfairDisplayFontFamily,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = RqWhite
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ruqyah_close_btn")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Quranic Healing", tint = RqWhite)
                        }
                    }

                    // Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple(RuqyahTab.RUQYAH, "Quranic Ruqyah", "ruqyah_tab_ruqyah"),
                            Triple(RuqyahTab.DUAS, "Masnoon Duas", "ruqyah_tab_duas"),
                            Triple(RuqyahTab.SITUATIONS, "12 Situations", "ruqyah_tab_situations"),
                            Triple(RuqyahTab.ROUTINE, "Routine & Saved (${favoriteIds.size})", "ruqyah_tab_routine")
                        ).forEach { (tab, label, tag) ->
                            val selected = activeTab == tab
                            FilterChip(
                                selected = selected,
                                onClick = { activeTab = tab },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RqGold.copy(alpha = 0.22f),
                                    selectedLabelColor = RqGold,
                                    labelColor = RqMist
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = Color.White.copy(alpha = 0.16f),
                                    selectedBorderColor = RqGold
                                ),
                                modifier = Modifier.testTag(tag)
                            )
                        }
                    }

                    // Main Scrollable Content
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Hero Artwork + Disclaimer Banner
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = RqCard,
                            border = BorderStroke(1.2.dp, RqGold.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Image(
                                    painter = painterResource(R.drawable.img_ruqyah_hero_1796886498919),
                                    contentDescription = "Quranic Healing artwork",
                                    contentScale = ContentScale.Crop,
                                    alpha = 0.34f,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(145.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(145.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, RqCard.copy(alpha = 0.96f))
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = RqEmerald, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "Authentic Sunnah & Medical Harmony",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = RqEmerald,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = RuqyahLibrary.disclaimerBanner.get(language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RqWhite,
                                        lineHeight = 19.sp
                                    )
                                }
                            }
                        }

                        // Live Interactive Ruqyah Player Controls
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = RqCard,
                            border = BorderStroke(1.dp, RqTeal.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ruqyah_audio_controls_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Interactive Ruqyah Player (${selectedQari.shortName})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = RqGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (audioState.isPlaying || audioState.isBuffering) {
                                            val roleText = audioState.currentTrackLabel.ifBlank {
                                                "Track ${audioState.currentTrackIndex + 1}/${audioState.totalTracks.coerceAtLeast(1)}"
                                            }
                                            Text(
                                                text = if (audioState.isBuffering) "Buffering: $roleText" else "Now Playing: $roleText",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RqEmerald,
                                                fontWeight = FontWeight.Bold
                                            )
                                        } else {
                                            Text(
                                                text = "Sequential Arabic & translation with zero voice overlap",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RqMist
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        FilterChip(
                                            selected = audioState.repeatCurrentTrack,
                                            onClick = { onToggleRepeatTrack(!audioState.repeatCurrentTrack) },
                                            leadingIcon = { Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(15.dp)) },
                                            label = { Text(if (audioState.repeatCurrentTrack) "Repeat On" else "Repeat", fontSize = 11.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = RqEmerald.copy(alpha = 0.2f),
                                                selectedLabelColor = RqEmerald,
                                                labelColor = RqMist
                                            ),
                                            modifier = Modifier.testTag("ruqyah_repeat_toggle")
                                        )
                                        if (audioState.isPlaying || audioState.isBuffering) {
                                            IconButton(onClick = onStopAudio, modifier = Modifier.size(38.dp)) {
                                                Icon(Icons.Rounded.Stop, contentDescription = "Stop Ruqyah audio", tint = Color(0xFFFB7185))
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    QariVoice.entries.forEach { qari ->
                                        FilterChip(
                                            selected = selectedQari == qari,
                                            onClick = { onSelectQari(qari) },
                                            label = { Text(qari.shortName, style = MaterialTheme.typography.labelSmall) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = RqGold.copy(alpha = 0.22f),
                                                selectedLabelColor = RqGold,
                                                labelColor = RqMist
                                            )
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
                            }
                        }

                        when (activeTab) {
                            RuqyahTab.RUQYAH -> {
                                RuqyahLibrary.ruqyahPassages.forEach { item ->
                                    val tag = "ruqyah_${item.id}"
                                    val isPlaying = audioState.isPlaying && audioState.activeTag == tag
                                    val isBuffering = audioState.isBuffering && audioState.activeTag == tag
                                    val isSaved = item.id in favoriteIds
                                    RuqyahPassageCard(
                                        title = item.title.get(language),
                                        reference = item.reference,
                                        grading = item.authenticityGrading,
                                        repeatHint = item.repeatSuggestion,
                                        arabic = item.arabic,
                                        roman = item.romanTransliteration,
                                        urdu = item.urdu,
                                        english = item.english,
                                        virtue = item.virtue.get(language),
                                        instruction = item.instructions.get(language),
                                        isSaved = isSaved,
                                        isPlaying = isPlaying,
                                        isBuffering = isBuffering,
                                        onToggleSave = { favoriteIds = RuqyahPrefsStore.toggleFavorite(context, item.id) },
                                        onPlayToggle = {
                                            if (isPlaying || isBuffering) onStopAudio()
                                            else onPlayAyahKeys(item.ayahKeys, tag)
                                        },
                                        onOpenFullSurah = if (item.surahNumberToOpenFull != null) onOpenFullSurahBaqarah else null,
                                        tagPrefix = item.id
                                    )
                                }
                            }

                            RuqyahTab.DUAS -> {
                                RuqyahLibrary.masnoonDuas.forEach { dua ->
                                    val isSaved = dua.id in favoriteIds
                                    MasnoonDuaCard(
                                        title = dua.title.get(language),
                                        arabic = dua.arabic,
                                        roman = dua.romanTransliteration,
                                        urdu = dua.urdu,
                                        english = dua.english,
                                        reference = dua.reference,
                                        grading = dua.authenticityGrading,
                                        practicalUse = dua.practicalUse.get(language),
                                        isSaved = isSaved,
                                        onToggleSave = { favoriteIds = RuqyahPrefsStore.toggleFavorite(context, dua.id) }
                                    )
                                }
                            }

                            RuqyahTab.SITUATIONS -> {
                                RuqyahLibrary.situationGuides.forEach { sit ->
                                    val tag = "ruqyah_${sit.id}"
                                    val isPlaying = audioState.isPlaying && audioState.activeTag == tag
                                    val isBuffering = audioState.isBuffering && audioState.activeTag == tag
                                    val isSaved = sit.id in favoriteIds
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = RqCard,
                                        border = BorderStroke(1.dp, RqEmerald.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("ruqyah_card_${sit.id}")
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = sit.title.get(language),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = RqGold,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(sit.ayahRef, style = MaterialTheme.typography.labelSmall, color = RqTeal)
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(
                                                        onClick = {
                                                            if (isPlaying || isBuffering) onStopAudio()
                                                            else onPlayAyahKeys(sit.ayahKeys, tag)
                                                        },
                                                        modifier = Modifier.size(40.dp)
                                                    ) {
                                                        if (isBuffering) {
                                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = RqGold, strokeWidth = 2.dp)
                                                        } else {
                                                            Icon(
                                                                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                                                contentDescription = "Play Ayah",
                                                                tint = if (isPlaying) RqEmerald else RqGold
                                                            )
                                                        }
                                                    }
                                                    IconButton(
                                                        onClick = { favoriteIds = RuqyahPrefsStore.toggleFavorite(context, sit.id) },
                                                        modifier = Modifier.size(40.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                            contentDescription = "Save situation",
                                                            tint = if (isSaved) RqAmber else RqMist
                                                        )
                                                    }
                                                }
                                            }
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Text(
                                                    text = sit.arabic,
                                                    fontFamily = AmiriFontFamily,
                                                    fontSize = 20.sp,
                                                    lineHeight = 34.sp,
                                                    color = RqWhite,
                                                    textAlign = TextAlign.Right,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Text(
                                                    text = sit.urdu,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = RqEmerald,
                                                    textAlign = TextAlign.Right,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                            Text(sit.roman, style = MaterialTheme.typography.labelSmall, color = RqGold)
                                            Text(sit.english, style = MaterialTheme.typography.bodySmall, color = RqMist)
                                            OrnamentalDiamondDivider(accentColor = RqEmerald)
                                            Text(sit.reflection.get(language), style = MaterialTheme.typography.bodySmall, color = RqWhite)
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = RqEmerald.copy(alpha = 0.1f),
                                                border = BorderStroke(1.dp, RqEmerald.copy(alpha = 0.4f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = sit.actionSteps.get(language),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = RqWhite,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                            sit.medicalNote?.let { med ->
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = RqAmber.copy(alpha = 0.12f),
                                                    border = BorderStroke(1.dp, RqAmber.copy(alpha = 0.6f)),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = med.get(language),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = RqAmber,
                                                        modifier = Modifier.padding(10.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            RuqyahTab.ROUTINE -> {
                                // Daily Checklist
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = RqCard,
                                    border = BorderStroke(1.2.dp, RqGold.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "Daily Ruqyah Shield Routine (${routineDoneIds.size}/${RuqyahLibrary.dailyRoutineSteps.size})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = RqGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        RuqyahLibrary.dailyRoutineSteps.forEach { step ->
                                            val checked = step.id in routineDoneIds
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (checked) RqEmerald.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.04f),
                                                border = BorderStroke(1.dp, if (checked) RqEmerald else Color.White.copy(alpha = 0.12f)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { routineDoneIds = RuqyahPrefsStore.toggleRoutineStep(context, step.id) }
                                                    .testTag("ruqyah_routine_${step.id}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                        contentDescription = null,
                                                        tint = if (checked) RqEmerald else RqMist
                                                    )
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(step.label.get(language), style = MaterialTheme.typography.bodySmall, color = RqWhite, fontWeight = FontWeight.SemiBold)
                                                        Text(step.timeHint.get(language), style = MaterialTheme.typography.labelSmall, color = RqTeal)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Saved Bookmarks
                                Text(
                                    text = "Saved Ruqyah Passages & Duas (${favoriteIds.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RqGold,
                                    fontWeight = FontWeight.Bold
                                )
                                val savedPassages = RuqyahLibrary.ruqyahPassages.filter { it.id in favoriteIds }
                                val savedDuas = RuqyahLibrary.masnoonDuas.filter { it.id in favoriteIds }
                                val savedSituations = RuqyahLibrary.situationGuides.filter { it.id in favoriteIds }
                                if (savedPassages.isEmpty() && savedDuas.isEmpty() && savedSituations.isEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = RqCard,
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Tap the Bookmark icon on any Ruqyah passage, Masnoon Dua, or Situation guide to pin it here for quick panic access.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = RqMist,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                } else {
                                    savedPassages.forEach { item ->
                                        val tag = "ruqyah_${item.id}"
                                        val isPlaying = audioState.isPlaying && audioState.activeTag == tag
                                        RuqyahPassageCard(
                                            title = item.title.get(language),
                                            reference = item.reference,
                                            grading = item.authenticityGrading,
                                            repeatHint = item.repeatSuggestion,
                                            arabic = item.arabic,
                                            roman = item.romanTransliteration,
                                            urdu = item.urdu,
                                            english = item.english,
                                            virtue = item.virtue.get(language),
                                            instruction = item.instructions.get(language),
                                            isSaved = true,
                                            isPlaying = isPlaying,
                                            isBuffering = audioState.isBuffering && audioState.activeTag == tag,
                                            onToggleSave = { favoriteIds = RuqyahPrefsStore.toggleFavorite(context, item.id) },
                                            onPlayToggle = {
                                                if (isPlaying) onStopAudio()
                                                else onPlayAyahKeys(item.ayahKeys, tag)
                                            },
                                            onOpenFullSurah = if (item.surahNumberToOpenFull != null) onOpenFullSurahBaqarah else null,
                                            tagPrefix = "saved_${item.id}"
                                        )
                                    }
                                    savedDuas.forEach { dua ->
                                        MasnoonDuaCard(
                                            title = dua.title.get(language),
                                            arabic = dua.arabic,
                                            roman = dua.romanTransliteration,
                                            urdu = dua.urdu,
                                            english = dua.english,
                                            reference = dua.reference,
                                            grading = dua.authenticityGrading,
                                            practicalUse = dua.practicalUse.get(language),
                                            isSaved = true,
                                            onToggleSave = { favoriteIds = RuqyahPrefsStore.toggleFavorite(context, dua.id) }
                                        )
                                    }
                                    savedSituations.forEach { sit ->
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = RqCard,
                                            border = BorderStroke(1.dp, RqEmerald.copy(alpha = 0.45f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(sit.title.get(language), color = RqGold, fontWeight = FontWeight.Bold)
                                                Text(sit.ayahRef, color = RqTeal, style = MaterialTheme.typography.labelSmall)
                                                Text(sit.actionSteps.get(language), color = RqWhite, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RuqyahPassageCard(
    title: String,
    reference: String,
    grading: String,
    repeatHint: String,
    arabic: String,
    roman: String,
    urdu: String,
    english: String,
    virtue: String,
    instruction: String,
    isSaved: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onToggleSave: () -> Unit,
    onPlayToggle: () -> Unit,
    onOpenFullSurah: (() -> Unit)?,
    tagPrefix: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = RqCard,
        border = BorderStroke(1.2.dp, RqGold.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ruqyah_card_$tagPrefix")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = RqGold, fontWeight = FontWeight.Bold)
                    Text("$reference · $repeatHint", style = MaterialTheme.typography.labelSmall, color = RqTeal)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onPlayToggle,
                        shape = RoundedCornerShape(50),
                        color = if (isPlaying) RqEmerald.copy(alpha = 0.22f) else RqGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, if (isPlaying) RqEmerald else RqGold),
                        modifier = Modifier.testTag("ruqyah_play_$tagPrefix")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isBuffering) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), color = RqGold, strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Play Ruqyah audio",
                                    tint = if (isPlaying) RqEmerald else RqGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(if (isPlaying) "Stop" else "Recite", style = MaterialTheme.typography.labelSmall, color = if (isPlaying) RqEmerald else RqGold)
                        }
                    }
                    IconButton(onClick = onToggleSave, modifier = Modifier.size(40.dp)) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Save Ruqyah passage",
                            tint = if (isSaved) RqAmber else RqMist
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = RqEmerald, modifier = Modifier.size(15.dp))
                Text(grading, style = MaterialTheme.typography.labelSmall, color = RqEmerald, fontWeight = FontWeight.Bold)
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = arabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 36.sp,
                    color = RqWhite,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = urdu,
                    style = MaterialTheme.typography.bodyMedium,
                    color = RqEmerald,
                    lineHeight = 25.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text(roman, style = MaterialTheme.typography.bodySmall, color = RqGold)
            Text(english, style = MaterialTheme.typography.bodySmall, color = RqMist)

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.05f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Hadith Virtue & Sunnah Guidance", style = MaterialTheme.typography.labelSmall, color = RqTeal, fontWeight = FontWeight.Bold)
                    Text(virtue, style = MaterialTheme.typography.bodySmall, color = RqWhite)
                    Text(instruction, style = MaterialTheme.typography.labelSmall, color = RqAmber)
                }
            }

            if (onOpenFullSurah != null) {
                Button(
                    onClick = onOpenFullSurah,
                    colors = ButtonDefaults.buttonColors(containerColor = RqGold, contentColor = Color(0xFF0A1412)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("ruqyah_open_full_baqarah_btn")
                ) {
                    Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open Full Surah Al-Baqarah (286 Ayahs)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MasnoonDuaCard(
    title: String,
    arabic: String,
    roman: String,
    urdu: String,
    english: String,
    reference: String,
    grading: String,
    practicalUse: String,
    isSaved: Boolean,
    onToggleSave: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = RqCard,
        border = BorderStroke(1.dp, RqTeal.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = RqGold, fontWeight = FontWeight.Bold)
                    Text("$reference · $grading", style = MaterialTheme.typography.labelSmall, color = RqEmerald)
                }
                IconButton(onClick = onToggleSave, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Save Masnoon Dua",
                        tint = if (isSaved) RqAmber else RqMist
                    )
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = arabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    lineHeight = 35.sp,
                    color = RqWhite,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = urdu,
                    style = MaterialTheme.typography.bodyMedium,
                    color = RqEmerald,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(roman, style = MaterialTheme.typography.labelSmall, color = RqGold)
            Text(english, style = MaterialTheme.typography.bodySmall, color = RqMist)
            Text(practicalUse, style = MaterialTheme.typography.labelSmall, color = RqAmber)
        }
    }
}

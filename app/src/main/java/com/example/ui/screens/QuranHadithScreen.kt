package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.AppLanguage
import com.example.data.CuratedHadiths
import com.example.data.FullSurahContent
import com.example.data.HadithBook
import com.example.data.HadithItem
import com.example.data.QariVoice
import com.example.data.QuranDirectory
import com.example.data.SurahAyahItem
import com.example.data.TilawatAudioMode
import com.example.ui.components.JannatSectionCard
import com.example.ui.components.OrnamentalDiamondDivider
import com.example.ui.components.PlaybackSpeedBar
import com.example.ui.components.TilawatAudioModeBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.PlayfairDisplayFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranHadithScreen(
    selectedQari: QariVoice,
    language: AppLanguage,
    selectedSurahNumber: Int,
    surahContent: FullSurahContent?,
    isSurahLoading: Boolean,
    selectedHadithBook: HadithBook,
    currentHadith: HadithItem,
    isHadithLoading: Boolean,
    audioState: AudioPlaybackState,
    onSelectQari: (QariVoice) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onSelectSurah: (Int) -> Unit,
    onPlaySurahAll: (List<SurahAyahItem>, String) -> Unit,
    onPlaySingleUrl: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    onSelectHadithBook: (HadithBook) -> Unit,
    onLoadRandomHadith: (HadithBook) -> Unit,
    selectedAudioMode: TilawatAudioMode = TilawatAudioMode.ARABIC_AND_URDU,
    onSelectAudioMode: (TilawatAudioMode) -> Unit = {},
    onPlaySingleAyah: (SurahAyahItem, String) -> Unit = { ayah, tag -> ayah.audioUrl?.let { onPlaySingleUrl(it, tag) } },
    onOpenRuqyahHealing: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    var showQuranMode by remember { mutableStateOf(true) }
    var surahSearch by remember { mutableStateOf("") }
    var ayahPage by remember(selectedSurahNumber) { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section Mode Switcher (Full 114-Surah Quran vs Bukhari/Muslim/Ibn Majah Hadith)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = showQuranMode,
                onClick = { showQuranMode = true },
                leadingIcon = { Icon(Icons.Rounded.AutoStories, null, modifier = Modifier.size(16.dp)) },
                label = { Text("Quran (114 Surahs)") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = palette.goldContainer,
                    selectedLabelColor = palette.goldAccent
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_full_quran")
            )
            FilterChip(
                selected = !showQuranMode,
                onClick = { showQuranMode = false },
                leadingIcon = { Icon(Icons.Rounded.MenuBook, null, modifier = Modifier.size(16.dp)) },
                label = { Text("Hadith Library") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = palette.tealContainer,
                    selectedLabelColor = palette.emeraldAccent
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("tab_hadith_library")
            )
        }

        // Quranic Healing & Ruqyah Shortcut Banner
        Surface(
            onClick = onOpenRuqyahHealing,
            shape = RoundedCornerShape(18.dp),
            color = palette.cardElevatedBg,
            border = BorderStroke(1.2.dp, palette.emeraldAccent.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quran_open_ruqyah_btn")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                palette.tealContainer.copy(alpha = 0.72f),
                                palette.cardElevatedBg,
                                palette.goldContainer.copy(alpha = 0.45f)
                            )
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.emeraldAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, palette.emeraldAccent.copy(alpha = 0.7f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.HealthAndSafety,
                            contentDescription = "Quranic Healing and Ruqyah",
                            tint = palette.emeraldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "قرآنی شفاء اور مسنون رقیہ"
                            AppLanguage.ROMAN_URDU -> "Quranic Healing & Masnoon Ruqyah"
                            else -> "Quranic Healing & Ruqyah Shariah"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "آیت الکرسی، 3 قل، سورۃ البقرہ اور 7 صحیح مسنون دعائیں"
                            AppLanguage.ROMAN_URDU -> "Ayat-ul-Kursi, 3 Quls, Surah Al-Baqarah & 7 Sahih Masnoon Duas"
                            else -> "Authentic passages, 7 Sahih Duas & 12 recovery situations"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.emeraldAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, palette.emeraldAccent)
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.URDU -> "کھولیں"
                            AppLanguage.ROMAN_URDU -> "Kholein"
                            else -> "Open"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.emeraldAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Multiple Qari Voices & Speed Selector Card
        JannatSectionCard(accentBorderColor = palette.goldAccent.copy(alpha = 0.55f)) {
            Text(
                text = "Qari Voice Chunein (${selectedQari.displayName})",
                style = MaterialTheme.typography.titleMedium,
                color = palette.goldAccent
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QariVoice.entries.forEach { qari ->
                    FilterChip(
                        selected = selectedQari == qari,
                        onClick = { onSelectQari(qari) },
                        label = { Text(qari.shortName, style = MaterialTheme.typography.labelSmall) },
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
                currentMode = selectedAudioMode,
                language = language,
                onSelectMode = onSelectAudioMode
            )
        }

        // Mockup #8 Featured Surahs Quick-Select Strip
        if (showQuranMode) {
            val featuredSurahs = remember {
                listOf(1, 2, 55, 67, 36, 18, 112, 24).mapNotNull { num ->
                    QuranDirectory.all114Surahs.firstOrNull { it.number == num }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "✦ FEATURED SURAHS · QURAN & GUIDANCE",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.goldAccent,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    featuredSurahs.forEach { meta ->
                        val active = selectedSurahNumber == meta.number
                        Card(
                            onClick = { onSelectSurah(meta.number) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (active) palette.cardElevatedBg else palette.cardBg
                            ),
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) palette.goldAccent else palette.cardBorder
                            ),
                            modifier = Modifier.width(136.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                if (active) palette.goldAccent.copy(alpha = 0.14f) else Color.Transparent,
                                                Color.Transparent
                                            )
                                        )
                                    )
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${meta.number}.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.emeraldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (active) palette.goldAccent else palette.tealAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = meta.englishName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.goldAccent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${meta.ayahCount} Ayahs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Surah Picker across all 114 Surahs
            JannatSectionCard(accentBorderColor = palette.tealAccent.copy(alpha = 0.55f)) {
                OutlinedTextField(
                    value = surahSearch,
                    onValueChange = { surahSearch = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    label = { Text("Surah talash karein (1-114 ya naam)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.goldAccent,
                        unfocusedBorderColor = palette.cardBorder,
                        focusedLabelColor = palette.goldAccent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                val filteredSurahs = remember(surahSearch) {
                    val q = surahSearch.trim()
                    if (q.isEmpty()) QuranDirectory.all114Surahs
                    else QuranDirectory.all114Surahs.filter {
                        it.englishName.contains(q, ignoreCase = true) ||
                            it.arabicName.contains(q) ||
                            it.number.toString() == q
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filteredSurahs.forEach { meta ->
                        FilterChip(
                            selected = selectedSurahNumber == meta.number,
                            onClick = { onSelectSurah(meta.number) },
                            label = {
                                Text(
                                    text = "${meta.number}. ${meta.englishName} (${meta.ayahCount})",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.tealContainer,
                                selectedLabelColor = palette.emeraldAccent
                            )
                        )
                    }
                }
            }

            if (isSurahLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = palette.goldAccent)
                }
            } else if (surahContent != null) {
                val surahTag = "full_surah_${surahContent.meta.number}_${selectedQari.shortName}"
                val isPlayingSurah = audioState.isPlaying && audioState.activeTag == surahTag
                val isBufferingSurah = audioState.isBuffering && audioState.activeTag == surahTag
                val waveTransition = rememberInfiniteTransition(label = "quran_wave")
                val wavePulse by waveTransition.animateFloat(
                    initialValue = 0.35f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(550, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "quran_wave_pulse"
                )

                JannatSectionCard(
                    elevated = true,
                    accentBorderColor = palette.goldAccent.copy(alpha = 0.65f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${surahContent.meta.number}. ${surahContent.meta.englishName}",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.goldAccent,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${surahContent.meta.arabicName} · ${surahContent.ayahs.size} Ayahs · ${selectedQari.shortName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        OrnamentalDiamondDivider()

                        // Prominent Glowing Circular Champagne Gold Play/Stop Ring (Mockup #8)
                        Surface(
                            onClick = {
                                if (isPlayingSurah || isBufferingSurah) onStopAudio()
                                else onPlaySurahAll(surahContent.ayahs, surahTag)
                            },
                            shape = CircleShape,
                            color = if (isPlayingSurah) palette.emeraldAccent.copy(alpha = 0.22f) else palette.goldContainer,
                            border = BorderStroke(
                                2.dp,
                                if (isPlayingSurah) palette.emeraldAccent else palette.goldAccent
                            ),
                            modifier = Modifier
                                .size(68.dp)
                                .testTag("quran_surah_hero_play_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isBufferingSurah) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(26.dp),
                                        color = palette.goldAccent,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isPlayingSurah) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isPlayingSurah) "Stop Surah Audio" else "Listen to Surah",
                                        tint = if (isPlayingSurah) palette.emeraldAccent else palette.goldAccent,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isPlayingSurah) "Reciting ${surahContent.meta.englishName}"
                                else "Listen to ${surahContent.meta.englishName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.goldAccent
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                listOf(8f, 14f, 10f, 16f, 9f).forEachIndexed { i, h ->
                                    val factor = if (isPlayingSurah) {
                                        if (i % 2 == 0) wavePulse else (1.35f - wavePulse)
                                    } else 0.55f
                                    Box(
                                        modifier = Modifier
                                            .width(2.5.dp)
                                            .height((h * factor).coerceIn(4f, 16f).dp)
                                            .background(palette.emeraldAccent, RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                    }

                    // Paginate 15 ayahs at a time for smooth mobile performance on long Surahs
                    val pageSize = 15
                    val totalPages = ((surahContent.ayahs.size - 1) / pageSize) + 1
                    val safePage = ayahPage.coerceIn(0, (totalPages - 1).coerceAtLeast(0))
                    val fromIdx = safePage * pageSize
                    val toIdx = (fromIdx + pageSize).coerceAtMost(surahContent.ayahs.size)
                    val slice = surahContent.ayahs.subList(fromIdx, toIdx)

                    if (totalPages > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { if (safePage > 0) ayahPage = safePage - 1 },
                                enabled = safePage > 0
                            ) { Text("Prev") }
                            Text(
                                text = "Ayahs ${fromIdx + 1}–$toIdx / ${surahContent.ayahs.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.tealAccent
                            )
                            OutlinedButton(
                                onClick = { if (safePage < totalPages - 1) ayahPage = safePage + 1 },
                                enabled = safePage < totalPages - 1
                            ) { Text("Next") }
                        }
                    }

                    slice.forEach { ayah ->
                        val ayahTag = "ayah_${surahContent.meta.number}_${ayah.numberInSurah}"
                        val isPlayingAyah = audioState.isPlaying && audioState.activeTag == ayahTag
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.bgMid.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, palette.cardBorder),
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
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = palette.goldContainer
                                    ) {
                                        Text(
                                            text = "${surahContent.meta.number}:${ayah.numberInSurah}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.goldAccent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (ayah.audioUrl != null) {
                                        IconButton(
                                            onClick = {
                                                if (isPlayingAyah) onStopAudio()
                                                else onPlaySingleAyah(ayah, ayahTag)
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isPlayingAyah) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = "Play Ayah",
                                                tint = if (isPlayingAyah) palette.emeraldAccent else palette.goldAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = ayah.arabic,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 21.sp,
                                        lineHeight = 36.sp,
                                        color = palette.arabicInk,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                if (ayah.urdu.isNotBlank()) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = ayah.urdu,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.emeraldAccent,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                if (language == AppLanguage.ENGLISH && ayah.english.isNotBlank()) {
                                    Text(
                                        text = ayah.english,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Bukhari, Sahih Muslim, Sunan Ibn Majah Library
            JannatSectionCard(accentBorderColor = palette.tealAccent.copy(alpha = 0.6f)) {
                Text(
                    text = "Kutub-e-Hadith (Bukhari · Muslim · Ibn Majah)",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.goldAccent
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HadithBook.entries.forEach { book ->
                        FilterChip(
                            selected = selectedHadithBook == book,
                            onClick = { onSelectHadithBook(book) },
                            label = { Text(book.displayName, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.tealContainer,
                                selectedLabelColor = palette.emeraldAccent
                            ),
                            modifier = Modifier.testTag("hadith_book_${book.key}")
                        )
                    }
                }
                OutlinedButton(
                    onClick = { onLoadRandomHadith(selectedHadithBook) },
                    enabled = !isHadithLoading,
                    border = BorderStroke(1.dp, palette.goldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isHadithLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = palette.goldAccent, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = palette.goldAccent, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Nayi Random Hadith (${selectedHadithBook.displayName})", color = palette.goldAccent)
                }
            }

            HadithCard(item = currentHadith, showEnglish = language == AppLanguage.ENGLISH)

            Text(
                text = "Muntakhab Ahadees (${selectedHadithBook.urduName})",
                style = MaterialTheme.typography.titleMedium,
                color = palette.goldAccent
            )
            CuratedHadiths.fallbackByBook[selectedHadithBook].orEmpty().forEach { item ->
                HadithCard(item = item, showEnglish = language == AppLanguage.ENGLISH)
            }
        }
        Spacer(modifier = Modifier.height(78.dp))
    }
}

@Composable
private fun HadithCard(
    item: HadithItem,
    showEnglish: Boolean
) {
    val palette = LocalJannatPalette.current
    JannatSectionCard(
        elevated = true,
        accentBorderColor = palette.goldAccent.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.goldContainer
            ) {
                Text(
                    text = "${item.book.displayName} #${item.number}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.goldAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = item.book.urduName,
                style = MaterialTheme.typography.labelMedium,
                color = palette.tealAccent
            )
        }
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = item.arabic,
                fontFamily = AmiriFontFamily,
                fontSize = 20.sp,
                lineHeight = 35.sp,
                color = palette.arabicInk,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = item.urdu,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.emeraldAccent,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (showEnglish && item.english.isNotBlank()) {
            Text(
                text = item.english,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

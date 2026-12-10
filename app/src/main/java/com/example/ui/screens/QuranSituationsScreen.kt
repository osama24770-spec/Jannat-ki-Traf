package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.AudioPlaybackState
import com.example.data.AiSituationSearchMatch
import com.example.data.AppLanguage
import com.example.data.ExploredSituationRecord
import com.example.data.QariVoice
import com.example.data.SavedVerseRecord
import com.example.data.SituationCategoryGroup
import com.example.data.SituationItem
import com.example.data.SituationsLibrary
import com.example.data.TilawatAudioMode
import com.example.data.localizedCopy
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.JannatSectionCard
import com.example.ui.components.OrnamentalDiamondDivider
import com.example.ui.components.PlaybackSpeedBar
import com.example.ui.components.TilawatAudioModeBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlinx.coroutines.delay
import java.util.Locale

sealed interface AiSituationSearchUiState {
    data object Idle : AiSituationSearchUiState
    data object Loading : AiSituationSearchUiState
    data class Success(val match: AiSituationSearchMatch) : AiSituationSearchUiState
    data class Error(val message: String) : AiSituationSearchUiState
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranSituationsScreen(
    language: AppLanguage,
    selectedQari: QariVoice,
    audioState: AudioPlaybackState,
    savedVerses: List<SavedVerseRecord>,
    exploredSituations: List<ExploredSituationRecord>,
    aiSearchState: AiSituationSearchUiState,
    onSmartSearch: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSelectQari: (QariVoice) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onPlayAyahKeys: (List<String>, String) -> Unit,
    onStopAudio: () -> Unit,
    onToggleSaveVerse: (SavedVerseRecord) -> Unit,
    onMarkSituationExplored: (String, SituationCategoryGroup, Boolean) -> Unit,
    onOpenRelapseRecovery: () -> Unit,
    onShowMessage: (String) -> Unit,
    selectedAudioMode: TilawatAudioMode = TilawatAudioMode.ARABIC_AND_URDU,
    onSelectAudioMode: (TilawatAudioMode) -> Unit = {},
    situations: List<SituationItem> = SituationsLibrary.allSituations,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val context = LocalContext.current
    val copy = localizedCopy(language)

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<SituationCategoryGroup?>(null) }
    var selectedSituation by remember { mutableStateOf<SituationItem?>(null) }
    var showEmergencyModal by remember { mutableStateOf(false) }
    var showSavedModal by remember { mutableStateOf(false) }
    var showExploredModal by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedSituation != null) {
        selectedSituation = null
    }

    fun openSituation(item: SituationItem) {
        selectedSituation = item
        onMarkSituationExplored(item.id, item.group, false)
    }

    if (showEmergencyModal) {
        EmergencyShieldDialog(
            language = language,
            audioState = audioState,
            selectedQari = selectedQari,
            onPlayAyahKeys = onPlayAyahKeys,
            onStopAudio = onStopAudio,
            onOpenRelapseRecovery = {
                showEmergencyModal = false
                onOpenRelapseRecovery()
            },
            onDismiss = { showEmergencyModal = false }
        )
    }

    if (showSavedModal) {
        SavedVersesDialog(
            title = copy.savedVersesLabel,
            savedVerses = savedVerses,
            audioState = audioState,
            onPlayAyahKeys = onPlayAyahKeys,
            onRemoveVerse = { verse -> onToggleSaveVerse(verse) },
            onOpenSituation = { sitId ->
                val target = SituationsLibrary.findById(sitId)
                if (target != null) {
                    showSavedModal = false
                    openSituation(target)
                }
            },
            onDismiss = { showSavedModal = false }
        )
    }

    if (showExploredModal) {
        ExploredHistoryDialog(
            title = copy.exploredHistoryLabel,
            explored = exploredSituations,
            language = language,
            onSelectSituation = { item ->
                showExploredModal = false
                openSituation(item)
            },
            onDismiss = { showExploredModal = false }
        )
    }

    AnimatedContent(
        targetState = selectedSituation,
        transitionSpec = {
            (fadeIn(tween(260)) + scaleIn(initialScale = 0.97f)) togetherWith fadeOut(tween(180))
        },
        label = "situations_detail_transition",
        modifier = modifier.fillMaxWidth()
    ) { activeItem ->
        if (activeItem != null) {
            SituationDetailContent(
                item = activeItem,
                language = language,
                selectedQari = selectedQari,
                selectedAudioMode = selectedAudioMode,
                audioState = audioState,
                isBookmarked = savedVerses.any { it.verseId == "sit_${activeItem.id}" },
                onBack = { selectedSituation = null },
                onSelectQari = onSelectQari,
                onSelectSpeed = onSelectSpeed,
                onSelectAudioMode = onSelectAudioMode,
                onPlayAyahKeys = onPlayAyahKeys,
                onToggleBookmark = {
                    val record = SavedVerseRecord(
                        verseId = "sit_${activeItem.id}",
                        ayahRef = activeItem.primaryAyahRef,
                        reference = activeItem.primaryReference,
                        arabic = activeItem.primaryArabic,
                        translation = activeItem.localizedPrimaryMeaning(language),
                        situationId = activeItem.id
                    )
                    onToggleSaveVerse(record)
                },
                onShare = {
                    val shareText = buildString {
                        appendLine(activeItem.localizedTitle(language))
                        appendLine()
                        appendLine(activeItem.primaryArabic)
                        appendLine()
                        appendLine("${activeItem.primaryReference}:")
                        appendLine(activeItem.localizedPrimaryMeaning(language))
                        appendLine()
                        appendLine(activeItem.dailyAction)
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, activeItem.primaryReference)
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(intent, copy.shareVerseBtn))
                    }.onFailure {
                        onShowMessage("Share app unavailable")
                    }
                },
                onTriggerEmergency = {
                    onMarkSituationExplored(activeItem.id, activeItem.group, true)
                    showEmergencyModal = true
                }
            )
        } else {
            // Browse & AI Smart Search Main View
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_situations_screen"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Ornate Calligraphic Header Banner matching Mockup #6
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "جَنَّتْ كِی طَرَفْ",
                        fontFamily = AmiriFontFamily,
                        fontSize = 32.sp,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        OrnamentalDiamondDivider(modifier = Modifier.weight(1f))
                        Text(
                            text = "  ${copy.tabSituations.uppercase(Locale.US)}  ",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.goldAccent,
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.Bold
                        )
                        OrnamentalDiamondDivider(modifier = Modifier.weight(1f))
                    }
                    Text(
                        text = copy.situationsTitle,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = copy.situationsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // AI Smart Feeling Search Card
                JannatSectionCard(
                    elevated = true,
                    accentBorderColor = palette.emeraldAccent.copy(alpha = 0.55f)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text(copy.situationsSearchHint) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.goldAccent)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank() || aiSearchState !is AiSituationSearchUiState.Idle) {
                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                        onClearSearch()
                                    }
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.goldAccent,
                            unfocusedBorderColor = palette.cardBorder,
                            focusedLabelColor = palette.goldAccent,
                            cursorColor = palette.goldAccent
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("situations_search_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onSmartSearch(searchQuery) },
                            enabled = searchQuery.isNotBlank() && aiSearchState !is AiSituationSearchUiState.Loading,
                            border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.emeraldAccent,
                                contentColor = if (palette.isDark) Color(0xFF03140E) else Color.White
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("situations_search_btn")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(copy.situationsSearchBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }

                    // AI Search Result / Loading / Error State
                    when (aiSearchState) {
                        is AiSituationSearchUiState.Loading -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = palette.goldAccent,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.goldAccent
                                )
                            }
                        }

                        is AiSituationSearchUiState.Success -> {
                            val match = aiSearchState.match
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.tealContainer.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("situations_ai_result_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = palette.goldContainer
                                    ) {
                                        Text(
                                            text = "✦ ${copy.aiReflectionBadgeLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.goldAccent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    if (match.reflection.isNotBlank()) {
                                        Text(
                                            text = match.reflection,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 21.sp
                                        )
                                    }
                                    if (match.immediateAction.isNotBlank()) {
                                        Text(
                                            text = "${copy.dailyActionTitle}: ${match.immediateAction}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.emeraldAccent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    val matchedSituations = match.matchedSituationIds.mapNotNull {
                                        SituationsLibrary.findById(it)
                                    }
                                    if (matchedSituations.isNotEmpty()) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            matchedSituations.forEach { sit ->
                                                Surface(
                                                    onClick = { openSituation(sit) },
                                                    shape = RoundedCornerShape(50),
                                                    color = palette.cardElevatedBg,
                                                    border = BorderStroke(1.dp, palette.goldAccent)
                                                ) {
                                                    Text(
                                                        text = sit.localizedTitle(language),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = palette.goldAccent,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Text(
                                        text = copy.scholarNote,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        is AiSituationSearchUiState.Error -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.crimsonContainer,
                                border = BorderStroke(1.dp, palette.crimsonAccent.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = aiSearchState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    TextButton(onClick = { onSmartSearch(searchQuery) }) {
                                        Text(copy.situationsSearchBtn, color = palette.goldAccent)
                                    }
                                }
                            }
                        }

                        AiSituationSearchUiState.Idle -> Unit
                    }
                }

                // "Surprise Me" + Saved Verses + Explored History + Emergency Quick Bar
                GoldPrimaryButton(
                    text = copy.surpriseMeBtn,
                    onClick = {
                        val pick = SituationsLibrary.pickSurpriseGuidance(selectedSituation?.id)
                        openSituation(pick)
                    },
                    modifier = Modifier.testTag("situations_surprise_btn")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showSavedModal = true },
                        border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("situations_saved_chip")
                    ) {
                        Icon(Icons.Rounded.Bookmark, null, tint = palette.goldAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${copy.savedVersesLabel} (${savedVerses.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.goldAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = { showExploredModal = true },
                        border = BorderStroke(1.dp, palette.emeraldAccent.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("situations_explored_chip")
                    ) {
                        Icon(Icons.Rounded.History, null, tint = palette.emeraldAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${copy.exploredHistoryLabel} (${exploredSituations.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.emeraldAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Direct Emergency Trigger Button
                Surface(
                    onClick = { showEmergencyModal = true },
                    shape = RoundedCornerShape(16.dp),
                    color = palette.crimsonContainer,
                    border = BorderStroke(1.4.dp, palette.crimsonAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("situations_top_emergency_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = palette.crimsonAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = copy.emergencyHelpCta,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (palette.isDark) Color.White else palette.crimsonAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Category Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All (${situations.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.goldContainer,
                            selectedLabelColor = palette.goldAccent
                        ),
                        modifier = Modifier.testTag("situations_cat_all")
                    )
                    SituationCategoryGroup.entries.forEach { group ->
                        val count = situations.count { it.group == group }
                        FilterChip(
                            selected = selectedCategory == group,
                            onClick = {
                                selectedCategory = if (selectedCategory == group) null else group
                            },
                            label = { Text("${group.localizedTitle(language)} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.tealContainer,
                                selectedLabelColor = palette.emeraldAccent
                            ),
                            modifier = Modifier.testTag("situations_cat_${group.key}")
                        )
                    }
                }

                // Situation Cards Grouped by Category
                val localFiltered = remember(searchQuery, selectedCategory, situations) {
                    val base = if (searchQuery.isBlank()) situations else SituationsLibrary.searchLocal(searchQuery)
                    if (selectedCategory == null) base else base.filter { it.group == selectedCategory }
                }

                val groupsToRender = if (selectedCategory != null) {
                    listOf(selectedCategory!!)
                } else {
                    SituationCategoryGroup.entries
                }

                groupsToRender.forEach { group ->
                    val items = localFiltered.filter { it.group == group }
                    if (items.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val catIcon = when (group) {
                                    SituationCategoryGroup.SPIRITUAL -> Icons.Rounded.Shield
                                    SituationCategoryGroup.EMOTIONAL -> Icons.Rounded.Favorite
                                    SituationCategoryGroup.LIFE -> Icons.Rounded.Explore
                                    SituationCategoryGroup.GROWTH -> Icons.Rounded.TrendingUp
                                }
                                Icon(catIcon, null, tint = palette.goldAccent, modifier = Modifier.size(20.dp))
                                Text(
                                    text = "${group.localizedTitle(language)} (${items.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            items.forEach { item ->
                                val isExplored = exploredSituations.any { it.situationId == item.id }
                                val isBookmarked = savedVerses.any { it.verseId == "sit_${item.id}" }
                                Surface(
                                    onClick = { openSituation(item) },
                                    shape = RoundedCornerShape(18.dp),
                                    color = palette.cardBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (item.isEmergencySensitive) {
                                            palette.crimsonAccent.copy(alpha = 0.45f)
                                        } else {
                                            palette.cardBorder
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("situation_card_${item.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = item.localizedTitle(language),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                if (item.isEmergencySensitive) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Shield,
                                                        contentDescription = "Emergency Mode",
                                                        tint = palette.crimsonAccent,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                                if (isBookmarked) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Bookmark,
                                                        contentDescription = "Saved",
                                                        tint = palette.goldAccent,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                                if (isExplored) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = "Explored",
                                                        tint = palette.emeraldAccent,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = item.primaryReference,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.goldAccent
                                        )
                                        Text(
                                            text = item.localizedPrimaryMeaning(language),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(78.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SituationDetailContent(
    item: SituationItem,
    language: AppLanguage,
    selectedQari: QariVoice,
    selectedAudioMode: TilawatAudioMode,
    audioState: AudioPlaybackState,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onSelectQari: (QariVoice) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onSelectAudioMode: (TilawatAudioMode) -> Unit,
    onPlayAyahKeys: (List<String>, String) -> Unit,
    onToggleBookmark: () -> Unit,
    onShare: () -> Unit,
    onTriggerEmergency: () -> Unit
) {
    val palette = LocalJannatPalette.current
    val copy = localizedCopy(language)
    val mainAudioTag = "situation_main_${item.id}"
    val isPlayingMain = audioState.isPlaying && audioState.activeTag == mainAudioTag
    val isBufferingMain = audioState.isBuffering && audioState.activeTag == mainAudioTag

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("situation_detail_view"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onBack,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier.testTag("situation_detail_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = palette.goldAccent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(copy.wizardBackBtn, color = palette.goldAccent)
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.tealContainer
            ) {
                Text(
                    text = item.group.localizedTitle(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.emeraldAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        Text(
            text = item.localizedTitle(language),
            style = MaterialTheme.typography.headlineSmall,
            color = palette.goldAccent,
            fontWeight = FontWeight.Bold
        )

        // Emergency Mode Alert CTA for Sensitive Categories
        if (item.isEmergencySensitive) {
            Surface(
                onClick = onTriggerEmergency,
                shape = RoundedCornerShape(18.dp),
                color = palette.crimsonContainer,
                border = BorderStroke(1.6.dp, palette.crimsonAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("situation_emergency_btn")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = palette.crimsonAccent,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = copy.emergencyHelpCta,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (palette.isDark) Color.White else palette.crimsonAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = copy.emergencyTimerTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.goldAccent
                        )
                    }
                }
            }
        }

        // Primary Quranic Ayah Card + Audio + Bookmark + Share
        JannatSectionCard(
            elevated = true,
            accentBorderColor = palette.goldAccent.copy(alpha = 0.7f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.goldContainer,
                    border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = item.primaryReference,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("situation_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isBookmarked) copy.savedVerseBtn else copy.saveVerseBtn,
                            tint = if (isBookmarked) palette.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("situation_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = copy.shareVerseBtn,
                            tint = palette.emeraldAccent
                        )
                    }
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = item.primaryArabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 24.sp,
                    lineHeight = 40.sp,
                    color = palette.arabicInk,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (language != AppLanguage.ARABIC && item.primaryTranslationUr.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = item.primaryTranslationUr,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 25.sp,
                        color = palette.emeraldAccent,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (language != AppLanguage.URDU && language != AppLanguage.ARABIC) {
                Text(
                    text = item.localizedPrimaryMeaning(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 22.sp
                )
            }

            Text(
                text = item.primaryRoman,
                style = MaterialTheme.typography.bodySmall,
                color = palette.goldAccent,
                fontWeight = FontWeight.Medium
            )

            // Qari voice chips & playback speed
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

            Button(
                onClick = { onPlayAyahKeys(listOf(item.primaryAyahRef), mainAudioTag) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPlayingMain) palette.emeraldAccent else palette.goldAccent,
                    contentColor = if (palette.isDark) Color(0xFF051510) else Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("situation_play_audio_btn")
            ) {
                if (isBufferingMain) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = if (isPlayingMain) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isPlayingMain) "Stop (${selectedQari.shortName})" else "${copy.listenQariBtn} (${selectedQari.shortName})",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Understanding the Ayah
        JannatSectionCard(accentBorderColor = palette.cobaltAccent.copy(alpha = 0.55f)) {
            Text(
                text = copy.understandingAyahTitle,
                style = MaterialTheme.typography.titleMedium,
                color = palette.goldAccent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = item.understanding,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp
            )
        }

        // Practical Guidance (Do / Avoid / Lesson)
        JannatSectionCard(accentBorderColor = palette.emeraldAccent.copy(alpha = 0.55f)) {
            Text(
                text = copy.practicalGuidanceTitle,
                style = MaterialTheme.typography.titleMedium,
                color = palette.goldAccent,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "✓ ${copy.doLabel}:",
                style = MaterialTheme.typography.labelLarge,
                color = palette.emeraldAccent,
                fontWeight = FontWeight.Bold
            )
            item.doSteps.forEach { step ->
                Text(
                    text = "• $step",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(4.dp))
            Text(
                text = "✕ ${copy.avoidLabel}:",
                style = MaterialTheme.typography.labelLarge,
                color = palette.crimsonAccent,
                fontWeight = FontWeight.Bold
            )
            item.avoidSteps.forEach { avoid ->
                Text(
                    text = "• $avoid",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.goldContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = copy.lessonLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.lesson,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Related Quranic Verses
        if (item.relatedVerses.isNotEmpty()) {
            JannatSectionCard(accentBorderColor = palette.tealAccent.copy(alpha = 0.5f)) {
                Text(
                    text = copy.relatedVersesTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.goldAccent,
                    fontWeight = FontWeight.Bold
                )
                item.relatedVerses.forEach { rel ->
                    val relTag = "sit_rel_${item.id}_${rel.ayahRef}"
                    val isPlayingRel = audioState.isPlaying && audioState.activeTag == relTag
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.cardElevatedBg,
                        border = BorderStroke(1.dp, palette.cardBorder),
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
                                Text(
                                    text = rel.reference,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.emeraldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { onPlayAyahKeys(listOf(rel.ayahRef), relTag) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlayingRel) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = copy.listenQariBtn,
                                        tint = if (isPlayingRel) palette.emeraldAccent else palette.goldAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = rel.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    lineHeight = 34.sp,
                                    color = palette.arabicInk,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Text(
                                text = rel.meaning,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Related Duas (Badged Quranic Dua vs Hadith Dua)
        if (item.relatedDuas.isNotEmpty()) {
            JannatSectionCard(accentBorderColor = palette.goldAccent.copy(alpha = 0.5f)) {
                Text(
                    text = copy.relatedDuasTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.goldAccent,
                    fontWeight = FontWeight.Bold
                )
                item.relatedDuas.forEach { dua ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.cardElevatedBg,
                        border = BorderStroke(1.dp, palette.cardBorder),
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
                                Text(
                                    text = dua.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (dua.isQuranicDua) palette.tealContainer else palette.goldContainer,
                                    border = BorderStroke(
                                        1.dp,
                                        if (dua.isQuranicDua) palette.emeraldAccent else palette.goldAccent
                                    )
                                ) {
                                    Text(
                                        text = if (dua.isQuranicDua) copy.quranBadgeLabel else copy.hadithBadgeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (dua.isQuranicDua) palette.emeraldAccent else palette.goldAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = dua.sourceRef,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.tealAccent
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = dua.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    lineHeight = 34.sp,
                                    color = palette.arabicInk,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Text(
                                text = dua.roman,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.goldAccent
                            )
                            Text(
                                text = dua.meaning,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Daily Action Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.tealContainer,
            border = BorderStroke(1.3.dp, palette.emeraldAccent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "✦ ${copy.dailyActionTitle}",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.emeraldAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.dailyAction,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 22.sp
                )
            }
        }
    }
}

@Composable
private fun EmergencyShieldDialog(
    language: AppLanguage,
    audioState: AudioPlaybackState,
    selectedQari: QariVoice,
    onPlayAyahKeys: (List<String>, String) -> Unit,
    onStopAudio: () -> Unit,
    onOpenRelapseRecovery: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalJannatPalette.current
    val copy = localizedCopy(language)
    var remainingSeconds by remember { mutableIntStateOf(300) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning) {
        while (timerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        }
        if (remainingSeconds == 0) {
            timerRunning = false
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val progress = ((300 - remainingSeconds) / 300f).coerceIn(0f, 1f)

    val glowTransition = rememberInfiniteTransition(label = "emergency_pulse")
    val glowAlpha by glowTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.98f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "emergency_alpha"
    )

    Dialog(
        onDismissRequest = {
            onStopAudio()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF1F060D),
                            palette.bgMid,
                            palette.bgBottom
                        )
                    )
                )
                .safeDrawingPadding()
                .padding(16.dp)
                .testTag("emergency_shield_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, null, tint = palette.crimsonAccent, modifier = Modifier.size(28.dp))
                        Text(
                            text = copy.emergencyShieldTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = {
                            onStopAudio()
                            onDismiss()
                        }
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Text(
                    text = copy.emergencyShieldMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFDE68A),
                    lineHeight = 22.sp
                )

                // 5-Minute Urge Reset Timer Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.4.dp, palette.goldAccent.copy(alpha = glowAlpha)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Timer, null, tint = palette.goldAccent)
                            Text(
                                text = copy.emergencyTimerTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.goldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "%02d:%02d", mins, secs),
                            style = MaterialTheme.typography.displayMedium,
                            color = if (remainingSeconds == 0) palette.emeraldAccent else Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("emergency_timer_display")
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            color = palette.emeraldAccent,
                            trackColor = palette.cardBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { timerRunning = !timerRunning },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.goldAccent,
                                    contentColor = Color(0xFF051510)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("emergency_timer_toggle_btn")
                            ) {
                                Icon(
                                    imageVector = if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (timerRunning) "Pause" else copy.emergencyStartTimerBtn, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    timerRunning = false
                                    remainingSeconds = 300
                                },
                                border = BorderStroke(1.dp, palette.cardBorder)
                            ) {
                                Icon(Icons.Rounded.Refresh, null, tint = palette.goldAccent)
                                Spacer(Modifier.width(4.dp))
                                Text(copy.emergencyResetTimerBtn, color = palette.goldAccent)
                            }
                        }
                    }
                }

                // Quran 23:97-98 & Surah An-Naas 114:1-6
                val emergencyTag1 = "emergency_muminun_97_98"
                EmergencyAyahCard(
                    title = "Surah Al-Mu'minun 23:97–98",
                    arabic = "رَّبِّ أَعُوذُ بِكَ مِنْ هَمَزَاتِ الشَّيَاطِينِ ۝ وَأَعُوذُ بِكَ رَبِّ أَن يَحْضُرُونِ",
                    meaning = "My Lord, I seek refuge in You from the incitements of the devils, and I seek refuge in You lest they be present with me.",
                    isPlaying = audioState.isPlaying && audioState.activeTag == emergencyTag1,
                    playLabel = "${copy.listenQariBtn} (${selectedQari.shortName})",
                    onPlayToggle = { onPlayAyahKeys(listOf("23:97", "23:98"), emergencyTag1) }
                )

                val emergencyTag2 = "emergency_naas_114"
                EmergencyAyahCard(
                    title = "Surah An-Naas 114:1–6",
                    arabic = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ",
                    meaning = "Say, 'I seek refuge in the Lord of mankind, Sovereign of mankind, God of mankind, from the evil of the retreating whisperer who whispers into the breasts of mankind — from among the jinn and mankind.'",
                    isPlaying = audioState.isPlaying && audioState.activeTag == emergencyTag2,
                    playLabel = "${copy.listenQariBtn} (${selectedQari.shortName})",
                    onPlayToggle = {
                        onPlayAyahKeys(listOf("114:1", "114:2", "114:3", "114:4", "114:5", "114:6"), emergencyTag2)
                    }
                )

                // 3 Immediate Practical Steps
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.dp, palette.emeraldAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = copy.practicalGuidanceTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.emeraldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text("1. Stand up immediately, put your phone down, and leave the isolated room.", style = MaterialTheme.typography.bodySmall, color = Color.White)
                        Text("2. Perform fresh Wudu with cool water and recite A'udhu billahi minash-shaitanir-rajeem 10 times.", style = MaterialTheme.typography.bodySmall, color = Color.White)
                        Text("3. Pray 2 Rakat Salat-ul-Hajah/Taubah or join family/friends where Allah's remembrance protects you.", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }

                OutlinedButton(
                    onClick = {
                        onStopAudio()
                        onOpenRelapseRecovery()
                    },
                    border = BorderStroke(1.dp, palette.crimsonAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, null, tint = palette.crimsonAccent)
                    Spacer(Modifier.width(6.dp))
                    Text(copy.noRelapsed, color = palette.crimsonAccent)
                }
            }
        }
    }
}

@Composable
private fun EmergencyAyahCard(
    title: String,
    arabic: String,
    meaning: String,
    isPlaying: Boolean,
    playLabel: String,
    onPlayToggle: () -> Unit
) {
    val palette = LocalJannatPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.cardBg,
        border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.6f)),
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
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.goldAccent,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    onClick = onPlayToggle,
                    shape = RoundedCornerShape(50),
                    color = if (isPlaying) palette.tealContainer else palette.goldContainer,
                    border = BorderStroke(1.dp, if (isPlaying) palette.emeraldAccent else palette.goldAccent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = if (isPlaying) palette.emeraldAccent else palette.goldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isPlaying) "Stop" else playLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isPlaying) palette.emeraldAccent else palette.goldAccent
                        )
                    }
                }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = arabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 36.sp,
                    color = palette.arabicInk,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                text = meaning,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun SavedVersesDialog(
    title: String,
    savedVerses: List<SavedVerseRecord>,
    audioState: AudioPlaybackState,
    onPlayAyahKeys: (List<String>, String) -> Unit,
    onRemoveVerse: (SavedVerseRecord) -> Unit,
    onOpenSituation: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalJannatPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevatedBg,
        title = { Text(title, color = palette.goldAccent, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (savedVerses.isEmpty()) {
                    Text(
                        text = "No saved verses yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    savedVerses.forEach { verse ->
                        val playing = audioState.isPlaying && audioState.activeTag == "saved_${verse.verseId}"
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.cardBg,
                            border = BorderStroke(1.dp, palette.cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !verse.situationId.isNullOrBlank()) {
                                    verse.situationId?.let(onOpenSituation)
                                }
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
                                    Text(
                                        text = verse.reference,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row {
                                        if (verse.ayahRef.isNotBlank()) {
                                            IconButton(
                                                onClick = { onPlayAyahKeys(listOf(verse.ayahRef), "saved_${verse.verseId}") },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (playing) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                                    contentDescription = "Listen",
                                                    tint = palette.emeraldAccent,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { onRemoveVerse(verse) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Remove",
                                                tint = palette.crimsonAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = verse.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 18.sp,
                                    lineHeight = 30.sp,
                                    color = palette.arabicInk
                                )
                                Text(
                                    text = verse.translation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK", color = palette.goldAccent)
            }
        }
    )
}

@Composable
private fun ExploredHistoryDialog(
    title: String,
    explored: List<ExploredSituationRecord>,
    language: AppLanguage,
    onSelectSituation: (SituationItem) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalJannatPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevatedBg,
        title = { Text(title, color = palette.emeraldAccent, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (explored.isEmpty()) {
                    Text(
                        text = "No explored situations yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    explored.forEach { rec ->
                        val item = SituationsLibrary.findById(rec.situationId)
                        if (item != null) {
                            Surface(
                                onClick = { onSelectSituation(item) },
                                shape = RoundedCornerShape(12.dp),
                                color = palette.cardBg,
                                border = BorderStroke(1.dp, palette.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.localizedTitle(language),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${item.primaryReference} · ${rec.exploreCount}x",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.goldAccent
                                        )
                                    }
                                    if (rec.emergencyUsed) {
                                        Icon(Icons.Rounded.Shield, null, tint = palette.crimsonAccent, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK", color = palette.goldAccent)
            }
        }
    )
}

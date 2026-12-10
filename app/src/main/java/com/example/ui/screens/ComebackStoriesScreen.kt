package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.AppLanguage
import com.example.data.ComebackCategory
import com.example.data.ComebackProgressStore
import com.example.data.ComebackStoriesLibrary
import com.example.data.ComebackStoriesRepository
import com.example.data.ComebackStoryPerson
import com.example.data.StoryEra
import com.example.data.StoryFaithGroup
import com.example.ui.theme.PlayfairDisplayFontFamily

private val CbDeepNavy = Color(0xFF03060E)
private val CbMidnightNavy = Color(0xFF0A1428)
private val CbCardDark = Color(0xFF0E1B33)
private val CbGold = Color(0xFFE6C27A)
private val CbCyan = Color(0xFF00F0FF)
private val CbEmerald = Color(0xFF34D399)
private val CbAmber = Color(0xFFF59E0B)
private val CbRose = Color(0xFFFB7185)
private val CbWhite = Color(0xFFF8FAFC)
private val CbMist = Color(0xFFCBD5E1)

private enum class ComebackQuickFilter {
    ALL, MUSLIM, NON_MUSLIM, HISTORICAL, MODERN, FAVORITES
}

@Composable
fun ComebackStoriesScreen(
    language: AppLanguage,
    onClose: () -> Unit,
    onOpenFightingFor: () -> Unit,
    onOpenFutureLetter: () -> Unit
) {
    val context = LocalContext.current
    val allStories = remember(context) { ComebackStoriesRepository.loadStories(context) }
    var favoriteIds by remember(context) { mutableStateOf(ComebackProgressStore.getFavoriteIds(context)) }
    var progressMap by remember(context) { mutableStateOf(ComebackProgressStore.getAllProgress(context)) }

    var searchQuery by remember { mutableStateOf("") }
    var quickFilter by remember { mutableStateOf(ComebackQuickFilter.ALL) }
    var categoryFilter by remember { mutableStateOf<ComebackCategory?>(null) }
    var selectedStoryId by remember { mutableStateOf<String?>(null) }

    val selectedStory = remember(selectedStoryId, allStories) {
        selectedStoryId?.let { id -> allStories.firstOrNull { it.id == id } }
    }
    val dailyFeatured = remember(allStories) { ComebackStoriesRepository.dailyFeatured(allStories) }

    val muslimCount = remember(allStories) { allStories.count { it.faithGroup == StoryFaithGroup.MUSLIM } }
    val nonMuslimCount = remember(allStories) { allStories.count { it.faithGroup == StoryFaithGroup.NON_MUSLIM } }
    val histCount = remember(allStories) { allStories.count { it.era == StoryEra.HISTORICAL } }
    val modernCount = remember(allStories) { allStories.count { it.era == StoryEra.MODERN } }

    val filteredStories = remember(allStories, searchQuery, quickFilter, categoryFilter, favoriteIds, language) {
        val q = searchQuery.trim().lowercase()
        allStories.filter { person ->
            val matchesQuick = when (quickFilter) {
                ComebackQuickFilter.ALL -> true
                ComebackQuickFilter.MUSLIM -> person.faithGroup == StoryFaithGroup.MUSLIM
                ComebackQuickFilter.NON_MUSLIM -> person.faithGroup == StoryFaithGroup.NON_MUSLIM
                ComebackQuickFilter.HISTORICAL -> person.era == StoryEra.HISTORICAL
                ComebackQuickFilter.MODERN -> person.era == StoryEra.MODERN
                ComebackQuickFilter.FAVORITES -> person.id in favoriteIds
            }
            val matchesCategory = categoryFilter == null || person.category == categoryFilter
            val matchesSearch = q.isBlank() ||
                person.name.lowercase().contains(q) ||
                person.subtitle.get(language).lowercase().contains(q) ||
                person.shortBio.get(language).lowercase().contains(q) ||
                person.sobrietyMilestone.get(language).lowercase().contains(q) ||
                person.category.label.get(language).lowercase().contains(q)
            matchesQuick && matchesCategory && matchesSearch
        }
    }

    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val glowTransition = rememberInfiniteTransition(label = "cb_ambient")
    val glowAlpha by glowTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "cb_glow_alpha"
    )

    Dialog(
        onDismissRequest = {
            if (selectedStory != null) selectedStoryId = null else onClose()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler {
            if (selectedStory != null) selectedStoryId = null else onClose()
        }

        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(CbDeepNavy, CbMidnightNavy, CbDeepNavy)))
                    .safeDrawingPadding()
                    .testTag("comeback_stories_screen"),
                contentAlignment = Alignment.TopCenter
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(CbGold.copy(alpha = 0.14f * glowAlpha), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.12f),
                            radius = size.minDimension * 0.65f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(CbCyan.copy(alpha = 0.12f * glowAlpha), Color.Transparent),
                            center = Offset(size.width * 0.15f, size.height * 0.85f),
                            radius = size.minDimension * 0.7f
                        )
                    )
                }

                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Top Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectedStory != null) {
                            OutlinedButton(
                                onClick = { selectedStoryId = null },
                                border = BorderStroke(1.dp, CbGold.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .height(42.dp)
                                    .testTag("comeback_back_to_list_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = CbGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU, AppLanguage.ARABIC -> "تمام کہانیاں"
                                        AppLanguage.ROMAN_URDU -> "Library (${allStories.size})"
                                        else -> "All ${allStories.size} Stories"
                                    },
                                    color = CbGold,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CbGold.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, CbGold.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = "✦ ${allStories.size} DOCUMENTED RECOVERY STORIES",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = CbGold,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = ComebackStoriesLibrary.featureName.get(language),
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CbWhite
                                )
                                Text(
                                    text = ComebackStoriesLibrary.tagline.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CbCyan
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (selectedStory != null) {
                                val isFav = selectedStory.id in favoriteIds
                                IconButton(
                                    onClick = { favoriteIds = ComebackProgressStore.toggleFavorite(context, selectedStory.id) },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("comeback_detail_fav_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Favorite story",
                                        tint = if (isFav) CbRose else CbGold
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val shareText = buildString {
                                            append("${selectedStory.name} — ${selectedStory.sobrietyMilestone.get(language)}\n\n")
                                            selectedStory.verifiedQuotes.firstOrNull()?.let {
                                                append("${it.quoteText.get(language)}\n— ${it.attribution}\n\n")
                                            }
                                            append(selectedStory.originalTakeaway.get(language))
                                        }
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, selectedStory.name))
                                    },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("comeback_detail_share_btn")
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Share story", tint = CbCyan)
                                }
                            }
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("comeback_close_btn")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close Comeback Stories", tint = CbWhite)
                            }
                        }
                    }

                    if (selectedStory == null) {
                        // Search Field
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = CbGold) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = CbMist)
                                    }
                                }
                            },
                            placeholder = {
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU, AppLanguage.ARABIC -> "نام، زمرہ یا کہانی تلاش کریں (${allStories.size})..."
                                        AppLanguage.ROMAN_URDU -> "Naam ya kahani talash karein (${allStories.size})..."
                                        else -> "Search ${allStories.size} stories by name, era, or topic..."
                                    },
                                    color = CbMist.copy(alpha = 0.7f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = CbWhite,
                                unfocusedTextColor = CbWhite,
                                focusedBorderColor = CbGold,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                                focusedContainerColor = CbCardDark.copy(alpha = 0.75f),
                                unfocusedContainerColor = CbCardDark.copy(alpha = 0.65f)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("comeback_search_input")
                        )

                        // Quick Faith & Era Filters
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val quickTabs = listOf(
                                Triple(ComebackQuickFilter.ALL, "All (${allStories.size})", "comeback_filter_all"),
                                Triple(ComebackQuickFilter.MUSLIM, "Muslim ($muslimCount)", "comeback_filter_muslim"),
                                Triple(ComebackQuickFilter.NON_MUSLIM, "Non-Muslim ($nonMuslimCount)", "comeback_filter_non_muslim"),
                                Triple(ComebackQuickFilter.HISTORICAL, "Historical ($histCount)", "comeback_filter_historical"),
                                Triple(ComebackQuickFilter.MODERN, "Modern ($modernCount)", "comeback_filter_modern"),
                                Triple(ComebackQuickFilter.FAVORITES, "Saved (${favoriteIds.size})", "comeback_filter_favorites")
                            )
                            quickTabs.forEach { (filterVal, label, tag) ->
                                val selected = quickFilter == filterVal
                                FilterChip(
                                    selected = selected,
                                    onClick = { quickFilter = filterVal },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CbGold.copy(alpha = 0.22f),
                                        selectedLabelColor = CbGold,
                                        labelColor = CbMist
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = Color.White.copy(alpha = 0.16f),
                                        selectedBorderColor = CbGold
                                    ),
                                    modifier = Modifier.testTag(tag)
                                )
                            }
                        }

                        // Topic Category Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = categoryFilter == null,
                                onClick = { categoryFilter = null },
                                label = { Text("All Topics", style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CbCyan.copy(alpha = 0.18f),
                                    selectedLabelColor = CbCyan,
                                    labelColor = CbMist
                                ),
                                modifier = Modifier.testTag("comeback_cat_all")
                            )
                            ComebackCategory.entries.forEach { cat ->
                                val sel = categoryFilter == cat
                                FilterChip(
                                    selected = sel,
                                    onClick = { categoryFilter = if (sel) null else cat },
                                    label = { Text(cat.label.get(language), style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CbCyan.copy(alpha = 0.18f),
                                        selectedLabelColor = CbCyan,
                                        labelColor = CbMist
                                    ),
                                    modifier = Modifier.testTag("comeback_cat_${cat.rawKey}")
                                )
                            }
                        }

                        // Lazy Library List + Daily Featured Spotlight Banner
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("comeback_library_list"),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            if (dailyFeatured != null && quickFilter == ComebackQuickFilter.ALL && searchQuery.isBlank() && categoryFilter == null) {
                                item(key = "daily_spotlight") {
                                    DailySpotlightCard(
                                        person = dailyFeatured,
                                        language = language,
                                        onOpenStory = { selectedStoryId = dailyFeatured.id }
                                    )
                                }
                            }

                            if (filteredStories.isEmpty()) {
                                item(key = "empty_state") {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = CbCardDark.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, CbGold.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "No matching stories found",
                                                color = CbGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Clear search or switch filters to explore all ${allStories.size} stories.",
                                                color = CbMist,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            OutlinedButton(
                                                onClick = {
                                                    searchQuery = ""
                                                    quickFilter = ComebackQuickFilter.ALL
                                                    categoryFilter = null
                                                },
                                                border = BorderStroke(1.dp, CbCyan)
                                            ) {
                                                Text("Reset Filters", color = CbCyan)
                                            }
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(filteredStories, key = { _, p -> p.id }) { idx, person ->
                                    StoryLibraryCard(
                                        indexNumber = idx + 1,
                                        person = person,
                                        language = language,
                                        isFavorite = person.id in favoriteIds,
                                        readPercent = progressMap[person.id] ?: 0,
                                        onToggleFavorite = {
                                            favoriteIds = ComebackProgressStore.toggleFavorite(context, person.id)
                                        },
                                        onClick = { selectedStoryId = person.id }
                                    )
                                }
                            }
                        }

                        // Cross-Feature Action Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenFightingFor,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CbGold,
                                    contentColor = Color(0xFF0B1120)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("comeback_to_fighting_for_btn")
                            ) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Fighting For?",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenFutureLetter,
                                border = BorderStroke(1.2.dp, CbEmerald),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("comeback_to_future_letter_btn")
                            ) {
                                Icon(Icons.Rounded.EditNote, contentDescription = null, tint = CbEmerald, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Future Letter",
                                    color = CbEmerald,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    } else {
                        // Detail View
                        val currentIdx = allStories.indexOfFirst { it.id == selectedStory.id }.coerceAtLeast(0)
                        val related = remember(selectedStory, allStories) {
                            ComebackStoriesRepository.relatedStories(selectedStory, allStories)
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            ComebackPersonDetailView(
                                person = selectedStory,
                                indexLabel = "STORY ${currentIdx + 1} / ${allStories.size}",
                                language = language,
                                relatedStories = related,
                                onProgressChanged = { pct ->
                                    ComebackProgressStore.saveProgress(context, selectedStory.id, pct)
                                    progressMap = ComebackProgressStore.getAllProgress(context)
                                },
                                onSelectStory = { nextId -> selectedStoryId = nextId },
                                onPrevStory = if (currentIdx > 0) {
                                    { selectedStoryId = allStories[currentIdx - 1].id }
                                } else null,
                                onNextStory = if (currentIdx < allStories.lastIndex) {
                                    { selectedStoryId = allStories[currentIdx + 1].id }
                                } else null
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailySpotlightCard(
    person: ComebackStoryPerson,
    language: AppLanguage,
    onOpenStory: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CbCardDark.copy(alpha = 0.94f),
        border = BorderStroke(1.4.dp, CbGold.copy(alpha = 0.8f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("comeback_daily_featured_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenStory)
            ) {
                StoryAvatar(person = person, size = 72.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = CbGold, modifier = Modifier.size(14.dp))
                        Text(
                            text = when (language) {
                                AppLanguage.URDU, AppLanguage.ARABIC -> "آج کی نمایاں کہانی"
                                AppLanguage.ROMAN_URDU -> "AAJ KI KHAAS KAHANI"
                                else -> "TODAY'S FEATURED STORY"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = CbGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = person.name,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = CbWhite
                    )
                    Text(
                        text = person.sobrietyMilestone.get(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = CbEmerald,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Documented Public Quote Spotlight Card
            person.verifiedQuotes.firstOrNull()?.let { q ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0A172B),
                    border = BorderStroke(1.dp, CbGold.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("comeback_verified_quotes_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = CbGold, modifier = Modifier.size(15.dp))
                            Text(
                                text = "DOCUMENTED STATEMENT",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = CbGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = q.quoteText.get(language),
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = CbWhite,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Original App Takeaway Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CbCyan.copy(alpha = 0.09f),
                border = BorderStroke(1.dp, CbCyan.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("comeback_original_takeaway_card")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ORIGINAL APP TAKEAWAY (NOT A QUOTE)",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = CbCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = person.originalTakeaway.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = CbWhite,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    onClick = onOpenStory,
                    shape = RoundedCornerShape(50),
                    color = CbGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, CbGold.copy(alpha = 0.65f)),
                    modifier = Modifier.testTag("comeback_open_daily_btn")
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.URDU, AppLanguage.ARABIC -> "مکمل کہانی اور 5 اسباق پڑھیں ←"
                            AppLanguage.ROMAN_URDU -> "Mukammal Kahani & 5 Lessons Parhein →"
                            else -> "Read Full Story & 5 Lessons →"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = CbGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryLibraryCard(
    indexNumber: Int,
    person: ComebackStoryPerson,
    language: AppLanguage,
    isFavorite: Boolean,
    readPercent: Int,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CbCardDark.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, CbGold.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("comeback_story_card_${person.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StoryAvatar(person = person, size = 68.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "#${indexNumber.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CbCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (person.faithGroup == StoryFaithGroup.MUSLIM) CbEmerald.copy(alpha = 0.16f) else CbGold.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = person.faithGroup.label.get(language),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (person.faithGroup == StoryFaithGroup.MUSLIM) CbEmerald else CbGold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.08f)
                        ) {
                            Text(
                                text = person.era.label.get(language),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = CbMist,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = person.name,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = CbWhite
                    )
                    Text(
                        text = person.subtitle.get(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = CbMist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("comeback_fav_btn_${person.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Save ${person.name}",
                        tint = if (isFavorite) CbRose else CbMist
                    )
                }
            }

            Text(
                text = person.shortBio.get(language),
                style = MaterialTheme.typography.bodySmall,
                color = CbMist,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CbCyan.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = person.category.label.get(language),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = CbCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (readPercent > 0) {
                    Text(
                        text = "$readPercent% read",
                        style = MaterialTheme.typography.labelSmall,
                        color = CbEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryAvatar(person: ComebackStoryPerson, size: Dp) {
    val context = LocalContext.current
    val historicalRes = person.historicalDrawableRes()
    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.8.dp, CbGold),
        color = CbMidnightNavy,
        modifier = Modifier.size(size)
    ) {
        if (historicalRes != null || person.imageUrl.isBlank()) {
            if (historicalRes != null) {
                Image(
                    painter = painterResource(historicalRes),
                    contentDescription = "${person.name} symbolic artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                MonogramFallback(person.monogram)
            }
        } else {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(person.imageUrl)
                    .addHeader("User-Agent", "JannatKiTarafAndroid/1.0")
                    .crossfade(true)
                    .build(),
                contentDescription = "${person.name} portrait",
                contentScale = ContentScale.Crop,
                loading = {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = CbGold, strokeWidth = 2.dp)
                    }
                },
                error = { MonogramFallback(person.monogram) },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun MonogramFallback(monogram: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(CbMidnightNavy, Color(0xFF15294A)))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = monogram,
            fontFamily = PlayfairDisplayFontFamily,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = CbGold
        )
    }
}

@Composable
private fun ComebackPersonDetailView(
    person: ComebackStoryPerson,
    indexLabel: String,
    language: AppLanguage,
    relatedStories: List<ComebackStoryPerson>,
    onProgressChanged: (Int) -> Unit,
    onSelectStory: (String) -> Unit,
    onPrevStory: (() -> Unit)?,
    onNextStory: (() -> Unit)?
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(person.id) {
        scrollState.scrollTo(0)
        onProgressChanged(20)
    }
    LaunchedEffect(scrollState.value, scrollState.maxValue, person.id) {
        if (scrollState.maxValue > 0) {
            val pct = ((scrollState.value.toFloat() / scrollState.maxValue.toFloat()) * 100f).toInt().coerceIn(20, 100)
            onProgressChanged(pct)
        }
    }

    val scrollFraction = if (scrollState.maxValue > 0) {
        (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
    } else 1f

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Live Reading Progress Track
        LinearProgressIndicator(
            progress = { scrollFraction.coerceAtLeast(0.05f) },
            color = CbGold,
            trackColor = Color.White.copy(alpha = 0.14f),
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(50))
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Header Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CbCardDark.copy(alpha = 0.94f),
                border = BorderStroke(1.2.dp, CbGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        StoryAvatar(person = person, size = 94.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = indexLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = CbCyan,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = person.name,
                                fontFamily = PlayfairDisplayFontFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = CbGold,
                                modifier = Modifier.testTag("comeback_person_title")
                            )
                            Text(
                                text = person.subtitle.get(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = CbMist
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CbEmerald.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, CbEmerald.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = person.sobrietyMilestone.get(language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CbEmerald,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(shape = RoundedCornerShape(50), color = CbGold.copy(alpha = 0.14f)) {
                            Text(
                                text = person.category.label.get(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = CbGold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.08f)) {
                            Text(
                                text = person.authenticityLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = CbMist,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = person.shortBio.get(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CbWhite,
                        lineHeight = 22.sp
                    )
                }
            }

            person.earlyLife?.let {
                StoryNarrativeBlock(
                    badge = when (language) {
                        AppLanguage.URDU, AppLanguage.ARABIC -> "ابتدائی زندگی"
                        AppLanguage.ROMAN_URDU -> "EARLY LIFE"
                        else -> "EARLY LIFE & BACKGROUND"
                    },
                    accent = CbMist,
                    body = it.get(language)
                )
            }

            StoryNarrativeBlock(
                badge = when (language) {
                    AppLanguage.URDU, AppLanguage.ARABIC -> "بڑی آزمائشیں اور جدوجہد"
                    AppLanguage.ROMAN_URDU -> "BARI MUSHKILAT AUR JADDOJAHAD"
                    else -> "MAJOR STRUGGLES"
                },
                accent = CbAmber,
                body = person.documentedHistory.get(language)
            )

            person.turningPoint?.let {
                StoryNarrativeBlock(
                    badge = when (language) {
                        AppLanguage.URDU, AppLanguage.ARABIC -> "زندگی بدل دینے والا موڑ"
                        AppLanguage.ROMAN_URDU -> "TURNING POINT"
                        else -> "THE TURNING POINT"
                    },
                    accent = CbCyan,
                    body = it.get(language)
                )
            }

            person.whatChanged?.let {
                StoryNarrativeBlock(
                    badge = when (language) {
                        AppLanguage.URDU, AppLanguage.ARABIC -> "عملی تبدیلی"
                        AppLanguage.ROMAN_URDU -> "KYA BADLA"
                        else -> "WHAT CHANGED"
                    },
                    accent = CbEmerald,
                    body = it.get(language)
                )
            }

            StoryNarrativeBlock(
                badge = when (language) {
                    AppLanguage.URDU, AppLanguage.ARABIC -> "تعمیرِ نو کا سفر"
                    AppLanguage.ROMAN_URDU -> "TRANSFORMATION JOURNEY"
                    else -> "TRANSFORMATION JOURNEY"
                },
                accent = CbEmerald,
                body = person.recoveryJourney.get(language)
            )

            person.achievements?.let {
                StoryNarrativeBlock(
                    badge = when (language) {
                        AppLanguage.URDU, AppLanguage.ARABIC -> "کامیابیاں اور ورثہ"
                        AppLanguage.ROMAN_URDU -> "ACHIEVEMENTS & LEGACY"
                        else -> "ACHIEVEMENTS & IMPACT"
                    },
                    accent = CbGold,
                    body = it.get(language)
                )
            }

            // 5 Key Lessons Section
            val lessons = person.fiveLessons.ifEmpty { listOf(person.whatTheyLearned) }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CbCardDark.copy(alpha = 0.9f),
                border = BorderStroke(1.2.dp, CbEmerald.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("comeback_five_lessons_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when (language) {
                            AppLanguage.URDU, AppLanguage.ARABIC -> "اس کہانی کے 5 اہم اسباق"
                            AppLanguage.ROMAN_URDU -> "5 IMPORTANT LESSONS"
                            else -> "5 IMPORTANT LESSONS"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = CbEmerald,
                        fontWeight = FontWeight.Bold
                    )
                    lessons.forEachIndexed { i, lesson ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.04f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = CbEmerald.copy(alpha = 0.2f),
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("${i + 1}", color = CbEmerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(
                                    text = lesson.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CbWhite,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                    }
                }
            }

            // Verified Public Quotations Section (strictly authentic)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF0A172B),
                border = BorderStroke(1.3.dp, CbGold.copy(alpha = 0.75f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("comeback_verified_quotes_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = CbGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = when (language) {
                                AppLanguage.URDU, AppLanguage.ARABIC -> "مستند عوامی بیانات"
                                AppLanguage.ROMAN_URDU -> "AUTHENTIC DOCUMENTED STATEMENTS"
                                else -> "DOCUMENTED PUBLIC STATEMENTS"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = CbGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    person.verifiedQuotes.forEach { q ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF10203A),
                            border = BorderStroke(1.dp, CbGold.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.FormatQuote, contentDescription = null, tint = CbGold, modifier = Modifier.size(20.dp))
                                Text(
                                    text = q.quoteText.get(language),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                    color = CbWhite,
                                    lineHeight = 22.sp
                                )
                                Text(
                                    text = "— ${q.attribution}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CbGold
                                )
                            }
                        }
                    }
                }
            }

            // Clearly Separated Original App Takeaway
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(350)) + slideInVertically(initialOffsetY = { it / 8 })
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CbCyan.copy(alpha = 0.1f),
                    border = BorderStroke(1.3.dp, CbCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("comeback_original_takeaway_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CbCyan, modifier = Modifier.size(18.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.URDU, AppLanguage.ARABIC -> "ایپ کا تحریکی سبق (شخصی بیان نہیں)"
                                    AppLanguage.ROMAN_URDU -> "ORIGINAL MOTIVATIONAL TAKEAWAY (NOT A QUOTE)"
                                    else -> "ORIGINAL MOTIVATIONAL TAKEAWAY (NOT A QUOTE)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CbCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = person.originalTakeaway.get(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CbWhite,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            // Sources Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.04f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Book, contentDescription = null, tint = CbMist, modifier = Modifier.size(16.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = person.sourceReferences,
                            style = MaterialTheme.typography.labelSmall,
                            color = CbMist,
                            lineHeight = 17.sp
                        )
                        Text(
                            text = ComebackStoriesLibrary.quoteDisclaimer.get(language),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CbMist.copy(alpha = 0.72f)
                        )
                    }
                }
            }

            // Related Stories Section
            if (relatedStories.isNotEmpty()) {
                Text(
                    text = when (language) {
                        AppLanguage.URDU, AppLanguage.ARABIC -> "ملتی جلتی کہانیاں"
                        AppLanguage.ROMAN_URDU -> "MILTI JULTI KAHANIYAN"
                        else -> "RELATED COMEBACK STORIES"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = CbGold,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    relatedStories.forEach { rel ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CbCardDark.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, CbGold.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .width(210.dp)
                                .clickable { onSelectStory(rel.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StoryAvatar(person = rel, size = 48.dp)
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(rel.name, color = CbWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(rel.category.label.get(language), color = CbCyan, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        // Prev / Next Story Bar inside Reader
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { onPrevStory?.invoke() },
                enabled = onPrevStory != null,
                border = BorderStroke(1.dp, CbGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .height(44.dp)
                    .testTag("comeback_prev_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = CbGold, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Prev Story", color = CbGold, style = MaterialTheme.typography.labelMedium)
            }

            OutlinedButton(
                onClick = { onNextStory?.invoke() },
                enabled = onNextStory != null,
                border = BorderStroke(1.dp, CbCyan.copy(alpha = 0.7f)),
                modifier = Modifier
                    .height(44.dp)
                    .testTag("comeback_next_btn")
            ) {
                Text("Next Story", color = CbCyan, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = CbCyan, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun StoryNarrativeBlock(
    badge: String,
    accent: Color,
    body: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CbCardDark.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = CbWhite,
                lineHeight = 22.sp
            )
        }
    }
}

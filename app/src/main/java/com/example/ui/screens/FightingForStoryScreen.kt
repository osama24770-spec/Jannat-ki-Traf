package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.AmbientStoryAudioPlayer
import com.example.data.AppLanguage
import com.example.data.FightingForChapter
import com.example.data.FightingForLibrary
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val FYF_CHAPTER_DURATION_MS = 7000L
private const val FYF_TICK_MS = 50L

private val FyfNavy = Color(0xFF040710)
private val FyfMidNavy = Color(0xFF0A1426)
private val FyfGold = Color(0xFFE6C27A)
private val FyfCyan = Color(0xFF00F0FF)
private val FyfEmerald = Color(0xFF34D399)
private val FyfWhite = Color(0xFFF8FAFC)
private val FyfMist = Color(0xFFCBD5E1)

@Composable
fun FightingForStoryScreen(
    language: AppLanguage,
    onClose: () -> Unit,
    onStartBuildingFuture: () -> Unit,
    onOpenFutureLetter: () -> Unit
) {
    val chapters = FightingForLibrary.chapters
    val totalPages = chapters.size + 1
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
    val scope = rememberCoroutineScope()

    val audioPlayer = remember { AmbientStoryAudioPlayer() }
    val isMuted by audioPlayer.isMuted.collectAsStateWithLifecycle()

    var isPaused by remember { mutableStateOf(false) }
    var isHoldingPause by remember { mutableStateOf(false) }
    var chapterProgress by remember { mutableFloatStateOf(0f) }

    val effectivePaused = isPaused || isHoldingPause
    val isFinalPage = pagerState.currentPage >= chapters.size
    val layoutDir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    DisposableEffect(Unit) {
        audioPlayer.start()
        onDispose { audioPlayer.stop() }
    }

    LaunchedEffect(pagerState.currentPage) {
        chapterProgress = 0f
    }

    LaunchedEffect(pagerState.currentPage, effectivePaused, isFinalPage) {
        if (isFinalPage) {
            chapterProgress = 1f
            return@LaunchedEffect
        }
        val step = FYF_TICK_MS.toFloat() / FYF_CHAPTER_DURATION_MS.toFloat()
        while (chapterProgress < 1f) {
            delay(FYF_TICK_MS)
            if (!effectivePaused) {
                chapterProgress = (chapterProgress + step).coerceAtMost(1f)
            }
        }
        if (pagerState.currentPage < totalPages - 1) {
            pagerState.animateScrollToPage(
                page = pagerState.currentPage + 1,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
    }

    fun goPrev() {
        val target = (pagerState.currentPage - 1).coerceAtLeast(0)
        scope.launch {
            chapterProgress = 0f
            pagerState.animateScrollToPage(target, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
    }

    fun goNext() {
        val target = (pagerState.currentPage + 1).coerceAtMost(totalPages - 1)
        scope.launch {
            chapterProgress = 0f
            pagerState.animateScrollToPage(target, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler { onClose() }

        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(FyfNavy, FyfMidNavy, FyfNavy)))
                    .testTag("fighting_for_screen"),
                contentAlignment = Alignment.Center
            ) {
                VerticalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("fyf_vertical_pager")
                ) { pageIndex ->
                    val offset = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                    if (pageIndex < chapters.size) {
                        FightingForChapterPage(
                            chapter = chapters[pageIndex],
                            language = language,
                            isActive = pagerState.currentPage == pageIndex,
                            isPaused = effectivePaused,
                            pageOffsetFraction = offset,
                            onHoldPauseChanged = { isHoldingPause = it }
                        )
                    } else {
                        FightingForFinalPage(
                            language = language,
                            onStartBuildingFuture = {
                                audioPlayer.stop()
                                onStartBuildingFuture()
                            },
                            onOpenFutureLetter = {
                                audioPlayer.stop()
                                onOpenFutureLetter()
                            },
                            onReplay = {
                                scope.launch {
                                    chapterProgress = 0f
                                    pagerState.animateScrollToPage(0)
                                }
                            }
                        )
                    }
                }

                // Top HUD
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .safeDrawingPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(totalPages) { idx ->
                            val fill = when {
                                idx < pagerState.currentPage -> 1f
                                idx == pagerState.currentPage -> chapterProgress
                                else -> 0f
                            }
                            val animatedFill by animateFloatAsState(
                                targetValue = fill,
                                animationSpec = tween(durationMillis = 80),
                                label = "fyf_prog_$idx"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(3.5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.22f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(animatedFill.coerceIn(0f, 1f))
                                        .background(
                                            Brush.horizontalGradient(
                                                if (idx == totalPages - 1) listOf(FyfGold, FyfEmerald)
                                                else listOf(FyfGold, FyfCyan)
                                            )
                                        )
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (!isFinalPage) {
                                    "CHAPTER 0${pagerState.currentPage + 1} / 0${chapters.size}"
                                } else {
                                    "YOUR FUTURE · DECISION"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = FyfGold,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                modifier = Modifier.testTag("fyf_chapter_counter")
                            )
                            Text(
                                text = FightingForLibrary.featureName.get(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = FyfMist.copy(alpha = 0.8f),
                                maxLines = 1
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { audioPlayer.toggleMute() },
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("fyf_mute_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = if (isMuted) "Unmute ambient sound" else "Mute ambient sound",
                                        tint = if (isMuted) FyfMist else FyfGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            if (!isFinalPage) {
                                Surface(
                                    onClick = { isPaused = !isPaused },
                                    shape = CircleShape,
                                    color = if (effectivePaused) FyfGold.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f),
                                    border = BorderStroke(1.dp, if (effectivePaused) FyfGold else Color.White.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("fyf_pause_resume_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (effectivePaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                            contentDescription = if (effectivePaused) "Resume" else "Pause",
                                            tint = if (effectivePaused) FyfGold else FyfWhite,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            Surface(
                                onClick = onClose,
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("fyf_close_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = FyfWhite, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }

                // Bottom Prev / Next Controls
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .safeDrawingPadding()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { goPrev() },
                        enabled = pagerState.currentPage > 0,
                        border = BorderStroke(1.dp, if (pagerState.currentPage > 0) FyfGold.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f)),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("fyf_prev_chapter_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Previous chapter",
                            tint = if (pagerState.currentPage > 0) FyfGold else Color.White.copy(alpha = 0.25f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Prev",
                            color = if (pagerState.currentPage > 0) FyfGold else Color.White.copy(alpha = 0.25f),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    Text(
                        text = if (isPaused) "PAUSED" else "SWIPE ↕",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPaused) FyfGold else FyfMist.copy(alpha = 0.72f),
                        letterSpacing = 1.sp
                    )

                    OutlinedButton(
                        onClick = { goNext() },
                        enabled = pagerState.currentPage < totalPages - 1,
                        border = BorderStroke(1.dp, if (pagerState.currentPage < totalPages - 1) FyfCyan.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.12f)),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("fyf_next_chapter_btn")
                    ) {
                        Text(
                            text = "Next",
                            color = if (pagerState.currentPage < totalPages - 1) FyfCyan else Color.White.copy(alpha = 0.25f),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Next chapter",
                            tint = if (pagerState.currentPage < totalPages - 1) FyfCyan else Color.White.copy(alpha = 0.25f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FightingForChapterPage(
    chapter: FightingForChapter,
    language: AppLanguage,
    isActive: Boolean,
    isPaused: Boolean,
    pageOffsetFraction: Float,
    onHoldPauseChanged: (Boolean) -> Unit
) {
    val kenBurnsScale by animateFloatAsState(
        targetValue = if (isActive && !isPaused) 1.07f else 1.0f,
        animationSpec = tween(durationMillis = 6800, easing = FastOutSlowInEasing),
        label = "fyf_ken_burns"
    )
    val glowTransition = rememberInfiniteTransition(label = "fyf_chapter_glow")
    val glowPulse by glowTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "fyf_glow"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onHoldPauseChanged(true)
                        tryAwaitRelease()
                        onHoldPauseChanged(false)
                    }
                )
            }
    ) {
        Image(
            painter = painterResource(id = chapter.backgroundImageRes),
            contentDescription = chapter.titleEn,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = kenBurnsScale
                    scaleY = kenBurnsScale
                    translationY = pageOffsetFraction * 90f
                    alpha = 0.44f
                }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            FyfNavy.copy(alpha = 0.86f),
                            FyfMidNavy.copy(alpha = 0.56f),
                            FyfNavy.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(FyfGold.copy(alpha = 0.16f * glowPulse), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.36f),
                    radius = size.minDimension * 0.52f
                )
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedVisibility(
                visible = isActive,
                enter = fadeIn(tween(420)) + slideInVertically(initialOffsetY = { it / 5 })
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = FyfGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, FyfGold)
                    ) {
                        Text(
                            text = "0${chapter.number} · ${chapter.titleLocalized.get(language)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = FyfGold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = chapter.headline.get(language),
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 29.sp,
                        lineHeight = 37.sp,
                        fontWeight = FontWeight.Bold,
                        color = FyfWhite
                    )

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xCC0B1528),
                        border = BorderStroke(1.dp, FyfCyan.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = chapter.reflection.get(language),
                                style = MaterialTheme.typography.bodyLarge,
                                color = FyfWhite,
                                lineHeight = 25.sp
                            )
                            if (language != AppLanguage.URDU && language != AppLanguage.ARABIC) {
                                Text(
                                    text = chapter.reflection.ur,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FyfGold.copy(alpha = 0.92f),
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = FyfEmerald.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, FyfEmerald.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = FyfEmerald, modifier = Modifier.size(18.dp))
                            Text(
                                text = chapter.anchorPromise.get(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = FyfEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FightingForFinalPage(
    language: AppLanguage,
    onStartBuildingFuture: () -> Unit,
    onOpenFutureLetter: () -> Unit,
    onReplay: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = FyfGold.copy(alpha = 0.18f),
                border = BorderStroke(2.dp, FyfGold),
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = FyfGold, modifier = Modifier.size(34.dp))
                }
            }

            Text(
                text = FightingForLibrary.finalHeadline1.get(language),
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 27.sp,
                lineHeight = 35.sp,
                fontWeight = FontWeight.Bold,
                color = FyfWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("fyf_final_headline_1")
            )

            Text(
                text = FightingForLibrary.finalHeadline2.get(language),
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold,
                color = FyfCyan,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("fyf_final_headline_2")
            )

            Text(
                text = FightingForLibrary.tagline.get(language),
                style = MaterialTheme.typography.bodyMedium,
                color = FyfMist,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(6.dp))

            Button(
                onClick = onStartBuildingFuture,
                colors = ButtonDefaults.buttonColors(
                    containerColor = FyfGold,
                    contentColor = Color(0xFF0A1220)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("fyf_start_building_btn")
            ) {
                Text(
                    text = FightingForLibrary.finalCtaLabel.get(language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onOpenFutureLetter,
                border = BorderStroke(1.3.dp, FyfEmerald),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("fyf_open_letter_btn")
            ) {
                Icon(Icons.Rounded.EditNote, contentDescription = null, tint = FyfEmerald, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when (language) {
                        AppLanguage.URDU, AppLanguage.ARABIC -> "مستقبل کے خاندان کے نام خط لکھیں"
                        AppLanguage.ROMAN_URDU -> "Mustaqbil Ke Khandan Ke Naam Khat Likhein"
                        else -> "Write Letter to Future Family"
                    },
                    color = FyfEmerald,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onReplay,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("fyf_replay_btn")
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = null, tint = FyfMist, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Replay Stories", color = FyfMist, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

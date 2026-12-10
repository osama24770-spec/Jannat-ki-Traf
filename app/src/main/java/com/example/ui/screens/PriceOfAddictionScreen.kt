package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.R
import com.example.audio.AmbientStoryAudioPlayer
import com.example.data.AddictionChapter
import com.example.data.PriceOfAddictionLibrary
import com.example.data.StoryAtmosphereStyle
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private const val CHAPTER_DURATION_MS = 7000L
private const val TICK_MS = 50L

private val StoryDeepBlack = Color(0xFF03050A)
private val StoryMidnightNavy = Color(0xFF081024)
private val ElectricCyan = Color(0xFF00F0FF)
private val SubtleViolet = Color(0xFFA78BFA)
private val CrispWhite = Color(0xFFF8FAFC)
private val MistSlate = Color(0xFFCBD5E1)

@Composable
fun PriceOfAddictionScreen(
    onClose: () -> Unit,
    onTakeBackControl: () -> Unit,
    onStartRecoveryJourney: () -> Unit
) {
    val chapters = PriceOfAddictionLibrary.chapters
    val totalPages = chapters.size + 1 // 10 chapters + Final Action Screen
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
    val scope = rememberCoroutineScope()

    val audioPlayer = remember { AmbientStoryAudioPlayer() }
    val isMuted by audioPlayer.isMuted.collectAsStateWithLifecycle()

    var isPaused by remember { mutableStateOf(false) }
    var isHoldingPause by remember { mutableStateOf(false) }
    var chapterProgress by remember { mutableFloatStateOf(0f) }

    val effectivePaused = isPaused || isHoldingPause
    val isFinalPage = pagerState.currentPage >= chapters.size

    DisposableEffect(Unit) {
        audioPlayer.start()
        onDispose {
            audioPlayer.stop()
        }
    }

    // Reset & drive smooth 7-second autoplay per chapter (stops automatically on final CTA screen)
    LaunchedEffect(pagerState.currentPage) {
        chapterProgress = 0f
    }

    LaunchedEffect(pagerState.currentPage, effectivePaused, isFinalPage) {
        if (isFinalPage) {
            chapterProgress = 1f
            return@LaunchedEffect
        }
        val step = TICK_MS.toFloat() / CHAPTER_DURATION_MS.toFloat()
        while (chapterProgress < 1f) {
            if (!effectivePaused) {
                delay(TICK_MS)
                chapterProgress = (chapterProgress + step).coerceAtMost(1f)
            } else {
                delay(TICK_MS)
            }
        }
        if (pagerState.currentPage < totalPages - 1) {
            pagerState.animateScrollToPage(
                page = pagerState.currentPage + 1,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
    }

    fun goToPrev() {
        val target = (pagerState.currentPage - 1).coerceAtLeast(0)
        scope.launch {
            chapterProgress = 0f
            pagerState.animateScrollToPage(
                page = target,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        }
    }

    fun goToNext() {
        val target = (pagerState.currentPage + 1).coerceAtMost(totalPages - 1)
        scope.launch {
            chapterProgress = 0f
            pagerState.animateScrollToPage(
                page = target,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler { onClose() }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(StoryDeepBlack, StoryMidnightNavy, StoryDeepBlack)
                        )
                    )
                    .testTag("price_of_addiction_screen"),
                contentAlignment = Alignment.Center
            ) {
                VerticalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("poa_vertical_pager")
                ) { pageIndex ->
                    val pageOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction)
                    if (pageIndex < chapters.size) {
                        StoryChapterPage(
                            chapter = chapters[pageIndex],
                            isActive = pagerState.currentPage == pageIndex,
                            isPaused = effectivePaused,
                            pageOffsetFraction = pageOffset,
                            onHoldPauseChanged = { holding -> isHoldingPause = holding }
                        )
                    } else {
                        FinalActionStoryPage(
                            onTakeBackControl = {
                                audioPlayer.stop()
                                onTakeBackControl()
                            },
                            onStartRecoveryJourney = {
                                audioPlayer.stop()
                                onStartRecoveryJourney()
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

                // Top Story HUD (Segmented Animated Progress Bars + Chapter Number + Mute/Pause/Close)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .safeDrawingPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 10 Instagram Stories-style Animated Progress Segments
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("poa_progress_bars"),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        chapters.forEachIndexed { idx, chap ->
                            val fill = when {
                                pagerState.currentPage > idx -> 1f
                                pagerState.currentPage == idx -> chapterProgress
                                else -> 0f
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(3.5.dp)
                                    .clip(CircleShape)
                                    .background(CrispWhite.copy(alpha = 0.22f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fill.coerceIn(0f, 1f))
                                        .clip(CircleShape)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(chap.accentCyan, chap.accentViolet)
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
                                text = if (isFinalPage) {
                                    "FINAL CHAPTER · YOUR CHOICE"
                                } else {
                                    "${chapters[pagerState.currentPage].code} / 10"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = ElectricCyan,
                                letterSpacing = 1.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("poa_chapter_counter")
                            )
                            Text(
                                text = PriceOfAddictionLibrary.FEATURE_NAME,
                                style = MaterialTheme.typography.labelSmall,
                                color = MistSlate.copy(alpha = 0.85f),
                                letterSpacing = 1.1.sp
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                onClick = { audioPlayer.toggleMute() },
                                shape = CircleShape,
                                color = StoryDeepBlack.copy(alpha = 0.58f),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("poa_mute_btn")
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = if (isMuted) "Unmute ambient sound" else "Mute ambient sound",
                                    tint = if (isMuted) MistSlate else ElectricCyan,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(18.dp)
                                )
                            }

                            if (!isFinalPage) {
                                Surface(
                                    onClick = { isPaused = !isPaused },
                                    shape = CircleShape,
                                    color = StoryDeepBlack.copy(alpha = 0.58f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (effectivePaused) SubtleViolet else ElectricCyan.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier.testTag("poa_pause_resume_btn")
                                ) {
                                    Icon(
                                        imageVector = if (effectivePaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                        contentDescription = if (effectivePaused) "Resume story" else "Pause story",
                                        tint = if (effectivePaused) SubtleViolet else ElectricCyan,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(18.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    audioPlayer.stop()
                                    onClose()
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(StoryDeepBlack.copy(alpha = 0.58f), CircleShape)
                                    .testTag("poa_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close The Price of Addiction",
                                    tint = CrispWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Previous / Swipe Hint / Next Controls
                if (!isFinalPage) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .safeDrawingPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { goToPrev() },
                            enabled = pagerState.currentPage > 0,
                            shape = RoundedCornerShape(50),
                            color = StoryDeepBlack.copy(alpha = 0.65f),
                            border = BorderStroke(
                                1.dp,
                                if (pagerState.currentPage > 0) ElectricCyan.copy(alpha = 0.45f) else CrispWhite.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier.testTag("poa_prev_chapter_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowUp,
                                    contentDescription = "Previous chapter",
                                    tint = if (pagerState.currentPage > 0) ElectricCyan else MistSlate.copy(alpha = 0.4f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Prev",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (pagerState.currentPage > 0) CrispWhite else MistSlate.copy(alpha = 0.4f)
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (effectivePaused) "PAUSED · TAP PLAY" else "SWIPE UP · NEXT CHAPTER",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (effectivePaused) SubtleViolet else ElectricCyan.copy(alpha = 0.85f),
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Surface(
                            onClick = { goToNext() },
                            shape = RoundedCornerShape(50),
                            color = StoryMidnightNavy.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.75f)),
                            modifier = Modifier.testTag("poa_next_chapter_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (pagerState.currentPage == chapters.size - 1) "Action" else "Next",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Next chapter",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoryChapterPage(
    chapter: AddictionChapter,
    isActive: Boolean,
    isPaused: Boolean,
    pageOffsetFraction: Float,
    onHoldPauseChanged: (Boolean) -> Unit
) {
    val kenBurnsScale by animateFloatAsState(
        targetValue = if (isActive && !isPaused) 1.09f else 1.01f,
        animationSpec = tween(durationMillis = 6800, easing = LinearEasing),
        label = "ken_burns_zoom"
    )

    val ambientTransition = rememberInfiniteTransition(label = "chapter_fx_${chapter.number}")
    val glowPulse by ambientTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val driftPhase by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7500, easing = LinearEasing)
        ),
        label = "drift_phase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(chapter.number) {
                detectTapGestures(
                    onPress = {
                        onHoldPauseChanged(true)
                        tryAwaitRelease()
                        onHoldPauseChanged(false)
                    }
                )
            }
            .testTag("poa_chapter_page_${chapter.number}")
    ) {
        // Full-Screen Cinematic Photography with Ken Burns + Parallax Motion
        Image(
            painter = painterResource(id = chapter.backgroundImageRes),
            contentDescription = chapter.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = kenBurnsScale
                    scaleY = kenBurnsScale
                    translationY = pageOffsetFraction * 90f
                }
        )

        // Deep Black & Midnight Navy Editorial Scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            StoryDeepBlack.copy(alpha = 0.78f),
                            StoryMidnightNavy.copy(alpha = 0.42f),
                            StoryDeepBlack.copy(alpha = 0.86f),
                            StoryDeepBlack.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        // Unique Per-Chapter Electric Cyan & Subtle Violet Atmosphere Canvas
        ChapterAtmosphereCanvas(
            atmosphere = chapter.atmosphere,
            cyan = chapter.accentCyan,
            violet = chapter.accentViolet,
            glowPulse = glowPulse,
            driftPhase = driftPhase
        )

        // Foreground Editorial Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(top = 86.dp, bottom = 74.dp, start = 18.dp, end = 18.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visible = isActive,
                enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 12 },
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Chapter Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = chapter.accentCyan.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, chapter.accentCyan.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(chapter.accentCyan)
                            )
                            Text(
                                text = "${chapter.code} — ${chapter.title}",
                                style = MaterialTheme.typography.labelMedium,
                                color = chapter.accentCyan,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.3.sp
                            )
                        }
                    }

                    // Punchy Emotional Headline
                    Text(
                        text = chapter.headline,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 27.sp,
                        lineHeight = 33.sp,
                        fontWeight = FontWeight.Bold,
                        color = CrispWhite
                    )

                    // Silent Losses Chips
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        chapter.silentLosses.forEachIndexed { idx, loss ->
                            val chipAccent = if (idx % 2 == 0) chapter.accentCyan else chapter.accentViolet
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = StoryMidnightNavy.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, chipAccent.copy(alpha = 0.48f))
                            ) {
                                Text(
                                    text = loss,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = chipAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Urdu Reflection First + English Editorial Reflection
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = StoryMidnightNavy.copy(alpha = 0.78f),
                        border = BorderStroke(
                            1.dp,
                            Brush.horizontalGradient(
                                listOf(chapter.accentCyan.copy(alpha = 0.55f), chapter.accentViolet.copy(alpha = 0.55f))
                            )
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = chapter.urduReflection,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = chapter.accentCyan,
                                    lineHeight = 25.sp,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Text(
                                text = chapter.impactDescription,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrispWhite.copy(alpha = 0.94f),
                                lineHeight = 21.sp
                            )
                        }
                    }

                    // Chapter 10 Contrasting Futures Comparison Card
                    if (chapter.comparisonLeftTitle != null && chapter.comparisonRightTitle != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF1A0F24).copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, chapter.accentViolet.copy(alpha = 0.65f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = chapter.comparisonLeftTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = chapter.accentViolet,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = chapter.comparisonLeftBody.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistSlate,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF06202B).copy(alpha = 0.88f),
                                border = BorderStroke(1.2.dp, chapter.accentCyan.copy(alpha = 0.85f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = chapter.comparisonRightTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = chapter.accentCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = chapter.comparisonRightBody.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrispWhite,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }

                    // Evidence-Based Scientific Note & Citation Badge
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StoryDeepBlack.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, chapter.accentViolet.copy(alpha = 0.42f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = chapter.accentViolet,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = chapter.scientificInsight,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistSlate,
                                    lineHeight = 18.sp
                                )
                                Text(
                                    text = chapter.sourceCitation,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = chapter.accentCyan.copy(alpha = 0.9f),
                                    fontWeight = FontWeight.SemiBold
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
private fun FinalActionStoryPage(
    onTakeBackControl: () -> Unit,
    onStartRecoveryJourney: () -> Unit,
    onReplay: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "final_aurora")
    val auraAlpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "final_aura_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("poa_final_action_page")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_poa_two_futures),
            contentDescription = "New sunrise horizon",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            StoryDeepBlack.copy(alpha = 0.78f),
                            StoryMidnightNavy.copy(alpha = 0.78f),
                            StoryDeepBlack.copy(alpha = 0.95f)
                        )
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricCyan.copy(alpha = auraAlpha * 0.26f),
                        SubtleViolet.copy(alpha = auraAlpha * 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.34f),
                    radius = size.maxDimension * 0.55f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.34f),
                radius = size.maxDimension * 0.55f
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 76.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = ElectricCyan.copy(alpha = 0.16f),
                border = BorderStroke(1.5.dp, ElectricCyan)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier
                        .padding(16.dp)
                        .size(34.dp)
                )
            }

            Text(
                text = PriceOfAddictionLibrary.FINAL_HEADLINE,
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 27.sp,
                lineHeight = 33.sp,
                fontWeight = FontWeight.Bold,
                color = CrispWhite,
                textAlign = TextAlign.Center
            )

            Text(
                text = PriceOfAddictionLibrary.FINAL_SUBHEAD,
                style = MaterialTheme.typography.titleMedium,
                color = ElectricCyan,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StoryMidnightNavy.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, SubtleViolet.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = PriceOfAddictionLibrary.FINAL_COMPASSION_NOTE,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistSlate,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Button(
                onClick = onTakeBackControl,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCyan,
                    contentColor = StoryDeepBlack
                ),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("poa_take_back_control_btn")
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "TAKE BACK CONTROL",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            OutlinedButton(
                onClick = onStartRecoveryJourney,
                border = BorderStroke(1.5.dp, SubtleViolet),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SubtleViolet.copy(alpha = 0.16f),
                    contentColor = CrispWhite
                ),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("poa_start_recovery_btn")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SubtleViolet, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "START MY RECOVERY JOURNEY",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            OutlinedButton(
                onClick = onReplay,
                border = BorderStroke(1.dp, CrispWhite.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("poa_replay_btn")
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = null, tint = MistSlate, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Replay All 10 Chapters", color = MistSlate, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun ChapterAtmosphereCanvas(
    atmosphere: StoryAtmosphereStyle,
    cyan: Color,
    violet: Color,
    glowPulse: Float,
    driftPhase: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Volumetric dual spotlight common base
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(cyan.copy(alpha = 0.18f * glowPulse), Color.Transparent),
                center = Offset(size.width * 0.22f, size.height * 0.22f),
                radius = size.maxDimension * 0.42f
            ),
            center = Offset(size.width * 0.22f, size.height * 0.22f),
            radius = size.maxDimension * 0.42f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(violet.copy(alpha = 0.17f * glowPulse), Color.Transparent),
                center = Offset(size.width * 0.82f, size.height * 0.48f),
                radius = size.maxDimension * 0.44f
            ),
            center = Offset(size.width * 0.82f, size.height * 0.48f),
            radius = size.maxDimension * 0.44f
        )

        when (atmosphere) {
            StoryAtmosphereStyle.NEURAL_RINGS -> {
                val center = Offset(size.width * 0.5f, size.height * 0.26f)
                for (i in 1..4) {
                    drawCircle(
                        color = if (i % 2 == 0) violet.copy(alpha = 0.22f) else cyan.copy(alpha = 0.24f),
                        radius = (34 + i * 28).dp.toPx() * (0.94f + glowPulse * 0.08f),
                        center = center,
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                }
            }

            StoryAtmosphereStyle.DRIFTING_SAND -> {
                for (i in 0 until 14) {
                    val xFrac = ((i * 0.17f) % 1f)
                    val yFrac = ((i * 0.13f + driftPhase) % 1f)
                    drawCircle(
                        color = cyan.copy(alpha = 0.35f),
                        radius = (2f + (i % 3)).dp.toPx(),
                        center = Offset(size.width * xFrac, size.height * yFrac)
                    )
                }
            }

            StoryAtmosphereStyle.RAIN_GLASS -> {
                for (i in 0 until 10) {
                    val x = size.width * (0.08f + i * 0.09f)
                    val yStart = size.height * ((driftPhase + i * 0.15f) % 0.85f)
                    drawLine(
                        color = cyan.copy(alpha = 0.22f),
                        start = Offset(x, yStart),
                        end = Offset(x - 8.dp.toPx(), yStart + 42.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }
            }

            StoryAtmosphereStyle.RISE_GRID -> {
                val step = 52.dp.toPx()
                var gx = step
                while (gx < size.width) {
                    drawLine(
                        color = violet.copy(alpha = 0.12f),
                        start = Offset(gx, 0f),
                        end = Offset(gx, size.height * 0.55f),
                        strokeWidth = 1.dp.toPx()
                    )
                    gx += step
                }
            }

            StoryAtmosphereStyle.MIRROR_SHARDS -> {
                val cx = size.width * 0.5f
                val cy = size.height * 0.28f
                for (i in 0 until 6) {
                    val angle = Math.toRadians((i * 60.0) + driftPhase * 360.0 * 0.05)
                    drawLine(
                        color = violet.copy(alpha = 0.26f),
                        start = Offset(cx, cy),
                        end = Offset(
                            cx + (120.dp.toPx() * cos(angle)).toFloat(),
                            cy + (120.dp.toPx() * sin(angle)).toFloat()
                        ),
                        strokeWidth = 1.3.dp.toPx()
                    )
                }
            }

            StoryAtmosphereStyle.CIRCADIAN_WAVE -> {
                val yMid = size.height * 0.28f
                for (i in 0 until 24) {
                    val x = size.width * (i / 24f)
                    val offset = sin((driftPhase * 6.28f) + (i * 0.45f)) * 24.dp.toPx()
                    drawCircle(
                        color = if (i % 2 == 0) cyan.copy(alpha = 0.45f) else violet.copy(alpha = 0.4f),
                        radius = 3.dp.toPx(),
                        center = Offset(x, yMid + offset)
                    )
                }
            }

            StoryAtmosphereStyle.LEDGER_SPARKS -> {
                for (i in 0 until 8) {
                    val bx = size.width * (0.14f + i * 0.10f)
                    val bh = (24 + ((i * 19) % 70)).dp.toPx() * (0.85f + 0.15f * glowPulse)
                    drawLine(
                        color = if (i % 2 == 0) cyan.copy(alpha = 0.28f) else violet.copy(alpha = 0.28f),
                        start = Offset(bx, size.height * 0.38f),
                        end = Offset(bx, size.height * 0.38f - bh),
                        strokeWidth = 3.dp.toPx()
                    )
                }
            }

            StoryAtmosphereStyle.SACRED_RAY -> {
                drawLine(
                    brush = Brush.verticalGradient(
                        listOf(cyan.copy(alpha = 0.36f * glowPulse), Color.Transparent)
                    ),
                    start = Offset(size.width * 0.5f, 0f),
                    end = Offset(size.width * 0.5f, size.height * 0.55f),
                    strokeWidth = 46.dp.toPx()
                )
            }

            StoryAtmosphereStyle.HORIZON_STAR -> {
                val starPoints = listOf(0.18f to 0.16f, 0.44f to 0.12f, 0.72f to 0.19f, 0.85f to 0.28f, 0.30f to 0.31f)
                starPoints.forEachIndexed { idx, (fx, fy) ->
                    drawCircle(
                        color = if (idx % 2 == 0) cyan.copy(alpha = 0.6f * glowPulse) else violet.copy(alpha = 0.55f),
                        radius = (3 + idx % 2).dp.toPx(),
                        center = Offset(size.width * fx, size.height * fy)
                    )
                }
            }

            StoryAtmosphereStyle.DUAL_PATH -> {
                val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                drawLine(
                    color = violet.copy(alpha = 0.45f),
                    start = Offset(size.width * 0.5f, size.height * 0.45f),
                    end = Offset(size.width * 0.15f, size.height * 0.14f),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = dash
                )
                drawLine(
                    color = cyan.copy(alpha = 0.7f * glowPulse),
                    start = Offset(size.width * 0.5f, size.height * 0.45f),
                    end = Offset(size.width * 0.85f, size.height * 0.14f),
                    strokeWidth = 2.8.dp.toPx()
                )
            }
        }
    }
}

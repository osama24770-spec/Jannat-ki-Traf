package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.AppLanguage
import com.example.data.CompleteQuranPassage
import com.example.data.DailyEntry
import com.example.data.MasnoonQuranDuas
import com.example.data.PanicDuas
import com.example.data.Profile
import com.example.data.QariVoice
import com.example.data.QuranicDuaItem
import com.example.data.TilawatAudioMode
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Full-screen Welcome overlay showing a COMPLETE, understandable 2–3 Ayah Quranic passage
 * with Arabic + Urdu + Roman/English meaning, celestial crescent animations, and playback speed.
 */
@Composable
fun FullScreenWelcomeOverlay(
    passage: CompleteQuranPassage,
    language: AppLanguage,
    userName: String,
    challengeDay: Int,
    selectedQari: QariVoice,
    selectedAudioMode: TilawatAudioMode = TilawatAudioMode.ARABIC_AND_URDU,
    playbackSpeed: Float,
    isAudioPlaying: Boolean,
    isAudioBuffering: Boolean,
    onSelectSpeed: (Float) -> Unit,
    onSelectAudioMode: (TilawatAudioMode) -> Unit = {},
    onToggleAudio: () -> Unit,
    onNewRandomPassage: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalJannatPalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "welcome_glow")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "welcome_pulse"
    )
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing)
        ),
        label = "welcome_orbit"
    )

    Dialog(
        onDismissRequest = onDismiss,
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
                .clickable(onClick = onDismiss)
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.cardElevatedBg.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier.testTag("welcome_tap_anywhere_pill")
                ) {
                    Text(
                        text = "(Click anywhere to continue)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(vertical = 10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.goldContainer,
                        border = BorderStroke(1.dp, palette.goldAccent)
                    ) {
                        Text(
                            text = "WELCOME BACK · CHALLENGE DAY $challengeDay",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.goldAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = if (userName.isNotBlank()) "Assalamu Alaikum, $userName!" else "Jannat Ki Taraf — Naya Qadam",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .size(146.dp)
                            .scale(pulse),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val r = size.minDimension * 0.45f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        palette.tealAccent.copy(alpha = 0.48f),
                                        Color.Transparent
                                    )
                                )
                            )
                            drawCircle(
                                color = palette.goldAccent.copy(alpha = 0.35f),
                                radius = r,
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                            for (i in 0 until 6) {
                                val rad = Math.toRadians((i * 60.0) + orbitAngle)
                                drawCircle(
                                    color = if (i % 2 == 0) palette.goldAccent else palette.emeraldAccent,
                                    radius = 3.5.dp.toPx(),
                                    center = Offset(
                                        cx + (r * cos(rad)).toFloat(),
                                        cy + (r * sin(rad)).toFloat()
                                    )
                                )
                            }
                        }
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_crescent),
                            contentDescription = "Jannat Ki Taraf crescent",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(116.dp)
                                .clip(CircleShape)
                        )
                    }

                    // Complete 2-3 Ayah Passage Card (Cohesive Full Meaning)
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.cardBg),
                        border = BorderStroke(1.5.dp, palette.goldAccent.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = false) {}
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = palette.tealContainer
                                    ) {
                                        Text(
                                            text = passage.reference,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.tealAccent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = passage.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                IconButton(
                                    onClick = onNewRandomPassage,
                                    modifier = Modifier.testTag("welcome_new_random_ayah_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Doosri Mukammal Ayat",
                                        tint = palette.goldAccent
                                    )
                                }
                            }

                            AnimatedContent(
                                targetState = passage,
                                transitionSpec = {
                                    (fadeIn(tween(300)) + scaleIn(initialScale = 0.96f)) togetherWith fadeOut(tween(200))
                                },
                                label = "welcome_passage_anim"
                            ) { current ->
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = current.arabic,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 21.sp,
                                            lineHeight = 38.sp,
                                            color = palette.arabicInk,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = palette.tealContainer.copy(alpha = 0.55f),
                                        border = BorderStroke(1.dp, palette.emeraldAccent.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                Text(
                                                    text = current.urdu,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    lineHeight = 25.sp,
                                                    color = palette.emeraldAccent,
                                                    textAlign = TextAlign.Right,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                            when (language) {
                                                AppLanguage.ENGLISH, AppLanguage.SPANISH -> {
                                                    Text(
                                                        text = current.english,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                AppLanguage.HINDI -> {
                                                    Text(
                                                        text = current.romanUrdu,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                AppLanguage.ROMAN_URDU -> {
                                                    Text(
                                                        text = current.romanUrdu,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                AppLanguage.URDU, AppLanguage.ARABIC -> Unit
                                            }
                                        }
                                    }
                                }
                            }

                            PlaybackSpeedBar(
                                currentSpeed = playbackSpeed,
                                onSelectSpeed = onSelectSpeed
                            )

                            TilawatAudioModeBar(
                                currentMode = selectedAudioMode,
                                language = language,
                                onSelectMode = onSelectAudioMode
                            )

                            OutlinedButton(
                                onClick = onToggleAudio,
                                border = BorderStroke(1.dp, palette.goldAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("startup_dialog_play_audio")
                            ) {
                                if (isAudioBuffering) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = palette.goldAccent,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isAudioPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Play Qari voice",
                                        tint = palette.goldAccent
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isAudioPlaying) "Tilawat Rokain (${selectedQari.shortName})"
                                    else "Mukammal Tilawat Sunain (${selectedQari.shortName})",
                                    color = palette.goldAccent
                                )
                            }
                        }
                    }
                }

                GoldPrimaryButton(
                    text = "Bismillah — Day $challengeDay Shuru Karein",
                    onClick = onDismiss,
                    modifier = Modifier.testTag("startup_mercy_continue_button")
                )
            }
        }
    }
}

private enum class PanicWindowTab {
    RANDOM_3_AUTO,
    ALL_20_DUAS,
    SHIELD_DUAS
}

/**
 * Full-Screen Animated Emergency Panic Window:
 * - Immediately auto-recites 3 randomly chosen Quranic Duas from the 20 Duas
 * - Supports live playback speed (0.75x..2.0x), Qari track highlighting, & All-20 browse
 * - Displays solemn celebratory pop-up: "Allah ki raza kay liye isko chor do." after recitation ends.
 */
@Composable
fun PanicDuaDialog(
    duasBundle: List<QuranicDuaItem>,
    trackToDuaMap: List<Int>,
    panicSessionId: Long,
    audioState: AudioPlaybackState,
    selectedQari: QariVoice,
    selectedAudioMode: TilawatAudioMode = TilawatAudioMode.ARABIC_AND_URDU,
    language: AppLanguage = AppLanguage.ROMAN_URDU,
    onReplayThreeRandom: (pickNewSet: Boolean) -> Unit,
    onPlaySingleDua: (QuranicDuaItem) -> Unit,
    onStopAudio: () -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onSelectAudioMode: (TilawatAudioMode) -> Unit = {},
    onDismiss: () -> Unit
) {
    val palette = LocalJannatPalette.current
    var activeTab by remember { mutableStateOf(PanicWindowTab.RANDOM_3_AUTO) }
    var shieldStep by remember { mutableIntStateOf(0) }

    val initialCompletionSeq = remember(panicSessionId) { audioState.completionSeq }
    var showAllahRazaPopup by remember(panicSessionId) { mutableStateOf(false) }

    LaunchedEffect(audioState.completionSeq, audioState.completedTag, panicSessionId) {
        if (audioState.completionSeq > initialCompletionSeq && audioState.completedTag == "panic_auto_3_duas") {
            showAllahRazaPopup = true
        }
    }

    val isAutoReciting = (audioState.isPlaying || audioState.isBuffering) &&
        audioState.activeTag == "panic_auto_3_duas"
    val activeRandomDuaIndex = if (isAutoReciting && trackToDuaMap.isNotEmpty()) {
        trackToDuaMap.getOrElse(audioState.currentTrackIndex) { -1 }
    } else -1

    val infiniteTransition = rememberInfiniteTransition(label = "panic_shield_aura")
    val waveScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "panic_wave"
    )
    val barWave by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "panic_eq_wave"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.crimsonContainer.copy(alpha = 0.95f),
                            palette.bgMid,
                            palette.bgBottom
                        )
                    )
                )
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = palette.crimsonAccent.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, palette.crimsonAccent)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = palette.crimsonAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "PANIC SHIELD — ALLAH KI PANAH",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.crimsonAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("panic_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                // Breathing Shield + Audio Waveform Indicator
                Box(
                    modifier = Modifier.size(106.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = if (isAutoReciting) palette.emeraldAccent.copy(alpha = 0.28f)
                            else palette.crimsonAccent.copy(alpha = 0.22f),
                            radius = (size.minDimension / 2f) * waveScale
                        )
                        drawCircle(
                            color = palette.goldAccent.copy(alpha = 0.5f),
                            radius = size.minDimension * 0.38f,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = palette.goldAccent,
                        modifier = Modifier.size(40.dp)
                    )
                }

                // Auto-Recitation Status & Playback Speed Bar
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.cardElevatedBg),
                    border = BorderStroke(1.dp, if (isAutoReciting) palette.emeraldAccent else palette.goldAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        audioState.isBuffering && audioState.activeTag == "panic_auto_3_duas" ->
                                            "3 Masnoon Duas Ki Tilawat Load Ho Rahi Hai..."
                                        isAutoReciting ->
                                            "Tilawat Jari Hai: Dua ${activeRandomDuaIndex + 1} / ${duasBundle.size} (${selectedQari.shortName})"
                                        else ->
                                            "3 Random Masnoon Quranic Duas (${selectedQari.shortName})"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isAutoReciting) palette.emeraldAccent else palette.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isAutoReciting && audioState.totalTracks > 0) {
                                    Text(
                                        text = "Ayat ${audioState.currentTrackIndex + 1} of ${audioState.totalTracks} · Tilawat mukammal hote hi paigham aayega",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (isAutoReciting) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = palette.tealContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        listOf(10f, 16f, 12f, 18f).forEachIndexed { i, h ->
                                            val factor = if (i % 2 == 0) barWave else (1.35f - barWave)
                                            Box(
                                                modifier = Modifier
                                                    .width(3.dp)
                                                    .height((h * factor).coerceIn(5f, 18f).dp)
                                                    .background(palette.emeraldAccent, RoundedCornerShape(50))
                                            )
                                        }
                                    }
                                }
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (isAutoReciting) onStopAudio()
                                    else onReplayThreeRandom(false)
                                },
                                border = BorderStroke(1.dp, palette.goldAccent),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (isAutoReciting) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = palette.goldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isAutoReciting) "Stop" else "3 Duas Sunain",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.goldAccent
                                )
                            }
                            OutlinedButton(
                                onClick = { onReplayThreeRandom(true) },
                                border = BorderStroke(1.dp, palette.tealAccent),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = palette.tealAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Nayi 3 Duas",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.tealAccent
                                )
                            }
                        }
                    }
                }

                // Sub-Tabs: 3 Auto Random Duas | All 20 Quranic Duas | Shield Duas
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        PanicWindowTab.RANDOM_3_AUTO to "3 Random",
                        PanicWindowTab.ALL_20_DUAS to "Tamam 20",
                        PanicWindowTab.SHIELD_DUAS to "Masnoon Shield"
                    ).forEach { (tab, label) ->
                        FilterChip(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.goldContainer,
                                selectedLabelColor = palette.goldAccent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                when (activeTab) {
                    PanicWindowTab.RANDOM_3_AUTO -> {
                        duasBundle.forEachIndexed { idx, dua ->
                            val isRecitingThis = idx == activeRandomDuaIndex
                            QuranicDuaCard(
                                dua = dua,
                                indexBadge = "Random Dua ${idx + 1}/3 · #${dua.id}",
                                isActiveNow = isRecitingThis ||
                                    ((audioState.isPlaying || audioState.isBuffering) && audioState.activeTag == "panic_single_${dua.id}"),
                                onPlay = { onPlaySingleDua(dua) }
                            )
                        }
                    }

                    PanicWindowTab.ALL_20_DUAS -> {
                        MasnoonQuranDuas.items.forEach { dua ->
                            val singleTag = "panic_single_${dua.id}"
                            QuranicDuaCard(
                                dua = dua,
                                indexBadge = "#${dua.id} · ${dua.category}",
                                isActiveNow = (audioState.isPlaying || audioState.isBuffering) && audioState.activeTag == singleTag,
                                onPlay = { onPlaySingleDua(dua) }
                            )
                        }
                    }

                    PanicWindowTab.SHIELD_DUAS -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PanicDuas.items.forEachIndexed { idx, _ ->
                                FilterChip(
                                    selected = shieldStep == idx,
                                    onClick = { shieldStep = idx },
                                    label = {
                                        Text(
                                            text = "دعا ${idx + 1}",
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.fillMaxWidth(),
                                            textAlign = TextAlign.Center
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.goldContainer,
                                        selectedLabelColor = palette.goldAccent
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        val shieldDua = PanicDuas.items[shieldStep]
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.cardBg),
                            border = BorderStroke(1.5.dp, palette.goldAccent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = shieldDua.stepTitleUrdu,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = shieldDua.arabic,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 25.sp,
                                        lineHeight = 42.sp,
                                        color = palette.arabicInk,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = palette.tealContainer,
                                        border = BorderStroke(1.dp, palette.emeraldAccent.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = shieldDua.urdu,
                                            style = MaterialTheme.typography.bodyLarge,
                                            lineHeight = 28.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                    Text(
                                        text = shieldDua.referenceUrdu,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.tealAccent
                                    )
                                }
                            }
                        }
                    }
                }

                GoldPrimaryButton(
                    text = "Tilawat Mukammal — Allah Ki Raza Ke Liye Chhora",
                    onClick = { showAllahRazaPopup = true },
                    modifier = Modifier.testTag("panic_complete_pledge_button")
                )
            }
        }
    }

    if (showAllahRazaPopup) {
        val scalePop by animateFloatAsState(
            targetValue = 1.0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
            label = "allah_raza_scale"
        )
        AlertDialog(
            onDismissRequest = {
                showAllahRazaPopup = false
                onDismiss()
            },
            containerColor = palette.cardElevatedBg,
            title = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(scalePop)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = palette.goldAccent,
                        modifier = Modifier.size(42.dp)
                    )
                    Text(
                        text = "Allah ki raza kay liye isko chor do.",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("allah_raza_popup_title")
                    )
                }
            },
            text = {
                Text(
                    text = "Beshak jo shakhs Allah ke khauf aur Uski raza ke liye burai chhor deta hai, Allah uske dil ko imaan ki mithaas aur behtareen badla ata farmata hai.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Ameen — Allah Ki Raza Ke Liye Chhora",
                    onClick = {
                        showAllahRazaPopup = false
                        onDismiss()
                    },
                    modifier = Modifier.testTag("allah_raza_popup_confirm")
                )
            }
        )
    }
}

@Composable
private fun QuranicDuaCard(
    dua: QuranicDuaItem,
    indexBadge: String,
    isActiveNow: Boolean,
    onPlay: () -> Unit
) {
    val palette = LocalJannatPalette.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActiveNow) palette.tealContainer.copy(alpha = 0.72f) else palette.cardBg
        ),
        border = BorderStroke(
            width = if (isActiveNow) 2.dp else 1.dp,
            color = if (isActiveNow) palette.emeraldAccent else palette.goldAccent.copy(alpha = 0.55f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isActiveNow) palette.emeraldAccent.copy(alpha = 0.2f) else palette.goldContainer
                    ) {
                        Text(
                            text = if (isActiveNow) "RECITING NOW · $indexBadge" else indexBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isActiveNow) palette.emeraldAccent else palette.goldAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = dua.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = dua.reference,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.tealAccent
                    )
                }
                IconButton(onClick = onPlay) {
                    Icon(
                        imageVector = if (isActiveNow) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Recite Dua",
                        tint = if (isActiveNow) palette.emeraldAccent else palette.goldAccent
                    )
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = dua.arabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 22.sp,
                    lineHeight = 38.sp,
                    color = palette.arabicInk,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = dua.urduMeaning,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 24.sp,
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

            if (!dua.note.isNullOrBlank()) {
                Text(
                    text = dua.note,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Screenshot 1-inspired Live Streak Ring Card with Days / Hrs / Mins / Secs ticking live.
 */
@Composable
fun LiveStreakHeroCard(
    profile: Profile,
    challengeDay: Int,
    relapseFreeDays: Int,
    onOpenRelapse: () -> Unit,
    onOpenPanic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val diffSeconds = max(0L, (nowMillis - profile.streakStartMillis) / 1000L)
    val daysShown = max(relapseFreeDays, (diffSeconds / 86400L).toInt())
    val hours = ((diffSeconds % 86400L) / 3600L).toInt()
    val mins = ((diffSeconds % 3600L) / 60L).toInt()
    val secs = (diffSeconds % 60L).toInt()

    val infiniteTransition = rememberInfiniteTransition(label = "streak_ring_spin")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing)
        ),
        label = "streak_rotation"
    )

    JannatSectionCard(
        elevated = true,
        accentBorderColor = palette.emeraldAccent.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.goldContainer,
                border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.7f))
            ) {
                Text(
                    text = "DAY $challengeDay · ${profile.name.ifBlank { "Musafir" }}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.goldAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            // Compact PANIC DUA pill preserved per user preference
            Surface(
                onClick = onOpenPanic,
                shape = RoundedCornerShape(50),
                color = palette.crimsonContainer,
                border = BorderStroke(1.dp, palette.crimsonAccent),
                modifier = Modifier.testTag("home_panic_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = "Panic Button",
                        tint = palette.crimsonAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "PANIC DUA",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.crimsonAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Dual Concentric Luminous Emerald + Brushed Champagne Gold Streak Rings
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.size(226.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val outerStroke = 8.5.dp.toPx()
                    val outerPad = outerStroke / 2f + 8.dp.toPx()
                    val outerSize = Size(size.width - outerPad * 2f, size.height - outerPad * 2f)

                    // Subtle outer emerald aura halo
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.emeraldAccent.copy(alpha = if (palette.isDark) 0.16f else 0.08f),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = size.minDimension * 0.5f
                        )
                    )

                    // Outer track ring
                    drawArc(
                        color = palette.cardBorder.copy(alpha = 0.45f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(outerPad, outerPad),
                        size = outerSize,
                        style = Stroke(width = outerStroke)
                    )

                    // Outer luminous emerald arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                palette.emeraldAccent.copy(alpha = 0.35f),
                                palette.emeraldAccent,
                                palette.tealAccent,
                                palette.emeraldAccent
                            )
                        ),
                        startAngle = -90f + (ringRotation * 0.14f),
                        sweepAngle = 305f,
                        useCenter = false,
                        topLeft = Offset(outerPad, outerPad),
                        size = outerSize,
                        style = Stroke(width = outerStroke, cap = StrokeCap.Round)
                    )

                    // Inner brushed Champagne Gold ring
                    val innerStroke = 4.5.dp.toPx()
                    val innerPad = outerPad + 14.dp.toPx()
                    val innerSize = Size(size.width - innerPad * 2f, size.height - innerPad * 2f)
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                palette.goldAccent.copy(alpha = 0.55f),
                                palette.goldAccent,
                                Color(0xFFFFE7A8),
                                palette.goldAccent
                            )
                        ),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(innerPad, innerPad),
                        size = innerSize,
                        style = Stroke(width = innerStroke)
                    )

                    // Left & right golden celestial diamond accents on horizontal midline
                    listOf(outerPad - 4.dp.toPx(), size.width - outerPad + 4.dp.toPx()).forEach { dx ->
                        drawCircle(
                            color = palette.goldAccent,
                            radius = 3.dp.toPx(),
                            center = Offset(dx, cy)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "S T R E A K",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.emeraldAccent,
                        letterSpacing = 2.4.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$daysShown",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 42.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "✦  DAYS  ✦",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.goldAccent,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = String.format(Locale.US, "%02d Hrs · %02d Mins · %02d Secs", hours, mins, secs),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.tealAccent,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Best Streak | Relapse / Taubah | Attempt Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text("BEST", style = MaterialTheme.typography.labelSmall, color = palette.emeraldAccent)
                Text(
                    "${max(profile.bestStreakDays, daysShown)} days",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.goldAccent,
                    fontWeight = FontWeight.Bold
                )
            }
            OutlinedButton(
                onClick = onOpenRelapse,
                border = BorderStroke(1.dp, palette.crimsonAccent.copy(alpha = 0.65f)),
                modifier = Modifier.testTag("home_relapse_recovery_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = palette.crimsonAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Relapse / Taubah",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.crimsonAccent
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("ATTEMPT", style = MaterialTheme.typography.labelSmall, color = palette.emeraldAccent)
                Text(
                    "#${profile.attemptCount}",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.goldAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Daily 0% -> 100% Check-in Report Card covering waking up to bedtime.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyProgressReportCard(
    challengeDay: Int,
    entry: DailyEntry?,
    onToggleSlot: (String) -> Unit,
    onGoToNight: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val pct = entry?.dailyProgressPercent() ?: 0
    val animatedPct by animateFloatAsState(
        targetValue = pct / 100f,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "daily_report_pct"
    )
    val slots = entry?.checkInSlots.orEmpty()
    val zikrDone = !entry?.rememberAllahOption.isNullOrBlank() ||
        ((entry?.tasbihCount ?: 0) >= (entry?.tasbihTarget ?: 100))
    val nightDone = entry?.nightDone != null

    JannatSectionCard(
        elevated = true,
        accentBorderColor = if (pct == 100) palette.emeraldAccent else palette.tealAccent.copy(alpha = 0.65f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Day $challengeDay Daily Progress Report",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.goldAccent
                )
                Text(
                    text = "Subah uthne se sone tak har waqt check-in karein (100% target)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.headlineSmall,
                color = if (pct == 100) palette.emeraldAccent else palette.goldAccent,
                fontWeight = FontWeight.Bold
            )
        }

        LinearProgressIndicator(
            progress = { animatedPct },
            color = if (pct == 100) palette.emeraldAccent else palette.tealAccent,
            trackColor = palette.cardBorder.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
        )

        val checkItems = listOf(
            "morning" to "Fajr / Morning (+15%)",
            "midday" to "Zuhr / Midday (+15%)",
            "afternoon" to "Asr / Guard (+15%)",
            "evening" to "Maghrib / Shukr (+15%)"
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            checkItems.forEach { (key, label) ->
                val done = key in slots
                FilterChip(
                    selected = done,
                    onClick = { onToggleSlot(key) },
                    leadingIcon = if (done) {
                        {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = palette.emeraldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else null,
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.tealContainer,
                        selectedLabelColor = palette.emeraldAccent
                    ),
                    modifier = Modifier.testTag("checkin_slot_$key")
                )
            }
            FilterChip(
                selected = zikrDone,
                onClick = {},
                label = {
                    Text(
                        text = if (zikrDone) "Zikar & Allah Yaad ✓ (+20%)" else "Zikar / Yaad (+20%)",
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = palette.goldContainer,
                    selectedLabelColor = palette.goldAccent
                )
            )
            FilterChip(
                selected = nightDone,
                onClick = onGoToNight,
                label = {
                    Text(
                        text = if (nightDone) "Night Tilawat ✓ (+20%)" else "Raat Tilawat (+20%)",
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
}

@Composable
fun Daily100CongratulationDialog(
    userName: String,
    challengeDay: Int,
    onDismiss: () -> Unit
) {
    val palette = LocalJannatPalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "confetti_spin")
    val spin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        label = "confetti_angle"
    )
    val bounce by animateFloatAsState(
        targetValue = 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "congrats_bounce"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardElevatedBg,
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .scale(bounce),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension * 0.42f
                        for (i in 0 until 8) {
                            val angle = Math.toRadians((i * 45.0) + spin)
                            drawCircle(
                                color = if (i % 2 == 0) palette.goldAccent else palette.emeraldAccent,
                                radius = 4.dp.toPx(),
                                center = Offset(cx + (r * cos(angle)).toFloat(), cy + (r * sin(angle)).toFloat())
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = palette.goldAccent,
                        modifier = Modifier.size(38.dp)
                    )
                }
                Text(
                    text = "MashaAllah! 100% Mukammal!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.goldAccent,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Text(
                text = "Mubarak ho ${userName.ifBlank { "Dost" }}! Aapne Day $challengeDay ke tamam subah se raat tak ke azkaar, check-ins aur Raat ki Tilawat 100% mukammal kar liye. Allah aapki is mehnat ko qabool farmaye! Ameen.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "Alhamdulillah!",
                onClick = onDismiss,
                modifier = Modifier.testTag("daily_100_congrats_ok")
            )
        }
    )
}

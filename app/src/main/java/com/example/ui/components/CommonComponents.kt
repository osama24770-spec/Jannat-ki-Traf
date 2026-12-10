package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.DailyEntry
import com.example.data.SpiritualGuidance
import com.example.data.VerseGuidance
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.RoyalEmerald
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import androidx.compose.material.icons.rounded.EmojiEvents

@Composable
fun IslamicPatternBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalJannatPalette.current
    val starTransition = rememberInfiniteTransition(label = "celestial_stars")
    val starPulse by starTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_alpha"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle cosmic teal aurora glow in dark mode
            if (palette.isDark) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.emeraldAccent.copy(alpha = 0.11f),
                            palette.tealAccent.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.24f),
                        radius = size.maxDimension * 0.55f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.24f),
                    radius = size.maxDimension * 0.55f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.goldAccent.copy(alpha = 0.07f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.82f, size.height * 0.68f),
                        radius = size.maxDimension * 0.4f
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.68f),
                    radius = size.maxDimension * 0.4f
                )
            }

            // Islamic 8-point geometric filigree mandala lattice
            val step = 118.dp.toPx()
            val radius = 26.dp.toPx()
            val strokeColor = palette.goldAccent.copy(alpha = palette.patternAlpha)

            var y = step / 2f
            while (y < size.height + step) {
                var x = step / 2f
                while (x < size.width + step) {
                    val path = Path()
                    for (i in 0 until 8) {
                        val angle = Math.toRadians((i * 45.0))
                        val outerX = x + (radius * cos(angle)).toFloat()
                        val outerY = y + (radius * sin(angle)).toFloat()
                        val innerAngle = Math.toRadians((i * 45.0 + 22.5))
                        val innerX = x + (radius * 0.48f * cos(innerAngle)).toFloat()
                        val innerY = y + (radius * 0.48f * sin(innerAngle)).toFloat()
                        if (i == 0) path.moveTo(outerX, outerY) else path.lineTo(outerX, outerY)
                        path.lineTo(innerX, innerY)
                    }
                    path.close()
                    drawPath(path = path, color = strokeColor, style = Stroke(width = 1.1f))
                    drawCircle(
                        color = strokeColor,
                        radius = radius * 0.22f,
                        center = Offset(x, y),
                        style = Stroke(width = 0.9f)
                    )
                    x += step
                }
                y += step
            }

            // Subtle twinkling golden/emerald starfield specks in Dark Mode
            if (palette.isDark) {
                val starCoords = listOf(
                    0.12f to 0.08f, 0.88f to 0.06f, 0.26f to 0.19f, 0.74f to 0.17f,
                    0.09f to 0.34f, 0.92f to 0.38f, 0.18f to 0.52f, 0.82f to 0.56f,
                    0.11f to 0.72f, 0.87f to 0.77f, 0.34f to 0.88f, 0.68f to 0.91f
                )
                starCoords.forEachIndexed { idx, (fx, fy) ->
                    val alpha = if (idx % 2 == 0) starPulse * 0.45f else (1.1f - starPulse) * 0.38f
                    val c = if (idx % 3 == 0) palette.emeraldAccent else palette.goldAccent
                    drawCircle(
                        color = c.copy(alpha = alpha),
                        radius = (1.6f + (idx % 2) * 0.8f).dp.toPx(),
                        center = Offset(size.width * fx, size.height * fy)
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun OrnamentalDiamondDivider(
    modifier: Modifier = Modifier,
    accentColor: Color? = null
) {
    val palette = LocalJannatPalette.current
    val activeColor = accentColor ?: palette.goldAccent
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, activeColor.copy(alpha = 0.55f))
                    )
                )
        )
        Text(
            text = " ✦ ",
            style = MaterialTheme.typography.labelSmall,
            color = activeColor,
            fontWeight = FontWeight.Bold
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(activeColor.copy(alpha = 0.55f), Color.Transparent)
                    )
                )
        )
    }
}

@Composable
fun CircularGlowBadgeIcon(
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    badgeSize: Dp = 40.dp,
    iconSize: Dp = 20.dp
) {
    val palette = LocalJannatPalette.current
    Surface(
        shape = CircleShape,
        color = if (palette.isDark) accentColor.copy(alpha = 0.14f) else accentColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
        modifier = modifier.size(badgeSize)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
fun JannatSectionCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    accentBorderColor: Color? = null,
    containerColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalJannatPalette.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor ?: if (elevated) palette.cardElevatedBg else palette.cardBg
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (palette.isDark) 0.dp else 3.dp
        ),
        border = BorderStroke(1.dp, accentBorderColor ?: palette.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = LocalJannatPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "gold_btn_press_scale"
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .scale(scale),
        shape = RoundedCornerShape(26.dp),
        border = if (enabled) BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.65f)) else null,
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.emeraldAccent,
            contentColor = if (palette.isDark) Color(0xFF03140E) else Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AnimatedLifeGauge(
    wastedYears: Int,
    remainingYears: Int,
    dozakhPct: Float,
    jannatPct: Float,
    wastedLabel: String,
    remainingLabel: String,
    quoteText: String = "Every breath is a page. Write your story with purpose.",
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val animatedJannatSweep by animateFloatAsState(
        targetValue = (jannatPct / 100f).coerceIn(0f, 1f) * 360f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "jannat_gauge_sweep"
    )
    val animatedDozakhSweep by animateFloatAsState(
        targetValue = (dozakhPct / 100f).coerceIn(0f, 1f) * 360f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "dozakh_gauge_sweep"
    )
    val animatedJannatPct by animateFloatAsState(
        targetValue = jannatPct,
        animationSpec = tween(durationMillis = 900),
        label = "jannat_num"
    )
    val animatedRemYears by animateIntAsState(
        targetValue = remainingYears,
        animationSpec = tween(durationMillis = 800),
        label = "rem_years_anim"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "gauge_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gauge_glow_alpha"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(138.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    val pad = strokeWidth / 2f + 4.dp.toPx()
                    val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)

                    drawArc(
                        color = palette.cardBorder.copy(alpha = 0.35f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    // Elapsed life warm gold/crimson arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(palette.goldAccent.copy(alpha = 0.9f), palette.crimsonAccent.copy(alpha = 0.85f), palette.goldAccent.copy(alpha = 0.9f))
                        ),
                        startAngle = -90f,
                        sweepAngle = animatedDozakhSweep,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    // Remaining life emerald/teal arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(RoyalEmerald, palette.tealAccent, palette.emeraldAccent)
                        ),
                        startAngle = -90f + animatedDozakhSweep,
                        sweepAngle = animatedJannatSweep,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    // Delicate dotted inner circle inspired by celestial compass dial
                    drawCircle(
                        color = palette.goldAccent.copy(alpha = glowAlpha * 0.42f),
                        radius = (size.minDimension / 2f) - strokeWidth - 8.dp.toPx(),
                        style = Stroke(
                            width = 1.2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 6.dp.toPx()), 0f)
                        )
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format(Locale.US, "%.1f%%", animatedJannatPct),
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "✦",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = palette.goldAccent.copy(alpha = 0.85f)
                    )
                    Text(
                        text = "$animatedRemYears yrs left",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.emeraldAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LifeProgressBar(
                    label = "$wastedLabel ($wastedYears yrs)",
                    percent = dozakhPct,
                    tone = palette.crimsonAccent
                )
                LifeProgressBar(
                    label = "$remainingLabel ($remainingYears yrs)",
                    percent = jannatPct,
                    tone = palette.emeraldAccent
                )
            }
        }

        if (quoteText.isNotBlank()) {
            HorizontalDivider(color = palette.cardBorder.copy(alpha = 0.6f))
            Text(
                text = "✦  \"$quoteText\"  ✦",
                style = MaterialTheme.typography.bodySmall,
                color = palette.goldAccent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun LifeProgressBar(
    label: String,
    percent: Float,
    tone: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val animatedProgress by animateFloatAsState(
        targetValue = (percent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "life_bar_progress"
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = String.format(Locale.US, "%.1f%%", percent),
                style = MaterialTheme.typography.labelLarge,
                color = tone,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(palette.cardBorder.copy(alpha = 0.5f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(tone.copy(alpha = 0.8f), tone)
                        )
                    )
            )
        }
    }
}

@Composable
fun AnimatedTasbihRing(
    count: Int,
    target: Int,
    zikrName: String,
    onTapBead: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val beadTotal = 33
    val progress = if (target > 0) (count.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedSweep by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tasbih_sweep"
    )
    val pulseScale by animateFloatAsState(
        targetValue = if (count % 2 == 1) 1.05f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tasbih_pulse"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "tasbih_aura")
    val auraAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tasbih_aura_alpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = modifier
                .size(214.dp)
                .scale(pulseScale)
                .clip(CircleShape)
                .clickable(onClick = onTapBead)
                .testTag("tasbih_ring_tap"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val ringRadius = size.minDimension * 0.41f
                val center = Offset(size.width / 2f, size.height / 2f)

                drawCircle(
                    color = if (progress >= 1f) palette.emeraldAccent.copy(alpha = auraAlpha)
                    else palette.goldAccent.copy(alpha = auraAlpha * 0.4f),
                    radius = ringRadius + 10.dp.toPx(),
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )

                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(palette.emeraldAccent, palette.tealAccent, palette.goldAccent)
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedSweep * 360f,
                    useCenter = false,
                    topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                )

                val activeBeads = (animatedSweep * beadTotal).toInt()
                val currentBead = count % beadTotal
                for (i in 0 until beadTotal) {
                    val angleRad = Math.toRadians((i * (360.0 / beadTotal)) - 90.0)
                    val bx = center.x + (ringRadius * cos(angleRad)).toFloat()
                    val by = center.y + (ringRadius * sin(angleRad)).toFloat()
                    val isCurrent = i == currentBead && count > 0
                    val isLit = i < activeBeads || progress >= 1f
                    if (isCurrent) {
                        drawCircle(
                            color = palette.goldAccent.copy(alpha = 0.35f),
                            radius = 10.dp.toPx(),
                            center = Offset(bx, by)
                        )
                    }
                    drawCircle(
                        color = when {
                            isCurrent -> palette.goldAccent
                            isLit -> palette.emeraldAccent
                            else -> palette.cardBorder.copy(alpha = 0.85f)
                        },
                        radius = if (isCurrent) 6.5.dp.toPx() else 4.2.dp.toPx(),
                        center = Offset(bx, by)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = zikrName,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.tealAccent,
                    maxLines = 1
                )
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.displaySmall,
                    color = if (progress >= 1f) palette.emeraldAccent else palette.goldAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "/ $target",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        AnimatedVisibility(visible = count >= target && target > 0) {
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.tealContainer,
                border = BorderStroke(1.dp, palette.emeraldAccent)
            ) {
                Text(
                    text = "MashaAllah! Target ($target) Mukammal",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.emeraldAccent,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
fun SmileyResolveMeter(
    label: String,
    percent: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val emoji = when {
        percent >= 90 -> "🤩"
        percent >= 70 -> "😄"
        percent >= 45 -> "😊"
        percent >= 20 -> "🙂"
        else -> "😐"
    }
    val scale by animateFloatAsState(
        targetValue = 0.9f + (percent / 100f) * 0.38f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "smiley_scale"
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = emoji,
                fontSize = 24.sp,
                modifier = Modifier.scale(scale)
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.titleMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun VerseGuidanceCard(
    verse: VerseGuidance,
    language: AppLanguage,
    badgeTitle: String? = null,
    accentColor: Color? = null,
    isAudioPlaying: Boolean = false,
    isAudioBuffering: Boolean = false,
    onToggleAudio: (() -> Unit)? = null,
    @DrawableRes backgroundImageRes: Int? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val activeAccent = accentColor ?: palette.goldAccent
    val isMultiAyah = verse.ayahKeys.size >= 3

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardElevatedBg),
        elevation = CardDefaults.cardElevation(defaultElevation = if (palette.isDark) 0.dp else 3.dp),
        border = BorderStroke(1.2.dp, activeAccent.copy(alpha = 0.65f))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (backgroundImageRes != null) {
                Image(
                    painter = painterResource(id = backgroundImageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = if (palette.isDark) 0.34f else 0.12f,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = if (palette.isDark) {
                                    listOf(
                                        palette.bgTop.copy(alpha = 0.92f),
                                        palette.bgMid.copy(alpha = 0.78f),
                                        palette.bgTop.copy(alpha = 0.58f)
                                    )
                                } else {
                                    listOf(
                                        palette.cardBg.copy(alpha = 0.94f),
                                        palette.cardBg.copy(alpha = 0.85f)
                                    )
                                }
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.tealContainer,
                            border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = badgeTitle ?: verse.reference,
                                style = MaterialTheme.typography.labelMedium,
                                color = activeAccent,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (isMultiAyah) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.goldContainer,
                                border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "${verse.ayahKeys.size} Ayahs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.goldAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (badgeTitle != null) {
                            Text(
                                text = verse.reference,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (onToggleAudio != null && (verse.ayahKeys.isNotEmpty() || verse.ayahRef.isNotBlank() || verse.directAudioUrl != null)) {
                            Surface(
                                onClick = onToggleAudio,
                                shape = RoundedCornerShape(50),
                                color = if (isAudioPlaying) palette.emeraldAccent.copy(alpha = 0.2f) else palette.goldContainer,
                                border = BorderStroke(1.dp, if (isAudioPlaying) palette.emeraldAccent else palette.goldAccent),
                                modifier = Modifier.testTag("verse_play_audio_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isAudioBuffering) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            color = palette.goldAccent,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isAudioPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Listen Qari Tilawat",
                                            tint = if (isAudioPlaying) palette.emeraldAccent else palette.goldAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isAudioPlaying) "Stop" else "Qari Audio",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isAudioPlaying) palette.emeraldAccent else palette.goldAccent
                                    )
                                }
                            }
                        }
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = verse.arabic,
                        fontFamily = AmiriFontFamily,
                        fontSize = 21.sp,
                        lineHeight = 37.sp,
                        color = palette.arabicInk,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OrnamentalDiamondDivider(accentColor = activeAccent)

                if (language != AppLanguage.ARABIC) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.tealContainer.copy(alpha = if (palette.isDark) 0.45f else 0.55f),
                        border = BorderStroke(1.dp, palette.emeraldAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = verse.urdu,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 25.sp,
                                color = palette.emeraldAccent,
                                textAlign = TextAlign.Right,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                val secondaryTranslation = when (language) {
                    AppLanguage.ENGLISH -> verse.english
                    AppLanguage.URDU, AppLanguage.ARABIC -> ""
                    AppLanguage.SPANISH -> verse.english
                    AppLanguage.HINDI -> "${verse.english}\n(${verse.romanUrdu})"
                    AppLanguage.ROMAN_URDU -> verse.romanUrdu
                }
                if (secondaryTranslation.isNotBlank()) {
                    Text(
                        text = secondaryTranslation,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun AiCoachCard(
    title: String,
    buttonLabel: String,
    guidance: SpiritualGuidance?,
    isLoading: Boolean,
    errorMessage: String? = null,
    onAskGuidance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    JannatSectionCard(
        elevated = true,
        accentBorderColor = palette.violetAccent.copy(alpha = 0.6f),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Psychology,
                contentDescription = null,
                tint = palette.goldAccent
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.goldAccent
            )
        }

        if (!errorMessage.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.crimsonContainer,
                border = BorderStroke(1.dp, palette.crimsonAccent.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (guidance != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.bgMid.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${guidance.title} (${guidance.verseReference})",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.goldAccent
                    )
                    Text(
                        text = guidance.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Amal: ${guidance.actionStep}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.emeraldAccent
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onAskGuidance,
            enabled = !isLoading,
            border = BorderStroke(1.dp, palette.goldAccent),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("ask_ai_coach_button")
        ) {
            Text(
                text = if (isLoading) "..." else buttonLabel,
                color = palette.goldAccent
            )
        }
    }
}

@Composable
fun PrayerFooter(
    onCopiedEmail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val prayerText = stringResource(R.string.footer_prayer)
    val authorText = stringResource(R.string.footer_author)
    val emailText = stringResource(R.string.footer_email)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 8.dp)
            .testTag("app_prayer_footer"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(
            color = palette.cardBorder,
            thickness = 1.dp,
            modifier = Modifier.padding(bottom = 14.dp)
        )
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = palette.cardBg),
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = palette.goldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = prayerText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = authorText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:$emailText")
                                    putExtra(Intent.EXTRA_SUBJECT, "Jannat Ki Taraf App")
                                }
                                runCatching { context.startActivity(intent) }
                            }
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = "Email developer",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = emailText,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.goldAccent,
                            textDecoration = TextDecoration.Underline
                        )
                    }
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(emailText))
                            onCopiedEmail()
                        },
                        modifier = Modifier.testTag("copy_footer_email_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy email address",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlaybackSpeedBar(
    currentSpeed: Float,
    onSelectSpeed: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Speed:",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        speeds.forEach { spd ->
            val selected = kotlin.math.abs(currentSpeed - spd) < 0.05f
            val label = if (spd == 1.0f) "1x" else if (spd == 2.0f) "2x" else "${spd}x"
            Surface(
                onClick = { onSelectSpeed(spd) },
                shape = RoundedCornerShape(50),
                color = if (selected) palette.goldContainer else palette.cardBg,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) palette.goldAccent else palette.cardBorder
                ),
                modifier = Modifier.testTag("speed_chip_${label}")
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = if (selected) palette.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun TilawatAudioModeBar(
    currentMode: com.example.data.TilawatAudioMode,
    language: AppLanguage,
    onSelectMode: (com.example.data.TilawatAudioMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = when (language) {
                AppLanguage.URDU, AppLanguage.ARABIC -> "تلاوت و ترجمہ آواز:"
                AppLanguage.ENGLISH -> "Tilawat Audio Voice:"
                else -> "Tilawat Audio Voice (Free Human Audio):"
            },
            style = MaterialTheme.typography.labelSmall,
            color = palette.goldAccent,
            fontWeight = FontWeight.SemiBold
        )
        androidx.compose.foundation.layout.FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            com.example.data.TilawatAudioMode.entries.forEach { mode ->
                val selected = currentMode == mode
                Surface(
                    onClick = { onSelectMode(mode) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) palette.tealContainer else palette.cardBg,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected) palette.emeraldAccent else palette.cardBorder
                    ),
                    modifier = Modifier.testTag("tilawat_mode_${mode.code}")
                ) {
                    Text(
                        text = mode.localizedLabel(language),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected) palette.emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun <T> SegmentedPillBar(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "segment"
) {
    val palette = LocalJannatPalette.current
    Surface(
        shape = RoundedCornerShape(50),
        color = if (palette.isDark) Color(0xCC061217) else palette.cardElevatedBg,
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { (item, label) ->
                val isSelected = item == selected
                Surface(
                    onClick = { onSelect(item) },
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) palette.emeraldAccent.copy(alpha = 0.2f) else Color.Transparent,
                    border = if (isSelected) BorderStroke(1.dp, palette.emeraldAccent) else null,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${testTagPrefix}_${label.lowercase().replace(" ", "_")}")
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) palette.emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 9.dp, horizontal = 6.dp)
                    )
                }
            }
        }
    }
}

private enum class InsightsRange {
    DAY,
    WEEK
}

@Composable
fun HabitAnalyticsInsightsCard(
    challengeDay: Int,
    todayEntry: DailyEntry?,
    entries: List<DailyEntry>,
    bestStreakDays: Int,
    attemptCount: Int,
    relapseCount: Int,
    totalAzkarCount: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    var range by androidx.compose.runtime.remember { mutableStateOf(InsightsRange.DAY) }

    val dailyPct = todayEntry?.dailyProgressPercent() ?: 0
    val animatedBalance by animateFloatAsState(
        targetValue = (dailyPct / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "insights_balance_fill"
    )
    val completedAzkarCount = todayEntry?.completedAzkar?.size ?: 0
    val slots = todayEntry?.checkInSlots.orEmpty()
    val zikrDone = !todayEntry?.rememberAllahOption.isNullOrBlank() ||
        ((todayEntry?.tasbihCount ?: 0) >= (todayEntry?.tasbihTarget ?: 100))
    val nightDone = todayEntry?.nightDone != null

    val dayBars: List<Pair<String, Pair<Float, Color>>> = listOf(
        "Fajr" to ((if ("morning" in slots) 1f else 0.14f) to palette.cobaltAccent),
        "Zuhr" to ((if ("midday" in slots) 1f else 0.14f) to palette.cobaltAccent),
        "Asr" to ((if ("afternoon" in slots) 1f else 0.14f) to palette.violetAccent),
        "Mgh" to ((if ("evening" in slots) 1f else 0.14f) to palette.cobaltAccent),
        "Zikr" to ((if (zikrDone) 1f else ((todayEntry?.tasbihCount ?: 0).toFloat() / (todayEntry?.tasbihTarget ?: 100).coerceAtLeast(1)).coerceIn(0.14f, 1f)) to palette.emeraldAccent),
        "Raat" to ((if (nightDone) 1f else 0.14f) to if (todayEntry?.nightDone == "no") palette.crimsonAccent else palette.goldAccent)
    )

    val weekEntries = entries.take(7).reversed()
    val weekBars: List<Pair<String, Pair<Float, Color>>> = if (weekEntries.isEmpty()) {
        listOf("D$challengeDay" to ((dailyPct / 100f).coerceIn(0.12f, 1f) to palette.cobaltAccent))
    } else {
        weekEntries.map { item ->
            val pct = item.dailyProgressPercent() / 100f
            val tone = when {
                item.nightDone == "no" -> palette.crimsonAccent
                item.dailyProgressPercent() >= 100 -> palette.emeraldAccent
                else -> palette.cobaltAccent
            }
            "D${item.challengeDay}" to (pct.coerceIn(0.12f, 1f) to tone)
        }
    }

    JannatSectionCard(
        elevated = false,
        accentBorderColor = palette.cardBorder,
        modifier = modifier.testTag("home_analytics_insights_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Insights · Day $challengeDay",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$dailyPct% Today",
                style = MaterialTheme.typography.labelLarge,
                color = palette.cobaltAccent,
                fontWeight = FontWeight.Bold
            )
        }

        SegmentedPillBar(
            options = listOf(InsightsRange.DAY to "Day", InsightsRange.WEEK to "Week"),
            selected = range,
            onSelect = { range = it },
            testTagPrefix = "insights_tab"
        )

        // Habits Balance Card with Floating Geometric Islamic Star Emblem
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.cardElevatedBg,
                border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 20.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Balance",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$dailyPct % of daily goal",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.cobaltAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(palette.cardBorder.copy(alpha = 0.55f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedBalance.coerceAtLeast(0.05f))
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(palette.goldAccent, palette.emeraldAccent)
                                    )
                                )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Azkaar: $completedAzkarCount/$totalAzkarCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Tasbih: ${todayEntry?.tasbihCount ?: 0}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.goldAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Centered 8-point geometric Islamic star floating above card border
            Surface(
                shape = CircleShape,
                color = palette.cardElevatedBg,
                border = BorderStroke(1.2.dp, palette.goldAccent.copy(alpha = 0.78f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(30.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension / 2f
                    val sq1 = Path().apply {
                        moveTo(cx - r * 0.72f, cy - r * 0.72f)
                        lineTo(cx + r * 0.72f, cy - r * 0.72f)
                        lineTo(cx + r * 0.72f, cy + r * 0.72f)
                        lineTo(cx - r * 0.72f, cy + r * 0.72f)
                        close()
                    }
                    val sq2 = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r, cy)
                        close()
                    }
                    drawPath(sq1, color = palette.goldAccent, style = Stroke(width = 1.6.dp.toPx()))
                    drawPath(sq2, color = palette.goldAccent, style = Stroke(width = 1.6.dp.toPx()))
                }
            }
        }

        // Peak Consistency Bar Chart (Pastel-Capped Columns inspired by Ibadah Pulse design)
        val activeBars = if (range == InsightsRange.DAY) dayBars else weekBars
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.cardElevatedBg,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (range == InsightsRange.DAY) "Today's Ibadah Pulse" else "Weekly Consistency",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (range == InsightsRange.DAY) "6 Checkpoints" else "${activeBars.size} Days",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.cobaltAccent
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                ) {
                    val count = activeBars.size.coerceAtLeast(1)
                    val slotWidth = size.width / count.toFloat()
                    val barWidth = (slotWidth * 0.56f).coerceIn(14.dp.toPx(), 34.dp.toPx())
                    val trackRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())

                    activeBars.forEachIndexed { idx, (_, metric) ->
                        val ratio = metric.first.coerceIn(0.24f, 1f)
                        val barColor = metric.second
                        val cx = idx * slotWidth + (slotWidth - barWidth) / 2f

                        // Soft column track background
                        drawRoundRect(
                            color = palette.cardBorder.copy(alpha = 0.25f),
                            topLeft = Offset(cx, 0f),
                            size = Size(barWidth, size.height),
                            cornerRadius = trackRadius
                        )
                        val barH = size.height * ratio
                        val topY = size.height - barH
                        // Pastel tinted body
                        drawRoundRect(
                            color = barColor.copy(alpha = if (palette.isDark) 0.26f else 0.16f),
                            topLeft = Offset(cx, topY),
                            size = Size(barWidth, barH),
                            cornerRadius = trackRadius
                        )
                        // Crisp vibrant top cap pill
                        val capH = 6.dp.toPx().coerceAtMost(barH)
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(cx, topY),
                            size = Size(barWidth, capH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    activeBars.forEach { (label, _) ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 2-Column Focus / Streak Metric Tiles matching Screenshot 6
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnalyticsMetricTile(
                label = "BEST STREAK",
                value = "$bestStreakDays Days",
                accent = palette.cobaltAccent,
                modifier = Modifier.weight(1f)
            )
            AnalyticsMetricTile(
                label = "ATTEMPT",
                value = "#$attemptCount",
                accent = palette.emeraldAccent,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnalyticsMetricTile(
                label = "AZKAAR DONE",
                value = "$completedAzkarCount / $totalAzkarCount",
                accent = palette.goldAccent,
                modifier = Modifier.weight(1f)
            )
            AnalyticsMetricTile(
                label = "RELAPSES",
                value = "${relapseCount}x",
                accent = palette.crimsonAccent,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AnalyticsMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.cardElevatedBg,
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.8.sp,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun rememberReducedMotion(userPref: Boolean): Boolean {
    val context = LocalContext.current
    return remember(userPref) {
        if (userPref) true
        else runCatching {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        }.getOrDefault(false)
    }
}

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalJannatPalette.current
    val activeAccent = accentColor ?: palette.emeraldAccent
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (palette.isDark) Color(0xD90A1728) else palette.cardElevatedBg.copy(alpha = 0.96f),
        border = BorderStroke(
            1.2.dp,
            Brush.linearGradient(
                listOf(
                    activeAccent.copy(alpha = 0.65f),
                    palette.goldAccent.copy(alpha = 0.4f),
                    activeAccent.copy(alpha = 0.35f)
                )
            )
        ),
        shadowElevation = if (palette.isDark) 0.dp else 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
fun MilestoneCelebrationDialog(
    title: String,
    trackerTitle: String,
    days: Int,
    onDismiss: () -> Unit
) {
    val palette = LocalJannatPalette.current
    val popScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "milestone_pop"
    )
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = palette.cardElevatedBg,
            border = BorderStroke(1.8.dp, palette.goldAccent),
            modifier = Modifier
                .fillMaxWidth()
                .scale(popScale)
                .testTag("milestone_celebration_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.goldContainer,
                    border = BorderStroke(1.5.dp, palette.goldAccent),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Milestone Trophy",
                            tint = palette.goldAccent,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Text(
                    text = "MashaAllah! Day $days",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.goldAccent,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.emeraldAccent,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "$trackerTitle — Allah aapke har qadam mein barkat aur sabit-qadmi ata farmaye.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                GoldPrimaryButton(
                    text = "Alhamdulillah, Continue",
                    onClick = onDismiss,
                    modifier = Modifier.testTag("milestone_dismiss_btn")
                )
            }
        }
    }
}




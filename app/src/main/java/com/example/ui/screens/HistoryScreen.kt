package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.DailyEntry
import com.example.data.localizedCopy
import com.example.ui.components.CircularGlowBadgeIcon
import com.example.ui.components.JannatSectionCard
import com.example.ui.components.OrnamentalDiamondDivider
import com.example.ui.components.SegmentedPillBar
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlin.math.roundToInt

private enum class HistoryFilter(val label: String) {
    ALL("Sab"),
    TILAWAT("Tilawat"),
    RESTART("Taubah")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(
    entries: List<DailyEntry>,
    language: AppLanguage,
    relapseCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val copy = localizedCopy(language)
    var filter by remember { mutableStateOf(HistoryFilter.ALL) }

    val filteredEntries = remember(entries, filter) {
        when (filter) {
            HistoryFilter.ALL -> entries
            HistoryFilter.TILAWAT -> entries.filter { it.nightDone == "yes" }
            HistoryFilter.RESTART -> entries.filter { it.nightDone == "no" }
        }
    }

    val tilawatCount = entries.count { it.nightDone != null }
    val avgJannat = if (entries.isEmpty()) 0 else {
        entries.map { it.jannatWish }.average().roundToInt()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Ornate Centered Serif Header matching Mockup #2
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = copy.historyTitle,
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 30.sp,
                color = palette.goldAccent,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            OrnamentalDiamondDivider()
        }

        // 4 Dark-Glass Luminous Stat Cards Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CelestialHistoryStatCard(
                icon = Icons.Rounded.CalendarMonth,
                value = "${entries.size}",
                label = "Total Days",
                accent = palette.goldAccent,
                modifier = Modifier.weight(1f)
            )
            CelestialHistoryStatCard(
                icon = Icons.Rounded.AutoStories,
                value = "$tilawatCount",
                label = "Tilawat",
                accent = palette.emeraldAccent,
                modifier = Modifier.weight(1f)
            )
            CelestialHistoryStatCard(
                icon = Icons.Rounded.Mosque,
                value = "$avgJannat%",
                label = "Avg Jannat",
                accent = palette.emeraldAccent,
                modifier = Modifier.weight(1f)
            )
            CelestialHistoryStatCard(
                icon = Icons.Rounded.LinkOff,
                value = "${relapseCount}x",
                label = "Relapses",
                accent = palette.goldAccent,
                modifier = Modifier.weight(1f)
            )
        }

        SegmentedPillBar(
            options = HistoryFilter.entries.map { it to it.label },
            selected = filter,
            onSelect = { filter = it },
            testTagPrefix = "history_filter"
        )

        if (filteredEntries.isEmpty()) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = palette.cardBg),
                border = BorderStroke(1.2.dp, palette.goldAccent.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularGlowBadgeIcon(
                            icon = Icons.Rounded.NightsStay,
                            accentColor = palette.emeraldAccent,
                            badgeSize = 72.dp,
                            iconSize = 40.dp
                        )
                        Text(
                            text = "Abhi koi record nahi",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Har naya din, ek naya mauka hai.\nJab Day 1 ya kisi din ki progress save hogi, woh yahan mehfooz hogi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        OrnamentalDiamondDivider()
                    }
                }
            }
        } else {
            filteredEntries.forEach { entry ->
                HistoryEntryCard(entry = entry)
            }
        }

        OrnamentalDiamondDivider()
        Text(
            text = "Jannat unke liye hai jo khud par sabr karte hain.\nHar din ka record Settings se Excel/JSON mein export karein.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(76.dp))
    }
}

@Composable
private fun CelestialHistoryStatCard(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.cardElevatedBg),
        border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accent.copy(alpha = if (palette.isDark) 0.14f else 0.06f),
                            Color.Transparent
                        )
                    )
                )
                .padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CircularGlowBadgeIcon(
                icon = icon,
                accentColor = accent,
                badgeSize = 36.dp,
                iconSize = 18.dp
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = palette.emeraldAccent,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HistoryEntryCard(entry: DailyEntry) {
    val palette = LocalJannatPalette.current
    val dailyPct = entry.dailyProgressPercent()
    val isRelapseRestart = entry.nightDone == "no"
    val isTilawatDone = entry.nightDone == "yes"
    val borderColor = when {
        isRelapseRestart -> palette.crimsonAccent.copy(alpha = 0.6f)
        isTilawatDone -> palette.emeraldAccent.copy(alpha = 0.65f)
        else -> palette.tealAccent.copy(alpha = 0.5f)
    }

    JannatSectionCard(accentBorderColor = borderColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.goldContainer,
                    border = BorderStroke(1.dp, palette.goldAccent)
                ) {
                    Text(
                        text = "Day ${entry.challengeDay}",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.tealContainer,
                    border = BorderStroke(1.dp, palette.tealAccent.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "$dailyPct% Daily",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.emeraldAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = entry.date,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = when {
                    isRelapseRestart -> palette.crimsonContainer
                    isTilawatDone -> palette.tealContainer
                    else -> palette.goldContainer
                },
                border = BorderStroke(1.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = when {
                            isRelapseRestart -> Icons.Rounded.Replay
                            isTilawatDone -> Icons.Rounded.NightsStay
                            else -> Icons.Rounded.AutoAwesome
                        },
                        contentDescription = null,
                        tint = when {
                            isRelapseRestart -> palette.crimsonAccent
                            isTilawatDone -> palette.emeraldAccent
                            else -> palette.goldAccent
                        },
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = when {
                            isRelapseRestart -> "Taubah Restart"
                            isTilawatDone -> "Tilawat Mukammal"
                            else -> "Rozana Progress"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isRelapseRestart -> palette.crimsonAccent
                            isTilawatDone -> palette.emeraldAccent
                            else -> palette.goldAccent
                        }
                    )
                }
            }
        }

        Text(
            text = "Jannat irada ${entry.jannatWish}% · Dozakh se bachao ${entry.avoidDozakh}% (${entry.dozakh})",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.goldAccent
        )

        if (entry.tasbihCount > 0 || entry.astagfirullahCount > 0) {
            Text(
                text = "Zikar: ${entry.selectedZikr} (${entry.tasbihCount}/${entry.tasbihTarget}) · Astagfirullah: ${entry.astagfirullahCount}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.emeraldAccent
            )
        }
        if (entry.goodDeed.isNotBlank()) {
            Text(
                text = "Neki: ${entry.goodDeed}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (entry.rememberedAllah.isNotBlank()) {
            Text(
                text = "Allah ki yaad: ${entry.rememberedAllah}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.tealAccent
            )
        }
        if (entry.satisfied.isNotBlank()) {
            Text(
                text = "Itminan: ${entry.satisfied}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (entry.trigger.isNotBlank()) {
            Text(
                text = "Trigger: ${entry.trigger}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.crimsonAccent
            )
        }
        if (entry.motivation.isNotBlank()) {
            Text(
                text = "Motivation: ${entry.motivation}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (isRelapseRestart) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Relapse ke baad Taubah aur nayi shuruat (${entry.listeningSeconds}s Tilawat)",
                style = MaterialTheme.typography.labelMedium,
                color = palette.goldAccent
            )
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AddictionCatalog
import com.example.data.AddictionCatalogItem
import com.example.data.AddictionCategoryGroup
import com.example.data.AddictionStrategiesLibrary
import com.example.data.AppLanguage
import com.example.data.StruggleLevel
import com.example.data.UserAddictionTracker
import com.example.data.todayStr
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.PlayfairDisplayFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddictionRecoveryHubScreen(
    language: AppLanguage,
    trackers: List<UserAddictionTracker>,
    today: String = todayStr(),
    onCheckInCleanToday: (String) -> Unit,
    onResetSlip: (String) -> Unit,
    onUpdateGoalDays: (String, Int) -> Unit,
    onToggleCatalogItem: (AddictionCatalogItem, StruggleLevel, Int) -> Unit,
    onAddCustomHabit: (String, StruggleLevel, Int) -> Unit,
    onDeleteTracker: (String) -> Unit,
    onOpenPanicShield: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalJannatPalette.current
    val scrollState = rememberScrollState()
    var selectedLevel by remember { mutableStateOf(StruggleLevel.MODERATE) }
    var selectedGoalDays by remember { mutableIntStateOf(30) }
    var customHabitText by remember { mutableStateOf("") }
    var slipConfirmTracker by remember { mutableStateOf<UserAddictionTracker?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.goldAccent,
        unfocusedBorderColor = palette.cardBorder,
        focusedLabelColor = palette.goldAccent,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = palette.goldAccent
    )

    Dialog(
        onDismissRequest = onClose,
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
                .testTag("addiction_recovery_hub_screen"),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Multi-Addiction Recovery Hub",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.goldAccent
                        )
                        Text(
                            text = "Independent clean streaks, tailored category strategies & safe recovery steps.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("addiction_hub_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Recovery Hub",
                            tint = palette.goldAccent
                        )
                    }
                }

                // Active Trackers List
                if (trackers.isEmpty()) {
                    GlassmorphicCard(accentColor = palette.goldAccent) {
                        Text(
                            text = "No active habit trackers yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.goldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Select any habit from Categories A–D below or add your own custom habit to start tracking clean days and receive tailored strategies.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    trackers.forEach { tracker ->
                        val cleanDays = tracker.currentCleanDays()
                        val checkedToday = today in tracker.cleanCheckInDates
                        val strategy = AddictionStrategiesLibrary.strategyFor(
                            category = tracker.category,
                            level = tracker.level,
                            itemId = tracker.id
                        )

                        GlassmorphicCard(
                            accentColor = if (checkedToday) palette.emeraldAccent else palette.goldAccent,
                            modifier = Modifier.testTag("hub_tracker_card_${tracker.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = palette.goldContainer,
                                        border = BorderStroke(1.dp, palette.goldAccent),
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = tracker.category.badge,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = palette.goldAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = tracker.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${tracker.category.localizedTitle(language)} · ${tracker.level.localizedLabel(language)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.emeraldAccent
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteTracker(tracker.id) },
                                    modifier = Modifier.testTag("tracker_delete_btn_${tracker.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove ${tracker.title}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Streak & Goal Bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$cleanDays / ${tracker.goalDays} Clean Days",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Best: ${maxOf(tracker.bestStreakDays, cleanDays)}d · Slips: ${tracker.relapseCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(
                                progress = { tracker.progressFraction() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = palette.emeraldAccent,
                                trackColor = palette.cardBorder
                            )

                            // Goal quick selector
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Target:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                listOf(7, 21, 30, 90, 180).forEach { goal ->
                                    FilterChip(
                                        selected = tracker.goalDays == goal,
                                        onClick = { onUpdateGoalDays(tracker.id, goal) },
                                        label = { Text("${goal}d", style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.goldContainer,
                                            selectedLabelColor = palette.goldAccent
                                        )
                                    )
                                }
                            }

                            // Category-specific Strategy Breakdown
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.cardBg.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, palette.tealAccent.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Psychology,
                                            contentDescription = null,
                                            tint = palette.tealAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = strategy.localizedHeadline(language),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = palette.tealAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    strategy.actionStepsEn.forEach { stepText ->
                                        Text(
                                            text = "• $stepText",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "Urge Protocol: ${strategy.emergencyProtocolEn}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.goldAccent
                                    )
                                    if (!strategy.safetyNoteEn.isNullOrBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = palette.crimsonContainer.copy(alpha = 0.7f),
                                            border = BorderStroke(1.dp, palette.crimsonAccent.copy(alpha = 0.6f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(8.dp),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.HealthAndSafety,
                                                    contentDescription = "Medical Safety Notice",
                                                    tint = palette.crimsonAccent,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = strategy.safetyNoteEn,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Clean Check-In & Isolated Slip Reset Actions
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onCheckInCleanToday(tracker.id) },
                                    enabled = !checkedToday,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.emeraldAccent,
                                        contentColor = if (palette.isDark) Color(0xFF04140D) else Color.White,
                                        disabledContainerColor = palette.tealContainer,
                                        disabledContentColor = palette.emeraldAccent
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .testTag("tracker_clean_btn_${tracker.id}")
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (checkedToday) "Checked In ✓" else "Clean Today ✓",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = { slipConfirmTracker = tracker },
                                    border = BorderStroke(1.dp, palette.crimsonAccent.copy(alpha = 0.65f)),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(0.75f)
                                        .height(46.dp)
                                        .testTag("tracker_slip_btn_${tracker.id}")
                                ) {
                                    Icon(Icons.Rounded.Refresh, null, tint = palette.crimsonAccent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "Log Slip",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.crimsonAccent
                                    )
                                }
                            }
                        }
                    }
                }

                // Panic quick trigger inside Hub
                OutlinedButton(
                    onClick = onOpenPanicShield,
                    border = BorderStroke(1.2.dp, palette.crimsonAccent),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Shield, null, tint = palette.crimsonAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Strong Urge Right Now? Open Panic Shield", color = palette.crimsonAccent, fontWeight = FontWeight.Bold)
                }

                // Add / Toggle Catalog Habits + Custom Habit
                GlassmorphicCard(accentColor = palette.tealAccent) {
                    Text(
                        text = "Add or Manage Habits (Categories A–D)",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StruggleLevel.entries.forEach { level ->
                            FilterChip(
                                selected = selectedLevel == level,
                                onClick = { selectedLevel = level },
                                label = { Text(level.localizedLabel(language), style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.goldContainer,
                                    selectedLabelColor = palette.goldAccent
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customHabitText,
                            onValueChange = { customHabitText = it },
                            label = { Text("Custom habit to overcome") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hub_custom_habit_input")
                        )
                        IconButton(
                            onClick = {
                                if (customHabitText.trim().isNotEmpty()) {
                                    onAddCustomHabit(customHabitText.trim(), selectedLevel, selectedGoalDays)
                                    customHabitText = ""
                                }
                            },
                            modifier = Modifier.testTag("hub_add_custom_habit_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add custom habit", tint = palette.goldAccent)
                        }
                    }

                    val activeIds = trackers.map { it.id }.toSet()
                    AddictionCategoryGroup.entries.forEach { group ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${group.badge}. ${group.localizedTitle(language)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.emeraldAccent,
                                fontWeight = FontWeight.Bold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AddictionCatalog.byCategory(group).forEach { item ->
                                    val isTracked = item.id in activeIds
                                    FilterChip(
                                        selected = isTracked,
                                        onClick = { onToggleCatalogItem(item, selectedLevel, selectedGoalDays) },
                                        label = { Text(item.localizedTitle(language), style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.tealContainer,
                                            selectedLabelColor = palette.emeraldAccent
                                        ),
                                        modifier = Modifier.testTag("hub_catalog_chip_${item.id}")
                                    )
                                }
                            }
                        }
                    }
                }

                GoldPrimaryButton(text = "Done", onClick = onClose)
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    slipConfirmTracker?.let { target ->
        AlertDialog(
            onDismissRequest = { slipConfirmTracker = null },
            containerColor = palette.cardElevatedBg,
            title = {
                Text(
                    text = "Reset '${target.title}' Only?",
                    color = palette.goldAccent,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "With Taubah and honesty, resetting this tracker starts a fresh clean counter while keeping all your other habit streaks completely intact.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetSlip(target.id)
                        slipConfirmTracker = null
                    }
                ) {
                    Text("Reset with Taubah", color = palette.crimsonAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { slipConfirmTracker = null }) { Text("Cancel") }
            }
        )
    }
}

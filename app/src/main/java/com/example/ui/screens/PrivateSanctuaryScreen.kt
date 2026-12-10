package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PrivateJournalEntry
import com.example.data.UserAddictionTracker
import com.example.data.todayStr
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.PlayfairDisplayFontFamily
import java.util.UUID
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrivateSanctuaryScreen(
    entries: List<PrivateJournalEntry>,
    trackers: List<UserAddictionTracker>,
    onSaveEntry: (PrivateJournalEntry) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalJannatPalette.current
    val scrollState = rememberScrollState()
    val moods = listOf("Steady", "Hopeful", "Tested", "Grateful", "Peaceful")

    var selectedMood by remember { mutableStateOf("Steady") }
    var urgeIntensity by remember { mutableIntStateOf(3) }
    var linkedTrackerId by remember { mutableStateOf<String?>(null) }
    var titleText by remember { mutableStateOf("") }
    var reflectionText by remember { mutableStateOf("") }
    var gratitudeText by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf(false) }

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
                .testTag("private_sanctuary_screen"),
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Private Recovery Journal",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.goldAccent
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, null, tint = palette.emeraldAccent, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Private on this device only — never displayed publicly.",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.emeraldAccent
                            )
                        }
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("private_journal_close_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Journal", tint = palette.goldAccent)
                    }
                }

                // Composer Card
                GlassmorphicCard(accentColor = palette.goldAccent) {
                    Text(
                        text = "Write Honest Reflection",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Mood / State of Heart:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        moods.forEach { mood ->
                            FilterChip(
                                selected = selectedMood == mood,
                                onClick = { selectedMood = mood },
                                label = { Text(mood, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.tealContainer,
                                    selectedLabelColor = palette.emeraldAccent
                                )
                            )
                        }
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Urge Intensity Today:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$urgeIntensity / 10",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (urgeIntensity >= 7) palette.crimsonAccent else palette.emeraldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = urgeIntensity.toFloat(),
                            onValueChange = { urgeIntensity = it.roundToInt() },
                            valueRange = 1f..10f,
                            steps = 8,
                            colors = SliderDefaults.colors(
                                thumbColor = palette.goldAccent,
                                activeTrackColor = palette.goldAccent
                            )
                        )
                    }

                    if (trackers.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = linkedTrackerId == null,
                                onClick = { linkedTrackerId = null },
                                label = { Text("General", style = MaterialTheme.typography.labelSmall) }
                            )
                            trackers.forEach { tracker ->
                                FilterChip(
                                    selected = linkedTrackerId == tracker.id,
                                    onClick = { linkedTrackerId = tracker.id },
                                    label = { Text(tracker.title, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.goldContainer,
                                        selectedLabelColor = palette.goldAccent
                                    )
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = titleText,
                        onValueChange = { titleText = it },
                        label = { Text("Entry Title (optional)") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("journal_title_input")
                    )

                    OutlinedTextField(
                        value = reflectionText,
                        onValueChange = {
                            reflectionText = it
                            if (it.isNotBlank()) inputError = false
                        },
                        label = { Text("What triggered or helped you today?") },
                        isError = inputError,
                        minLines = 3,
                        maxLines = 6,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("journal_reflection_input")
                    )

                    OutlinedTextField(
                        value = gratitudeText,
                        onValueChange = { gratitudeText = it },
                        label = { Text("Alhamdulillah — one blessing / win today") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("journal_gratitude_input")
                    )

                    GoldPrimaryButton(
                        text = "Save Privately",
                        onClick = {
                            if (reflectionText.trim().isEmpty()) {
                                inputError = true
                            } else {
                                onSaveEntry(
                                    PrivateJournalEntry(
                                        entryId = UUID.randomUUID().toString(),
                                        date = todayStr(),
                                        mood = selectedMood,
                                        urgeIntensity = urgeIntensity,
                                        title = titleText.trim().ifBlank { "$selectedMood · ${todayStr()}" },
                                        reflection = reflectionText.trim(),
                                        gratitude = gratitudeText.trim(),
                                        linkedAddictionId = linkedTrackerId
                                    )
                                )
                                titleText = ""
                                reflectionText = ""
                                gratitudeText = ""
                                inputError = false
                            }
                        },
                        modifier = Modifier.testTag("journal_save_entry_btn")
                    )
                }

                // Saved Journal Entries
                Text(
                    text = "Saved Reflections (${entries.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.goldAccent,
                    fontWeight = FontWeight.Bold
                )

                if (entries.isEmpty()) {
                    GlassmorphicCard(accentColor = palette.cardBorder) {
                        Text(
                            text = "No private reflections yet. Writing down triggers and wins cuts relapse risk and clarifies your path.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    entries.forEach { entry ->
                        GlassmorphicCard(
                            accentColor = palette.tealAccent,
                            modifier = Modifier.testTag("journal_entry_card_${entry.entryId}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${entry.date} · Mood: ${entry.mood} · Urge: ${entry.urgeIntensity}/10",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.emeraldAccent
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteEntry(entry.entryId) },
                                    modifier = Modifier.testTag("journal_delete_btn_${entry.entryId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete entry",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = entry.reflection,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 20.sp
                            )
                            if (entry.gratitude.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = palette.goldContainer.copy(alpha = 0.6f),
                                    border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Shukr: ${entry.gratitude}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.goldAccent,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppLanguage
import com.example.data.FutureLetterCopy
import com.example.data.LetterRecipientType
import com.example.data.PrivateLetterRecord
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.PlayfairDisplayFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FutureLetterScreen(
    language: AppLanguage,
    savedLetters: List<PrivateLetterRecord>,
    onSaveLetter: (PrivateLetterRecord) -> Unit,
    onDeleteLetter: (String) -> Unit,
    onOpenPanicShield: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalJannatPalette.current
    val layoutDir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    var selectedRecipient by remember { mutableStateOf(LetterRecipientType.FUTURE_SELF) }
    var readDuringUrgesMode by remember { mutableStateOf(false) }

    val existingForTab = remember(savedLetters, selectedRecipient) {
        savedLetters.firstOrNull { it.recipientType == selectedRecipient.key }
    }

    var letterTitle by remember(selectedRecipient, existingForTab?.updatedAtMillis) {
        mutableStateOf(
            existingForTab?.title?.takeIf { it.isNotBlank() }
                ?: if (selectedRecipient == LetterRecipientType.FUTURE_SELF) {
                    when (language) {
                        AppLanguage.URDU, AppLanguage.ARABIC -> "میری آنے والی ذات کے نام خط"
                        AppLanguage.ROMAN_URDU -> "Mere Aane Wale Kal Ki Zaat Ke Naam"
                        else -> "A Letter to My Future Self"
                    }
                } else {
                    when (language) {
                        AppLanguage.URDU, AppLanguage.ARABIC -> "میرے مستقبل کے خاندان کے نام خط"
                        AppLanguage.ROMAN_URDU -> "Mere Mustaqbil Ke Khandan Ke Naam"
                        else -> "A Letter to My Future Family"
                    }
                }
        )
    }

    var letterContent by remember(selectedRecipient, existingForTab?.updatedAtMillis) {
        mutableStateOf(existingForTab?.content.orEmpty())
    }

    var selectedCommitments by remember(selectedRecipient, existingForTab?.updatedAtMillis) {
        mutableStateOf(existingForTab?.commitments.orEmpty())
    }

    var customCommitmentInput by remember { mutableStateOf("") }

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
        BackHandler { onClose() }

        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(palette.bgTop, palette.bgMid, palette.bgBottom))
                    )
                    .safeDrawingPadding()
                    .testTag("future_letter_screen"),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.tealContainer,
                                border = BorderStroke(1.dp, palette.emeraldAccent.copy(alpha = 0.65f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Rounded.Lock, null, tint = palette.emeraldAccent, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = FutureLetterCopy.privacyNote.get(language),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = palette.emeraldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = FutureLetterCopy.featureTitle.get(language),
                                fontFamily = PlayfairDisplayFontFamily,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.goldAccent
                            )
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("letter_close_btn")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Letters", tint = MaterialTheme.colorScheme.onBackground)
                        }
                    }

                    // Toggle: Write/Edit vs Read During Urges
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { readDuringUrgesMode = false },
                            border = BorderStroke(
                                1.2.dp,
                                if (!readDuringUrgesMode) palette.goldAccent else palette.cardBorder
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("letter_write_mode_btn")
                        ) {
                            Icon(
                                Icons.Rounded.Edit,
                                null,
                                tint = if (!readDuringUrgesMode) palette.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.URDU, AppLanguage.ARABIC -> "لکھیں / ترمیم"
                                    AppLanguage.ROMAN_URDU -> "Likhein / Edit"
                                    else -> "Write / Edit"
                                },
                                color = if (!readDuringUrgesMode) palette.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Button(
                            onClick = { readDuringUrgesMode = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (readDuringUrgesMode) palette.emeraldAccent else palette.cardElevatedBg,
                                contentColor = if (readDuringUrgesMode) Color(0xFF04140E) else palette.emeraldAccent
                            ),
                            border = BorderStroke(1.2.dp, palette.emeraldAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("letter_read_during_urges_toggle")
                        ) {
                            Icon(Icons.Rounded.MenuBook, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.URDU, AppLanguage.ARABIC -> "آزمائش میں پڑھیں"
                                    AppLanguage.ROMAN_URDU -> "Read During Urges"
                                    else -> "Read During Urges"
                                },
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    AnimatedContent(
                        targetState = readDuringUrgesMode,
                        label = "letter_mode_switch",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { isReadingMode ->
                        if (isReadingMode) {
                            UrgeReadingSanctuaryView(
                                language = language,
                                savedLetters = savedLetters,
                                onBackToWrite = { readDuringUrgesMode = false },
                                onOpenPanicShield = onOpenPanicShield
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Recipient Selector
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = selectedRecipient == LetterRecipientType.FUTURE_SELF,
                                        onClick = { selectedRecipient = LetterRecipientType.FUTURE_SELF },
                                        label = {
                                            Text(
                                                text = when (language) {
                                                    AppLanguage.URDU, AppLanguage.ARABIC -> "آنے والی ذات"
                                                    AppLanguage.ROMAN_URDU -> "Future Self"
                                                    else -> "Future Self"
                                                },
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.goldContainer,
                                            selectedLabelColor = palette.goldAccent
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("letter_tab_future_self")
                                    )
                                    FilterChip(
                                        selected = selectedRecipient == LetterRecipientType.FUTURE_FAMILY,
                                        onClick = { selectedRecipient = LetterRecipientType.FUTURE_FAMILY },
                                        label = {
                                            Text(
                                                text = when (language) {
                                                    AppLanguage.URDU, AppLanguage.ARABIC -> "مستقبل کا خاندان"
                                                    AppLanguage.ROMAN_URDU -> "Future Family"
                                                    else -> "Future Family"
                                                },
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.tealContainer,
                                            selectedLabelColor = palette.emeraldAccent
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("letter_tab_future_family")
                                    )
                                }

                                OutlinedTextField(
                                    value = letterTitle,
                                    onValueChange = { letterTitle = it },
                                    label = { Text("Letter Title") },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("letter_title_input")
                                )

                                OutlinedTextField(
                                    value = letterContent,
                                    onValueChange = { letterContent = it },
                                    label = {
                                        Text(
                                            when (language) {
                                                AppLanguage.URDU, AppLanguage.ARABIC -> "اپنا نجی خط یہاں لکھیں..."
                                                AppLanguage.ROMAN_URDU -> "Apna private khat yahan likhein..."
                                                else -> "Write your honest private letter here..."
                                            }
                                        )
                                    },
                                    minLines = 5,
                                    maxLines = 9,
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("letter_content_input")
                                )

                                OutlinedButton(
                                    onClick = {
                                        val starter = if (selectedRecipient == LetterRecipientType.FUTURE_SELF) {
                                            FutureLetterCopy.starterSelfPrompt.get(language)
                                        } else {
                                            FutureLetterCopy.starterFamilyPrompt.get(language)
                                        }
                                        letterContent = starter
                                    },
                                    border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.55f)),
                                    modifier = Modifier.testTag("letter_use_starter_btn")
                                ) {
                                    Text(
                                        text = when (language) {
                                            AppLanguage.URDU, AppLanguage.ARABIC -> "نمونہ خط شامل کریں"
                                            AppLanguage.ROMAN_URDU -> "Starter Prompt Use Karein"
                                            else -> "Fill Thoughtful Starter Prompt"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.goldAccent
                                    )
                                }

                                // Personal Commitments Picker
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = palette.cardBg,
                                    border = BorderStroke(1.dp, palette.emeraldAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = when (language) {
                                                AppLanguage.URDU, AppLanguage.ARABIC -> "میرے ذاتی عہد (Commitments)"
                                                AppLanguage.ROMAN_URDU -> "Mere Personal Commitments / Waday"
                                                else -> "My Personal Commitments"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = palette.emeraldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            FutureLetterCopy.defaultCommitments(language).forEach { pledge ->
                                                val active = pledge in selectedCommitments
                                                FilterChip(
                                                    selected = active,
                                                    onClick = {
                                                        selectedCommitments = if (active) {
                                                            selectedCommitments - pledge
                                                        } else {
                                                            selectedCommitments + pledge
                                                        }
                                                    },
                                                    leadingIcon = if (active) {
                                                        {
                                                            Icon(
                                                                Icons.Rounded.CheckCircle,
                                                                null,
                                                                tint = palette.emeraldAccent,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    } else null,
                                                    label = { Text(pledge, style = MaterialTheme.typography.labelSmall) },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = palette.tealContainer,
                                                        selectedLabelColor = palette.emeraldAccent
                                                    )
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = customCommitmentInput,
                                                onValueChange = { customCommitmentInput = it },
                                                label = { Text("Add own commitment") },
                                                singleLine = true,
                                                colors = fieldColors,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("letter_commitment_input")
                                            )
                                            OutlinedButton(
                                                onClick = {
                                                    val trimmed = customCommitmentInput.trim()
                                                    if (trimmed.isNotEmpty()) {
                                                        selectedCommitments = (selectedCommitments + trimmed).distinct()
                                                        customCommitmentInput = ""
                                                    }
                                                },
                                                border = BorderStroke(1.dp, palette.emeraldAccent),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("letter_add_commitment_btn")
                                            ) {
                                                Icon(Icons.Rounded.Add, contentDescription = "Add commitment", tint = palette.emeraldAccent)
                                            }
                                        }
                                    }
                                }

                                // Primary Save Button
                                Button(
                                    onClick = {
                                        val cleanBody = letterContent.trim()
                                        if (cleanBody.isBlank() && selectedCommitments.isEmpty()) return@Button
                                        val now = System.currentTimeMillis()
                                        val record = PrivateLetterRecord(
                                            letterId = selectedRecipient.key,
                                            recipientType = selectedRecipient.key,
                                            title = letterTitle.trim().ifBlank { selectedRecipient.key },
                                            content = cleanBody,
                                            commitments = selectedCommitments,
                                            updatedAtMillis = now,
                                            createdAtMillis = existingForTab?.createdAtMillis ?: now
                                        )
                                        onSaveLetter(record)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.goldAccent,
                                        contentColor = Color(0xFF09121E)
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("letter_save_btn")
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = when (language) {
                                            AppLanguage.URDU, AppLanguage.ARABIC -> "خط اور عہد محفوظ کریں"
                                            AppLanguage.ROMAN_URDU -> "Private Letter Save Karein"
                                            else -> "Save Letter & Commitments Privately"
                                        },
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (savedLetters.isNotEmpty()) {
                                    Text(
                                        text = "Saved Private Letters (${savedLetters.size})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    savedLetters.forEach { saved ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = palette.cardElevatedBg,
                                            border = BorderStroke(1.dp, palette.cardBorder),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = saved.title,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = palette.goldAccent,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    if (saved.content.isNotBlank()) {
                                                        Text(
                                                            text = saved.content,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 2
                                                        )
                                                    }
                                                }
                                                IconButton(onClick = { onDeleteLetter(saved.letterId) }) {
                                                    Icon(Icons.Rounded.DeleteOutline, "Delete letter", tint = palette.crimsonAccent)
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UrgeReadingSanctuaryView(
    language: AppLanguage,
    savedLetters: List<PrivateLetterRecord>,
    onBackToWrite: () -> Unit,
    onOpenPanicShield: () -> Unit
) {
    val palette = LocalJannatPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .testTag("letter_urge_reading_view"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.tealContainer.copy(alpha = 0.72f),
            border = BorderStroke(1.4.dp, palette.emeraldAccent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = palette.emeraldAccent)
                    Text(
                        text = when (language) {
                            AppLanguage.URDU, AppLanguage.ARABIC -> "رک جائیں — سانس لیں — یہ الفاظ آپ کے اپنے ہیں"
                            AppLanguage.ROMAN_URDU -> "Ruk Jayein · Saans Lein · Apne Khud Ke Alfaz Parhein"
                            else -> "Pause · Breathe · Read Your Own Words"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.emeraldAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = FutureLetterCopy.featureSubtitle.get(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (savedLetters.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.cardBg,
                border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.URDU, AppLanguage.ARABIC -> "ابھی کوئی نجی خط محفوظ نہیں کیا گیا"
                            AppLanguage.ROMAN_URDU -> "Abhi aapne koi letter save nahi kiya."
                            else -> "No saved private letters yet."
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(onClick = onBackToWrite, border = BorderStroke(1.dp, palette.goldAccent)) {
                        Text("Write My First Letter", color = palette.goldAccent)
                    }
                }
            }
        } else {
            savedLetters.forEach { letter ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.cardElevatedBg,
                    border = BorderStroke(1.4.dp, palette.goldAccent.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = letter.title,
                            fontFamily = PlayfairDisplayFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.goldAccent
                        )
                        if (letter.content.isNotBlank()) {
                            Text(
                                text = letter.content,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 25.sp
                            )
                        }
                        if (letter.commitments.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "MY COMMITMENTS:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.emeraldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                letter.commitments.forEach { item ->
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, null, tint = palette.emeraldAccent, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = item,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onOpenPanicShield,
            colors = ButtonDefaults.buttonColors(containerColor = palette.crimsonAccent, contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("letter_read_open_panic_btn")
        ) {
            Icon(Icons.Rounded.Shield, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Open Panic Shield (3 Quranic Duas)", fontWeight = FontWeight.Bold)
        }
    }
}

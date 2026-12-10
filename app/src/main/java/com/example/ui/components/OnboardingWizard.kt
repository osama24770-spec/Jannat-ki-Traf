package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AddictionCatalog
import com.example.data.AddictionCategoryGroup
import com.example.data.AddictionStrategiesLibrary
import com.example.data.AppLanguage
import com.example.data.Profile
import com.example.data.SpiritualFocus
import com.example.data.SpiritualVerses
import com.example.data.StruggleLevel
import com.example.data.UserAddictionTracker
import com.example.data.calculateAgeFromDob
import com.example.data.localizedCopy
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalJannatPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizard(
    profile: Profile,
    signedInEmail: String?,
    isAuthLoading: Boolean,
    onLanguageSelected: (AppLanguage) -> Unit,
    onConnectGoogle: () -> Unit,
    onCompleteOnboarding: (Profile) -> Unit,
    onCompleteOnboardingWithTrackers: ((Profile, List<UserAddictionTracker>) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val reducedMotion = rememberReducedMotion(profile.reducedMotion)
    var step by remember { mutableIntStateOf(0) }
    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var nameError by remember { mutableStateOf(false) }
    var selectedCatalogIds by remember { mutableStateOf(setOf("pornography", "social_media")) }
    var customHabits by remember { mutableStateOf(listOf<String>()) }
    var customHabitInput by remember { mutableStateOf("") }
    var selectedStruggleLevel by remember { mutableStateOf(StruggleLevel.MODERATE) }
    var selectedGoalDays by remember { mutableIntStateOf(30) }
    var selectedSpiritualFocus by remember(profile.spiritualFocus) {
        mutableStateOf(SpiritualFocus.fromKey(profile.spiritualFocus))
    }
    var dateOfBirth by remember(profile.dateOfBirth) { mutableStateOf(profile.dateOfBirth) }
    var expectedLife by remember(profile.expectedLife) { mutableIntStateOf(profile.expectedLife) }
    var challengeStart by remember(profile.challengeStart) { mutableStateOf(profile.challengeStart) }
    var sleepTime by remember(profile.sleepTime) { mutableStateOf(profile.sleepTime) }
    var remindersEnabled by remember(profile.remindersEnabled) { mutableStateOf(profile.remindersEnabled) }
    var pulseBurst by remember { mutableStateOf(false) }

    var showDobPicker by remember { mutableStateOf(false) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val activeLanguage = profile.appLanguage
    val copy = localizedCopy(activeLanguage)
    val dir = if (activeLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val currentAge = calculateAgeFromDob(dateOfBirth, profile.birthYear)
    val effectiveExpected = max(currentAge + 1, expectedLife)
    val remainingYears = max(1, effectiveExpected - currentAge)
    val elapsedFraction = (currentAge.toFloat() / effectiveExpected.toFloat()).coerceIn(0f, 0.95f)
    val remainingFraction = (1f - elapsedFraction).coerceIn(0.05f, 1f)

    LaunchedEffect(pulseBurst) {
        if (pulseBurst) {
            delay(360)
            pulseBurst = false
        }
    }

    val burstScale by animateFloatAsState(
        targetValue = if (pulseBurst && !reducedMotion) 1.03f else 1f,
        animationSpec = tween(if (reducedMotion) 0 else 220, easing = FastOutSlowInEasing),
        label = "wizard_burst"
    )

    val haloAlpha = if (reducedMotion) {
        0.68f
    } else {
        val glowTransition = rememberInfiniteTransition(label = "wizard_glow")
        val animatedAlpha by glowTransition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.92f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "halo_alpha"
        )
        animatedAlpha
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.goldAccent,
        unfocusedBorderColor = palette.cardBorder,
        focusedLabelColor = palette.goldAccent,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = palette.goldAccent
    )

    val selectedCatalogItems = remember(selectedCatalogIds) {
        AddictionCatalog.allItems.filter { it.id in selectedCatalogIds }
    }

    fun buildTrackersList(): List<UserAddictionTracker> {
        val catalogTrackers = selectedCatalogItems.map { item ->
            AddictionCatalog.createTrackerFromCatalog(
                item = item,
                language = activeLanguage,
                struggleLevel = selectedStruggleLevel,
                goalDays = selectedGoalDays
            )
        }
        val customTrackers = customHabits.map { customName ->
            AddictionCatalog.createCustomTracker(
                customName = customName,
                struggleLevel = selectedStruggleLevel,
                goalDays = selectedGoalDays
            )
        }
        return (catalogTrackers + customTrackers).distinctBy { it.id }
    }

    CompositionLocalProvider(LocalLayoutDirection provides dir) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .scale(burstScale)
                .testTag("onboarding_wizard_container"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Animated step progress indicator
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.cardBg.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.4f)),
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
                            text = copy.onboardingTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.goldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.goldContainer
                        ) {
                            Text(
                                text = "${step + 1} / 5",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.goldAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { (step + 1) / 5f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = palette.goldAccent,
                        trackColor = palette.cardBorder
                    )
                }
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                    } else {
                        val forward = targetState >= initialState
                        (slideInHorizontally(
                            animationSpec = tween(380, easing = FastOutSlowInEasing)
                        ) { if (forward) it / 3 else -it / 3 } + fadeIn(tween(320)) + scaleIn(initialScale = 0.96f))
                            .togetherWith(
                                slideOutHorizontally(
                                    animationSpec = tween(260)
                                ) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(220))
                            )
                    }
                },
                label = "onboarding_step_content"
            ) { currentStep ->
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = palette.cardBg.copy(alpha = 0.96f),
                    border = BorderStroke(
                        1.4.dp,
                        Brush.linearGradient(
                            listOf(
                                palette.goldAccent.copy(alpha = haloAlpha),
                                palette.emeraldAccent.copy(alpha = 0.55f),
                                palette.goldAccent.copy(alpha = 0.45f)
                            )
                        )
                    ),
                    shadowElevation = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (currentStep) {
                            0 -> {
                                // Screen 1: Welcome to a better version of yourself + Language + Name + Optional Cloud Sync
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AppLanguage.entries.forEach { lang ->
                                        FilterChip(
                                            selected = activeLanguage == lang,
                                            onClick = { onLanguageSelected(lang) },
                                            label = {
                                                Text(
                                                    text = lang.displayName,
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

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = palette.goldContainer,
                                        border = BorderStroke(1.dp, palette.goldAccent),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = palette.goldAccent,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "Welcome to a better version of yourself.",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = palette.goldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${copy.assalam} · ${copy.appTitle}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.emeraldAccent
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = palette.tealContainer.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, palette.tealAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = copy.wizardWelcomeMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 22.sp,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }

                                val mercy = SpiritualVerses.startupMercyVerse
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = palette.cardElevatedBg,
                                    border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = mercy.reference,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.goldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = mercy.arabic,
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 21.sp,
                                                lineHeight = 34.sp,
                                                color = palette.arabicInk,
                                                textAlign = TextAlign.Right,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        Text(
                                            text = when (activeLanguage) {
                                                AppLanguage.ENGLISH -> mercy.english
                                                AppLanguage.URDU -> mercy.urdu
                                                AppLanguage.ARABIC -> "لا تقنطوا من رحمة الله — إن الله يغفر الذنوب جميعاً"
                                                AppLanguage.SPANISH -> "No desesperen de la misericordia de Allah; Él perdona todos los pecados."
                                                AppLanguage.HINDI -> "अल्लाह की रहमत से निराश न हों — बेशक अल्लाह सारे गुनाह माफ़ कर देता है।"
                                                AppLanguage.ROMAN_URDU -> "${mercy.urdu}\n${mercy.romanUrdu}"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 20.sp
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = name,
                                    onValueChange = {
                                        name = it
                                        if (it.isNotBlank()) nameError = false
                                    },
                                    label = { Text(copy.wizardNameHint) },
                                    leadingIcon = { Icon(Icons.Rounded.Person, null, tint = palette.goldAccent) },
                                    singleLine = true,
                                    isError = nameError,
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wizard_name_input")
                                )

                                AnimatedVisibility(visible = nameError) {
                                    Text(
                                        text = copy.wizardNameHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.crimsonAccent
                                    )
                                }

                                // Compact Optional Google Cloud Backup Card
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.cardElevatedBg,
                                    border = BorderStroke(1.dp, palette.cardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (signedInEmail != null) Icons.Rounded.CheckCircle else Icons.Rounded.CloudDone,
                                            contentDescription = null,
                                            tint = if (signedInEmail != null) palette.emeraldAccent else palette.goldAccent
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (!signedInEmail.isNullOrBlank()) copy.syncedAsLabel(signedInEmail) else copy.cloudSyncTitle,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (!signedInEmail.isNullOrBlank()) palette.emeraldAccent else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = copy.offlineLocalNote,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (signedInEmail.isNullOrBlank()) {
                                            OutlinedButton(
                                                onClick = onConnectGoogle,
                                                enabled = !isAuthLoading,
                                                border = BorderStroke(1.dp, palette.goldAccent),
                                                modifier = Modifier.testTag("wizard_google_signin_btn")
                                            ) {
                                                if (isAuthLoading) {
                                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = palette.goldAccent)
                                                } else {
                                                    Text("Sync", style = MaterialTheme.typography.labelSmall, color = palette.goldAccent)
                                                }
                                            }
                                        }
                                    }
                                }

                                GoldPrimaryButton(
                                    text = copy.wizardNextBtn,
                                    onClick = {
                                        if (name.trim().isBlank()) {
                                            nameError = true
                                        } else {
                                            pulseBurst = true
                                            step = 1
                                        }
                                    },
                                    modifier = Modifier.testTag("wizard_step0_next")
                                )
                            }

                            1 -> {
                                // Screen 2: Select the addictions or habits you want to overcome (Categories A-D + Custom + Struggle Level)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Shield, null, tint = palette.goldAccent)
                                    Text(
                                        text = "Select the addictions or habits you want to overcome.",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = "Pick as many as apply—your dashboard will tailor category-specific strategies privately on your device.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                AddictionCategoryGroup.entries.forEach { group ->
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "${group.badge}. ${group.localizedTitle(activeLanguage)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = palette.emeraldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            AddictionCatalog.byCategory(group).forEach { item ->
                                                val selected = item.id in selectedCatalogIds
                                                FilterChip(
                                                    selected = selected,
                                                    onClick = {
                                                        selectedCatalogIds = if (selected) {
                                                            selectedCatalogIds - item.id
                                                        } else {
                                                            selectedCatalogIds + item.id
                                                        }
                                                    },
                                                    label = {
                                                        Text(
                                                            text = item.localizedTitle(activeLanguage),
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                    },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = palette.tealContainer,
                                                        selectedLabelColor = palette.emeraldAccent
                                                    ),
                                                    modifier = Modifier.testTag("wizard_catalog_chip_${item.id}")
                                                )
                                            }
                                        }
                                    }
                                }

                                // Custom Habit Entry
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = customHabitInput,
                                        onValueChange = { customHabitInput = it },
                                        label = { Text("Add custom habit (optional)") },
                                        singleLine = true,
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("wizard_custom_habit_input")
                                    )
                                    IconButton(
                                        onClick = {
                                            val trimmed = customHabitInput.trim()
                                            if (trimmed.isNotEmpty() && trimmed !in customHabits) {
                                                customHabits = customHabits + trimmed
                                                customHabitInput = ""
                                            }
                                        },
                                        modifier = Modifier.testTag("wizard_add_custom_habit_btn")
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Add custom habit", tint = palette.goldAccent)
                                    }
                                }
                                if (customHabits.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        customHabits.forEach { habit ->
                                            FilterChip(
                                                selected = true,
                                                onClick = { customHabits = customHabits - habit },
                                                label = { Text("$habit ×", style = MaterialTheme.typography.labelSmall) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = palette.goldContainer,
                                                    selectedLabelColor = palette.goldAccent
                                                )
                                            )
                                        }
                                    }
                                }

                                // Struggle Level selector
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "Current struggle level:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        StruggleLevel.entries.forEach { level ->
                                            FilterChip(
                                                selected = selectedStruggleLevel == level,
                                                onClick = { selectedStruggleLevel = level },
                                                label = {
                                                    Text(
                                                        text = level.localizedLabel(activeLanguage),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1
                                                    )
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = palette.goldContainer,
                                                    selectedLabelColor = palette.goldAccent
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("wizard_struggle_${level.key}")
                                            )
                                        }
                                    }
                                }

                                WizardNavRow(
                                    backLabel = copy.wizardBackBtn,
                                    nextLabel = copy.wizardNextBtn,
                                    onBack = { step = 0 },
                                    onNext = {
                                        pulseBurst = true
                                        step = 2
                                    },
                                    nextTag = "wizard_step1_next"
                                )
                            }

                            2 -> {
                                // Screen 3: Set your personal recovery goals + Age & Expected Life + Taubah Hadith
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Flag, null, tint = palette.goldAccent)
                                    Text(
                                        text = "Set your personal recovery goals.",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = "Choose your first clean milestone target:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.emeraldAccent
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(7, 21, 30, 90, 180).forEach { goal ->
                                        FilterChip(
                                            selected = selectedGoalDays == goal,
                                            onClick = { selectedGoalDays = goal },
                                            label = { Text("$goal Days") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = palette.goldContainer,
                                                selectedLabelColor = palette.goldAccent
                                            ),
                                            modifier = Modifier.testTag("wizard_goal_chip_$goal")
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = { showDobPicker = true },
                                    border = BorderStroke(1.dp, palette.cardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Cake, null, tint = palette.goldAccent)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "DOB: $dateOfBirth (${copy.ageLabel}: $currentAge)",
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "${copy.expectedLifeLabel}: $expectedLife",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Slider(
                                        value = expectedLife.toFloat(),
                                        onValueChange = { expectedLife = it.roundToInt() },
                                        valueRange = 40f..100f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = palette.goldAccent,
                                            activeTrackColor = palette.goldAccent,
                                            inactiveTrackColor = palette.cardBorder
                                        )
                                    )
                                    Text(
                                        text = copy.expectedLifeExplanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 17.sp,
                                        modifier = Modifier.testTag("wizard_expected_life_note")
                                    )
                                }

                                // Animated Graphical Life & Chances Ring
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = palette.cardElevatedBg,
                                    border = BorderStroke(1.dp, palette.emeraldAccent.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wizard_graphical_chances_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.size(94.dp)
                                            ) {
                                                Canvas(modifier = Modifier.size(94.dp)) {
                                                    val stroke = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
                                                    drawArc(
                                                        color = palette.crimsonAccent.copy(alpha = 0.28f),
                                                        startAngle = -90f,
                                                        sweepAngle = 360f,
                                                        useCenter = false,
                                                        style = stroke
                                                    )
                                                    drawArc(
                                                        brush = Brush.sweepGradient(
                                                            listOf(palette.emeraldAccent, palette.goldAccent, palette.emeraldAccent)
                                                        ),
                                                        startAngle = -90f,
                                                        sweepAngle = 360f * remainingFraction,
                                                        useCenter = false,
                                                        style = stroke
                                                    )
                                                }
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = "${(remainingFraction * 100).roundToInt()}%",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = palette.emeraldAccent,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "$remainingYears yrs",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = copy.wizardReassuranceText,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = FontWeight.SemiBold,
                                                    lineHeight = 19.sp
                                                )
                                                Text(
                                                    text = "${copy.yearsWastedLabel}: $currentAge · ${copy.yearsLeftLabel}: $remainingYears",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.goldAccent
                                                )
                                            }
                                        }

                                        // Taubah Hadith until last breath
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = palette.goldContainer.copy(alpha = 0.65f),
                                            border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.45f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = copy.wizardTaubahHadithTitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.goldAccent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                    Text(
                                                        text = copy.wizardTaubahHadithArabic,
                                                        fontFamily = AmiriFontFamily,
                                                        fontSize = 19.sp,
                                                        lineHeight = 30.sp,
                                                        color = palette.arabicInk,
                                                        textAlign = TextAlign.Right,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                                Text(
                                                    text = copy.wizardTaubahHadithTranslation,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }

                                WizardNavRow(
                                    backLabel = copy.wizardBackBtn,
                                    nextLabel = copy.wizardNextBtn,
                                    onBack = { step = 1 },
                                    onNext = {
                                        pulseBurst = true
                                        step = 3
                                    },
                                    nextTag = "wizard_step2_next"
                                )
                            }

                            3 -> {
                                // Screen 4: Choose your preferred spiritual and motivational guidance + Bedtime Shield & Reminders
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Spa, null, tint = palette.goldAccent)
                                    Text(
                                        text = "Choose your preferred spiritual and motivational guidance.",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SpiritualFocus.entries.forEach { focus ->
                                        val selected = selectedSpiritualFocus == focus
                                        Surface(
                                            onClick = { selectedSpiritualFocus = focus },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (selected) palette.tealContainer else palette.cardElevatedBg,
                                            border = BorderStroke(
                                                width = if (selected) 1.5.dp else 1.dp,
                                                color = if (selected) palette.emeraldAccent else palette.cardBorder
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("wizard_focus_${focus.key}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = focus.localizedTitle(activeLanguage),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (selected) palette.emeraldAccent else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = focus.descEn,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = { showStartPicker = true },
                                    border = BorderStroke(1.dp, palette.cardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.CalendarToday, null, tint = palette.goldAccent)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "${copy.challengeDayLabel}: $challengeStart",
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                OutlinedButton(
                                    onClick = { showTimePicker = true },
                                    border = BorderStroke(1.dp, palette.cardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Schedule, null, tint = palette.goldAccent)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "${copy.nightTitle}: $sleepTime",
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Daily Islamic Reminders & Bedtime Shield",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Switch(
                                        checked = remindersEnabled,
                                        onCheckedChange = { remindersEnabled = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = palette.goldAccent,
                                            checkedTrackColor = palette.goldContainer
                                        )
                                    )
                                }

                                WizardNavRow(
                                    backLabel = copy.wizardBackBtn,
                                    nextLabel = copy.wizardNextBtn,
                                    onBack = { step = 2 },
                                    onNext = {
                                        pulseBurst = true
                                        step = 4
                                    },
                                    nextTag = "wizard_step3_next"
                                )
                            }

                            4 -> {
                                // Screen 5: Generate your personalized recovery dashboard
                                val previewTrackers = buildTrackersList()
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.TrackChanges, null, tint = palette.emeraldAccent)
                                    Text(
                                        text = "Generate your personalized recovery dashboard.",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = palette.goldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = palette.cardElevatedBg,
                                    border = BorderStroke(1.2.dp, palette.emeraldAccent.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wizard_dashboard_summary_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "Bismillah, ${name.trim().ifBlank { "Friend" }}!",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = palette.goldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "First Target: $selectedGoalDays Clean Days · Level: ${selectedStruggleLevel.localizedLabel(activeLanguage)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.emeraldAccent
                                        )
                                        Text(
                                            text = "Spiritual Focus: ${selectedSpiritualFocus.localizedTitle(activeLanguage)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Tracking ${previewTrackers.size} habit(s) with tailored strategies:",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.goldAccent
                                        )
                                        if (previewTrackers.isEmpty()) {
                                            Text(
                                                text = "• General Self-Control & Spiritual Growth (you can add habits anytime)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else {
                                            previewTrackers.take(4).forEach { tracker ->
                                                val strat = AddictionStrategiesLibrary.strategyFor(
                                                    category = tracker.category,
                                                    level = tracker.level,
                                                    itemId = tracker.id
                                                )
                                                Text(
                                                    text = "• ${tracker.title} -> ${strat.headlineEn}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (previewTrackers.size > 4) {
                                                Text(
                                                    text = "+ ${previewTrackers.size - 4} more habits queued",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.emeraldAccent
                                                )
                                            }
                                        }
                                    }
                                }

                                WizardNavRow(
                                    backLabel = copy.wizardBackBtn,
                                    nextLabel = "Generate Dashboard",
                                    onBack = { step = 3 },
                                    onNext = {
                                        val parsedYear = dateOfBirth.take(4).toIntOrNull() ?: profile.birthYear
                                        val completedProfile = profile.copy(
                                            name = name.trim(),
                                            email = signedInEmail ?: profile.email,
                                            dateOfBirth = dateOfBirth,
                                            birthYear = parsedYear,
                                            expectedLife = expectedLife,
                                            challengeStart = challengeStart,
                                            sleepTime = sleepTime,
                                            remindersEnabled = remindersEnabled,
                                            spiritualFocus = selectedSpiritualFocus.key,
                                            setupComplete = true,
                                            streakStartMillis = System.currentTimeMillis()
                                        )
                                        val trackers = buildTrackersList()
                                        if (onCompleteOnboardingWithTrackers != null) {
                                            onCompleteOnboardingWithTrackers(completedProfile, trackers)
                                        } else {
                                            onCompleteOnboarding(completedProfile)
                                        }
                                    },
                                    nextTag = "wizard_finish_button"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDobPicker) {
        val dateState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDobPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = dateState.selectedDateMillis
                        if (millis != null) {
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            dateOfBirth = sdf.format(Date(millis))
                        }
                        showDobPicker = false
                    }
                ) { Text("OK", color = palette.goldAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showDobPicker = false }) { Text(copy.wizardBackBtn) }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showStartPicker) {
        val dateState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = dateState.selectedDateMillis
                        if (millis != null) {
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            challengeStart = sdf.format(Date(millis))
                        }
                        showStartPicker = false
                    }
                ) { Text("OK", color = palette.goldAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) { Text(copy.wizardBackBtn) }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        val parts = sleepTime.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 22
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 30
        val timeState = rememberTimePickerState(initialHour = h, initialMinute = m, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = palette.cardElevatedBg,
            title = { Text(copy.wizardStartSleepTitle, color = palette.goldAccent) },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        sleepTime = String.format(Locale.US, "%02d:%02d", timeState.hour, timeState.minute)
                        showTimePicker = false
                    }
                ) { Text("OK", color = palette.goldAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(copy.wizardBackBtn) }
            }
        )
    }
}

@Composable
private fun WizardNavRow(
    backLabel: String,
    nextLabel: String,
    onBack: () -> Unit,
    onNext: () -> Unit,
    nextTag: String
) {
    val palette = LocalJannatPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onBack,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier
                .weight(0.38f)
                .height(50.dp)
        ) {
            Text(backLabel, maxLines = 1)
        }
        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.goldAccent,
                contentColor = if (palette.isDark) Color(0xFF061611) else Color.White
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .weight(0.62f)
                .height(50.dp)
                .testTag(nextTag)
        ) {
            Text(
                text = nextLabel,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun InteractiveAppTourDialog(
    language: AppLanguage,
    onDismissKnowsApp: () -> Unit,
    onCompleteTour: () -> Unit
) {
    val palette = LocalJannatPalette.current
    val copy = localizedCopy(language)
    val dir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    var tourStarted by remember { mutableStateOf(false) }
    var tourStep by remember { mutableIntStateOf(0) }

    val tourCards = remember(language) { buildLocalizedTourSteps(language) }

    Dialog(
        onDismissRequest = onDismissKnowsApp,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides dir) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = palette.cardBg,
                border = BorderStroke(1.5.dp, palette.goldAccent.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(8.dp)
                    .testTag("interactive_tour_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (!tourStarted) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = palette.goldAccent, modifier = Modifier.size(28.dp))
                            Text(
                                text = copy.tourPromptTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.goldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = copy.tourPromptSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 21.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismissKnowsApp,
                                border = BorderStroke(1.dp, palette.cardBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("tour_yes_btn")
                            ) {
                                Text(copy.tourYesKnowApp, maxLines = 2, textAlign = TextAlign.Center)
                            }
                            Button(
                                onClick = { tourStarted = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.goldAccent,
                                    contentColor = if (palette.isDark) Color(0xFF061611) else Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("tour_no_btn")
                            ) {
                                Text(
                                    copy.tourNoTeachMe,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        val item = tourCards[tourStep]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = palette.goldContainer
                            ) {
                                Text(
                                    text = copy.tourStepLabel(tourStep + 1, tourCards.size),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.goldAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            TextButton(onClick = onCompleteTour) {
                                Text(copy.tourYesKnowApp, style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        AnimatedContent(
                            targetState = item,
                            transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.96f)).togetherWith(fadeOut()) },
                            label = "tour_feature_card"
                        ) { current ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = palette.cardElevatedBg,
                                border = BorderStroke(1.dp, palette.emeraldAccent.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = current.icon,
                                            contentDescription = null,
                                            tint = palette.goldAccent,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Text(
                                            text = current.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = palette.goldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = current.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 22.sp
                                    )
                                }
                            }
                        }

                        GoldPrimaryButton(
                            text = if (tourStep < tourCards.lastIndex) copy.tourNextBtn else copy.tourDoneBtn,
                            onClick = {
                                if (tourStep < tourCards.lastIndex) {
                                    tourStep += 1
                                } else {
                                    onCompleteTour()
                                }
                            },
                            modifier = Modifier.testTag("tour_step_next_btn")
                        )
                    }
                }
            }
        }
    }
}

private data class TourStepInfo(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private fun buildLocalizedTourSteps(lang: AppLanguage): List<TourStepInfo> = when (lang) {
    AppLanguage.ENGLISH -> listOf(
        TourStepInfo("1. Live Streak & Daily Progress", "Track your Days, Hours, Minutes, and Seconds of purity alongside 4 daily check-in windows and your Animated Tasbih.", Icons.Rounded.Favorite),
        TourStepInfo("2. Panic Shield & Home Widget", "Whenever temptations strike, tap the Panic Shield button or home-screen widget to immediately start 3 Masnoon Duas with Qari recitation.", Icons.Rounded.Shield),
        TourStepInfo("3. Quran for Every Situation", "Explore 38 spiritual, emotional, life, and growth situations with authentic Quranic guidance, AI feeling search, and Emergency Mode.", Icons.Rounded.Spa),
        TourStepInfo("4. Complete Quran & Hadith Books", "Read and listen to all 114 Surahs in 5 Qari voices with speed control, plus Sahih Bukhari, Sahih Muslim, and Ibn Majah.", Icons.Rounded.MenuBook),
        TourStepInfo("5. Bedtime Sunnahs & Relapse Recovery", "Before sleeping, listen to Surah Al-Mulk, Ayat-ul-Kursi, and Teen Qul, or restart immediately with Taubah and audio healing.", Icons.Rounded.NightsStay),
        TourStepInfo("6. Cloud Sync & Invite Friends", "Keep your progress backed up to your Google account across devices and invite friends to join this pure path.", Icons.Rounded.CloudDone)
    )
    AppLanguage.URDU -> listOf(
        TourStepInfo("1. لائیو اسٹریکس اور روزانہ پیشرفت", "اپنے پاکیزہ دن، گھنٹے، منٹ اور سیکنڈز دیکھیں، 4 اوقات کے چیک ان مکمل کریں اور تسبیح پڑھیں۔", Icons.Rounded.Favorite),
        TourStepInfo("2. پینک شیلڈ اور ہوم وجیٹ", "جب بھی نفس یا وسوسہ آئے، فوری پینک بٹن دبائیں اور 3 مسنون دعاؤں کی تلاوت شروع کریں۔", Icons.Rounded.Shield),
        TourStepInfo("3. ہر کیفیت کے لیے قرآن", "38 روحانی، جذباتی اور زندگی کے مسائل پر مبنی قرآنی رہنمائی، AI سرچ اور ایمرجنسی موڈ استعمال کریں۔", Icons.Rounded.Spa),
        TourStepInfo("4. مکمل قرآن اور کتبِ حدیث", "5 قاریوں کی آواز میں 114 سورتیں اسپیڈ کنٹرول کے ساتھ سنیں اور بخاری، مسلم و ابن ماجہ پڑھیں۔", Icons.Rounded.MenuBook),
        TourStepInfo("5. رات کی تلاوت اور توبہ", "سونے سے پہلے سورہ ملک، آیت الکرسی اور تین قل سنیں، یا لغزش پر فوراً توبہ کے ساتھ دوبارہ آغاز کریں۔", Icons.Rounded.NightsStay),
        TourStepInfo("6. کلاؤڈ بیک اپ اور دعوت", "گوگل اکاؤنٹ سے اپنا تمام ریکارڈ محفوظ رکھیں اور دوستوں کو بھی اس نیکی کی دعوت دیں۔", Icons.Rounded.CloudDone)
    )
    AppLanguage.ARABIC -> listOf(
        TourStepInfo("1. عداد الثبات والتقدم اليومي", "تابع أيامك وساعاتك ودقائقك في الطهارة مع أربع فترات يومية والمسبحة التفاعلية.", Icons.Rounded.Favorite),
        TourStepInfo("2. درع الطوارئ الفوري", "عند أي وسوسة أو فتنة، اضغط زر الطوارئ أو الويدجت لبدء 3 أدعية مأثورة بالصوت فوراً.", Icons.Rounded.Shield),
        TourStepInfo("3. القرآن لكل موقف", "استكشف 38 حالة روحية وعاطفية وحياتية مع آيات موثوقة وبحث ذكي ووضع الطوارئ.", Icons.Rounded.Spa),
        TourStepInfo("4. القرآن الكامل وكتب الحديث", "اقرأ واستمع لجميع السور الـ114 بأصوات 5 قراء مع التحكم بالسرعة، بالإضافة إلى البخاري ومسلم وابن ماجه.", Icons.Rounded.MenuBook),
        TourStepInfo("5. سنن النوم وبداية التوبة", "قبل النوم استمع لسورة الملك وآية الكرسي والمعوذات، أو جدد التوبة فوراً.", Icons.Rounded.NightsStay),
        TourStepInfo("6. المزامنة السحابية ودعوة الأصدقاء", "احفظ سجلك عبر حساب غوغل عند تغيير الجهاز وشارك الخير مع أصدقائك.", Icons.Rounded.CloudDone)
    )
    AppLanguage.SPANISH -> listOf(
        TourStepInfo("1. Racha en Vivo y Progreso Diario", "Sigue tus días, horas, minutos y segundos de pureza con 4 check-ins diarios y tu Tasbih animado.", Icons.Rounded.Favorite),
        TourStepInfo("2. Escudo de Pánico Instantáneo", "Cuando llegue la tentación, pulsa el Escudo de Pánico para escuchar 3 Duas protectoras de inmediato.", Icons.Rounded.Shield),
        TourStepInfo("3. Corán para Cada Situación", "Explora 38 situaciones espirituales y emocionales con aleyas verificadas, búsqueda inteligente y Modo de Emergencia.", Icons.Rounded.Spa),
        TourStepInfo("4. Corán Completo y Libros de Hadiz", "Lee y escucha las 114 Suras con 5 recitadores y control de velocidad, además de Bukhari, Muslim e Ibn Majah.", Icons.Rounded.MenuBook),
        TourStepInfo("5. Sunnahs Nocturnas y Tawbah", "Antes de dormir escucha Surah Al-Mulk, Ayat-ul-Kursi y las Tres Qul, o reinicia con Tawbah cuando lo necesites.", Icons.Rounded.NightsStay),
        TourStepInfo("6. Nube Google e Invitar Amigos", "Respalda tu historial en la nube para cualquier teléfono nuevo e invita a tus amigos.", Icons.Rounded.CloudDone)
    )
    AppLanguage.HINDI -> listOf(
        TourStepInfo("1. लाइव स्ट्रीक और दैनिक प्रगति", "अपने पाकीज़गी के दिन, घंटे, मिनट और सेकंड ट्रैक करें, 4 दैनिक चेक-इन करें और तस्बीह पढ़ें।", Icons.Rounded.Favorite),
        TourStepInfo("2. पैनिक शील्ड और होम विजेट", "जब भी वसवसा आए, तुरंत पैनिक बटन दबाएँ और 3 मसनून दुआओं की तिलावत सुनें।", Icons.Rounded.Shield),
        TourStepInfo("3. हर स्थिति के लिए क़ुरआन", "38 रूहानी, भावनात्मक और जीवन की स्थितियों के लिए प्रामाणिक आयतें, AI खोज और इमरजेंसी मोड देखें।", Icons.Rounded.Spa),
        TourStepInfo("4. पूरा क़ुरआन और हदीस किताबें", "5 क़ारी आवाज़ों में स्पीड कंट्रोल के साथ 114 सूरह सुनें और बुखारी, मुस्लिम व इब्न माजा पढ़ें।", Icons.Rounded.MenuBook),
        TourStepInfo("5. रात की सुन्नतें और तौबा", "सोने से पहले सूरह मुल्क, आयतुल कुर्सी और तीन क़ुल सुनें, या फिसलने पर तौबा के साथ नई शुरुआत करें।", Icons.Rounded.NightsStay),
        TourStepInfo("6. क्लाउड सिंक और दोस्तों को आमंत्रण", "गूगल अकाउंट से अपना रिकॉर्ड सुरक्षित रखें और दोस्तों को भी आमंत्रित करें।", Icons.Rounded.CloudDone)
    )
    AppLanguage.ROMAN_URDU -> listOf(
        TourStepInfo("1. Live Streak aur Daily Report", "Apne paak din, ghante, minute aur second dekhein, din mein 4 bar check-in karein aur Tasbih parhein.", Icons.Rounded.Favorite),
        TourStepInfo("2. Panic Shield & Home Screen Button", "Jab bhi nafs ya waswasa sataye, Panic Button dabate hi foran 3 Masnoon Duas Qari ki awaaz mein shuru hongi.", Icons.Rounded.Shield),
        TourStepInfo("3. Quran for Every Situation", "38 haalaton (urges, udasi, rizq, taqwa) par verified Qurani hidayat, AI feeling search aur Emergency Shield.", Icons.Rounded.Spa),
        TourStepInfo("4. Mukammal Quran & Hadith Books", "5 Qari voices aur speed control ke sath 114 Surahs sunain, aur Bukhari, Muslim, Ibn Majah parhein.", Icons.Rounded.MenuBook),
        TourStepInfo("5. Raat ki Sunnahs & Taubah Restart", "Sone se pehle Surah Al-Mulk, Ayat-ul-Kursi, Teen Qul sunain, ya slip hone par foran Taubah ke sath restart karein.", Icons.Rounded.NightsStay),
        TourStepInfo("6. Cloud Sync & Invite a Friend", "Google account jor kar naye phone mein bhi sara record bachayein aur doston ko app share karein.", Icons.Rounded.CloudDone)
    )
}

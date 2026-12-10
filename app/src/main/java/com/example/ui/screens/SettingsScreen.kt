package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TableView
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppShareConfig
import com.example.data.Profile
import com.example.data.QariVoice
import com.example.data.calculateAgeFromDob
import com.example.data.localizedCopy
import com.example.data.todayStr
import com.example.notifications.NightReminderReceiver
import com.example.notifications.PanicWidgetProvider
import com.example.notifications.ReminderKind
import com.example.security.BiometricHelper
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.JannatSectionCard
import com.example.ui.components.OrnamentalDiamondDivider
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    profile: Profile,
    onboarding: Boolean,
    signedInEmail: String? = null,
    isAuthLoading: Boolean = false,
    onConnectGoogle: () -> Unit = {},
    onSyncNow: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onSave: (Profile) -> Unit,
    onResetHistory: () -> Unit,
    onExportCsv: (Uri) -> Unit,
    onExportJson: (Uri) -> Unit,
    onImportJson: (Uri) -> Unit,
    onGetBackupJson: suspend () -> String = { "" },
    onImportBackupText: (String) -> Unit = {},
    onEnablePinLock: (String, Boolean) -> Unit = { _, _ -> },
    onDisableAppLock: () -> Unit = {},
    onToggleReducedMotion: (Boolean) -> Unit = {},
    onOpenPrivateJournal: () -> Unit = {},
    onDeleteAllRecoveryData: () -> Unit = {},
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val copy = localizedCopy(profile.appLanguage)

    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var email by remember(profile.email) { mutableStateOf(profile.email) }
    var dateOfBirth by remember(profile.dateOfBirth) { mutableStateOf(profile.dateOfBirth) }
    var expectedLife by remember(profile.expectedLife) { mutableIntStateOf(profile.expectedLife) }
    var religion by remember(profile.religion) { mutableStateOf(profile.religion) }
    var challengeStart by remember(profile.challengeStart) { mutableStateOf(profile.challengeStart) }
    var sleepTime by remember(profile.sleepTime) { mutableStateOf(profile.sleepTime) }
    var remindersEnabled by remember(profile.remindersEnabled) { mutableStateOf(profile.remindersEnabled) }
    var languageCode by remember(profile.language) { mutableStateOf(profile.language) }
    var themeMode by remember(profile.themeMode) { mutableStateOf(profile.themeMode) }
    var selectedQari by remember(profile.selectedQari) { mutableStateOf(profile.selectedQari) }
    var azkar by remember(profile.azkar) { mutableStateOf(profile.azkar) }
    var triggers by remember(profile.customTriggers) { mutableStateOf(profile.customTriggers) }
    var motivations by remember(profile.motivations) { mutableStateOf(profile.motivations) }

    var newZikr by remember { mutableStateOf("") }
    var newTrigger by remember { mutableStateOf("") }
    var newMotivation by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }

    var showDobPicker by remember { mutableStateOf(false) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showPasteRestoreDialog by remember { mutableStateOf(false) }
    var pasteRestoreText by remember { mutableStateOf("") }
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var pinInputText by remember { mutableStateOf("") }
    var biometricChecked by remember(profile.biometricUnlockEnabled) { mutableStateOf(profile.biometricUnlockEnabled) }
    var showDeleteAllConfirm by remember { mutableStateOf(false) }
    var testAyahIdx by remember { mutableIntStateOf(0) }
    var pendingTestKind by remember { mutableStateOf<ReminderKind?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            remindersEnabled = true
            val kind = pendingTestKind
            pendingTestKind = null
            if (kind != null) {
                NightReminderReceiver.showReminderNotification(
                    context = context,
                    userName = name.ifBlank { "Osama" },
                    kind = kind,
                    ayahIndex = testAyahIdx
                )
                testAyahIdx += 1
                onShowMessage("Notification permission mil gayi aur test alert bhej diya gaya!")
            } else {
                onShowMessage("Raat aur din ki yaad-dihani ki ijazat mil gayi.")
            }
        } else {
            pendingTestKind = null
            remindersEnabled = false
            onShowMessage("Notifications ki ijazat nahi mili — Phone Settings mein ijazat dein.")
        }
    }

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) onExportCsv(uri) }

    val createJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) onExportJson(uri) }

    val openJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportJson(uri) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.goldAccent,
        unfocusedBorderColor = palette.cardBorder,
        focusedLabelColor = palette.goldAccent,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = palette.goldAccent
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!onboarding) {
            // Centered Glowing Emblem Logo Badge Header matching Mockup #7
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.cardElevatedBg,
                    border = BorderStroke(2.dp, palette.goldAccent),
                    modifier = Modifier.size(92.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_jannat_emblem),
                            contentDescription = "Jannat Ki Taraf Emblem",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                }
                Text(
                    text = copy.appTitle,
                    fontFamily = PlayfairDisplayFontFamily,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.goldAccent,
                    textAlign = TextAlign.Center
                )
                OrnamentalDiamondDivider()
                Text(
                    text = "Striving towards Jannah, one step at a time · Relapses: ${profile.relapseCount}x",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = copy.onboardingTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.goldAccent
                )
                Text(
                    text = "Apni maloomat darj karein taake rozana hisaab, Excel export aur raat ka alarm set ho sake. Email bilkul optional hai.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Theme (Dark / Bright Mode) & Language Card
        JannatSectionCard {
            Text(
                text = "Theme Mode (Dark / Bright)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = themeMode != "bright",
                    onClick = { themeMode = "dark" },
                    leadingIcon = { Icon(Icons.Rounded.DarkMode, null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Dark Mode") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.goldContainer,
                        selectedLabelColor = palette.goldAccent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_theme_dark")
                )
                FilterChip(
                    selected = themeMode == "bright",
                    onClick = { themeMode = "bright" },
                    leadingIcon = { Icon(Icons.Rounded.LightMode, null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Bright Mode") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.tealContainer,
                        selectedLabelColor = palette.emeraldAccent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_theme_bright")
                )
            }

            Text(
                text = "Language / Zuban / زبان",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = languageCode == lang.code,
                        onClick = { languageCode = lang.code },
                        label = { Text(lang.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.goldContainer,
                            selectedLabelColor = palette.goldAccent
                        )
                    )
                }
            }
        }

        // Default Qari Voice Selection
        JannatSectionCard {
            Text(
                text = "Qari Voice (Tilawat ki Awaaz)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Mukhtalif Qari hazraat ki awaaz mein rozana aur random Ayat sunne ke liye chunein:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QariVoice.entries.forEach { qari ->
                    FilterChip(
                        selected = selectedQari == qari.editionId,
                        onClick = { selectedQari = qari.editionId },
                        label = { Text(qari.displayName, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.goldContainer,
                            selectedLabelColor = palette.goldAccent
                        )
                    )
                }
            }
        }

        // Personal Profile & Optional Email Fields Card
        JannatSectionCard {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                label = { Text("Name / Apna Naam") },
                placeholder = { Text("Masalan: Muhammad Osama Ali") },
                isError = nameError != null,
                supportingText = nameError?.let { err -> { Text(err) } },
                colors = fieldColors,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_name_input")
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email (Optional — Phone change backup ke liye)") },
                placeholder = { Text("Chaho to khali chhor dein ya email likhein") },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = palette.goldAccent) },
                colors = fieldColors,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_email_input")
            )

            val birthYearParsed = dateOfBirth.take(4).toIntOrNull() ?: profile.birthYear
            val computedAge = calculateAgeFromDob(dateOfBirth, birthYearParsed)

            // Date of Birth Picker Row
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.cardElevatedBg,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showDobPicker = true }
                    .testTag("settings_dob_picker")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Date of Birth (Umar: $computedAge saal)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = dateOfBirth,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.goldAccent
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.Cake,
                        contentDescription = "Choose date of birth",
                        tint = palette.goldAccent
                    )
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Estimated Life (Mutawaqqa umar)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$expectedLife saal",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.goldAccent
                    )
                }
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
                    modifier = Modifier.testTag("settings_expected_life_note")
                )
            }

            OutlinedTextField(
                value = religion,
                onValueChange = { religion = it },
                label = { Text("Religion (Mazhab)") },
                colors = fieldColors,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Challenge Start Date Picker Row
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.cardElevatedBg,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showStartPicker = true }
                    .testTag("settings_challenge_date_picker")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Challenge Start Date",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = challengeStart,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.goldAccent
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = "Choose challenge start date",
                        tint = palette.goldAccent
                    )
                }
            }
        }

        // Sleep Time & Multi-Reminder Alerts Card
        JannatSectionCard {
            Text(
                text = "Daily Reminders & Night Alarm",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.cardElevatedBg,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showTimePicker = true }
                    .testTag("settings_sleep_time_picker")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Sone ka waqt (Sleep Time)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = sleepTime,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.goldAccent
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = "Choose sleep time",
                        tint = palette.goldAccent
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "12 Rozana Quranic Ayat Alerts",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Subah 7:00 se Raat 9:30 tak 12 Quranic Ayat alerts + Sone par Tilawat alarm",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = remindersEnabled,
                    onCheckedChange = { wantEnable ->
                        if (!wantEnable) {
                            remindersEnabled = false
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                remindersEnabled = true
                            } else {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            remindersEnabled = true
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = palette.goldAccent,
                        checkedTrackColor = palette.goldContainer
                    ),
                    modifier = Modifier.testTag("settings_reminders_switch")
                )
            }

            if (!onboarding && remindersEnabled) {
                fun triggerTestAlert(kind: ReminderKind, label: String) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !NightReminderReceiver.hasNotificationPermission(context)
                    ) {
                        pendingTestKind = kind
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        return
                    }
                    val sent = NightReminderReceiver.showReminderNotification(
                        context = context,
                        userName = name.ifBlank { "Osama" },
                        kind = kind,
                        ayahIndex = testAyahIdx
                    )
                    testAyahIdx += 1
                    onShowMessage(
                        if (sent) label else "Notification permission required in system settings."
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            triggerTestAlert(
                                ReminderKind.QURAN_AYAH,
                                "Quranic Ayat notification abhi bhej di gayi!"
                            )
                        },
                        border = BorderStroke(1.dp, palette.cardBorder)
                    ) {
                        Icon(Icons.Outlined.NotificationsActive, null, tint = palette.goldAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Test Quran Ayat Alert", style = MaterialTheme.typography.labelSmall, color = palette.goldAccent)
                    }
                    OutlinedButton(
                        onClick = {
                            triggerTestAlert(
                                ReminderKind.NIGHT_SLEEP,
                                "Night Tilawat alarm test bhej di gayi."
                            )
                        },
                        border = BorderStroke(1.dp, palette.cardBorder)
                    ) {
                        Text("Test Night Alarm", style = MaterialTheme.typography.labelSmall, color = palette.goldAccent)
                    }
                    OutlinedButton(
                        onClick = {
                            val requested = PanicWidgetProvider.pinToHomeScreen(context)
                            onShowMessage(
                                if (requested) "Phone Home Screen par Panic Shield Widget add karein!"
                                else "Home Screen par long-press -> Widgets -> PANIC SHIELD add karein."
                            )
                        },
                        border = BorderStroke(1.dp, palette.crimsonAccent),
                        modifier = Modifier.testTag("settings_pin_panic_widget")
                    ) {
                        Text("Pin Panic Widget", style = MaterialTheme.typography.labelSmall, color = palette.crimsonAccent)
                    }
                    OutlinedButton(
                        onClick = {
                            val ok = NightReminderReceiver.showPersistentPanicShieldNotification(
                                context = context,
                                userName = name.ifBlank { "Osama" }
                            )
                            onShowMessage(
                                if (ok) "Always-On Panic Shield notification active hai!"
                                else "Notification permission required."
                            )
                        },
                        border = BorderStroke(1.dp, palette.cobaltAccent),
                        modifier = Modifier.testTag("settings_always_on_panic_notif")
                    ) {
                        Text("Always-On Panic Bar", style = MaterialTheme.typography.labelSmall, color = palette.cobaltAccent)
                    }
                }
            }
        }

        // Editable Azkaar, Triggers, Motivations
        EditableTagCard(
            title = "Apne Rozana Azkaar",
            items = azkar,
            inputLabel = "Naya zikr shamil karein",
            inputValue = newZikr,
            onInputChange = { newZikr = it },
            onAdd = {
                val trimmed = newZikr.trim()
                if (trimmed.isNotEmpty() && trimmed !in azkar) {
                    azkar = azkar + trimmed
                    newZikr = ""
                }
            },
            onRemove = { azkar = azkar - it }
        )

        EditableTagCard(
            title = "Apne Triggers (Kamzoriyan)",
            items = triggers,
            inputLabel = "Naya trigger shamil karein",
            inputValue = newTrigger,
            onInputChange = { newTrigger = it },
            onAdd = {
                val trimmed = newTrigger.trim()
                if (trimmed.isNotEmpty() && trimmed !in triggers) {
                    triggers = triggers + trimmed
                    newTrigger = ""
                }
            },
            onRemove = { triggers = triggers - it }
        )

        EditableTagCard(
            title = "Apni Motivations (Wajuhaat)",
            items = motivations,
            inputLabel = "Nayi motivation likhein",
            inputValue = newMotivation,
            onInputChange = { newMotivation = it },
            onAdd = {
                val trimmed = newMotivation.trim()
                if (trimmed.isNotEmpty() && trimmed !in motivations) {
                    motivations = motivations + trimmed
                    newMotivation = ""
                }
            },
            onRemove = { motivations = motivations - it }
        )

        GoldPrimaryButton(
            text = if (onboarding) "Safar Shuru Karein" else "Settings Mehfooz Karein",
            onClick = {
                val trimmedName = name.trim()
                if (trimmedName.isEmpty()) {
                    nameError = "Meharbani karke apna naam darj karein"
                    return@GoldPrimaryButton
                }
                val birthYearFromDob = dateOfBirth.take(4).toIntOrNull() ?: profile.birthYear
                val ageNow = calculateAgeFromDob(dateOfBirth, birthYearFromDob)
                onSave(
                    profile.copy(
                        name = trimmedName,
                        email = email.trim(),
                        dateOfBirth = dateOfBirth,
                        birthYear = birthYearFromDob,
                        expectedLife = expectedLife.coerceAtLeast(ageNow + 1),
                        religion = religion.trim().ifBlank { "Islam" },
                        challengeStart = challengeStart,
                        sleepTime = sleepTime,
                        remindersEnabled = remindersEnabled,
                        setupComplete = true,
                        language = languageCode,
                        themeMode = themeMode,
                        selectedQari = selectedQari,
                        azkar = azkar,
                        motivations = motivations,
                        customTriggers = triggers
                    )
                )
            },
            modifier = Modifier.testTag("save_settings_button")
        )

        // Cloud Sync with Google Account (Cross-Device Record Persistence)
        JannatSectionCard(
            elevated = true,
            accentBorderColor = palette.emeraldAccent.copy(alpha = 0.6f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = palette.emeraldAccent)
                Text(
                    text = copy.cloudSyncTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.goldAccent
                )
            }
            Text(
                text = copy.cloudSyncSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!signedInEmail.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.tealContainer,
                    border = BorderStroke(1.dp, palette.emeraldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = palette.emeraldAccent, modifier = Modifier.size(18.dp))
                        Text(
                            text = copy.syncedAsLabel(signedInEmail),
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.emeraldAccent
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSyncNow,
                        border = BorderStroke(1.dp, palette.goldAccent),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_sync_now_btn")
                    ) {
                        Icon(Icons.Rounded.Sync, null, tint = palette.goldAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(copy.syncNowBtn, style = MaterialTheme.typography.labelSmall, color = palette.goldAccent)
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, palette.crimsonAccent.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_signout_btn")
                    ) {
                        Text(copy.signOutBtn, style = MaterialTheme.typography.labelSmall, color = palette.crimsonAccent)
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onConnectGoogle,
                    enabled = !isAuthLoading,
                    border = BorderStroke(1.2.dp, palette.goldAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_google_signin_btn")
                ) {
                    if (isAuthLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = palette.goldAccent, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.CloudDone, null, tint = palette.goldAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(copy.signInWithGoogleBtn, color = palette.goldAccent, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = copy.offlineLocalNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Invite a Friend Share Card
        JannatSectionCard(accentBorderColor = palette.goldAccent.copy(alpha = 0.55f)) {
            Text(
                text = copy.inviteFriendLabel,
                style = MaterialTheme.typography.titleMedium,
                color = palette.goldAccent
            )
            Text(
                text = copy.inviteFriendSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = {
                    val ok = AppShareConfig.shareInvite(context, profile.appLanguage)
                    if (!ok) onShowMessage(AppShareConfig.SHARED_APP_URL)
                },
                border = BorderStroke(1.dp, palette.emeraldAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_invite_friend_btn")
            ) {
                Icon(Icons.Rounded.Share, null, tint = palette.emeraldAccent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(copy.inviteFriendLabel, color = palette.emeraldAccent, fontWeight = FontWeight.Bold)
            }
        }

        // Optional Email Portability, Restore Code & Excel CSV Export
        JannatSectionCard(accentBorderColor = palette.tealAccent.copy(alpha = 0.55f)) {
            Text(
                text = "Optional Email Sync & Phone-Change Backup",
                style = MaterialTheme.typography.titleMedium,
                color = palette.goldAccent
            )
            Text(
                text = "Naya phone lene par apni tamam progress dobara hasil karne ke liye backup apni email par bhejein, ya paste karke foran restore karein.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val json = onGetBackupJson()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                if (email.isNotBlank()) {
                                    putExtra(Intent.EXTRA_EMAIL, arrayOf(email.trim()))
                                }
                                putExtra(
                                    Intent.EXTRA_SUBJECT,
                                    "Jannat Ki Taraf Progress Backup (${name.ifBlank { "User" }})"
                                )
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, "Send Progress to Email / Cloud"))
                            }.onFailure {
                                onShowMessage("Email/Share app nahi mila — Save Backup file use karein.")
                            }
                        }
                    },
                    border = BorderStroke(1.dp, palette.goldAccent),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Email, null, tint = palette.goldAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Email Progress", style = MaterialTheme.typography.labelSmall, color = palette.goldAccent)
                }

                OutlinedButton(
                    onClick = { showPasteRestoreDialog = true },
                    border = BorderStroke(1.dp, palette.tealAccent),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("paste_restore_code_btn")
                ) {
                    Icon(Icons.Outlined.ContentPaste, null, tint = palette.emeraldAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Paste / Login", style = MaterialTheme.typography.labelSmall, color = palette.emeraldAccent)
                }
            }

            if (!onboarding) {
                OutlinedButton(
                    onClick = { createCsvLauncher.launch("jannat_ki_taraf_${todayStr()}.csv") },
                    border = BorderStroke(1.dp, palette.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.TableView, null, tint = palette.goldAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export Excel (.csv) File", color = palette.goldAccent)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { createJsonLauncher.launch("jannat_backup_${todayStr()}.json") },
                        border = BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.CloudUpload, null, tint = palette.goldAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save File", style = MaterialTheme.typography.labelSmall, color = palette.goldAccent)
                    }
                    OutlinedButton(
                        onClick = { openJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                        border = BorderStroke(1.dp, palette.cardBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.CloudDownload, null, tint = palette.goldAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import File", style = MaterialTheme.typography.labelSmall, color = palette.goldAccent)
                    }
                }
            }
        }

        if (!onboarding) {
            // Privacy, Security & Accessibility Section
            JannatSectionCard(
                elevated = true,
                accentBorderColor = palette.goldAccent.copy(alpha = 0.6f),
                modifier = Modifier.testTag("settings_privacy_security_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.goldAccent)
                    Text(
                        text = "Privacy, Security & Accessibility",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.goldAccent,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Reduced Motion toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reduced Motion",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Minimize transitions and subtle glow animations",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.reducedMotion,
                        onCheckedChange = onToggleReducedMotion,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.goldAccent,
                            checkedTrackColor = palette.goldContainer
                        ),
                        modifier = Modifier.testTag("settings_reduced_motion_switch")
                    )
                }

                // App Lock (PIN & Biometrics)
                OutlinedButton(
                    onClick = {
                        if (profile.appLockEnabled) {
                            onDisableAppLock()
                        } else {
                            pinInputText = ""
                            showPinSetupDialog = true
                        }
                    },
                    border = BorderStroke(
                        1.dp,
                        if (profile.appLockEnabled) palette.emeraldAccent else palette.goldAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_app_lock_btn")
                ) {
                    Icon(Icons.Rounded.Lock, null, tint = palette.goldAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (profile.appLockEnabled) "App Lock Active (Tap to Disable)" else "Enable 4-Digit PIN & Biometric Lock",
                        color = if (profile.appLockEnabled) palette.emeraldAccent else palette.goldAccent,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onOpenPrivateJournal,
                    border = BorderStroke(1.dp, palette.tealAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_open_private_journal_btn")
                ) {
                    Text("Open Private Recovery Journal", color = palette.tealAccent, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { showDeleteAllConfirm = true },
                    border = BorderStroke(1.dp, palette.crimsonAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_delete_all_data_btn")
                ) {
                    Icon(Icons.Rounded.DeleteForever, null, tint = palette.crimsonAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Delete All Personal Recovery Data", color = palette.crimsonAccent, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = { showResetConfirm = true },
                border = BorderStroke(1.dp, palette.crimsonAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteSweep,
                    contentDescription = null,
                    tint = palette.crimsonAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Rozana Record Saaf Karein", color = palette.crimsonAccent)
            }
            Spacer(modifier = Modifier.height(78.dp))
        }
    }

    if (showPasteRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showPasteRestoreDialog = false },
            containerColor = palette.cardElevatedBg,
            title = { Text("Email Backup Restore Karein", color = palette.goldAccent) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Apne purane phone ya email se copy kiya hua JSON backup text yahan paste karein:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = pasteRestoreText,
                        onValueChange = { pasteRestoreText = it },
                        label = { Text("Backup JSON Code") },
                        colors = fieldColors,
                        minLines = 4,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (pasteRestoreText.isNotBlank()) {
                            onImportBackupText(pasteRestoreText.trim())
                            pasteRestoreText = ""
                        }
                        showPasteRestoreDialog = false
                    }
                ) { Text("Restore Karein", color = palette.goldAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showPasteRestoreDialog = false }) { Text("Band karein") }
            }
        )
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
                ) { Text("Chunein", color = palette.goldAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showDobPicker = false }) { Text("Band karein") }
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
                ) { Text("Chunein", color = palette.goldAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) { Text("Band karein") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        val parts = sleepTime.split(":")
        val initialHour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 22
        val initialMinute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 30
        val timeState = rememberTimePickerState(
            initialHour = initialHour,
            initialMinute = initialMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = palette.cardElevatedBg,
            title = { Text("Sone ka waqt chunein", color = palette.goldAccent) },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        sleepTime = String.format(
                            Locale.US,
                            "%02d:%02d",
                            timeState.hour,
                            timeState.minute
                        )
                        showTimePicker = false
                    }
                ) { Text("Set karein", color = palette.goldAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = palette.cardElevatedBg,
            title = { Text("Record saaf karein?", fontWeight = FontWeight.Bold) },
            text = { Text("Kya aap waqai apna tamam rozana history record delete karna chahte hain?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetHistory()
                    }
                ) { Text("Haan, Saaf Karein", color = palette.crimsonAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Nahi") }
            }
        )
    }

    if (showPinSetupDialog) {
        val biometricReady = remember { BiometricHelper.isBiometricAvailable(context) }
        Dialog(
            onDismissRequest = { showPinSetupDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.cardElevatedBg,
                    border = BorderStroke(1.5.dp, palette.goldAccent),
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Set 4-Digit App Lock PIN",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.goldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Protect your private habits, journal, and future letters on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = pinInputText,
                            onValueChange = { next ->
                                if (next.length <= 4 && next.all { it.isDigit() }) {
                                    pinInputText = next
                                }
                            },
                            label = { Text("4-Digit PIN") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_pin_input")
                        )
                        if (biometricReady) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Fingerprint, null, tint = palette.emeraldAccent, modifier = Modifier.size(18.dp))
                                    Text("Also allow Biometric Unlock", style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(
                                    checked = biometricChecked,
                                    onCheckedChange = { biometricChecked = it }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showPinSetupDialog = false }) { Text("Cancel") }
                            TextButton(
                                onClick = {
                                    if (pinInputText.length == 4) {
                                        onEnablePinLock(pinInputText, biometricReady && biometricChecked)
                                        showPinSetupDialog = false
                                    } else {
                                        onShowMessage("Enter all 4 digits.")
                                    }
                                },
                                modifier = Modifier.testTag("settings_pin_confirm_btn")
                            ) {
                                Text("Save PIN", color = palette.goldAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteAllConfirm) {
        Dialog(
            onDismissRequest = { showDeleteAllConfirm = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.cardElevatedBg,
                    border = BorderStroke(1.5.dp, palette.crimsonAccent),
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Delete All Personal Recovery Data?",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.crimsonAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "This permanently deletes all addiction trackers, daily progress logs, private journal entries, future letters, saved verses, and resets your profile to fresh start.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showDeleteAllConfirm = false }) { Text("Cancel") }
                            TextButton(
                                onClick = {
                                    showDeleteAllConfirm = false
                                    onDeleteAllRecoveryData()
                                },
                                modifier = Modifier.testTag("settings_delete_all_confirm_btn")
                            ) {
                                Text("Delete Everything", color = palette.crimsonAccent, fontWeight = FontWeight.Bold)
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
private fun EditableTagCard(
    title: String,
    items: List<String>,
    inputLabel: String,
    inputValue: String,
    onInputChange: (String) -> Unit,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit
) {
    val palette = LocalJannatPalette.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.goldAccent,
        unfocusedBorderColor = palette.cardBorder,
        focusedLabelColor = palette.goldAccent,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = palette.goldAccent
    )
    JannatSectionCard {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.forEach { item ->
                InputChip(
                    selected = true,
                    onClick = {},
                    label = { Text(item, style = MaterialTheme.typography.labelSmall) },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "$item hatayein",
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { onRemove(item) }
                        )
                    },
                    colors = InputChipDefaults.inputChipColors(
                        selectedContainerColor = palette.cardElevatedBg,
                        selectedLabelColor = MaterialTheme.colorScheme.onSurface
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
                value = inputValue,
                onValueChange = onInputChange,
                label = { Text(inputLabel) },
                colors = fieldColors,
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onAdd) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Add",
                    tint = palette.goldAccent
                )
            }
        }
    }
}

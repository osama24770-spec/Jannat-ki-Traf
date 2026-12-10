package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DailyEntry
import com.example.data.Profile
import com.example.data.SpiritualGuidance
import com.example.data.localizedCopy
import com.example.ui.components.AiCoachCard
import com.example.ui.components.CircularGlowBadgeIcon
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.JannatSectionCard
import com.example.ui.components.OrnamentalDiamondDivider
import com.example.ui.components.SmileyResolveMeter
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalJannatPalette
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyJourneySection(
    profile: Profile,
    entry: DailyEntry?,
    today: String,
    aiGuidance: SpiritualGuidance?,
    isAiLoading: Boolean,
    aiGuidanceError: String? = null,
    onAskAiGuidance: (trigger: String, jannatWish: Int) -> Unit,
    onSave: (DailyEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalJannatPalette.current
    val copy = localizedCopy(profile.appLanguage)

    var goodDeed by remember(today, entry?.goodDeed) { mutableStateOf(entry?.goodDeed ?: "") }
    var jannatWish by remember(today, entry?.jannatWish) { mutableIntStateOf(entry?.jannatWish ?: 80) }
    var avoidDozakh by remember(today, entry?.avoidDozakh) { mutableIntStateOf(entry?.avoidDozakh ?: 85) }
    var dozakhChoice by remember(today, entry?.dozakh) { mutableStateOf(entry?.dozakh ?: copy.dozakhDefNo) }
    var satisfied by remember(today, entry?.satisfied) { mutableStateOf(entry?.satisfied ?: "") }
    var trigger by remember(today, entry?.trigger) { mutableStateOf(entry?.trigger ?: "") }
    var motivation by remember(today, entry?.motivation) { mutableStateOf(entry?.motivation ?: "") }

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
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Aaj (Today) · $today",
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = palette.goldAccent
            )
            Text(
                text = copy.appSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Mockup #5 Card 1: Prophet Ibrahim's Prayer Hero Card with Mosque Backdrop
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = palette.cardElevatedBg),
            border = BorderStroke(1.2.dp, palette.goldAccent.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_crescent),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = if (palette.isDark) 0.36f else 0.12f,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    palette.bgTop.copy(alpha = if (palette.isDark) 0.90f else 0.94f),
                                    palette.bgMid.copy(alpha = if (palette.isDark) 0.72f else 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✦ PROPHET IBRAHIM'S PRAYER",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.goldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.goldContainer,
                            border = BorderStroke(1.dp, palette.goldAccent.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "Quran 2:126",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.goldAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = "رَبِّ اجْعَلْ هَٰذَا بَلَدًا آمِنًا وَارْزُقْ أَهْلَهُ مِنَ الثَّمَرَاتِ",
                            fontFamily = AmiriFontFamily,
                            fontSize = 23.sp,
                            lineHeight = 38.sp,
                            color = palette.arabicInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OrnamentalDiamondDivider()
                    Text(
                        text = "Rabbij-‘al haadhal-balada aaminan warzuq ahlahu minath-thamarat.",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = palette.goldAccent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Ae mere Rabb! Is shehar ko aman wala bana de aur iske rehne walon ko pakeeza rizq aur neik hidayat ata farma.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Mockup #5 Card 2: Hadith Quote Card (Aid in Worship)
        JannatSectionCard(
            elevated = true,
            accentBorderColor = palette.goldAccent.copy(alpha = 0.5f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularGlowBadgeIcon(
                    icon = Icons.Rounded.AutoStories,
                    accentColor = palette.goldAccent,
                    badgeSize = 42.dp,
                    iconSize = 20.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "HADITH",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.goldAccent,
                        letterSpacing = 1.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Aid in Worship & Steadfastness",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Neki aur parhezgari mein ek doosre ki madad karo — jo apne bhai ki hajat puri karta hai, Allah uski madad farmata hai. (Sahih Bukhari 2447)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Mockup #5 Card 3: Luminous Emerald Action Step Card ("AAJ KA AMALI QADAM")
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = palette.tealContainer),
            border = BorderStroke(1.2.dp, palette.emeraldAccent.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                palette.emeraldAccent.copy(alpha = if (palette.isDark) 0.18f else 0.10f),
                                palette.cardBg
                            )
                        )
                    )
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularGlowBadgeIcon(
                    icon = Icons.Rounded.DirectionsWalk,
                    accentColor = palette.emeraldAccent,
                    badgeSize = 44.dp,
                    iconSize = 22.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "AAJ KA AMALI QADAM",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.emeraldAccent,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Start your day with shukr and sincere du'a.",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Neeche aaj ki neki aur irade mehfooz karein taake din 100% pure guzre.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 1. Good Deed + Animated Smiley Intentions Card
        JannatSectionCard(accentBorderColor = palette.tealAccent.copy(alpha = 0.55f)) {
            OutlinedTextField(
                value = goodDeed,
                onValueChange = { goodDeed = it },
                label = { Text(copy.goodDeedLabel) },
                placeholder = { Text("Masalan: Namaz waqt par parhi, kisi ki madad ki...") },
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("good_deed_input"),
                minLines = 2
            )

            // Jannat Wish Slider + Animated Smiley Face
            Column {
                SmileyResolveMeter(
                    label = copy.jannatSliderLabel,
                    percent = jannatWish,
                    accentColor = palette.goldAccent
                )
                Slider(
                    value = jannatWish.toFloat(),
                    onValueChange = { jannatWish = it.roundToInt() },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.goldAccent,
                        activeTrackColor = palette.goldAccent,
                        inactiveTrackColor = palette.cardBorder
                    ),
                    modifier = Modifier.testTag("jannat_wish_slider")
                )
            }

            // Avoid Dozakh Slider + Animated Smiley Face
            Column {
                SmileyResolveMeter(
                    label = copy.dozakhSliderLabel,
                    percent = avoidDozakh,
                    accentColor = palette.emeraldAccent
                )
                Slider(
                    value = avoidDozakh.toFloat(),
                    onValueChange = { avoidDozakh = it.roundToInt() },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.emeraldAccent,
                        activeTrackColor = palette.emeraldAccent,
                        inactiveTrackColor = palette.cardBorder
                    ),
                    modifier = Modifier.testTag("avoid_dozakh_slider")
                )
            }

            // Dozakh Question: "No" or "Definitely No"
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = copy.dozakhQuestion,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(copy.dozakhNo, copy.dozakhDefNo).forEach { choice ->
                        FilterChip(
                            selected = dozakhChoice == choice,
                            onClick = { dozakhChoice = choice },
                            label = { Text(choice) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.goldContainer,
                                selectedLabelColor = palette.goldAccent
                            )
                        )
                    }
                }
            }

            // Celebratory Jannat-ul-Firdaus Message
            AnimatedVisibility(visible = jannatWish >= 70 && avoidDozakh >= 70) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.goldContainer,
                    border = BorderStroke(1.dp, palette.goldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = palette.goldAccent
                        )
                        Text(
                            text = copy.firdausBanner(profile.name.ifBlank { "Dost" }),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.goldAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // 2. Satisfaction, Triggers & Personal Motivation
        JannatSectionCard(accentBorderColor = palette.emeraldAccent.copy(alpha = 0.55f)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = copy.satisfiedLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "Haan, Alhamdulillah",
                        "Koshish jari hai",
                        "Kal behtar karoon ga InshaAllah"
                    ).forEach { chip ->
                        FilterChip(
                            selected = satisfied == chip,
                            onClick = { satisfied = chip },
                            label = { Text(chip, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.goldContainer,
                                selectedLabelColor = palette.goldAccent
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = satisfied,
                    onValueChange = { satisfied = it },
                    label = { Text(copy.satisfiedLabel) },
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("satisfied_input")
                )
            }

            // Triggers (from customizable list!)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = copy.triggerLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    profile.customTriggers.forEach { chip ->
                        FilterChip(
                            selected = trigger == chip,
                            onClick = { trigger = chip },
                            label = { Text(chip, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.crimsonContainer,
                                selectedLabelColor = palette.crimsonAccent
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = trigger,
                    onValueChange = { trigger = it },
                    label = { Text(copy.triggerLabel) },
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("trigger_input")
                )
            }

            // Personal Motivation
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = copy.motivationLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (profile.motivations.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        profile.motivations.forEach { m ->
                            FilterChip(
                                selected = motivation == m,
                                onClick = { motivation = m },
                                leadingIcon = if (motivation == m) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = palette.goldAccent
                                        )
                                    }
                                } else null,
                                label = { Text(m, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.goldContainer,
                                    selectedLabelColor = palette.goldAccent
                                )
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = motivation,
                    onValueChange = { motivation = it },
                    label = { Text(copy.motivationLabel) },
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("motivation_input")
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            GoldPrimaryButton(
                text = copy.saveProgressLabel,
                onClick = {
                    val current = entry ?: DailyEntry(date = today)
                    onSave(
                        current.copy(
                            date = today,
                            goodDeed = goodDeed.trim(),
                            jannatWish = jannatWish,
                            avoidDozakh = avoidDozakh,
                            dozakh = dozakhChoice,
                            satisfied = satisfied.trim(),
                            trigger = trigger.trim(),
                            motivation = motivation.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("save_daily_journey_button")
            )
        }

        // 3. AI Spiritual Guard & Guidance Card
        AiCoachCard(
            title = copy.aiCoachTitle,
            buttonLabel = copy.aiCoachAskBtn,
            guidance = aiGuidance,
            isLoading = isAiLoading,
            errorMessage = aiGuidanceError,
            onAskGuidance = { onAskAiGuidance(trigger, jannatWish) }
        )

        Spacer(modifier = Modifier.height(78.dp))
    }
}

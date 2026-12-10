package com.example

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.audio.QuranAudioPlayer
import com.example.data.AppLanguage
import com.example.data.AppShareConfig
import com.example.data.BedtimeMasnoonDuas
import com.example.data.BedtimeSunnahDeeds
import com.example.data.BedtimeSurahsLibrary
import com.example.data.CompleteQuranPassages
import com.example.data.DailyChastityHadiths
import com.example.data.DailyEntry
import com.example.data.HadithBook
import com.example.data.MasnoonQuranDuas
import com.example.data.PanicDuas
import com.example.data.PriceOfAddictionLibrary
import com.example.data.Profile
import com.example.data.QariVoice
import com.example.data.QuranDirectory
import com.example.data.SituationCategoryGroup
import com.example.data.SituationsLibrary
import com.example.data.SpiritualVerses
import com.example.data.buildExcelCsv
import com.example.data.computeLifeStats
import com.example.data.localizedCopy
import com.example.data.relapseFreeDays
import com.example.notifications.NightReminderReceiver
import com.example.notifications.PanicWidgetProvider
import com.example.notifications.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xhdpi")
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `main activity launches 5-step onboarding, tour, home multi-addiction, spiritual hub, journal, stories, letters, and settings`() {
        // Step 0 of OnboardingWizard: Language + Welcome + Surah 39:53 + Name + Optional Google Sync
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("wizard_name_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("wizard_name_input").performScrollTo().performTextReplacement("Osama")
        composeRule.onNodeWithTag("wizard_step0_next").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Step 1: Multi-Addiction Categories A-D + Custom Habit + Struggle Level
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("wizard_catalog_chip_smoking").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("wizard_catalog_chip_smoking").performScrollTo().performClick()
        composeRule.onNodeWithTag("wizard_struggle_high").performScrollTo().performClick()
        composeRule.onNodeWithTag("wizard_step1_next").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Step 2: Recovery Goal + Age/Life Gauge + Taubah Hadith
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("wizard_graphical_chances_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("wizard_goal_chip_90").performScrollTo().performClick()
        composeRule.onNodeWithTag("wizard_expected_life_note").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wizard_graphical_chances_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wizard_step2_next").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Step 3: Spiritual Focus & Bedtime Shield
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("wizard_focus_istighfar_dhikr").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("wizard_focus_istighfar_dhikr").performScrollTo().performClick()
        composeRule.onNodeWithTag("wizard_step3_next").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Step 4: Personalized Summary -> Generate Dashboard
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("wizard_dashboard_summary_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("wizard_dashboard_summary_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wizard_finish_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Interactive App Tour prompt ("Have you used this app before?") -> choose No & step through 6 cards
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tour_no_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tour_no_btn").performClick()
        composeRule.waitForIdle()

        repeat(6) {
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodesWithTag("tour_step_next_btn").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("tour_step_next_btn").performClick()
            composeRule.waitForIdle()
        }

        // Now on Home screen
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("home_top_chastity_hadith_banner").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("topbar_day_badge").performScrollTo().assertTextContains("Day 01")
        composeRule.onNodeWithTag("home_top_chastity_hadith_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("home_multi_addiction_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("home_spiritual_journal_strip").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("home_open_situations_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("home_invite_friend_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("home_pin_panic_widget_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("home_analytics_insights_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("insights_tab_week").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_expected_life_note").performScrollTo().assertIsDisplayed()

        // Floating Panic Button -> Panic Dua Dialog
        composeRule.onNodeWithTag("home_floating_panic_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("panic_complete_pledge_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("panic_close_button").performClick()
        composeRule.waitForIdle()

        // Home screen ordering: Price of Addiction -> Comeback -> Fighting For -> Future Letters
        // and Quran Passage right above Tasbih counter
        composeRule.onNodeWithTag("home_open_price_of_addiction_btn").performScrollTo()
        val poaY = composeRule.onNodeWithTag("home_open_price_of_addiction_btn").fetchSemanticsNode().boundsInRoot.top
        composeRule.onNodeWithTag("home_open_comeback_stories_btn").performScrollTo()
        val comebackY = composeRule.onNodeWithTag("home_open_comeback_stories_btn").fetchSemanticsNode().boundsInRoot.top
        composeRule.onNodeWithTag("home_open_fighting_for_btn").performScrollTo()
        val fightingY = composeRule.onNodeWithTag("home_open_fighting_for_btn").fetchSemanticsNode().boundsInRoot.top
        composeRule.onNodeWithTag("home_open_future_letter_btn").performScrollTo()
        val letterY = composeRule.onNodeWithTag("home_open_future_letter_btn").fetchSemanticsNode().boundsInRoot.top
        assertTrue("Price of Addiction precedes Comeback Stories", poaY < comebackY)
        assertTrue("Comeback Stories precedes Fighting For", comebackY < fightingY)
        assertTrue("Fighting For precedes Future Letters", fightingY < letterY)

        composeRule.onNodeWithTag("home_tasbih_section_card").performScrollTo()
        val quranY = composeRule.onNodeWithTag("home_quran_passage_section").fetchSemanticsNode().boundsInRoot.top
        val tasbihY = composeRule.onNodeWithTag("home_tasbih_section_card").fetchSemanticsNode().boundsInRoot.top
        assertTrue("Quran passage must appear right above Tasbih counter", quranY < tasbihY)

        // Open Multi-Addiction Recovery Hub -> Check in smoking + Add custom habit + Close
        composeRule.onNodeWithTag("home_open_addiction_hub_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("addiction_recovery_hub_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tracker_clean_btn_smoking").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hub_custom_habit_input").performScrollTo().performTextReplacement("Mindless Scrolling")
        composeRule.onNodeWithTag("hub_add_custom_habit_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("addiction_hub_close_btn").performClick()
        composeRule.waitForIdle()

        // Open Islamic Spiritual Hub -> Mark Fajr, +33 Istighfar, Good Deed, Reminders tab, Close
        composeRule.onNodeWithTag("home_open_spiritual_hub_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("islamic_spiritual_hub_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("prayer_slot_fajr").performScrollTo().performClick()
        composeRule.onNodeWithTag("istighfar_plus_33").performScrollTo().performClick()
        composeRule.onNodeWithTag("good_deed_item_0").performScrollTo().performClick()
        composeRule.onNodeWithTag("spiritual_tab_reminders").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("spiritual_send_sample_reminder_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("spiritual_hub_close_btn").performClick()
        composeRule.waitForIdle()

        // Open Private Sanctuary Journal -> Save entry -> Close
        composeRule.onNodeWithTag("home_open_private_journal_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("private_sanctuary_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("journal_title_input").performScrollTo().performTextReplacement("Day 1 Reflection")
        composeRule.onNodeWithTag("journal_reflection_input").performScrollTo().performTextReplacement("Stepped away from phone and prayed two rakat.")
        composeRule.onNodeWithTag("journal_gratitude_input").performScrollTo().performTextReplacement("Alhamdulillah for clarity")
        composeRule.onNodeWithTag("journal_save_entry_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("private_journal_close_btn").performClick()
        composeRule.waitForIdle()

        // Open Comeback Stories -> Check 100-story library filters, verified quotes & takeaway cards -> Close
        composeRule.onNodeWithTag("home_open_comeback_stories_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("comeback_stories_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("comeback_search_input").assertIsDisplayed()
        composeRule.onNodeWithTag("comeback_verified_quotes_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("comeback_original_takeaway_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("comeback_filter_muslim").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("comeback_close_btn").performClick()
        composeRule.waitForIdle()

        // Open Quranic Healing & Ruqyah -> Check tabs (Passages, 7 Duas, 12 Situations, Routine) -> Close
        composeRule.onNodeWithTag("home_open_ruqyah_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("ruqyah_healing_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("ruqyah_audio_controls_card").assertIsDisplayed()
        composeRule.onNodeWithTag("ruqyah_tab_duas").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ruqyah_tab_situations").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ruqyah_tab_routine").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ruqyah_close_btn").performClick()
        composeRule.waitForIdle()

        // Open What Are You Fighting For -> Advance to final screen -> Open Future Letter
        composeRule.onNodeWithTag("home_open_fighting_for_btn").performScrollTo()
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithTag("home_open_fighting_for_btn").performClick()
        repeat(10) { composeRule.mainClock.advanceTimeBy(50) }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("fighting_for_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("fyf_pause_resume_btn").performClick()
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
        repeat(6) {
            composeRule.onNodeWithTag("fyf_next_chapter_btn").performClick()
            composeRule.waitForIdle()
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("fyf_open_letter_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("fyf_open_letter_btn").performClick()
        composeRule.waitForIdle()

        // Save Future Letter & close
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("future_letter_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("letter_title_input").performScrollTo().performTextReplacement("My Promise")
        composeRule.onNodeWithTag("letter_content_input").performScrollTo().performTextReplacement("I choose patience and peace today.")
        composeRule.onNodeWithTag("letter_save_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("letter_close_btn").performClick()
        composeRule.waitForIdle()

        // Open THE PRICE OF ADDICTION -> Pause/Next/Prev -> Take Back Control -> Situations Tab
        composeRule.onNodeWithTag("home_open_price_of_addiction_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("price_of_addiction_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("poa_chapter_counter").assertTextContains("CHAPTER 01 / 10")
        composeRule.onNodeWithTag("poa_pause_resume_btn").performClick()
        composeRule.onNodeWithTag("poa_mute_btn").performClick()
        composeRule.onNodeWithTag("poa_next_chapter_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("poa_chapter_counter").assertTextContains("CHAPTER 02 / 10")
        composeRule.onNodeWithTag("poa_prev_chapter_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("poa_chapter_counter").assertTextContains("CHAPTER 01 / 10")

        repeat(10) {
            composeRule.onNodeWithTag("poa_next_chapter_btn").performClick()
            composeRule.waitForIdle()
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("poa_take_back_control_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("poa_take_back_control_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quran_situations_screen").assertIsDisplayed()

        // Navigate explicitly on Situations tab + detail + Emergency Mode + bookmark
        composeRule.onNodeWithTag("nav_tab_situations").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quran_situations_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("situations_surprise_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("situation_card_sexual_urges").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("situation_emergency_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("situation_bookmark_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("situation_emergency_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("emergency_timer_display").assertIsDisplayed()

        // Return to Quran tab, Night tab & Settings Privacy/Security
        composeRule.onNodeWithTag("nav_tab_quran").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_full_quran").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_night").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("night_bedtime_protection_section").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("night_library_tab_masnoon_duas").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("night_random_bedtime_dua").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("night_library_tab_5_sunnahs").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bedtime_sunnah_step_1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("night_pleased_allah_yes").performScrollTo().assertIsDisplayed()

        // Settings: verify Privacy & Security card + Reduced Motion + PIN lock setup
        composeRule.onNodeWithTag("topbar_settings_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_privacy_security_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_reduced_motion_switch").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_app_lock_btn").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("settings_pin_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_pin_input").performTextReplacement("1234")
        composeRule.onNodeWithTag("settings_pin_confirm_btn").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `external panic launch intent immediately handles widget action`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = PanicWidgetProvider.ACTION_OPEN_PANIC
            putExtra(NightReminderReceiver.EXTRA_OPEN_PANIC, true)
        }
        val controller = Robolectric.buildActivity(MainActivity::class.java, launchIntent).create().start().resume()
        val activity = controller.get()
        assertEquals(PanicWidgetProvider.ACTION_OPEN_PANIC, activity.intent.action)
        assertTrue(activity.intent.getBooleanExtra(NightReminderReceiver.EXTRA_OPEN_PANIC, false))
        controller.pause().stop().destroy()
    }

    @Test
    fun `app name, footer, and shared invite URL match expected values`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Jannat Ki Taraf", context.getString(R.string.app_name))
        assertEquals("Remember me in your prayer", context.getString(R.string.footer_prayer))
        assertEquals("Muhammad Osama Ali", context.getString(R.string.footer_author))
        assertEquals("osamaali270@gmail.com", context.getString(R.string.footer_email))
        assertEquals(
            "https://ais-pre-4zizwvh7qsngueqs73hxci-319674882038.europe-west1.run.app",
            AppShareConfig.SHARED_APP_URL
        )
    }

    @Test
    fun `all six languages including Arabic, Spanish, Hindi, Urdu have complete localized copy and RTL flags`() {
        assertEquals(6, AppLanguage.entries.size)
        assertTrue(AppLanguage.URDU.isRtl)
        assertTrue(AppLanguage.ARABIC.isRtl)
        assertFalse(AppLanguage.ENGLISH.isRtl)
        assertFalse(AppLanguage.SPANISH.isRtl)
        assertFalse(AppLanguage.HINDI.isRtl)
        assertFalse(AppLanguage.ROMAN_URDU.isRtl)

        AppLanguage.entries.forEach { lang ->
            val copy = localizedCopy(lang)
            assertTrue(copy.appTitle.isNotBlank())
            assertTrue(copy.assalam.isNotBlank())
            assertTrue(copy.situationsTitle.isNotBlank())
            assertTrue(copy.inviteShareMessage(AppShareConfig.SHARED_APP_URL).contains(AppShareConfig.SHARED_APP_URL))
            assertTrue(copy.wizardTaubahHadithArabic.isNotBlank())
        }
    }

    @Test
    fun `quran for every situation contains 38 authentic situations across 4 categories with emergency items`() {
        val all = SituationsLibrary.allSituations
        assertEquals(38, all.size)
        assertEquals(4, SituationCategoryGroup.entries.size)
        SituationCategoryGroup.entries.forEach { group ->
            assertTrue(SituationsLibrary.byGroup(group).isNotEmpty())
        }
        val sensitive = all.filter { it.isEmergencySensitive }
        assertTrue(sensitive.size >= 5)
        assertTrue(all.all {
            it.primaryArabic.isNotBlank() &&
                it.primaryReference.isNotBlank() &&
                it.doSteps.isNotEmpty() &&
                it.avoidSteps.isNotEmpty() &&
                it.relatedDuas.isNotEmpty() &&
                it.dailyAction.isNotBlank()
        })
    }

    @Test
    fun `excel scenario DOB 1997-07-17 and expected life 65 computes 29 wasted and 36 remaining`() {
        val profile = Profile(
            name = "Muhammad Osama Ali",
            dateOfBirth = "1997-07-17",
            birthYear = 1997,
            expectedLife = 65,
            challengeStart = "2026-12-05",
            lastRelapse = null,
            relapseCount = 2
        )
        val stats = computeLifeStats(profile, "2026-12-05")
        assertEquals(29, stats.age)
        assertEquals(29, stats.wasted)
        assertEquals(36, stats.remaining)
        assertEquals(1, stats.day)
        assertEquals(0, relapseFreeDays(profile, "2026-12-05"))
        assertEquals(2, profile.relapseCount)
    }

    @Test
    fun `excel csv export includes challenge day, relapse count, and localized copy works`() {
        val profile = Profile(
            name = "Osama",
            email = "osama@example.com",
            dateOfBirth = "1997-07-17",
            expectedLife = 65,
            relapseCount = 1
        )
        val entry = DailyEntry(
            date = "2026-12-06",
            challengeDay = 2,
            trigger = "social media",
            astagfirullahCount = 33
        )
        val csv = buildExcelCsv(profile, listOf(entry))
        assertTrue(csv.contains("Challenge Day"))
        assertTrue(csv.contains("Relapse Count"))
        assertTrue(csv.contains("Challenge Start Date"))
        assertTrue(csv.contains("Daily Progress %"))
        assertTrue(csv.contains("Email"))
        assertTrue(csv.contains("Astagfirullah"))
        assertTrue(csv.contains("social media"))

        assertEquals("Current Age", localizedCopy(AppLanguage.ENGLISH).ageLabel)
        assertEquals("موجودہ عمر", localizedCopy(AppLanguage.URDU).ageLabel)
    }

    @Test
    fun `daily Quranic verse rotates by date, contains 3 plus complete ayahs, startup mercy verse exists, and 12 daily slots scheduled`() {
        val idx1 = SpiritualVerses.dailyIndexForDate("2026-12-05")
        val idx2 = SpiritualVerses.dailyIndexForDate("2026-12-06")
        assertNotEquals(idx1, idx2)
        assertEquals("39:53", SpiritualVerses.startupMercyVerse.ayahRef)
        assertTrue(SpiritualVerses.dailyMotivations.size >= 12)
        assertTrue(
            "Every Home screen Quran passage must include at least 3 complete ayahs",
            SpiritualVerses.dailyMotivations.all { v ->
                v.ayahKeys.size >= 3 &&
                    v.ayahKeys.distinct().size >= 3 &&
                    v.arabic.isNotBlank() &&
                    v.urdu.isNotBlank() &&
                    v.english.isNotBlank()
            }
        )
        assertTrue(ReminderScheduler.DAILY_QURAN_SLOTS.size in 10..15)
    }

    @Test
    fun `full quran 114 surahs, 5 qaris, hadith books, panic duas, theme mode, and 100 percent progress`() {
        assertEquals(114, QuranDirectory.all114Surahs.size)
        assertEquals(6236, QuranDirectory.TOTAL_QURAN_AYAHS)
        assertEquals(5, QariVoice.entries.size)
        assertEquals(3, HadithBook.entries.size)
        assertEquals(3, PanicDuas.items.size)

        assertTrue(Profile(themeMode = "dark").isDarkTheme)
        assertFalse(Profile(themeMode = "bright").isDarkTheme)

        val incomplete = DailyEntry(checkInSlots = listOf("morning", "midday"))
        assertEquals(30, incomplete.dailyProgressPercent())

        val fullDay = DailyEntry(
            checkInSlots = listOf("morning", "midday", "afternoon", "evening"),
            rememberAllahOption = "remembered",
            nightDone = "yes"
        )
        assertEquals(100, fullDay.dailyProgressPercent())
    }

    @Test
    fun `bedtime surahs including Surah Al-Mulk, 4 masnoon duas, and 5 sunnah deeds are complete`() {
        assertEquals(5, BedtimeSurahsLibrary.items.size)
        assertTrue(BedtimeSurahsLibrary.items.any { it.id == "surah_mulk" && it.ayahKeys.size == 30 })
        assertTrue(BedtimeSurahsLibrary.items.any { it.id == "ayat_ul_kursi" && it.ayahKeys == listOf("2:255") })
        assertTrue(BedtimeSurahsLibrary.items.any { it.id == "baqarah_last_two" && it.ayahKeys == listOf("2:285", "2:286") })
        assertTrue(BedtimeSurahsLibrary.items.any { it.id == "teen_qul_3x" && it.repeatTarget == 3 })
        assertTrue(BedtimeSurahsLibrary.items.any { it.id == "surah_kafirun" && it.ayahKeys.size == 6 })

        assertEquals(4, BedtimeMasnoonDuas.items.size)
        assertTrue(BedtimeMasnoonDuas.items.all { it.arabic.isNotBlank() && it.meaningUrdu.isNotBlank() })
        assertEquals(5, BedtimeSunnahDeeds.items.size)
    }

    @Test
    fun `complete passages, 20 panic duas, daily chastity hadiths, and playback speed work as expected`() {
        assertTrue(CompleteQuranPassages.items.size >= 15)
        assertTrue(CompleteQuranPassages.items.all {
            it.ayahKeys.isNotEmpty() && it.arabic.isNotBlank() && it.urdu.isNotBlank() && it.english.isNotBlank()
        })

        assertEquals(20, MasnoonQuranDuas.items.size)
        val pickedThree = MasnoonQuranDuas.pickRandomThree()
        assertEquals(3, pickedThree.size)
        assertEquals(3, pickedThree.map { it.id }.distinct().size)

        assertTrue(DailyChastityHadiths.items.size >= 10)
        val h1 = DailyChastityHadiths.dailyForDate("2026-12-05")
        val h2 = DailyChastityHadiths.dailyForDate("2026-12-06")
        assertNotEquals(h1.reference, h2.reference)
        assertTrue(h1.basharatBadge.isNotBlank() && h1.arabic.isNotBlank() && h1.urdu.isNotBlank())

        val player = QuranAudioPlayer()
        assertEquals(1.0f, player.state.value.playbackSpeed)
        player.setPlaybackSpeed(1.5f)
        assertEquals(1.5f, player.state.value.playbackSpeed)
        player.setPlaybackSpeed(5.0f)
        assertEquals(2.5f, player.state.value.playbackSpeed)
        player.setPlaybackSpeed(0.1f)
        assertEquals(0.5f, player.state.value.playbackSpeed)
    }

    @Test
    fun `price of addiction has 10 compassionate chapters with real citations and zero invented stats or medical myths`() {
        val chapters = PriceOfAddictionLibrary.chapters
        assertEquals(10, chapters.size)
        assertEquals((1..10).toList(), chapters.map { it.number })
        assertTrue(chapters.all {
            it.title.isNotBlank() &&
                it.headline.isNotBlank() &&
                it.impactDescription.isNotBlank() &&
                it.urduReflection.isNotBlank() &&
                it.scientificInsight.isNotBlank() &&
                it.sourceCitation.startsWith("Source:")
        })
        // Guardrail: never invent percentages or make infertility / brain-damage myths
        val combinedText = chapters.joinToString(" ") {
            "${it.impactDescription} ${it.scientificInsight} ${it.headline}"
        }.lowercase()
        assertFalse(combinedText.contains("%"))
        assertFalse(combinedText.contains("causes infertility"))
        assertFalse(combinedText.contains("permanent brain damage"))
        assertTrue(PriceOfAddictionLibrary.FINAL_COMPASSION_NOTE.contains("worthless"))
        assertEquals("THE PRICE OF ADDICTION", PriceOfAddictionLibrary.FEATURE_NAME)
        assertEquals("What addiction silently takes away from your life.", PriceOfAddictionLibrary.TAGLINE)
    }
}

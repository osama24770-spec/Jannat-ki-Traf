package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.QuranAudioPlayer
import com.example.data.AddictionCatalog
import com.example.data.AddictionCategoryGroup
import com.example.data.AddictionStrategiesLibrary
import com.example.data.AppLanguage
import com.example.data.ComebackStoriesLibrary
import com.example.data.ComebackStoriesRepository
import com.example.data.FightingForLibrary
import com.example.data.FutureLetterCopy
import com.example.data.IslamicSpiritualLibrary
import com.example.data.JannatDatabase
import com.example.data.JannatRepository
import com.example.data.MilestoneCelebrations
import com.example.data.PinSecurityHelper
import com.example.data.PrivateJournalEntry
import com.example.data.PrivateLetterRecord
import com.example.data.Profile
import com.example.data.RuqyahLibrary
import com.example.data.SpiritualFocus
import com.example.data.SpiritualVerseTopic
import com.example.data.StoryFaithGroup
import com.example.data.StruggleLevel
import com.example.data.SurahAyahItem
import com.example.data.TilawatAudioMode
import com.example.data.buildSurahAyahsPlaylist
import com.example.data.buildSurahAyahsTrackQueue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RecoveryPlatformUnitTest {

    @Test
    fun `addiction catalog has 24 items across categories A to D and builds trackers cleanly`() {
        assertEquals(24, AddictionCatalog.allItems.size)
        assertEquals(4, AddictionCategoryGroup.entries.size)
        AddictionCategoryGroup.entries.forEach { group ->
            assertTrue(AddictionCatalog.byCategory(group).isNotEmpty())
        }

        val item = AddictionCatalog.allItems.first { it.id == "smoking" }
        val tracker = AddictionCatalog.createTrackerFromCatalog(
            item = item,
            language = AppLanguage.ENGLISH,
            struggleLevel = StruggleLevel.HIGH,
            goalDays = 90
        )
        assertEquals("smoking", tracker.id)
        assertEquals(AddictionCategoryGroup.SUBSTANCE, tracker.category)
        assertEquals(StruggleLevel.HIGH, tracker.level)
        assertEquals(90, tracker.goalDays)
        assertFalse(tracker.isCustom)

        val custom = AddictionCatalog.createCustomTracker("Late Night Browsing", StruggleLevel.MILD, 21)
        assertTrue(custom.isCustom)
        assertTrue(custom.id.startsWith("custom_"))
        assertEquals(21, custom.goalDays)
    }

    @Test
    fun `addiction strategies cover every category with substance medical safety guidance`() {
        AddictionCategoryGroup.entries.forEach { group ->
            val strategy = AddictionStrategiesLibrary.strategyFor(group, StruggleLevel.MODERATE, "test")
            assertTrue(strategy.actionStepsEn.isNotEmpty())
            assertTrue(strategy.emergencyProtocolEn.isNotBlank())
            assertTrue(strategy.localizedHeadline(AppLanguage.URDU).isNotBlank())
        }
        val substance = AddictionStrategiesLibrary.strategyFor(AddictionCategoryGroup.SUBSTANCE, StruggleLevel.SEVERE, "alcohol")
        val safetyNote = requireNotNull(substance.safetyNoteEn)
        assertTrue(safetyNote.contains("physician", ignoreCase = true) || safetyNote.contains("medical", ignoreCase = true))

        val digital = AddictionStrategiesLibrary.strategyFor(AddictionCategoryGroup.SEXUAL_DIGITAL, StruggleLevel.MODERATE, "pornography")
        assertNull(digital.safetyNoteEn)
    }

    @Test
    fun `islamic spiritual library covers all 5 verse topics, transliterated duas, seerah, articles, and rotating reminders`() {
        assertEquals(5, SpiritualVerseTopic.entries.size)
        SpiritualVerseTopic.entries.forEach { topic ->
            val matching = IslamicSpiritualLibrary.categorizedVerses.filter { it.topic == topic }
            assertTrue("Topic $topic must have verses", matching.isNotEmpty())
        }
        assertTrue(IslamicSpiritualLibrary.authenticDuas.isNotEmpty())
        assertTrue(IslamicSpiritualLibrary.authenticDuas.all {
            it.arabic.isNotBlank() && it.transliteration.isNotBlank() && it.translationEn.isNotBlank() && it.translationUrdu.isNotBlank()
        })
        assertTrue(IslamicSpiritualLibrary.seerahLessons.isNotEmpty())
        assertTrue(IslamicSpiritualLibrary.educationalArticles.isNotEmpty())
        assertTrue(IslamicSpiritualLibrary.dailyGoodDeedsCatalog.size >= 5)

        val r0 = IslamicSpiritualLibrary.dailyReminderPayload(0, SpiritualFocus.PATIENCE_HOPE)
        val r1 = IslamicSpiritualLibrary.dailyReminderPayload(1, SpiritualFocus.ISTIGHFAR_DHIKR)
        assertNotEquals(r0.title, r1.title)
        assertTrue(r0.body.isNotBlank() && r1.body.isNotBlank())
    }

    @Test
    fun `tilawat audio mode plays complete Arabic before translation and isolates single-language tracks`() {
        val sampleAyahs = listOf(
            SurahAyahItem(
                numberInSurah = 1,
                globalNumber = 1,
                arabic = "بِسْمِ اللَّهِ",
                urdu = "اللہ کے نام سے",
                english = "In the name of Allah",
                audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/1.mp3"
            ),
            SurahAyahItem(
                numberInSurah = 2,
                globalNumber = 2,
                arabic = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                urdu = "سب تعریفیں اللہ کے لیے ہیں",
                english = "All praise is due to Allah",
                audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/2.mp3"
            ),
            SurahAyahItem(
                numberInSurah = 3,
                globalNumber = 3,
                arabic = "الرَّحْمَٰنِ الرَّحِيمِ",
                urdu = "بڑا مہربان نہایت رحم والا",
                english = "The Entirely Merciful, the Especially Merciful",
                audioUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/3.mp3"
            )
        )
        val arOnly = buildSurahAyahsPlaylist(sampleAyahs, TilawatAudioMode.ONLY_ARABIC)
        assertEquals(
            listOf(
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/1.mp3",
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/2.mp3",
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/3.mp3"
            ),
            arOnly
        )

        val arUrQueue = buildSurahAyahsTrackQueue(sampleAyahs, TilawatAudioMode.ARABIC_AND_URDU)
        assertEquals(6, arUrQueue.size)
        // Strict per-ayah sequence: Ayah 1 Ar -> Ayah 1 Ur -> Ayah 2 Ar -> Ayah 2 Ur -> Ayah 3 Ar -> Ayah 3 Ur
        assertEquals(
            listOf(
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/1.mp3",
                "https://cdn.islamic.network/quran/audio/64/ur.khan/1.mp3",
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/2.mp3",
                "https://cdn.islamic.network/quran/audio/64/ur.khan/2.mp3",
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/3.mp3",
                "https://cdn.islamic.network/quran/audio/64/ur.khan/3.mp3"
            ),
            arUrQueue.map { it.url }
        )
        assertEquals(
            listOf(
                "Arabic Ayah", "Urdu Translation",
                "Arabic Ayah", "Urdu Translation",
                "Arabic Ayah", "Urdu Translation"
            ),
            arUrQueue.map { it.roleLabel }
        )

        val arEnQueue = buildSurahAyahsTrackQueue(sampleAyahs, TilawatAudioMode.ARABIC_AND_ENGLISH)
        assertEquals(6, arEnQueue.size)
        assertEquals(
            listOf(
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/1.mp3",
                "https://cdn.islamic.network/quran/audio/192/en.walk/1.mp3",
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/2.mp3",
                "https://cdn.islamic.network/quran/audio/192/en.walk/2.mp3",
                "https://cdn.islamic.network/quran/audio/128/ar.alafasy/3.mp3",
                "https://cdn.islamic.network/quran/audio/192/en.walk/3.mp3"
            ),
            arEnQueue.map { it.url }
        )
        assertEquals(
            listOf(
                "Arabic Ayah", "English Translation",
                "Arabic Ayah", "English Translation",
                "Arabic Ayah", "English Translation"
            ),
            arEnQueue.map { it.roleLabel }
        )

        val urOnly = buildSurahAyahsPlaylist(sampleAyahs, TilawatAudioMode.URDU_ONLY)
        assertEquals(3, urOnly.size)
        assertTrue(urOnly.all { it.contains("/ur.khan/") })

        val enOnly = buildSurahAyahsPlaylist(sampleAyahs, TilawatAudioMode.ENGLISH_ONLY)
        assertEquals(3, enOnly.size)
        assertTrue(enOnly.all { it.contains("/en.walk/") })

        val player = QuranAudioPlayer()
        assertFalse(player.state.value.repeatCurrentTrack)
        player.setRepeatCurrentTrack(true)
        assertTrue(player.state.value.repeatCurrentTrack)
    }

    @Test
    fun `comeback stories preserve verified quotes, source references, and zero prohibited misattributions`() {
        val stories = ComebackStoriesLibrary.stories
        assertEquals(4, stories.size)
        assertEquals(listOf("eminem", "elton_john", "jamie_lee_curtis", "robert_downey_jr"), stories.map { it.id })
        stories.forEach { person ->
            assertTrue(person.shortBio.en.isNotBlank())
            assertTrue(person.documentedHistory.en.isNotBlank())
            assertTrue(person.recoveryJourney.en.isNotBlank())
            assertTrue(person.verifiedQuotes.isNotEmpty())
            assertTrue(person.originalTakeaway.en.isNotBlank())
            assertTrue(person.sourceReferences.isNotBlank())
            val personText = "${person.shortBio.en} ${person.documentedHistory.en} ${person.recoveryJourney.en}".lowercase()
            assertFalse(personText.contains("pornography"))
            assertFalse(personText.contains("masturbation"))
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        val full100 = ComebackStoriesRepository.loadStories(context)
        assertEquals(100, full100.size)
        assertEquals(70, full100.count { it.faithGroup == StoryFaithGroup.MUSLIM })
        assertEquals(30, full100.count { it.faithGroup == StoryFaithGroup.NON_MUSLIM })
        assertEquals(listOf("eminem", "elton_john", "jamie_lee_curtis", "robert_downey_jr"), full100.take(4).map { it.id })
        assertTrue(full100.all { it.fiveLessons.size == 5 && it.verifiedQuotes.isNotEmpty() && it.sourceReferences.isNotBlank() })
        val allText = full100.joinToString(" ") { "${it.shortBio.en} ${it.documentedHistory.en} ${it.recoveryJourney.en}" }.lowercase()
        assertFalse(allText.contains("pornography"))
        assertFalse(allText.contains("masturbation"))
    }

    @Test
    fun `ruqyah library provides authentic passages, 7 sahih masnoon duas, 12 situations, and daily routine`() {
        assertTrue(RuqyahLibrary.ruqyahPassages.any { it.id == "ruqyah_fatihah" })
        assertTrue(RuqyahLibrary.ruqyahPassages.any { it.id == "ruqyah_ayat_kursi" && it.ayahKeys == listOf("2:255") })
        assertTrue(RuqyahLibrary.ruqyahPassages.any { it.id == "ruqyah_three_quls" })
        assertTrue(RuqyahLibrary.ruqyahPassages.any { it.id == "ruqyah_baqarah_last_two" && it.ayahKeys == listOf("2:285", "2:286") })
        assertTrue(RuqyahLibrary.ruqyahPassages.any { it.surahNumberToOpenFull == 2 })
        assertEquals(7, RuqyahLibrary.masnoonDuas.size)
        assertTrue(RuqyahLibrary.masnoonDuas.all { it.arabic.isNotBlank() && it.reference.isNotBlank() && it.authenticityGrading.isNotBlank() })
        assertEquals(12, RuqyahLibrary.situationGuides.size)
        assertEquals(5, RuqyahLibrary.dailyRoutineSteps.size)
    }

    @Test
    fun `fighting for has 6 chapters and future letter copy covers 3 primary languages`() {
        assertEquals(6, FightingForLibrary.chapters.size)
        assertEquals((1..6).toList(), FightingForLibrary.chapters.map { it.number })
        assertEquals(5, FutureLetterCopy.defaultCommitments(AppLanguage.ENGLISH).size)
        assertEquals(5, FutureLetterCopy.defaultCommitments(AppLanguage.URDU).size)
        assertEquals(5, FutureLetterCopy.defaultCommitments(AppLanguage.ROMAN_URDU).size)
    }

    @Test
    fun `pin security helper hashes with salt and milestone celebrations match expected days`() {
        val hash1 = PinSecurityHelper.hashPin("2468")
        val hash2 = PinSecurityHelper.hashPin("2468")
        assertNotEquals("Salted hashes must be distinct", hash1, hash2)
        assertTrue(PinSecurityHelper.verifyPin("2468", hash1))
        assertTrue(PinSecurityHelper.verifyPin("2468", hash2))
        assertFalse(PinSecurityHelper.verifyPin("1111", hash1))

        assertTrue(MilestoneCelebrations.isMilestoneDay(7))
        assertTrue(MilestoneCelebrations.isMilestoneDay(30))
        assertTrue(MilestoneCelebrations.isMilestoneDay(90))
        assertFalse(MilestoneCelebrations.isMilestoneDay(8))
    }

    @Test
    fun `room v7 repository saves trackers, private journal, exports backup, and wipes all personal data cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, JannatDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = JannatRepository(db.jannatDao())
            repo.saveProfile(Profile(name = "Test User", setupComplete = true, appLockEnabled = true))

            val tracker = AddictionCatalog.createTrackerFromCatalog(
                AddictionCatalog.allItems.first(),
                AppLanguage.ENGLISH,
                StruggleLevel.MODERATE,
                30
            )
            repo.saveAddictionTracker(tracker)
            repo.savePrivateJournalEntry(
                PrivateJournalEntry(
                    entryId = "j_1",
                    title = "Gratitude",
                    reflection = "Kept my promise today",
                    gratitude = "Alhamdulillah"
                )
            )
            repo.savePrivateLetter(
                PrivateLetterRecord(
                    letterId = "l_1",
                    recipientType = "future_family",
                    title = "To my family",
                    content = "Always protecting peace"
                )
            )

            assertEquals(1, repo.observeAddictionTrackers().first().size)
            assertEquals(1, repo.observePrivateJournal().first().size)
            assertEquals(1, repo.observePrivateLetters().first().size)

            val backupJson = repo.exportBackupJson()
            assertTrue(backupJson.contains("Gratitude"))
            assertTrue(backupJson.contains("To my family"))

            val wipedProfile = repo.wipeAllPersonalRecoveryData()
            assertFalse(wipedProfile.setupComplete)
            assertFalse(wipedProfile.appLockEnabled)
            assertTrue(repo.observeAddictionTrackers().first().isEmpty())
            assertTrue(repo.observePrivateJournal().first().isEmpty())
            assertTrue(repo.observePrivateLetters().first().isEmpty())
        } finally {
            db.close()
        }
    }
}

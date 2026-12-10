package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val email: String = "",
    val dateOfBirth: String,
    val birthYear: Int,
    val expectedLife: Int,
    val religion: String,
    val challengeStart: String,
    val lastRelapse: String?,
    val relapseCount: Int = 0,
    val bestStreakDays: Int = 0,
    val attemptCount: Int = 1,
    val streakStartMillis: Long = System.currentTimeMillis(),
    val sleepTime: String,
    val remindersEnabled: Boolean,
    val setupComplete: Boolean,
    val hasSeenTour: Boolean = false,
    val language: String,
    val themeMode: String = "dark",
    val selectedQari: String = QariVoice.ALAFASY.editionId,
    val tilawatAudioMode: String = TilawatAudioMode.ARABIC_AND_URDU.code,
    val spiritualFocus: String = SpiritualFocus.PATIENCE_HOPE.key,
    val reducedMotion: Boolean = false,
    val appLockEnabled: Boolean = false,
    val biometricUnlockEnabled: Boolean = true,
    val appLockPinHash: String = "",
    val azkar: List<String>,
    val motivations: List<String>,
    val customTriggers: List<String>
)

@Entity(tableName = "daily_entries")
data class DailyEntryEntity(
    @PrimaryKey val date: String,
    val challengeDay: Int = 1,
    val goodDeed: String,
    val jannatWish: Int,
    val avoidDozakh: Int,
    val dozakh: String,
    val satisfied: String,
    val rememberedAllah: String,
    val rememberAllahOption: String,
    val trigger: String,
    val motivation: String,
    val selectedZikr: String,
    val tasbihTarget: Int,
    val completedAzkar: List<String>,
    val tasbihCount: Int,
    val astagfirullahCount: Int,
    val checkInSlots: List<String> = emptyList(),
    val prayersCompleted: List<String> = emptyList(),
    val goodDeedsCompleted: List<String> = emptyList(),
    val istighfarCount: Int = 0,
    val dhikrSessionCount: Int = 0,
    val challengeCompleted: Boolean,
    val nightDone: String?,
    val listeningSeconds: Int
)

@Entity(tableName = "saved_verses")
data class SavedVerseEntity(
    @PrimaryKey val verseId: String,
    val ayahRef: String,
    val reference: String,
    val arabic: String,
    val translation: String,
    val situationId: String?,
    val savedAtMillis: Long
)

@Entity(tableName = "explored_situations")
data class ExploredSituationEntity(
    @PrimaryKey val situationId: String,
    val categoryGroup: String,
    val exploreCount: Int,
    val emergencyUsed: Boolean,
    val lastExploredMillis: Long
)

@Entity(tableName = "private_letters")
data class PrivateLetterEntity(
    @PrimaryKey val letterId: String,
    val recipientType: String,
    val title: String,
    val content: String,
    val commitments: List<String>,
    val updatedAtMillis: Long,
    val createdAtMillis: Long
)

@Entity(tableName = "addiction_trackers")
data class AddictionTrackerEntity(
    @PrimaryKey val id: String,
    val title: String,
    val categoryGroup: String,
    val struggleLevel: String,
    val goalDays: Int,
    val goalNote: String,
    val streakStartMillis: Long,
    val bestStreakDays: Int,
    val cleanCheckInDates: List<String>,
    val relapseCount: Int,
    val isCustom: Boolean,
    val createdAtMillis: Long
)

@Entity(tableName = "private_journal")
data class PrivateJournalEntity(
    @PrimaryKey val entryId: String,
    val date: String,
    val mood: String,
    val urgeIntensity: Int,
    val title: String,
    val reflection: String,
    val gratitude: String,
    val linkedAddictionId: String?,
    val createdAtMillis: Long
)

class StringListConverters {
    @TypeConverter
    fun fromList(list: List<String>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }

    @TypeConverter
    fun toList(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val value = arr.optString(i).trim()
                    if (value.isNotEmpty()) add(value)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

@Dao
interface JannatDao {
    @Query("SELECT * FROM profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ProfileEntity)

    @Query("SELECT * FROM daily_entries ORDER BY date DESC LIMIT 366")
    fun observeRecentEntries(): Flow<List<DailyEntryEntity>>

    @Query("SELECT * FROM daily_entries ORDER BY date DESC LIMIT 366")
    suspend fun getAllEntriesOnce(): List<DailyEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntry(entry: DailyEntryEntity)

    @Query("DELETE FROM daily_entries")
    suspend fun clearEntries()

    @Query("SELECT * FROM saved_verses ORDER BY savedAtMillis DESC")
    fun observeSavedVerses(): Flow<List<SavedVerseEntity>>

    @Query("SELECT * FROM saved_verses WHERE verseId = :verseId LIMIT 1")
    suspend fun getSavedVerseOnce(verseId: String): SavedVerseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedVerse(verse: SavedVerseEntity)

    @Query("DELETE FROM saved_verses WHERE verseId = :verseId")
    suspend fun deleteSavedVerse(verseId: String)

    @Query("SELECT * FROM explored_situations ORDER BY lastExploredMillis DESC")
    fun observeExploredSituations(): Flow<List<ExploredSituationEntity>>

    @Query("SELECT * FROM explored_situations WHERE situationId = :situationId LIMIT 1")
    suspend fun getExploredSituationOnce(situationId: String): ExploredSituationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExploredSituation(item: ExploredSituationEntity)

    @Query("SELECT * FROM private_letters ORDER BY updatedAtMillis DESC")
    fun observePrivateLetters(): Flow<List<PrivateLetterEntity>>

    @Query("SELECT * FROM private_letters ORDER BY updatedAtMillis DESC")
    suspend fun getAllPrivateLettersOnce(): List<PrivateLetterEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrivateLetter(letter: PrivateLetterEntity)

    @Query("DELETE FROM private_letters WHERE letterId = :letterId")
    suspend fun deletePrivateLetter(letterId: String)

    @Query("DELETE FROM private_letters")
    suspend fun clearPrivateLetters()

    @Query("DELETE FROM saved_verses")
    suspend fun clearSavedVerses()

    @Query("DELETE FROM explored_situations")
    suspend fun clearExploredSituations()

    @Query("SELECT * FROM addiction_trackers ORDER BY createdAtMillis ASC")
    fun observeAddictionTrackers(): Flow<List<AddictionTrackerEntity>>

    @Query("SELECT * FROM addiction_trackers ORDER BY createdAtMillis ASC")
    suspend fun getAllAddictionTrackersOnce(): List<AddictionTrackerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAddictionTracker(tracker: AddictionTrackerEntity)

    @Query("DELETE FROM addiction_trackers WHERE id = :id")
    suspend fun deleteAddictionTracker(id: String)

    @Query("DELETE FROM addiction_trackers")
    suspend fun clearAddictionTrackers()

    @Query("SELECT * FROM private_journal ORDER BY createdAtMillis DESC")
    fun observePrivateJournal(): Flow<List<PrivateJournalEntity>>

    @Query("SELECT * FROM private_journal ORDER BY createdAtMillis DESC")
    suspend fun getAllPrivateJournalOnce(): List<PrivateJournalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrivateJournalEntry(entry: PrivateJournalEntity)

    @Query("DELETE FROM private_journal WHERE entryId = :entryId")
    suspend fun deletePrivateJournalEntry(entryId: String)

    @Query("DELETE FROM private_journal")
    suspend fun clearPrivateJournal()
}

@Database(
    entities = [
        ProfileEntity::class,
        DailyEntryEntity::class,
        SavedVerseEntity::class,
        ExploredSituationEntity::class,
        PrivateLetterEntity::class,
        AddictionTrackerEntity::class,
        PrivateJournalEntity::class
    ],
    version = 7,
    exportSchema = false
)
@TypeConverters(StringListConverters::class)
abstract class JannatDatabase : RoomDatabase() {
    abstract fun jannatDao(): JannatDao

    companion object {
        @Volatile
        private var INSTANCE: JannatDatabase? = null

        fun getInstance(context: Context): JannatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    JannatDatabase::class.java,
                    "jannat_ki_taraf.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

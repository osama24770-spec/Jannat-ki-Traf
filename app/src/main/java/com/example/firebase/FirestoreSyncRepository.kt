package com.example.firebase

import android.content.Context
import com.example.R
import com.example.data.DailyEntry
import com.example.data.ExploredSituationRecord
import com.example.data.Profile
import com.example.data.SavedVerseRecord
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreSyncRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth get() = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In required before Firestore access.")

    fun currentUserIdOrNull(): String? = auth.currentUser?.uid

    fun observeRemoteProfile(uid: String): Flow<Profile?> = flow {
        require(uid == requireUserId()) { "UID mismatch" }
        val path = "users/$uid/profile/main"
        emitAll(
            db.collection("users").document(uid).collection("profile").document("main")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        FirestoreProfileDto::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toDomain()
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeRemoteEntries(uid: String): Flow<List<DailyEntry>> = flow {
        require(uid == requireUserId()) { "UID mismatch" }
        val path = "users/$uid/entries"
        emitAll(
            db.collection("users").document(uid).collection("entries")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        doc.toObject(
                            FirestoreDailyEntryDto::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )?.toDomain()
                    }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRemoteSavedVerses(uid: String): Flow<List<SavedVerseRecord>> = flow {
        require(uid == requireUserId()) { "UID mismatch" }
        val path = "users/$uid/saved_verses"
        emitAll(
            db.collection("users").document(uid).collection("saved_verses")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        val dto = doc.toObject(
                            FirestoreSavedVerseDto::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: return@mapNotNull null
                        if (!dto.bookmarked) return@mapNotNull null
                        SavedVerseRecord(
                            verseId = dto.id.ifBlank { doc.id },
                            ayahRef = dto.ayahRef,
                            reference = dto.reference,
                            arabic = dto.arabic,
                            translation = dto.translation,
                            situationId = dto.situationId,
                            savedAtMillis = dto.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                        )
                    }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRemoteExploredSituations(uid: String): Flow<List<ExploredSituationRecord>> = flow {
        require(uid == requireUserId()) { "UID mismatch" }
        val path = "users/$uid/explored_situations"
        emitAll(
            db.collection("users").document(uid).collection("explored_situations")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        val dto = doc.toObject(
                            FirestoreExploredSituationDto::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: return@mapNotNull null
                        ExploredSituationRecord(
                            situationId = dto.situationKey.ifBlank { doc.id },
                            categoryGroup = dto.categoryGroup,
                            exploreCount = dto.exploreCount,
                            emergencyUsed = dto.emergencyUsed,
                            lastExploredMillis = dto.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                        )
                    }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    val toLog = fsErr ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncProfile(profile: Profile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/profile/main"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("profile").document("main")
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(profile.toFirestoreUpdateMap()).await()
            } else {
                docRef.set(profile.toFirestoreCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncDailyEntry(entry: DailyEntry): Result<Unit> {
        val docId = sanitizeFirestoreDocId(entry.date)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/entries/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("entries").document(docId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(entry.toFirestoreUpdateMap()).await()
            } else {
                docRef.set(entry.toFirestoreCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncSavedVerse(record: SavedVerseRecord, bookmarked: Boolean): Result<Unit> {
        val docId = sanitizeFirestoreDocId(record.verseId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saved_verses/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("saved_verses").document(docId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any?>(
                    "ayahRef" to record.ayahRef.ifBlank { "general" }.take(32),
                    "reference" to record.reference.ifBlank { "Quran" }.take(120),
                    "arabic" to record.arabic.ifBlank { record.reference }.take(4000),
                    "translation" to record.translation.take(4000),
                    "situationId" to record.situationId?.takeIf { it.isNotBlank() }?.take(100),
                    "bookmarked" to bookmarked,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                @Suppress("UNCHECKED_CAST")
                docRef.update(updates as Map<String, Any>).await()
            } else {
                val createPayload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "ayahRef" to record.ayahRef.ifBlank { "general" }.take(32),
                    "reference" to record.reference.ifBlank { "Quran" }.take(120),
                    "arabic" to record.arabic.ifBlank { record.reference }.take(4000),
                    "translation" to record.translation.take(4000),
                    "situationId" to record.situationId?.takeIf { it.isNotBlank() }?.take(100),
                    "bookmarked" to bookmarked,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                @Suppress("UNCHECKED_CAST")
                docRef.set(createPayload as Map<String, Any>).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncExploredSituation(record: ExploredSituationRecord): Result<Unit> {
        val docId = sanitizeFirestoreDocId(record.situationId)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/explored_situations/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("explored_situations").document(docId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "categoryGroup" to record.categoryGroup.ifBlank { "spiritual" }.take(64),
                        "exploreCount" to record.exploreCount.coerceIn(1, 100000),
                        "emergencyUsed" to record.emergencyUsed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "situationKey" to docId,
                        "categoryGroup" to record.categoryGroup.ifBlank { "spiritual" }.take(64),
                        "exploreCount" to record.exploreCount.coerceIn(1, 100000),
                        "emergencyUsed" to record.emergencyUsed,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchRemoteSnapshotOnce(): Result<RemoteBundle> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val basePath = "users/$uid"
        return try {
            val profileDoc = db.collection("users").document(uid).collection("profile").document("main")
                .get().await()
            val profile = profileDoc.toObject(
                FirestoreProfileDto::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )?.toDomain()

            val entryDocs = db.collection("users").document(uid).collection("entries").get().await()
            val entries = entryDocs.documents.mapNotNull {
                it.toObject(
                    FirestoreDailyEntryDto::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )?.toDomain()
            }

            val verseDocs = db.collection("users").document(uid).collection("saved_verses").get().await()
            val verses = verseDocs.documents.mapNotNull { doc ->
                val dto = doc.toObject(
                    FirestoreSavedVerseDto::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: return@mapNotNull null
                if (!dto.bookmarked) return@mapNotNull null
                SavedVerseRecord(
                    verseId = dto.id.ifBlank { doc.id },
                    ayahRef = dto.ayahRef,
                    reference = dto.reference,
                    arabic = dto.arabic,
                    translation = dto.translation,
                    situationId = dto.situationId,
                    savedAtMillis = dto.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                )
            }

            val sitDocs = db.collection("users").document(uid).collection("explored_situations").get().await()
            val situations = sitDocs.documents.mapNotNull { doc ->
                val dto = doc.toObject(
                    FirestoreExploredSituationDto::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: return@mapNotNull null
                ExploredSituationRecord(
                    situationId = dto.situationKey.ifBlank { doc.id },
                    categoryGroup = dto.categoryGroup,
                    exploreCount = dto.exploreCount,
                    emergencyUsed = dto.emergencyUsed,
                    lastExploredMillis = dto.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                )
            }

            Result.success(RemoteBundle(profile, entries, verses, situations))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, basePath)
            Result.failure(e)
        }
    }

    data class RemoteBundle(
        val profile: Profile?,
        val entries: List<DailyEntry>,
        val savedVerses: List<SavedVerseRecord>,
        val exploredSituations: List<ExploredSituationRecord>
    )
}

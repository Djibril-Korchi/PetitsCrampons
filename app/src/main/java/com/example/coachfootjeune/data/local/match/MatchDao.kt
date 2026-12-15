package com.example.coachfootjeune.data.local.match

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.coachfootjeune.domain.model.Match
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Transaction
    @Query("SELECT * FROM matches ORDER BY date DESC")
    fun observeMatchesWithEvents(): Flow<List<MatchWithEvents>>

    @Transaction
    @Query("SELECT * FROM matches WHERE id = :matchId")
    fun observeMatchWithEvents(matchId: String): Flow<MatchWithEvents?>

    @Query("SELECT id FROM matches")
    suspend fun getMatchIds(): List<String>

    @Upsert
    suspend fun upsertMatches(matches: List<MatchEntity>)

    @Upsert
    suspend fun upsertEvents(events: List<MatchEventEntity>)

    @Transaction
    suspend fun upsertMatchesWithEvents(matches: List<MatchEntity>, events: List<MatchEventEntity>) {
        upsertMatches(matches)
        upsertEvents(events)
    }

    @Query("INSERT OR IGNORE INTO matches (id, date, adversaire, format, scoreEquipe, scoreAdversaire) VALUES (:id, :date, :adversaire, :format, :scoreEquipe, :scoreAdversaire)")
    suspend fun insertMatch(id: String, date: String, adversaire: String, format: String, scoreEquipe: Int, scoreAdversaire: Int)

    @Query("INSERT OR IGNORE INTO event_annotations (eventId, estEpingle, note) VALUES (:eventId, 0, NULL)")
    suspend fun insertAnnotationIfAbsent(eventId: String)

    @Query("UPDATE event_annotations SET estEpingle = :pinned WHERE eventId = :eventId")
    suspend fun updateAnnotationPinned(eventId: String, pinned: Boolean)

    @Query("UPDATE event_annotations SET note = :note WHERE eventId = :eventId")
    suspend fun updateAnnotationNote(eventId: String, note: String?)

    @Transaction
    suspend fun setAnnotationPinned(eventId: String, pinned: Boolean) {
        insertAnnotationIfAbsent(eventId)
        updateAnnotationPinned(eventId, pinned)
    }

    @Transaction
    suspend fun setAnnotationNote(eventId: String, note: String?) {
        insertAnnotationIfAbsent(eventId)
        updateAnnotationNote(eventId, note)
    }
}

package com.example.coachfootjeune.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Transaction
    @Query("SELECT * FROM matches ORDER BY date DESC")
    fun observeMatchesWithEvents(): Flow<List<MatchWithEvents>>

    @Transaction
    @Query("SELECT * FROM matches WHERE id = :matchId")
    fun observeMatchWithEvents(matchId: String): Flow<MatchWithEvents?>

    @Upsert
    suspend fun upsertMatches(matches: List<MatchEntity>)

    @Upsert
    suspend fun upsertEvents(events: List<MatchEventEntity>)

    @Query("SELECT * FROM event_annotations WHERE eventId = :eventId")
    suspend fun getAnnotation(eventId: String): EventAnnotationEntity?

    @Upsert
    suspend fun upsertAnnotation(annotation: EventAnnotationEntity)
}

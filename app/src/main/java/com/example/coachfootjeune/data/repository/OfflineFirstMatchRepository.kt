package com.example.coachfootjeune.data.repository

import com.example.coachfootjeune.data.local.MatchDao
import com.example.coachfootjeune.data.local.toDomain
import com.example.coachfootjeune.data.local.toEntity
import com.example.coachfootjeune.data.network.MatchRemoteDataSource
import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineFirstMatchRepository(
    private val dao: MatchDao,
    private val remote: MatchRemoteDataSource,
) : MatchRepository {

    override val matches: Flow<List<Match>> =
        dao.observeMatchesWithEvents().map { rows -> rows.map { it.toDomain() } }

    override fun observeMatch(matchId: String): Flow<Match?> =
        dao.observeMatchWithEvents(matchId).map { it?.toDomain() }

    override suspend fun refresh() {
        val fetched = remote.fetchMatches()
        dao.upsertMatchesWithEvents(
            matches = fetched.map { it.toEntity() },
            events = fetched.flatMap { match -> match.evenements.map { it.toEntity() } },
        )
    }

    override suspend fun setEventPinned(eventId: String, pinned: Boolean) {
        dao.setAnnotationPinned(eventId, pinned)
    }

    override suspend fun setEventNote(eventId: String, note: String?) {
        dao.setAnnotationNote(eventId, note)
    }
}

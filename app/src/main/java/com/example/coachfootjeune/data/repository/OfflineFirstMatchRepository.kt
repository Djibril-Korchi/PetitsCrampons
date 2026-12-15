package com.example.coachfootjeune.data.repository

import com.example.coachfootjeune.data.local.match.MatchDao
import com.example.coachfootjeune.data.local.SyncStateStore
import com.example.coachfootjeune.data.local.match.MatchEventEntity
import com.example.coachfootjeune.data.local.match.toDomain
import com.example.coachfootjeune.data.local.match.toEntity
import com.example.coachfootjeune.data.network.MatchRemoteDataSource
import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.EventType
import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.model.MatchEvent
import com.example.coachfootjeune.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.Instant
import java.util.UUID

class OfflineFirstMatchRepository(
    private val dao: MatchDao,
    private val remote: MatchRemoteDataSource,
    private val syncState: SyncStateStore,
    private val clock: Clock = Clock.systemUTC(),
) : MatchRepository {

    override val matches: Flow<List<Match>> =
        dao.observeMatchesWithEvents().map { rows -> rows.map { it.toDomain() } }

    override fun observeMatch(matchId: String): Flow<Match?> =
        dao.observeMatchWithEvents(matchId).map { it?.toDomain() }

    override suspend fun refresh() {
        val startedAt = Instant.now(clock)
        val lastSyncAt = syncState.lastSyncAt()
        val knownIds = dao.getMatchIds().toSet()
        val fetched = remote.fetchMatches().map { header ->
            val since = lastSyncAt.takeIf { header.id in knownIds }
            remote.fetchMatch(header.id, since) ?: header
        }
        dao.upsertMatchesWithEvents(
            matches = fetched.map { it.toEntity() },
            events = fetched.flatMap { match -> match.evenements.map { it.toEntity() } },
        )
        syncState.setLastSyncAt(startedAt)
    }

    override suspend fun setEventPinned(eventId: String, pinned: Boolean) {
        dao.setAnnotationPinned(eventId, pinned)
    }

    override suspend fun setEventNote(eventId: String, note: String?) {
        dao.setAnnotationNote(eventId, note)
    }

    override suspend fun insertMatch(match: Match) {
        dao.insertMatch(match.id, match.date.toString(), match.adversaire, match.format.toString(), match.scoreEquipe, match.scoreAdversaire)

        val events = match.evenements.mapIndexed { index, e ->
            MatchEventEntity(
                id = UUID.randomUUID().toString(),
                matchId = e.matchId,
                minute = e.minute,
                type = e.type.toString(),
                equipe = e.equipe.toString(),
                joueurId = e.joueurId,
                commentaire = e.commentaire
            )
        }

        dao.upsertEvents(events)
    }
}

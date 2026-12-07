package com.example.coachfootjeune.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val matchDateFormatter = DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRENCH)

@Composable
fun HistoryRoute(
    onOpenMatch: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(state = state, onOpenMatch = onOpenMatch, onRetry = viewModel::refresh, modifier = modifier)
}

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onOpenMatch: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = pluralStringResource(R.plurals.history_match_count, state.matches.size, state.matches.size),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = Dimens.spacingLarge, vertical = Dimens.spacingSmall),
        )
        if (state.error != null && state.matches.isNotEmpty()) {
            HistoryErrorBanner(onRetry = onRetry)
        }
        when {
            state.matches.isNotEmpty() -> HistoryList(matches = state.matches, onOpenMatch = onOpenMatch)
            state.loading -> HistoryLoading()
            state.error != null -> HistoryErrorContent(onRetry = onRetry)
            else -> HistoryMessage(text = stringResource(R.string.history_empty))
        }
    }
}

@Composable
private fun HistoryList(matches: List<Match>, onOpenMatch: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = Dimens.spacingLarge, vertical = Dimens.spacingSmall),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
    ) {
        items(matches, key = { it.id }) { match ->
            MatchCard(match = match, onClick = { onOpenMatch(match.id) })
        }
    }
}

@Composable
private fun MatchCard(match: Match, onClick: () -> Unit) {
    val date = match.date.format(matchDateFormatter).replaceFirstChar { it.titlecase(Locale.FRENCH) }
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.minTouchTarget)) {
        Column(modifier = Modifier.padding(Dimens.spacingMedium)) {
            Text(
                text = stringResource(R.string.history_match_title, date, match.adversaire),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(
                    R.string.history_match_summary,
                    stringResource(R.string.history_match_score, match.scoreEquipe, match.scoreAdversaire),
                    pluralStringResource(R.plurals.history_event_count, match.evenements.size, match.evenements.size),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun HistoryErrorBanner(onRetry: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.spacingLarge),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.history_error_load),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onRetry, modifier = Modifier.heightIn(min = Dimens.minTouchTarget)) {
            Text(stringResource(R.string.history_retry))
        }
    }
}

@Composable
private fun HistoryLoading() {
    val description = stringResource(R.string.history_loading)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = description })
    }
}

@Composable
private fun HistoryErrorContent(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.history_error_load),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
        )
        Button(onClick = onRetry, modifier = Modifier.heightIn(min = Dimens.minTouchTarget)) {
            Text(stringResource(R.string.history_retry))
        }
    }
}

@Composable
private fun HistoryMessage(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

private val previewMatches = listOf(
    Match(id = "m-1", date = LocalDate.of(2026, 10, 31), adversaire = "FC Voisins", scoreEquipe = 2, scoreAdversaire = 1),
    Match(id = "m-2", date = LocalDate.of(2026, 10, 24), adversaire = "AS Plaine"),
)

@Preview(showBackground = true)
@Composable
private fun HistoryScreenPreview() {
    CoachFootJeuneTheme {
        HistoryScreen(state = HistoryUiState(matches = previewMatches), onOpenMatch = {}, onRetry = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryScreenErrorPreview() {
    CoachFootJeuneTheme {
        HistoryScreen(state = HistoryUiState(error = HistoryError.CHARGEMENT), onOpenMatch = {}, onRetry = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryScreenEmptyPreview() {
    CoachFootJeuneTheme {
        HistoryScreen(state = HistoryUiState(), onOpenMatch = {}, onRetry = {})
    }
}

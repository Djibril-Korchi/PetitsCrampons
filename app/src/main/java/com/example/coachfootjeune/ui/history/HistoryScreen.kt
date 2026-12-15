package com.example.coachfootjeune.ui.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.ui.commun.TitreSection
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens
import java.time.LocalDate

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
        TitreSection(
            texte = pluralStringResource(R.plurals.history_match_count, state.matches.size, state.matches.size),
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
        contentPadding = PaddingValues(horizontal = Dimens.spacingMedium, vertical = Dimens.spacingSmall),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
    ) {
        items(matches, key = { it.id }) { match ->
            MatchCard(match = match, onClick = { onOpenMatch(match.id) })
        }
    }
}

@Composable
private fun MatchCard(match: Match, onClick: () -> Unit) {
    val date = formatMatchDate(match.date)
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(Dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.largeTouchTarget),
    ) {
        Row(
            modifier = Modifier.padding(start = Dimens.spacingMedium, top = Dimens.spacingMedium, bottom = Dimens.spacingMedium, end = Dimens.spacingSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.spacingXSmall)) {
                Text(
                    text = date.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = match.adversaire,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = pluralStringResource(R.plurals.history_event_count, match.evenements.size, match.evenements.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PastilleScore(scoreEquipe = match.scoreEquipe, scoreAdversaire = match.scoreAdversaire)
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PastilleScore(scoreEquipe: Int, scoreAdversaire: Int) {
    val (fond, texte) = when {
        scoreEquipe > scoreAdversaire -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        scoreEquipe < scoreAdversaire -> MaterialTheme.colorScheme.inverseSurface to MaterialTheme.colorScheme.inverseOnSurface
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurface
    }
    PastilleCouleur(fond = fond, texte = texte) {
        Text(
            text = stringResource(R.string.history_match_score, scoreEquipe, scoreAdversaire),
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
private fun PastilleCouleur(fond: Color, texte: Color, content: @Composable () -> Unit) {
    Surface(color = fond, contentColor = texte, shape = MaterialTheme.shapes.medium) {
        Box(modifier = Modifier.padding(horizontal = Dimens.spacingMedium, vertical = Dimens.spacingSmall)) {
            content()
        }
    }
}

@Composable
private fun HistoryErrorBanner(onRetry: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.spacingMedium),
    ) {
        Row(
            modifier = Modifier.padding(start = Dimens.spacingMedium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
        ) {
            Icon(Icons.Default.CloudOff, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
            Text(
                text = stringResource(R.string.history_error_load),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onRetry, modifier = Modifier.heightIn(min = Dimens.minTouchTarget)) {
                Text(stringResource(R.string.history_retry), color = MaterialTheme.colorScheme.onErrorContainer)
            }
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
        modifier = Modifier.fillMaxSize().padding(Dimens.spacingLarge),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            Icons.Default.CloudOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(Dimens.logoSmall),
        )
        Text(
            text = stringResource(R.string.history_error_load),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onRetry,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.heightIn(min = Dimens.minTouchTarget),
        ) {
            Text(stringResource(R.string.history_retry))
        }
    }
}

@Composable
private fun HistoryMessage(text: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(Dimens.spacingLarge),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            Icons.AutoMirrored.Outlined.EventNote,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(Dimens.logoSmall),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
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

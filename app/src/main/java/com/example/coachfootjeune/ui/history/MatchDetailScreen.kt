package com.example.coachfootjeune.ui.history

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.EventType
import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.model.MatchEvent
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens
import java.time.LocalDate

private val minuteColumnWidth = 44.dp
private val dotSize = 14.dp
private val lineWidth = 2.dp

@Composable
fun MatchDetailRoute(
    onBack: () -> Unit,
    onOpenReview: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MatchDetailViewModel = viewModel(factory = MatchDetailViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MatchDetailScreen(
        state = state,
        onBack = onBack,
        onOpenReview = onOpenReview,
        onSelectFiltreType = viewModel::selectFiltreType,
        onSelectFiltreJoueur = viewModel::selectFiltreJoueur,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    state: MatchDetailUiState,
    onBack: () -> Unit,
    onOpenReview: (String) -> Unit,
    onSelectFiltreType: (FiltreType) -> Unit,
    onSelectFiltreJoueur: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        bottomBar = {
            val match = state.match
            if (match != null && match.evenements.isNotEmpty()) {
                Button(
                    onClick = { onOpenReview(match.id) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = Dimens.spacingLarge, vertical = Dimens.spacingSmall)
                        .heightIn(min = Dimens.minTouchTarget),
                ) {
                    Icon(Icons.Default.Slideshow, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
                    Text(
                        stringResource(R.string.review_open),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = Dimens.spacingSmall),
                    )
                }
            }
        },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                title = { state.match?.let { MatchDetailHeader(match = it) } },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.match_detail_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            val match = state.match
            if (match != null && match.evenements.isNotEmpty()) {
                FilterBar(
                    filtreType = state.filtreType,
                    filtreJoueurId = state.filtreJoueurId,
                    joueurs = state.joueursFiltrables,
                    onSelectFiltreType = onSelectFiltreType,
                    onSelectFiltreJoueur = onSelectFiltreJoueur,
                )
            }
            when {
                match != null && state.timeline.isNotEmpty() -> Timeline(items = state.timeline)
                match != null && match.evenements.isNotEmpty() ->
                    DetailMessage(text = stringResource(R.string.match_detail_filter_empty))
                match != null -> DetailMessage(text = stringResource(R.string.match_detail_empty))
                state.loading -> DetailLoading()
                state.error == MatchDetailError.INTROUVABLE ->
                    DetailMessage(text = stringResource(R.string.match_detail_not_found))
                else -> DetailMessage(
                    text = stringResource(R.string.match_detail_error_load),
                    isError = true,
                )
            }
        }
    }
}

@Composable
private fun FilterBar(
    filtreType: FiltreType,
    filtreJoueurId: String?,
    joueurs: List<JoueurFiltrable>,
    onSelectFiltreType: (FiltreType) -> Unit,
    onSelectFiltreJoueur: (String?) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = Dimens.spacingMedium, vertical = Dimens.spacingXSmall),
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
    ) {
        FiltreType.entries.forEach { type ->
            FilterChip(
                selected = type == filtreType,
                onClick = { onSelectFiltreType(type) },
                label = { Text(stringResource(filtreLabel(type)), style = MaterialTheme.typography.labelLarge) },
                shape = MaterialTheme.shapes.medium,
            )
        }
        if (joueurs.isNotEmpty()) {
            PlayerFilterChip(joueurs = joueurs, filtreJoueurId = filtreJoueurId, onSelectFiltreJoueur = onSelectFiltreJoueur)
        }
    }
}

@Composable
private fun PlayerFilterChip(
    joueurs: List<JoueurFiltrable>,
    filtreJoueurId: String?,
    onSelectFiltreJoueur: (String?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selection = joueurs.firstOrNull { it.id == filtreJoueurId }
    Box {
        FilterChip(
            selected = selection != null,
            onClick = { expanded = true },
            label = { Text(selection?.nom ?: stringResource(R.string.filter_joueur), style = MaterialTheme.typography.labelLarge) },
            shape = MaterialTheme.shapes.medium,
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.filter_tous_joueurs)) },
                onClick = {
                    onSelectFiltreJoueur(null)
                    expanded = false
                },
            )
            joueurs.forEach { joueur ->
                DropdownMenuItem(
                    text = { Text(joueur.nom) },
                    onClick = {
                        onSelectFiltreJoueur(joueur.id)
                        expanded = false
                    },
                )
            }
        }
    }
}

@StringRes
private fun filtreLabel(type: FiltreType): Int = when (type) {
    FiltreType.TOUT -> R.string.filter_tout
    FiltreType.BUTS -> R.string.filter_buts
    FiltreType.FAUTES -> R.string.filter_fautes
    FiltreType.CHANGEMENTS -> R.string.filter_changements
    FiltreType.BLESSURES -> R.string.filter_blessures
}

@Composable
private fun MatchDetailHeader(match: Match) {
    Column {
        Text(
            text = stringResource(R.string.match_detail_title, match.adversaire, match.scoreEquipe, match.scoreAdversaire),
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = stringResource(
                R.string.history_match_summary,
                formatMatchDate(match.date),
                pluralStringResource(R.plurals.history_event_count, match.evenements.size, match.evenements.size),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Timeline(items: List<TimelineItem>) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = Dimens.spacingMedium, vertical = Dimens.spacingMedium),
    ) {
        items(items, key = { it.eventId }) { item ->
            TimelineRow(item = item, isLast = item == items.last())
        }
    }
}

@Composable
private fun TimelineRow(item: TimelineItem, isLast: Boolean) {
    val isHighlight = item.type == EventType.BUT
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
    ) {
        Text(
            text = stringResource(R.string.match_detail_minute, item.minute),
            style = MaterialTheme.typography.titleSmall,
            color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            modifier = Modifier.width(minuteColumnWidth).padding(top = 1.dp),
        )
        Box(modifier = Modifier.width(dotSize).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(lineWidth)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
            }
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(dotSize)
                    .background(
                        color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = CircleShape,
                    )
                    .border(
                        width = lineWidth,
                        color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        shape = CircleShape,
                    ),
            )
        }
        Column(
            modifier = Modifier.weight(1f).padding(start = Dimens.spacingXSmall, bottom = Dimens.spacingLarge),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = timelineTitle(item),
                style = MaterialTheme.typography.titleMedium,
                color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            timelineScore(item)?.let {
                Text(text = it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            }
            item.commentaire?.let {
                Text(text = it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            annotationText(item)?.let {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.padding(top = Dimens.spacingXSmall),
                ) {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = Dimens.spacingSmall, vertical = Dimens.spacingXSmall),
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailLoading() {
    val description = stringResource(R.string.match_detail_loading)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = description })
    }
}

@Composable
private fun DetailMessage(text: String, isError: Boolean = false) {
    Box(modifier = Modifier.fillMaxSize().padding(Dimens.spacingLarge), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private val previewMatch = Match(
    id = "m-2026-10-31",
    date = LocalDate.of(2026, 10, 31),
    adversaire = "FC Voisins",
    scoreEquipe = 2,
    scoreAdversaire = 1,
)

private val previewTimeline = listOf(
    TimelineItem("e1", 3, EventType.BUT, adverse = false, joueurNom = "Léo", scoreEquipe = 1, scoreAdversaire = 0),
    TimelineItem("e2", 9, EventType.FAUTE, adverse = false, joueurNom = "Adam", commentaire = "Coup franc adverse"),
    TimelineItem("e3", 18, EventType.BUT_ADVERSE, adverse = true, scoreEquipe = 1, scoreAdversaire = 1),
    TimelineItem("e4", 21, EventType.CHANGEMENT, adverse = false, joueurNom = "Sami", commentaire = "Remplace Léo"),
    TimelineItem("e5", 27, EventType.BUT, adverse = false, joueurNom = "Inès", scoreEquipe = 2, scoreAdversaire = 1),
)

private val previewEvents = previewTimeline.map {
    MatchEvent(id = it.eventId, matchId = previewMatch.id, minute = it.minute, type = it.type)
}

@Preview(showBackground = true)
@Composable
private fun MatchDetailScreenPreview() {
    CoachFootJeuneTheme {
        MatchDetailScreen(
            state = MatchDetailUiState(
                match = previewMatch.copy(evenements = previewEvents),
                timeline = previewTimeline,
                joueursFiltrables = listOf(JoueurFiltrable("p-7", "Léo"), JoueurFiltrable("p-8", "Inès")),
            ),
            onBack = {},
            onOpenReview = {},
            onSelectFiltreType = {},
            onSelectFiltreJoueur = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MatchDetailScreenNotFoundPreview() {
    CoachFootJeuneTheme {
        MatchDetailScreen(
            state = MatchDetailUiState(error = MatchDetailError.INTROUVABLE),
            onBack = {},
            onOpenReview = {},
            onSelectFiltreType = {},
            onSelectFiltreJoueur = {},
        )
    }
}

package com.example.coachfootjeune.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.EventType
import com.example.coachfootjeune.domain.model.Match
import com.example.coachfootjeune.domain.usecase.SetEventNoteUseCase
import com.example.coachfootjeune.ui.commun.CarteSection
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun ReviewRoute(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReviewViewModel = viewModel(factory = ReviewViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ReviewScreen(
        state = state,
        onClose = onClose,
        onSetPinned = viewModel::setPinned,
        onSaveNote = viewModel::saveNote,
        onSetSeulementEpingles = viewModel::setSeulementEpingles,
        onErrorShown = viewModel::onErrorShown,
        modifier = modifier,
    )
}

@Composable
fun ReviewScreen(
    state: ReviewUiState,
    onClose: () -> Unit,
    onSetPinned: (String, Boolean) -> Unit,
    onSaveNote: (String, String) -> Unit,
    onSetSeulementEpingles: (Boolean) -> Unit,
    onErrorShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    KeepScreenOn()
    val snackbarHostState = remember { SnackbarHostState() }
    val saveErrorMessage = stringResource(R.string.review_error_save)
    LaunchedEffect(state.error) {
        if (state.error == ReviewError.ENREGISTREMENT) {
            snackbarHostState.showSnackbar(saveErrorMessage)
            onErrorShown()
        }
    }
    var noteEventId by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            ReviewTopBar(state = state, onClose = onClose, onSetSeulementEpingles = onSetSeulementEpingles)
            val match = state.match
            when {
                match != null && state.items.isNotEmpty() -> key(state.seulementEpingles) {
                    ReviewPager(
                        items = state.items,
                        onSetPinned = onSetPinned,
                        onEditNote = { noteEventId = it },
                    )
                }
                match != null -> ReviewMessage(
                    text = stringResource(
                        if (state.seulementEpingles) R.string.review_no_pinned else R.string.match_detail_empty,
                    ),
                )
                state.loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val description = stringResource(R.string.match_detail_loading)
                    CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = description })
                }
                state.error == ReviewError.INTROUVABLE -> ReviewMessage(text = stringResource(R.string.match_detail_not_found))
                else -> ReviewMessage(text = stringResource(R.string.match_detail_error_load))
            }
        }
    }

    val editedItem = state.items.firstOrNull { it.eventId == noteEventId }
    if (editedItem != null) {
        NoteDialog(
            initialNote = editedItem.noteCoach.orEmpty(),
            onDismiss = { noteEventId = null },
            onSave = { note ->
                onSaveNote(editedItem.eventId, note)
                noteEventId = null
            },
        )
    }
}

@Composable
private fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}

@Composable
private fun ReviewTopBar(
    state: ReviewUiState,
    onClose: () -> Unit,
    onSetSeulementEpingles: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.spacingSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
    ) {
        IconButton(onClick = onClose) {
            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.review_close))
        }
        val match = state.match
        Text(
            text = match?.let {
                stringResource(R.string.match_detail_title, it.adversaire, it.scoreEquipe, it.scoreAdversaire)
            }.orEmpty(),
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (match != null) {
            FilterChip(
                selected = state.seulementEpingles,
                onClick = { onSetSeulementEpingles(!state.seulementEpingles) },
                label = { Text(stringResource(R.string.review_pinned_only, state.nombreEpingles)) },
                leadingIcon = { Icon(Icons.Default.PushPin, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall)) },
                shape = MaterialTheme.shapes.medium,
            )
        }
    }
}

@Composable
private fun ReviewPager(
    items: List<TimelineItem>,
    onSetPinned: (String, Boolean) -> Unit,
    onEditNote: (String) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { items.size })
    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            key = { items[it].eventId },
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { page ->
            ReviewEventPage(item = items[page])
        }
        val current = items.getOrNull(pagerState.currentPage)
        if (current != null) {
            ReviewActions(item = current, onSetPinned = onSetPinned, onEditNote = onEditNote)
        }
        ReviewNavigation(pagerState = pagerState, pageCount = items.size)
    }
}

@Composable
private fun ReviewEventPage(item: TimelineItem) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.spacingLarge)
            .semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            Text(
                text = stringResource(R.string.match_detail_minute, item.minute),
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.padding(horizontal = Dimens.spacingLarge, vertical = Dimens.spacingSmall),
            )
        }
        Text(text = timelineTitle(item), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        timelineScore(item)?.let {
            Text(text = it, style = MaterialTheme.typography.displaySmall)
        }
        item.commentaire?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        annotationText(item)?.let {
            CarteSection {
                Text(
                    text = it,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun ReviewActions(
    item: TimelineItem,
    onSetPinned: (String, Boolean) -> Unit,
    onEditNote: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.spacingLarge),
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
    ) {
        FilledTonalButton(
            onClick = { onSetPinned(item.eventId, !item.estEpingle) },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.weight(1f).heightIn(min = Dimens.minTouchTarget),
        ) {
            Icon(
                imageVector = if (item.estEpingle) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                contentDescription = null,
                modifier = Modifier.size(Dimens.iconSmall),
            )
            Text(
                text = stringResource(if (item.estEpingle) R.string.review_unpin else R.string.review_pin),
                modifier = Modifier.padding(start = Dimens.spacingSmall),
            )
        }
        OutlinedButton(
            onClick = { onEditNote(item.eventId) },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.weight(1f).heightIn(min = Dimens.minTouchTarget),
        ) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
            Text(
                text = stringResource(if (item.noteCoach == null) R.string.review_note_add else R.string.review_note_edit),
                modifier = Modifier.padding(start = Dimens.spacingSmall),
            )
        }
    }
}

@Composable
private fun ReviewNavigation(pagerState: PagerState, pageCount: Int) {
    val scope = rememberCoroutineScope()
    val page = pagerState.currentPage
    Row(
        modifier = Modifier.fillMaxWidth().padding(Dimens.spacingSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(
            onClick = { scope.launch { pagerState.animateScrollToPage(page - 1) } },
            enabled = page > 0,
            modifier = Modifier.size(Dimens.minTouchTarget),
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.review_previous))
        }
        Text(
            text = stringResource(R.string.review_position, page + 1, pageCount),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        IconButton(
            onClick = { scope.launch { pagerState.animateScrollToPage(page + 1) } },
            enabled = page < pageCount - 1,
            modifier = Modifier.size(Dimens.minTouchTarget),
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = stringResource(R.string.review_next))
        }
    }
}

@Composable
private fun NoteDialog(initialNote: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var note by rememberSaveable { mutableStateOf(initialNote) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.review_note_title)) },
        text = {
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(SetEventNoteUseCase.NOTE_MAX_LENGTH) },
                label = { Text(stringResource(R.string.review_note_label)) },
                supportingText = {
                    Text(stringResource(R.string.review_note_counter, note.length, SetEventNoteUseCase.NOTE_MAX_LENGTH))
                },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            Button(onClick = { onSave(note) }) { Text(stringResource(R.string.review_note_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.review_note_cancel)) }
        },
    )
}

@Composable
private fun ReviewMessage(text: String) {
    Box(modifier = Modifier.fillMaxSize().padding(Dimens.spacingLarge), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private val previewReviewMatch = Match(
    id = "m-2026-10-31",
    date = LocalDate.of(2026, 10, 31),
    adversaire = "FC Voisins",
    scoreEquipe = 2,
    scoreAdversaire = 1,
)

@Preview(showBackground = true)
@Composable
private fun ReviewScreenPreview() {
    CoachFootJeuneTheme {
        ReviewScreen(
            state = ReviewUiState(
                match = previewReviewMatch,
                items = listOf(
                    TimelineItem(
                        eventId = "e1",
                        minute = 12,
                        type = EventType.FAUTE,
                        adverse = false,
                        joueurNom = "Tom",
                        commentaire = "Tacle en retard",
                        estEpingle = true,
                        noteCoach = "Rester debout sur le tacle",
                    ),
                ),
                nombreEpingles = 1,
            ),
            onClose = {},
            onSetPinned = { _, _ -> },
            onSaveNote = { _, _ -> },
            onSetSeulementEpingles = {},
            onErrorShown = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ReviewScreenNoPinnedPreview() {
    CoachFootJeuneTheme {
        ReviewScreen(
            state = ReviewUiState(match = previewReviewMatch, seulementEpingles = true),
            onClose = {},
            onSetPinned = { _, _ -> },
            onSaveNote = { _, _ -> },
            onSetSeulementEpingles = {},
            onErrorShown = {},
        )
    }
}

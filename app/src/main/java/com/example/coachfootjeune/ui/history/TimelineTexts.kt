package com.example.coachfootjeune.ui.history

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.EventType

@Composable
fun timelineTitle(item: TimelineItem): String {
    val label = stringResource(eventLabel(item.type, item.adverse))
    return item.joueurNom?.let { stringResource(R.string.match_detail_event_with_player, label, it) } ?: label
}

@Composable
fun timelineScore(item: TimelineItem): String? {
    val nous = item.scoreEquipe ?: return null
    val eux = item.scoreAdversaire ?: return null
    return if (item.type == EventType.BUT) {
        stringResource(R.string.match_detail_score_nous, nous, eux)
    } else {
        stringResource(R.string.history_match_score, nous, eux)
    }
}

@Composable
fun annotationText(item: TimelineItem): String? = when {
    item.estEpingle && item.noteCoach != null -> stringResource(R.string.annotation_pinned_note, item.noteCoach)
    item.estEpingle -> stringResource(R.string.annotation_pinned)
    else -> item.noteCoach
}

@StringRes
fun eventLabel(type: EventType, adverse: Boolean): Int = when (type) {
    EventType.BUT -> R.string.event_but
    EventType.BUT_ADVERSE -> R.string.event_but_adverse
    EventType.FAUTE -> if (adverse) R.string.event_faute_adverse else R.string.event_faute
    EventType.CHANGEMENT -> if (adverse) R.string.event_changement_adverse else R.string.event_changement
    EventType.BLESSURE -> if (adverse) R.string.event_blessure_adverse else R.string.event_blessure
    EventType.DEBUT_PERIODE -> R.string.event_debut_periode
    EventType.FIN_PERIODE -> R.string.event_fin_periode
}

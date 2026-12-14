package com.example.coachfootjeune.ui.composition

import com.example.coachfootjeune.domain.model.Composition
import com.example.coachfootjeune.domain.model.Dispositif
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Player

enum class AvertissementComposition { GARDIEN_NON_GARDIEN, INCOMPLETE }

data class EmplacementUi(
    val index: Int,
    val joueur: Player? = null,
) {
    val estPosteGardien: Boolean
        get() = index == Composition.INDEX_GARDIEN
}

data class CompositionUiState(
    val dispositif: Dispositif = Dispositif.parDefaut(MatchFormat.A_CINQ),
    val emplacements: List<EmplacementUi> = List(MatchFormat.A_CINQ.joueursParEquipe) { EmplacementUi(it) },
    val banc: List<Player> = emptyList(),
    val joueurSelectionneId: String? = null,
    val estValidee: Boolean = false,
) {
    val format: MatchFormat
        get() = dispositif.format

    val gardien: Player?
        get() = emplacements.firstOrNull { it.estPosteGardien }?.joueur

    val nombreTitulaires: Int
        get() = emplacements.count { it.joueur != null }

    val joueurSelectionne: Player?
        get() = joueurSelectionneId?.let { id ->
            banc.find { it.id == id } ?: emplacements.firstNotNullOfOrNull { e -> e.joueur?.takeIf { it.id == id } }
        }

    val avertissements: List<AvertissementComposition>
        get() = buildList {
            val gardienPlace = gardien
            if (gardienPlace != null && !gardienPlace.estGardien) add(AvertissementComposition.GARDIEN_NON_GARDIEN)
            if (nombreTitulaires < emplacements.size) add(AvertissementComposition.INCOMPLETE)
        }
}

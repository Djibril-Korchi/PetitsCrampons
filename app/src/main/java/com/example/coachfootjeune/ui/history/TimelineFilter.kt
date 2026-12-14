package com.example.coachfootjeune.ui.history

import com.example.coachfootjeune.domain.model.EventType

enum class FiltreType(private val types: Set<EventType>?) {
    TOUT(null),
    BUTS(setOf(EventType.BUT, EventType.BUT_ADVERSE)),
    FAUTES(setOf(EventType.FAUTE)),
    CHANGEMENTS(setOf(EventType.CHANGEMENT)),
    BLESSURES(setOf(EventType.BLESSURE)),
    ;

    fun accepte(type: EventType): Boolean = types?.contains(type) ?: true
}

data class JoueurFiltrable(val id: String, val nom: String)

fun filterTimeline(items: List<TimelineItem>, filtreType: FiltreType, filtreJoueurId: String?): List<TimelineItem> =
    items.filter { item ->
        filtreType.accepte(item.type) && (filtreJoueurId == null || item.joueurId == filtreJoueurId)
    }

fun joueursFiltrables(items: List<TimelineItem>): List<JoueurFiltrable> =
    items.mapNotNull { item ->
        val id = item.joueurId ?: return@mapNotNull null
        val nom = item.joueurNom ?: return@mapNotNull null
        JoueurFiltrable(id, nom)
    }
        .distinctBy { it.id }
        .sortedBy { it.nom }

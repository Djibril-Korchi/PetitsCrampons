package com.example.coachfootjeune.domain.model

/**
 * Composition d'équipe : un emplacement par joueur du format (id du joueur, ou null si vide).
 * L'emplacement [INDEX_GARDIEN] est celui du gardien, les suivants suivent les lignes du [dispositif].
 */
data class Composition(
    val dispositif: Dispositif = Dispositif.parDefaut(MatchFormat.A_CINQ),
    val emplacements: List<String?> = List(dispositif.format.joueursParEquipe) { null },
) {
    val format: MatchFormat
        get() = dispositif.format

    val titulaires: List<String>
        get() = emplacements.filterNotNull()

    val gardienId: String?
        get() = emplacements.getOrNull(INDEX_GARDIEN)

    val estComplete: Boolean
        get() = emplacements.none { it == null }

    fun indexDe(joueurId: String): Int = emplacements.indexOf(joueurId)

    /** Place le joueur sur l'emplacement. S'il était déjà sur le terrain, il échange sa place avec l'occupant ; sinon l'occupant retourne au banc. */
    fun placer(joueurId: String, index: Int): Composition {
        if (index !in emplacements.indices) return this
        val source = indexDe(joueurId)
        if (source == index) return this
        val occupant = emplacements[index]
        val nouveaux = emplacements.toMutableList()
        nouveaux[index] = joueurId
        if (source >= 0) nouveaux[source] = occupant
        return copy(emplacements = nouveaux)
    }

    fun retirer(joueurId: String): Composition =
        copy(emplacements = emplacements.map { if (it == joueurId) null else it })

    /** Change de format en gardant les premiers emplacements (dont le gardien) ; les joueurs en trop retournent au banc. */
    fun avecFormat(nouveauFormat: MatchFormat): Composition =
        if (nouveauFormat == format) this else avecDispositif(Dispositif.parDefaut(nouveauFormat))

    /** Change de dispositif : chaque joueur garde son numéro d'emplacement, seule sa position sur le terrain change. */
    fun avecDispositif(nouveauDispositif: Dispositif): Composition =
        Composition(nouveauDispositif, List(nouveauDispositif.format.joueursParEquipe) { emplacements.getOrNull(it) })

    /** Vide les emplacements des joueurs qui ne sont plus disponibles (absents ou archivés). */
    fun limiterA(joueursDisponibles: Set<String>): Composition =
        copy(emplacements = emplacements.map { id -> id?.takeIf { it in joueursDisponibles } })

    companion object {
        const val INDEX_GARDIEN = 0
    }
}

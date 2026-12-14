package com.example.coachfootjeune.ui.match

import com.example.coachfootjeune.domain.model.Equipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BilanTest {

    private val leo = joueursMatchExemple.first { it.prenom == "Léo" }
    private val ines = joueursMatchExemple.first { it.prenom == "Inès" }
    private val sami = joueursMatchExemple.first { it.prenom == "Sami" }

    private fun resultat(numero: Int, buts: List<But>, changements: List<Changement> = emptyList()) =
        ResultatMatch(numeroMatch = numero, adversaire = "Adversaire $numero", buts = buts, changements = changements)

    @Test
    fun `buteurs_severalMatches_countsGoalsPerPlayerSortedDescending`() {
        val resultats = listOf(
            resultat(1, listOf(But(Equipe.NOUS, 3, ines.id), But(Equipe.NOUS, 5, leo.id))),
            resultat(2, listOf(But(Equipe.NOUS, 2, leo.id))),
        )

        val buteurs = resultats.buteurs(joueursMatchExemple)

        assertEquals(listOf("Léo" to 2, "Inès" to 1), buteurs.map { it.joueur.prenom to it.buts })
    }

    @Test
    fun `buteurs_opponentGoalsAndUnknownScorers_ignored`() {
        val resultats = listOf(
            resultat(
                1,
                listOf(But(Equipe.ADVERSAIRE, 1), But(Equipe.NOUS, 2), But(Equipe.NOUS, 4, "p-999")),
            ),
        )

        assertTrue(resultats.buteurs(joueursMatchExemple).isEmpty())
    }

    @Test
    fun `buteurs_noMatch_empty`() {
        assertTrue(emptyList<ResultatMatch>().buteurs(joueursMatchExemple).isEmpty())
    }

    @Test
    fun `changements_severalMatches_concatenatesInOrder`() {
        val premier = Changement(leo, sami, 5, 1)
        val second = Changement(sami, ines, 3, 2)
        val resultats = listOf(resultat(1, emptyList(), listOf(premier)), resultat(2, emptyList(), listOf(second)))

        assertEquals(listOf(premier, second), resultats.changements())
    }

    @Test
    fun `resultatMatch_score_countsGoalsPerTeam`() {
        val resultat = resultat(1, listOf(But(Equipe.NOUS, 1), But(Equipe.NOUS, 2), But(Equipe.ADVERSAIRE, 3)))

        assertEquals(2, resultat.scoreNous)
        assertEquals(1, resultat.scoreAdversaire)
    }
}

package com.example.coachfootjeune.data.repository

import com.example.coachfootjeune.domain.model.Poste
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class InMemoryPlayerRepositoryTest {

    private val repository = InMemoryPlayerRepository()

    @Test
    fun `ajouterJoueur_validNumber_addsPlayerWithNumber`() {
        repository.ajouterJoueur("Zoé", 23, Poste.MILIEU, estGardien = false)

        val ajoute = repository.joueurs.value.last()
        assertEquals("Zoé", ajoute.prenom)
        assertEquals(23, ajoute.numeroMaillot)
        assertEquals("p-13", ajoute.id)
    }

    @Test
    fun `ajouterJoueur_numberZero_ignored`() {
        val avant = repository.joueurs.value

        repository.ajouterJoueur("Zoé", 0, Poste.MILIEU, estGardien = false)

        assertEquals(avant, repository.joueurs.value)
    }

    @Test
    fun `ajouterJoueur_blankFirstName_ignored`() {
        val avant = repository.joueurs.value

        repository.ajouterJoueur("   ", 23, Poste.MILIEU, estGardien = false)

        assertEquals(avant, repository.joueurs.value)
    }

    @Test
    fun `joueursExemple_allPlayers_haveJerseyNumber`() {
        assertFalse(repository.joueurs.value.any { it.numeroMaillot < 1 })
    }
}

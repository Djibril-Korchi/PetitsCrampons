package com.example.coachfootjeune.data.repository

import com.example.coachfootjeune.domain.repository.ErreurAuth
import com.example.coachfootjeune.domain.repository.ResultatAuth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryAuthRepositoryTest {

    private val repository = InMemoryAuthRepository()

    @Test
    fun `connexion_compteDemo_connecteLeCoach`() {
        val resultat = repository.connexion(" COACH@petitcrampon.fr ", InMemoryAuthRepository.MOT_DE_PASSE_DEMO)

        assertTrue(resultat is ResultatAuth.Succes)
        assertEquals(InMemoryAuthRepository.EMAIL_DEMO, repository.coachConnecte.value?.email)
    }

    @Test
    fun `connexion_mauvaisMotDePasse_echoue`() {
        val resultat = repository.connexion(InMemoryAuthRepository.EMAIL_DEMO, "faux")

        assertEquals(ResultatAuth.Echec(ErreurAuth.IDENTIFIANTS_INCORRECTS), resultat)
        assertNull(repository.coachConnecte.value)
    }

    @Test
    fun `connexion_emailInconnu_echoue`() {
        assertEquals(
            ResultatAuth.Echec(ErreurAuth.IDENTIFIANTS_INCORRECTS),
            repository.connexion("inconnu@club.fr", "Secret-123abc"),
        )
    }

    @Test
    fun `inscription_valide_creeLeCompteEtConnecte`() {
        val resultat = repository.inscription("  Karim ", "Karim@Club.fr", "Secret-123abc")

        assertTrue(resultat is ResultatAuth.Succes)
        assertEquals("Karim", repository.coachConnecte.value?.nom)
        assertEquals("karim@club.fr", repository.coachConnecte.value?.email)

        repository.deconnexion()
        assertTrue(repository.connexion("karim@club.fr", "Secret-123abc") is ResultatAuth.Succes)
    }

    @Test
    fun `inscription_emailDejaUtilise_echoue`() {
        assertEquals(
            ResultatAuth.Echec(ErreurAuth.EMAIL_DEJA_UTILISE),
            repository.inscription("Autre", InMemoryAuthRepository.EMAIL_DEMO, "Secret-123abc"),
        )
    }

    @Test
    fun `inscription_saisiesInvalides_echoue`() {
        assertEquals(ResultatAuth.Echec(ErreurAuth.CHAMPS_INCOMPLETS), repository.inscription(" ", "a@b.fr", "Secret-123abc"))
        assertEquals(ResultatAuth.Echec(ErreurAuth.EMAIL_INVALIDE), repository.inscription("Karim", "pas-un-email", "Secret-123abc"))
        assertEquals(ResultatAuth.Echec(ErreurAuth.MOT_DE_PASSE_TROP_FAIBLE), repository.inscription("Karim", "a@b.fr", "123"))
        assertNull(repository.coachConnecte.value)
    }

    @Test
    fun `inscription_emailDejaUtiliseAvecCasseOuEspacesDifferents_echoue`() {
        repository.inscription("Karim", "karim@club.fr", "Secret-123abc")
        repository.deconnexion()

        assertEquals(
            ResultatAuth.Echec(ErreurAuth.EMAIL_DEJA_UTILISE),
            repository.inscription("Autre Karim", "  KARIM@Club.FR ", "Autre-456defg"),
        )
        assertNull(repository.coachConnecte.value)
        assertTrue(repository.emailDejaUtilise(" Karim@club.fr"))
        assertFalse(repository.emailDejaUtilise("autre@club.fr"))
    }

    @Test
    fun `inscription_motDePasseNonConformeCnil_echoue`() {
        listOf("Court-1a", "sansmajuscule-123", "SANSMINUSCULE-123", "SansChiffre-abc", "SansSpecial123abc").forEach {
            assertEquals(it, ResultatAuth.Echec(ErreurAuth.MOT_DE_PASSE_TROP_FAIBLE), repository.inscription("Karim", "k@club.fr", it))
        }
        assertFalse(repository.emailDejaUtilise("k@club.fr"))
    }

    @Test
    fun `deconnexion_retireLeCoachConnecte`() {
        repository.connexion(InMemoryAuthRepository.EMAIL_DEMO, InMemoryAuthRepository.MOT_DE_PASSE_DEMO)
        repository.deconnexion()

        assertNull(repository.coachConnecte.value)
    }
}

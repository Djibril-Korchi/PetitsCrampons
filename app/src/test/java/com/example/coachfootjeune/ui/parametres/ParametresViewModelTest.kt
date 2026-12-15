package com.example.coachfootjeune.ui.parametres

import com.example.coachfootjeune.data.repository.InMemoryParametresRepository
import com.example.coachfootjeune.domain.model.Categorie
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Parametres
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ParametresViewModelTest {

    private val repository = InMemoryParametresRepository()

    private fun createViewModel() = ParametresViewModel(repository)

    @Test
    fun `valeursParDefaut_reprennentCellesDuMatch`() {
        val parametres = repository.parametres.value

        assertEquals(Parametres(), parametres)
        assertEquals(MatchFormat.A_CINQ, parametres.formatParDefaut)
        assertEquals(2, parametres.nombrePeriodes)
        assertEquals(10 * 60_000L, parametres.dureePeriodeMs)
        assertEquals(5 * 60_000L, parametres.intervalleRotationMs)
    }

    @Test
    fun `initial_formulaireReprendLesParametresEnregistresSansErreur`() {
        repository.enregistrer(Parametres(nomEquipe = "Les Crampons", categorie = Categorie.U11, dureePeriodeMinutes = 15))

        val state = createViewModel().uiState.value

        assertEquals("Les Crampons", state.nomEquipe)
        assertEquals(Categorie.U11, state.categorie)
        assertEquals("15", state.dureePeriode)
        assertTrue(state.estValide)
        assertFalse(state.enregistre)
    }

    @Test
    fun `nomVide_afficheUneErreurEtBloqueLEnregistrement`() {
        val viewModel = createViewModel()

        viewModel.changerNomEquipe("   ")
        viewModel.enregistrer()

        val state = viewModel.uiState.value
        assertEquals(ErreurChamp.NOM_VIDE, state.erreurNom)
        assertFalse(state.enregistre)
        assertEquals(Parametres(), repository.parametres.value)
    }

    @Test
    fun `dureePeriode_horsLimitesOuNonNumerique_afficheUneErreur`() {
        val viewModel = createViewModel()

        listOf("0", "46", "abc", "").forEach { saisie ->
            viewModel.changerDureePeriode(saisie)
            assertEquals(saisie, ErreurChamp.MINUTES_HORS_LIMITES, viewModel.uiState.value.erreurDureePeriode)
        }
        listOf("1", "45", " 20 ").forEach { saisie ->
            viewModel.changerDureePeriode(saisie)
            assertNull(saisie, viewModel.uiState.value.erreurDureePeriode)
        }
    }

    @Test
    fun `intervalleRotation_invalide_bloqueLEnregistrement`() {
        val viewModel = createViewModel()

        viewModel.changerIntervalleRotation("90")
        viewModel.enregistrer()

        assertEquals(ErreurChamp.MINUTES_HORS_LIMITES, viewModel.uiState.value.erreurIntervalleRotation)
        assertFalse(viewModel.uiState.value.enregistre)
        assertEquals(Parametres(), repository.parametres.value)
    }

    @Test
    fun `intervalleRotation_superieurOuEgalALaDureeDuMatch_bloqueLEnregistrement`() {
        val viewModel = createViewModel()
        viewModel.changerNombrePeriodes(2)
        viewModel.changerDureePeriode("10")

        listOf("20", "25").forEach { saisie ->
            viewModel.changerIntervalleRotation(saisie)
            assertEquals(saisie, ErreurChamp.ROTATION_TROP_LONGUE, viewModel.uiState.value.erreurIntervalleRotation)
        }
        viewModel.enregistrer()
        assertFalse(viewModel.uiState.value.enregistre)
        assertEquals(Parametres(), repository.parametres.value)

        viewModel.changerIntervalleRotation("19")
        assertNull(viewModel.uiState.value.erreurIntervalleRotation)
    }

    @Test
    fun `reduireLaDureeDuMatch_rendLeRappelInvalide`() {
        val viewModel = createViewModel()
        viewModel.changerIntervalleRotation("8")
        assertNull(viewModel.uiState.value.erreurIntervalleRotation)

        viewModel.changerNombrePeriodes(1)
        viewModel.changerDureePeriode("8")

        assertEquals(ErreurChamp.ROTATION_TROP_LONGUE, viewModel.uiState.value.erreurIntervalleRotation)
        assertFalse(viewModel.uiState.value.estValide)
    }

    @Test
    fun `nombrePeriodes_horsDe1a4_estIgnore`() {
        val viewModel = createViewModel()

        viewModel.changerNombrePeriodes(4)
        viewModel.changerNombrePeriodes(5)
        viewModel.changerNombrePeriodes(0)

        assertEquals(4, viewModel.uiState.value.nombrePeriodes)
    }

    @Test
    fun `enregistrer_valide_metAJourLeRepository`() {
        val viewModel = createViewModel()

        viewModel.changerNomEquipe("  Les Crampons  ")
        viewModel.changerCategorie(Categorie.U11)
        viewModel.changerFormat(MatchFormat.A_HUIT)
        viewModel.changerNombrePeriodes(3)
        viewModel.changerDureePeriode("20")
        viewModel.changerIntervalleRotation("7")
        viewModel.enregistrer()

        assertTrue(viewModel.uiState.value.enregistre)
        assertEquals(
            Parametres(
                nomEquipe = "Les Crampons",
                categorie = Categorie.U11,
                formatParDefaut = MatchFormat.A_HUIT,
                nombrePeriodes = 3,
                dureePeriodeMinutes = 20,
                intervalleRotationMinutes = 7,
            ),
            repository.parametres.value,
        )
    }

    @Test
    fun `modificationApresEnregistrement_effaceLaConfirmation`() {
        val viewModel = createViewModel()
        viewModel.enregistrer()
        assertTrue(viewModel.uiState.value.enregistre)

        viewModel.changerCategorie(Categorie.U13)

        assertFalse(viewModel.uiState.value.enregistre)
    }
}

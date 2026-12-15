package com.example.coachfootjeune.ui.composition

import com.example.coachfootjeune.data.repository.InMemoryCompositionRepository
import com.example.coachfootjeune.domain.model.Dispositif
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.testing.FakePlayerRepository
import com.example.coachfootjeune.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CompositionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val yanis = Player(id = "p-1", prenom = "Yanis", numeroMaillot = 1, postePrefere = Poste.GARDIEN, estGardien = true)
    private val lina = Player(id = "p-2", prenom = "Lina", numeroMaillot = 2, postePrefere = Poste.DEFENSEUR)
    private val leo = Player(id = "p-3", prenom = "Léo", numeroMaillot = 3, postePrefere = Poste.MILIEU)
    private val sami = Player(id = "p-4", prenom = "Sami", numeroMaillot = 4, postePrefere = Poste.ATTAQUANT)
    private val noahAbsent = Player(id = "p-5", prenom = "Noah", numeroMaillot = 5, estPresent = false)
    private val hugoArchive = Player(id = "p-6", prenom = "Hugo", numeroMaillot = 6, estArchive = true)

    private val playerRepository = FakePlayerRepository(listOf(yanis, lina, leo, sami, noahAbsent, hugoArchive))
    private val compositionRepository = InMemoryCompositionRepository()

    private fun TestScope.createViewModel(): CompositionViewModel {
        val viewModel = CompositionViewModel(playerRepository, compositionRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        advanceUntilIdle()
        return viewModel
    }

    private fun CompositionUiState.joueurA(index: Int) = emplacements[index].joueur?.id

    @Test
    fun `initial_banc_contientLesPresentsNonArchives`() = runTest {
        val state = createViewModel().uiState.value

        assertEquals(MatchFormat.A_CINQ, state.format)
        assertEquals(5, state.emplacements.size)
        assertEquals(listOf(yanis, lina, leo, sami), state.banc)
        assertTrue(AvertissementComposition.INCOMPLETE in state.avertissements)
    }

    @Test
    fun `placer_depuisLeBanc_occupeLEmplacementEtQuitteLeBanc`() = runTest {
        val viewModel = createViewModel()

        viewModel.placer(lina.id, 2)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(lina.id, state.joueurA(2))
        assertFalse(lina in state.banc)
    }

    @Test
    fun `placer_surEmplacementOccupeDepuisLeBanc_renvoieLOccupantAuBanc`() = runTest {
        val viewModel = createViewModel()
        viewModel.placer(lina.id, 2)

        viewModel.placer(leo.id, 2)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(leo.id, state.joueurA(2))
        assertTrue(lina in state.banc)
    }

    @Test
    fun `placer_entreDeuxEmplacements_echangeLesJoueurs`() = runTest {
        val viewModel = createViewModel()
        viewModel.placer(lina.id, 1)
        viewModel.placer(leo.id, 3)

        viewModel.placer(lina.id, 3)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(lina.id, state.joueurA(3))
        assertEquals(leo.id, state.joueurA(1))
    }

    @Test
    fun `placer_versEmplacementVide_libereLAncien`() = runTest {
        val viewModel = createViewModel()
        viewModel.placer(lina.id, 1)

        viewModel.placer(lina.id, 4)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(lina.id, state.joueurA(4))
        assertNull(state.joueurA(1))
    }

    @Test
    fun `retirer_renvoieLeJoueurAuBanc`() = runTest {
        val viewModel = createViewModel()
        viewModel.placer(sami.id, 4)

        viewModel.retirer(sami.id)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.joueurA(4))
        assertTrue(sami in state.banc)
    }

    @Test
    fun `changerFormat_versHuit_gardeLesTitulairesEtAjouteDesPlaces`() = runTest {
        val viewModel = createViewModel()
        viewModel.placer(yanis.id, 0)
        viewModel.placer(sami.id, 4)

        viewModel.changerFormat(MatchFormat.A_HUIT)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(MatchFormat.A_HUIT, state.format)
        assertEquals(8, state.emplacements.size)
        assertEquals(yanis.id, state.joueurA(0))
        assertEquals(sami.id, state.joueurA(4))
    }

    @Test
    fun `changerFormat_versCinq_renvoieLesJoueursEnTropAuBanc`() = runTest {
        val viewModel = createViewModel()
        viewModel.changerFormat(MatchFormat.A_HUIT)
        viewModel.placer(yanis.id, 0)
        viewModel.placer(lina.id, 6)

        viewModel.changerFormat(MatchFormat.A_CINQ)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(5, state.emplacements.size)
        assertEquals(yanis.id, state.joueurA(0))
        assertTrue(lina in state.banc)
    }

    @Test
    fun `changerFormat_choisitLeDispositifParDefautDuFormat`() = runTest {
        val viewModel = createViewModel()
        assertEquals(Dispositif.CINQ_2_1_1, viewModel.uiState.value.dispositif)
        viewModel.changerDispositif(Dispositif.CINQ_3_1)

        viewModel.changerFormat(MatchFormat.A_HUIT)
        advanceUntilIdle()

        assertEquals(Dispositif.parDefaut(MatchFormat.A_HUIT), viewModel.uiState.value.dispositif)
    }

    @Test
    fun `changerFormat_identique_gardeLeDispositif`() = runTest {
        val viewModel = createViewModel()
        viewModel.changerDispositif(Dispositif.CINQ_2_2)

        viewModel.changerFormat(MatchFormat.A_CINQ)
        advanceUntilIdle()

        assertEquals(Dispositif.CINQ_2_2, viewModel.uiState.value.dispositif)
    }

    @Test
    fun `changerDispositif_gardeLesJoueursSurLeursEmplacements`() = runTest {
        val viewModel = createViewModel()
        viewModel.placer(yanis.id, 0)
        viewModel.placer(lina.id, 1)
        viewModel.placer(sami.id, 4)

        viewModel.changerDispositif(Dispositif.CINQ_1_2_1)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(Dispositif.CINQ_1_2_1, state.dispositif)
        assertEquals(listOf(yanis.id, lina.id, null, null, sami.id), state.emplacements.map { it.joueur?.id })
        assertEquals(listOf(leo), state.banc)
    }

    @Test
    fun `valider_enregistreLeDispositif`() = runTest {
        val viewModel = createViewModel()
        viewModel.changerDispositif(Dispositif.CINQ_3_1)

        viewModel.valider()
        advanceUntilIdle()

        assertEquals(Dispositif.CINQ_3_1, compositionRepository.compositionValidee.value?.dispositif)
    }

    @Test
    fun `gardienNonGardien_declencheUnAvertissement`() = runTest {
        val viewModel = createViewModel()

        viewModel.placer(lina.id, 0)
        advanceUntilIdle()

        assertTrue(AvertissementComposition.GARDIEN_NON_GARDIEN in viewModel.uiState.value.avertissements)
    }

    @Test
    fun `clicJoueurPuisClicEmplacement_placeLeJoueur`() = runTest {
        val viewModel = createViewModel()

        viewModel.cliquerJoueurBanc(leo.id)
        advanceUntilIdle()
        assertEquals(leo.id, viewModel.uiState.value.joueurSelectionneId)

        viewModel.cliquerEmplacement(3)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(leo.id, state.joueurA(3))
        assertNull(state.joueurSelectionneId)
    }

    @Test
    fun `clicTitulairePuisClicBanc_retireLeJoueur`() = runTest {
        val viewModel = createViewModel()
        viewModel.placer(leo.id, 3)

        viewModel.cliquerEmplacement(3)
        viewModel.cliquerBanc()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.joueurA(3))
        assertTrue(leo in state.banc)
    }

    @Test
    fun `joueurDevenuAbsent_quitteLeTerrain`() = runTest {
        val viewModel = createViewModel()
        viewModel.placer(sami.id, 4)

        playerRepository.changerPresence(sami.id, false)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.joueurA(4))
        assertFalse(sami in state.banc)
    }

    @Test
    fun `valider_enregistreLaCompositionEtUneModificationLaRendNonValidee`() = runTest {
        val viewModel = createViewModel()
        listOf(yanis, lina, leo, sami).forEachIndexed { index, joueur -> viewModel.placer(joueur.id, index) }

        viewModel.valider()
        advanceUntilIdle()

        val validee = compositionRepository.compositionValidee.value
        assertEquals(listOf(yanis.id, lina.id, leo.id, sami.id), validee?.titulaires)
        assertTrue(viewModel.uiState.value.estValidee)

        viewModel.retirer(sami.id)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.estValidee)
    }
}

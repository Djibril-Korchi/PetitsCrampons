package com.example.coachfootjeune.ui.login

import com.example.coachfootjeune.data.repository.InMemoryAuthRepository
import com.example.coachfootjeune.domain.repository.ErreurAuth
import com.example.coachfootjeune.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(UnconfinedTestDispatcher())

    private fun createViewModel() = AuthViewModel(InMemoryAuthRepository())

    @Test
    fun `connexion_reussie_exposeLeCoachSansErreur`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.connexion(InMemoryAuthRepository.EMAIL_DEMO, InMemoryAuthRepository.MOT_DE_PASSE_DEMO)

        assertNotNull(viewModel.uiState.value.coachConnecte)
        assertNull(viewModel.uiState.value.erreur)
    }

    @Test
    fun `connexion_echouee_exposeLeMessageEtEffacerErreurLeRetire`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.connexion(InMemoryAuthRepository.EMAIL_DEMO, "faux")
        assertEquals(ErreurAuth.IDENTIFIANTS_INCORRECTS.message(), viewModel.uiState.value.erreur)
        assertNull(viewModel.uiState.value.coachConnecte)

        viewModel.effacerErreur()
        assertNull(viewModel.uiState.value.erreur)
    }

    @Test
    fun `inscription_puisDeconnexion_videLeCoach`() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

        viewModel.inscription("Karim", "karim@club.fr", "Secret-123abc")
        assertEquals("Karim", viewModel.uiState.value.coachConnecte?.nom)

        viewModel.deconnexion()
        assertNull(viewModel.uiState.value.coachConnecte)
    }
}

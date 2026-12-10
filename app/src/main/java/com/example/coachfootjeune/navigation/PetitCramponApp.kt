package com.example.coachfootjeune.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.coachfootjeune.ui.history.HistoryRoute
import com.example.coachfootjeune.ui.home.HomeScreen
import com.example.coachfootjeune.ui.login.LoginScreen
import com.example.coachfootjeune.ui.match.MatchScreen
import com.example.coachfootjeune.ui.players.AddPlayerScreen
import com.example.coachfootjeune.ui.players.PlayerViewModel
import com.example.coachfootjeune.ui.players.PlayersScreen

@Composable
fun PetitCramponApp() {
    val playerViewModel: PlayerViewModel = viewModel()
    val playerState by playerViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val selectOnglet: (OngletAccueil) -> Unit = { onglet ->
        navController.navigate(onglet.route) {
            popUpTo(Destinations.EFFECTIF) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(navController = navController, startDestination = Destinations.CONNEXION) {
        composable(Destinations.CONNEXION) {
            LoginScreen(onLogin = {
                navController.navigate(Destinations.EFFECTIF) {
                    popUpTo(Destinations.CONNEXION) { inclusive = true }
                    launchSingleTop = true
                }
            })
        }
        composable(Destinations.EFFECTIF) {
            HomeScreen(ongletSelectionne = OngletAccueil.EFFECTIF, onSelectOnglet = selectOnglet) {
                val viewModel: PlayerViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                PlayersScreen(
                    joueurs = uiState.joueursActifs,
                    nombrePresents = uiState.joueursPresents.size,
                    onChangerPresence = viewModel::changerPresence,
                )
            }
        }
        composable(Destinations.MATCH) {
            HomeScreen(ongletSelectionne = OngletAccueil.MATCH, onSelectOnglet = selectOnglet) {
                MatchScreen()
            }
        }
        composable(Destinations.HISTORIQUE) {
            HomeScreen(ongletSelectionne = OngletAccueil.HISTORIQUE, onSelectOnglet = selectOnglet) {
                HistoryRoute(onOpenMatch = { matchId -> navController.navigate(Destinations.detailMatch(matchId)) })
            }
        }
        composable(Destinations.EFFECTIF) {
            HomeScreen(ongletSelectionne = OngletAccueil.EFFECTIF, onSelectOnglet = selectOnglet) {
                PlayersScreen(
                    joueurs = playerState.joueursActifs,
                    nombrePresents = playerState.joueursPresents.size,
                    onChangerPresence = playerViewModel::changerPresence,
                    onAjouter = { navController.navigate(Destinations.AJOUT_JOUEUR) },
                )
            }
        }
        composable(Destinations.MATCH) {
            HomeScreen(ongletSelectionne = OngletAccueil.MATCH, onSelectOnglet = selectOnglet) {
                MatchScreen()
            }
        }
        composable(Destinations.HISTORIQUE) {
            HomeScreen(ongletSelectionne = OngletAccueil.HISTORIQUE, onSelectOnglet = selectOnglet) {
                HistoryRoute(onOpenMatch = { matchId -> navController.navigate(Destinations.detailMatch(matchId)) })
            }
        }
        composable(
            route = Destinations.DETAIL_MATCH,
            arguments = listOf(navArgument("matchId") { type = NavType.StringType }),
        ) { entry ->
            val matchId = entry.arguments?.getString("matchId")

            HomeScreen(ongletSelectionne = OngletAccueil.HISTORIQUE, onSelectOnglet = selectOnglet) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Détail du match n°$matchId", style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
        composable(Destinations.AJOUT_JOUEUR) {
            AddPlayerScreen(
                onAjouter = { prenom, numero, poste, gardien ->
                    playerViewModel.ajouterJoueur(prenom, numero, poste, gardien)
                    navController.popBackStack()   // retour à la liste
                },
                onRetour = { navController.popBackStack() },
            )
        }
    }
}
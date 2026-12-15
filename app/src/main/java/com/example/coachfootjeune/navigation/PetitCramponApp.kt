package com.example.coachfootjeune.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.coachfootjeune.ui.composition.CompositionRoute
import com.example.coachfootjeune.ui.history.HistoryRoute
import com.example.coachfootjeune.ui.home.HomeScreen
import com.example.coachfootjeune.ui.login.AuthViewModel
import com.example.coachfootjeune.ui.login.LoginScreen
import com.example.coachfootjeune.ui.login.RegisterScreen
import com.example.coachfootjeune.ui.match.MatchScreen
import com.example.coachfootjeune.ui.parametres.ParametresRoute
import com.example.coachfootjeune.ui.players.AddPlayerScreen
import com.example.coachfootjeune.ui.players.EditPlayerScreen
import com.example.coachfootjeune.ui.players.PlayerViewModel
import com.example.coachfootjeune.ui.players.PlayersScreen

@Composable
fun PetitCramponApp() {
    val playerViewModel: PlayerViewModel = viewModel(factory = PlayerViewModel.Factory)
    val playerState by playerViewModel.uiState.collectAsStateWithLifecycle()
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    // Calculée une seule fois : un coach déjà connecté (ex. après rotation) arrive directement sur l'effectif.
    val startDestination = remember {
        if (authViewModel.uiState.value.coachConnecte != null) Destinations.EFFECTIF else Destinations.CONNEXION
    }
    val allerALAccueil = {
        navController.navigate(Destinations.EFFECTIF) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }
    val deconnecter = {
        authViewModel.deconnexion()
        navController.navigate(Destinations.CONNEXION) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }
    val ouvrirParametres = { navController.navigate(Destinations.PARAMETRES) { launchSingleTop = true } }
    val selectOnglet: (OngletAccueil) -> Unit = { onglet ->
        navController.navigate(onglet.route) {
            popUpTo(Destinations.EFFECTIF) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Destinations.CONNEXION) {
            LaunchedEffect(authState.coachConnecte) {
                if (authState.coachConnecte != null) allerALAccueil()
            }
            LoginScreen(
                erreur = authState.erreur,
                onConnexion = authViewModel::connexion,
                onAllerInscription = {
                    authViewModel.effacerErreur()
                    navController.navigate(Destinations.INSCRIPTION) { launchSingleTop = true }
                },
                onSaisie = authViewModel::effacerErreur,
            )
        }
        composable(Destinations.INSCRIPTION) {
            LaunchedEffect(authState.coachConnecte) {
                if (authState.coachConnecte != null) allerALAccueil()
            }
            RegisterScreen(
                erreur = authState.erreur,
                onInscription = authViewModel::inscription,
                onAllerConnexion = {
                    authViewModel.effacerErreur()
                    navController.popBackStack()
                },
                onSaisie = authViewModel::effacerErreur,
            )
        }
        composable(Destinations.EFFECTIF) {
            HomeScreen(ongletSelectionne = OngletAccueil.EFFECTIF, onSelectOnglet = selectOnglet, onDeconnexion = deconnecter, onParametres = ouvrirParametres) {
                PlayersScreen(
                    joueurs = playerState.joueursActifs,
                    nombrePresents = playerState.joueursPresents.size,
                    onChangerPresence = playerViewModel::changerPresence,
                    onAjouter = { navController.navigate(Destinations.AJOUT_JOUEUR) },
                    onOuvrirJoueur = { joueurId -> navController.navigate(Destinations.modifierJoueur(joueurId)) },
                    onComposition = { navController.navigate(Destinations.COMPOSITION) { launchSingleTop = true } },
                )
            }
        }
        composable(Destinations.MATCH) {
            HomeScreen(ongletSelectionne = OngletAccueil.MATCH, onSelectOnglet = selectOnglet, onDeconnexion = deconnecter, onParametres = ouvrirParametres) {
                MatchScreen()
            }
        }
        composable(Destinations.HISTORIQUE) {
            HomeScreen(ongletSelectionne = OngletAccueil.HISTORIQUE, onSelectOnglet = selectOnglet, onDeconnexion = deconnecter, onParametres = ouvrirParametres) {
                HistoryRoute(onOpenMatch = { matchId -> navController.navigate(Destinations.detailMatch(matchId)) })
            }
        }
        composable(
            route = Destinations.DETAIL_MATCH,
            arguments = listOf(navArgument("matchId") { type = NavType.StringType }),
        ) { entry ->
            val matchId = entry.arguments?.getString("matchId")

            HomeScreen(ongletSelectionne = OngletAccueil.HISTORIQUE, onSelectOnglet = selectOnglet, onDeconnexion = deconnecter, onParametres = ouvrirParametres) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Détail du match n°$matchId", style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
        composable(Destinations.COMPOSITION) {
            CompositionRoute(onRetour = { navController.popBackStack() })
        }
        composable(Destinations.PARAMETRES) {
            ParametresRoute(
                // Ne dépile que si Paramètres est encore affiché (évite un double retour après la Snackbar).
                onRetour = { navController.popBackStack(Destinations.PARAMETRES, inclusive = true) },
                onDeconnexion = deconnecter,
            )
        }
        composable(Destinations.AJOUT_JOUEUR) {
            AddPlayerScreen(
                onAjouter = { prenom, poste, gardien ->
                    playerViewModel.ajouterJoueur(prenom, poste, gardien)
                    navController.popBackStack()
                },
                onRetour = { navController.popBackStack() },
            )
        }
        composable(
            route = Destinations.MODIFIER_JOUEUR,
            arguments = listOf(navArgument("joueurId") { type = NavType.StringType }),
        ) { entry ->
            val joueurId = entry.arguments?.getString("joueurId")
            val joueur = playerState.joueurs.find { it.id == joueurId }

            if (joueur != null) {
                EditPlayerScreen(
                    joueur = joueur,
                    onEnregistrer = { joueurModifie ->
                        playerViewModel.modifierJoueur(joueurModifie)
                        navController.popBackStack()
                    },
                    onArchiver = {
                        playerViewModel.archiverJoueur(joueur.id)
                        navController.popBackStack()
                    },
                    onRetour = { navController.popBackStack() },
                )
            }
        }
    }
}
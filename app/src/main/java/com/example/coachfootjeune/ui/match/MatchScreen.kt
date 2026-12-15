package com.example.coachfootjeune.ui.match

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens

@Composable
fun MatchRoute(
    modifier: Modifier = Modifier,
    viewModel: MatchViewModel = viewModel(factory = MatchViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val saveError by viewModel.saveError.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val messageErreur = stringResource(R.string.match_erreur_enregistrement)

    LaunchedEffect(saveError) {
        if (saveError) {
            snackbarHostState.showSnackbar(messageErreur)
            viewModel.onSaveErrorShown()
        }
    }
    val permissionNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    LaunchedEffect(state.enPause) {
        if (!state.enPause) MatchChronoService.demarrer(context)
    }

    val demarrer = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            permissionNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        viewModel.demarrer()
    }

    Box(modifier = modifier) {
        when (state.ecran) {
            EcranMatch.EN_COURS -> MatchScreen(
                state = state,
                onDemarrer = demarrer,
                onPause = viewModel::mettreEnPause,
                onPeriodeSuivante = viewModel::periodeSuivante,
                onButNous = viewModel::ajouterButNous,
                onButAdversaire = viewModel::ajouterButAdversaire,
                onChoisirButeur = viewModel::choisirButeur,
                onAnnulerBut = viewModel::annulerDernierBut,
                onFermerAlerteRotation = viewModel::fermerAlerteRotation,
                onSelectionnerSortant = viewModel::selectionnerSortant,
                onFaireEntrer = viewModel::faireEntrer,
                onAnnulerSelection = viewModel::annulerSelection,
                onTerminerMatch = viewModel::terminerMatch,
                onChangerAdversaire = viewModel::changerAdversaire,
                isStart = viewModel.isStart()
            )
            EcranMatch.BILAN_MATCH -> state.resultats.lastOrNull()?.let { resultat ->
                BilanMatchScreen(
                    resultat = resultat,
                    joueurs = state.joueurs,
                    onMatchSuivant = viewModel::matchSuivant,
                    onTerminerPlateau = viewModel::terminerPlateau,
                )
            }
            EcranMatch.BILAN_PLATEAU -> BilanPlateauScreen(
                resultats = state.resultats,
                joueurs = state.joueurs,
                onTerminer = viewModel::nouveauPlateau,
            )
        }
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
fun MatchScreen(
    state: MatchUiState,
    onDemarrer: () -> Unit,
    onPause: () -> Unit,
    onPeriodeSuivante: () -> Unit,
    onButNous: () -> Unit,
    onButAdversaire: () -> Unit,
    onChoisirButeur: (String) -> Unit,
    onAnnulerBut: () -> Unit,
    onFermerAlerteRotation: () -> Unit,
    onSelectionnerSortant: (String) -> Unit,
    onFaireEntrer: (String) -> Unit,
    onAnnulerSelection: () -> Unit,
    onTerminerMatch: () -> Unit,
    onChangerAdversaire: (String) -> Unit,
    modifier: Modifier = Modifier,
    isStart: Boolean
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.spacingLarge, vertical = Dimens.spacingSmall),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
    ) {
        MatchEntete(
            state = state,
            onDemarrer = onDemarrer,
            onPause = onPause,
            onPeriodeSuivante = onPeriodeSuivante,
            onTerminerMatch = onTerminerMatch,
        )
        if (state.pasCommence) {
            OutlinedTextField(
                value = state.adversaire,
                onValueChange = onChangerAdversaire,
                label = { Text(stringResource(R.string.match_adversaire_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        MatchScore(scoreNous = state.scoreNous, scoreAdversaire = state.scoreAdversaire)
        MatchBoutonsBut(
            onButNous = onButNous,
            onButAdversaire = onButAdversaire,
            onAnnulerBut = onAnnulerBut,
            annulationPossible = state.buts.isNotEmpty(),
            isStart = isStart
        )
        val dernierBut = state.buts.lastOrNull()
        AnimatedVisibility(visible = dernierBut?.equipe == Equipe.NOUS && dernierBut.buteurId == null) {
            MatchChoixButeur(joueurs = state.terrain, onChoisirButeur = onChoisirButeur)
        }
        MatchChrono(tempsEcouleMs = state.tempsEcouleMs, dureePeriodeMs = state.dureePeriodeMs)
        MatchRotation(
            alerte = state.alerteRotation,
            rotationRestanteMs = state.rotationRestanteMs,
            onFermerAlerte = onFermerAlerteRotation,
        )
        MatchTerrain(terrain = state.terrain, onSelectionnerSortant = onSelectionnerSortant)
        MatchBanc(banc = state.banc)
        TextButton(
            onClick = onTerminerMatch,
            enabled = state.enPause,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .heightIn(min = Dimens.minTouchTarget),
        ) { Text(stringResource(R.string.match_terminer)) }
    }
    state.joueurSortant?.let { sortant ->
        MatchFeuilleChangement(
            sortant = sortant,
            banc = state.banc,
            onFaireEntrer = onFaireEntrer,
            onFermer = onAnnulerSelection,
        )
    }
}

@Composable
private fun MatchTerrain(terrain: List<Player>, onSelectionnerSortant: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
        Text(
            text = stringResource(R.string.match_terrain),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
        ) {
            terrain.forEach { joueur ->
                val description = stringResource(R.string.match_faire_sortir, joueur.prenom, joueur.numeroMaillot)
                OutlinedButton(
                    onClick = { onSelectionnerSortant(joueur.id) },
                    modifier = Modifier
                        .heightIn(min = Dimens.minTouchTarget)
                        .semantics { contentDescription = description },
                ) { Text(joueur.prenom) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MatchFeuilleChangement(
    sortant: Player,
    banc: List<Player>,
    onFaireEntrer: (String) -> Unit,
    onFermer: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onFermer) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.spacingLarge)
                .padding(bottom = Dimens.spacingLarge),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
        ) {
            Text(
                text = stringResource(R.string.match_faire_entrer),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.match_faire_entrer_sous_titre),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (banc.isEmpty()) {
                Text(stringResource(R.string.match_banc_vide), style = MaterialTheme.typography.bodyLarge)
            }
            banc.forEach { joueur ->
                OutlinedButton(
                    onClick = { onFaireEntrer(joueur.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Dimens.minTouchTarget),
                ) {
                    Text(joueur.prenom, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text(stringResource(R.string.match_numero, joueur.numeroMaillot))
                }
            }
            Text(
                text = stringResource(R.string.match_sort, sortant.prenom, sortant.numeroMaillot),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun MatchEntete(
    state: MatchUiState,
    onDemarrer: () -> Unit,
    onPause: () -> Unit,
    onPeriodeSuivante: () -> Unit,
    onTerminerMatch: () -> Unit,
) {
    val periode = if (state.periode == 1) {
        stringResource(R.string.match_periode_premiere)
    } else {
        stringResource(R.string.match_periode_suivantes, state.periode)
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.match_titre, state.numeroMatch, periode),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.match_contre, state.adversaire.ifBlank { stringResource(R.string.match_adversaire_inconnu) }),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        when {
            state.matchTermine -> Button(
                onClick = onTerminerMatch,
                modifier = Modifier.heightIn(min = Dimens.minTouchTarget),
            ) { Text(stringResource(R.string.match_voir_bilan)) }
            state.periodeTerminee -> TextButton(
                onClick = onPeriodeSuivante,
                modifier = Modifier.heightIn(min = Dimens.minTouchTarget),
            ) { Text(stringResource(R.string.match_periode_suivante)) }
            state.enPause -> TextButton(
                onClick = onDemarrer,
                modifier = Modifier.heightIn(min = Dimens.minTouchTarget),
            ) {
                Text(
                    stringResource(
                        if (state.tempsEcouleMs == 0L) R.string.match_demarrer else R.string.match_reprendre,
                    ),
                )
            }
            else -> TextButton(
                onClick = onPause,
                modifier = Modifier.heightIn(min = Dimens.minTouchTarget),
            ) { Text(stringResource(R.string.match_pause)) }
        }
    }
}

@Composable
private fun MatchScore(scoreNous: Int, scoreAdversaire: Int) {
    val description = stringResource(R.string.match_score_description, scoreNous, scoreAdversaire)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
            },
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.match_nous), style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.match_score, scoreNous, scoreAdversaire),
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(stringResource(R.string.match_eux), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun MatchBoutonsBut(
    onButNous: () -> Unit,
    onButAdversaire: () -> Unit,
    onAnnulerBut: () -> Unit,
    annulationPossible: Boolean,
    isStart: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)) {
            OutlinedButton(
                enabled = isStart,
                onClick = onButNous,
                modifier = Modifier.weight(1f).heightIn(min = Dimens.minTouchTarget),
            ) { Text(stringResource(R.string.match_but_nous), style = MaterialTheme.typography.titleMedium) }
            OutlinedButton(
                enabled = isStart,
                onClick = onButAdversaire,
                modifier = Modifier.weight(1f).heightIn(min = Dimens.minTouchTarget),
            ) { Text(stringResource(R.string.match_but_eux), style = MaterialTheme.typography.titleMedium) }
        }
        TextButton(
            onClick = onAnnulerBut,
            enabled = annulationPossible,
            modifier = Modifier.heightIn(min = Dimens.minTouchTarget),
        ) { Text(stringResource(R.string.match_annuler_but)) }
    }
}

@Composable
private fun MatchChoixButeur(joueurs: List<Player>, onChoisirButeur: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
        Text(stringResource(R.string.match_buteur_question), style = MaterialTheme.typography.titleSmall)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
        ) {
            joueurs.forEach { joueur ->
                OutlinedButton(
                    onClick = { onChoisirButeur(joueur.id) },
                    modifier = Modifier.heightIn(min = Dimens.minTouchTarget),
                ) { Text(joueur.prenom) }
            }
        }
    }
}

@Composable
private fun MatchChrono(tempsEcouleMs: Long, dureePeriodeMs: Long) {
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(R.string.match_temps_libelle),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = formaterChrono(tempsEcouleMs),
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.displayLarge,
        )
        Text(
            text = stringResource(R.string.match_temps_sur, formaterChrono(dureePeriodeMs)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MatchRotation(alerte: Boolean, rotationRestanteMs: Long, onFermerAlerte: () -> Unit) {
    AnimatedVisibility(visible = alerte, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Assertive },
        ) {
            Row(
                modifier = Modifier.padding(Dimens.spacingMedium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.match_rotation_alerte),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onFermerAlerte,
                    modifier = Modifier.heightIn(min = Dimens.minTouchTarget),
                ) { Text(stringResource(R.string.match_rotation_ok)) }
            }
        }
    }
    AnimatedVisibility(visible = !alerte) {
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.match_rotation_dans, formaterCompteARebours(rotationRestanteMs)),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(Dimens.spacingMedium),
            )
        }
    }
}

@Composable
private fun MatchBanc(banc: List<Player>) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
        Text(
            text = pluralStringResource(R.plurals.match_banc, banc.size, banc.size),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        banc.forEach { joueur ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(joueur.prenom, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Text(stringResource(R.string.match_numero, joueur.numeroMaillot), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MatchScreenPreview() {
    CoachFootJeuneTheme {
        MatchScreen(
            state = MatchUiState(
                adversaire = MatchSession.ADVERSAIRE_EXEMPLE,
                tempsEcouleMs = 462_000L,
                enPause = false,
                rotationRestanteMs = 18_000L,
                terrain = joueursMatchExemple.take(5),
                banc = joueursMatchExemple.drop(5),
                buts = listOf(But(Equipe.NOUS, 3, "p-7"), But(Equipe.ADVERSAIRE, 5), But(Equipe.NOUS, 7)),
            ),
            onDemarrer = {},
            onPause = {},
            onPeriodeSuivante = {},
            onButNous = {},
            onButAdversaire = {},
            onChoisirButeur = {},
            onAnnulerBut = {},
            onFermerAlerteRotation = {},
            onSelectionnerSortant = {},
            onFaireEntrer = {},
            onAnnulerSelection = {},
            onTerminerMatch = {},
            onChangerAdversaire = {},
            isStart = true
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MatchScreenAlertePreview() {
    CoachFootJeuneTheme {
        MatchScreen(
            state = MatchUiState(
                adversaire = MatchSession.ADVERSAIRE_EXEMPLE,
                tempsEcouleMs = 300_000L,
                enPause = false,
                rotationRestanteMs = 0L,
                alerteRotation = true,
                terrain = joueursMatchExemple.take(5),
                banc = joueursMatchExemple.drop(5),
            ),
            onDemarrer = {},
            onPause = {},
            onPeriodeSuivante = {},
            onButNous = {},
            onButAdversaire = {},
            onChoisirButeur = {},
            onAnnulerBut = {},
            onFermerAlerteRotation = {},
            onSelectionnerSortant = {},
            onFaireEntrer = {},
            onAnnulerSelection = {},
            onTerminerMatch = {},
            onChangerAdversaire = {},
            isStart = false
        )
    }
}

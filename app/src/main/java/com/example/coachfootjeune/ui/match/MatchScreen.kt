package com.example.coachfootjeune.ui.match

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.ui.commun.CarteSection
import com.example.coachfootjeune.ui.commun.PastilleNumero
import com.example.coachfootjeune.ui.commun.TitreSection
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
            .padding(horizontal = Dimens.spacingMedium, vertical = Dimens.spacingSmall),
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
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Surface(
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(vertical = Dimens.spacingLarge, horizontal = Dimens.spacingMedium),
                verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
            ) {
                MatchScore(scoreNous = state.scoreNous, scoreAdversaire = state.scoreAdversaire)
                HorizontalDivider(color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.15f))
                MatchChrono(tempsEcouleMs = state.tempsEcouleMs, dureePeriodeMs = state.dureePeriodeMs)
            }
        }
        MatchBoutonsBut(
            onButNous = onButNous,
            onButAdversaire = onButAdversaire,
            onAnnulerBut = onAnnulerBut,
            annulationPossible = state.buts.isNotEmpty(),
            isStart = isStart
        )
        val dernierBut = state.buts.lastOrNull()
        AnimatedVisibility(
            visible = dernierBut?.equipe == Equipe.NOUS && dernierBut.buteurId == null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            MatchChoixButeur(joueurs = state.terrain, onChoisirButeur = onChoisirButeur)
        }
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
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .heightIn(min = Dimens.minTouchTarget),
        ) {
            Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
            Text(stringResource(R.string.match_terminer), modifier = Modifier.padding(start = Dimens.spacingSmall))
        }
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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
            TitreSection(texte = stringResource(R.string.match_terrain_titre), modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.match_terrain_aide),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
        ) {
            terrain.forEach { joueur ->
                val description = stringResource(R.string.match_faire_sortir, joueur.prenom, joueur.numeroMaillot)
                OutlinedButton(
                    onClick = { onSelectionnerSortant(joueur.id) },
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(Dimens.borderThin, MaterialTheme.colorScheme.outline),
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                    modifier = Modifier
                        .heightIn(min = Dimens.minTouchTarget)
                        .semantics { contentDescription = description },
                ) {
                    PastilleNumero(numero = joueur.numeroMaillot, taille = 28.dp)
                    Text(
                        joueur.prenom,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(start = Dimens.spacingSmall),
                    )
                }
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
    ModalBottomSheet(onDismissRequest = onFermer, containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.spacingLarge)
                .padding(bottom = Dimens.spacingLarge),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
        ) {
            Text(
                text = stringResource(R.string.match_faire_entrer),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.match_faire_entrer_sous_titre),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(Dimens.spacingMedium),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
                ) {
                    Icon(Icons.Default.SwapVert, contentDescription = null)
                    Text(
                        text = stringResource(R.string.match_sort, sortant.prenom, sortant.numeroMaillot),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
            Spacer(modifier = Modifier.height(Dimens.spacingXSmall))
            if (banc.isEmpty()) {
                Text(
                    stringResource(R.string.match_banc_vide),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            banc.forEach { joueur ->
                OutlinedButton(
                    onClick = { onFaireEntrer(joueur.id) },
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(Dimens.borderThin, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = Dimens.largeTouchTarget),
                ) {
                    PastilleNumero(numero = joueur.numeroMaillot, taille = 32.dp)
                    Text(
                        joueur.prenom,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f).padding(start = Dimens.spacingMedium),
                    )
                }
            }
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.match_titre, state.numeroMatch, periode),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.match_contre, state.adversaire.ifBlank { stringResource(R.string.match_adversaire_inconnu) }),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val modifierBouton = Modifier.heightIn(min = Dimens.minTouchTarget)
        when {
            state.matchTermine -> Button(
                onClick = onTerminerMatch,
                shape = MaterialTheme.shapes.medium,
                modifier = modifierBouton,
            ) { Text(stringResource(R.string.match_voir_bilan)) }
            state.periodeTerminee -> Button(
                onClick = onPeriodeSuivante,
                shape = MaterialTheme.shapes.medium,
                contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                modifier = modifierBouton,
            ) {
                Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
                Text(stringResource(R.string.match_periode_suivante), modifier = Modifier.padding(start = Dimens.spacingSmall))
            }
            state.enPause -> Button(
                onClick = onDemarrer,
                shape = MaterialTheme.shapes.medium,
                contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                modifier = modifierBouton,
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
                Text(
                    stringResource(
                        if (state.tempsEcouleMs == 0L) R.string.match_demarrer else R.string.match_reprendre,
                    ),
                    modifier = Modifier.padding(start = Dimens.spacingSmall),
                )
            }
            else -> FilledTonalButton(
                onClick = onPause,
                shape = MaterialTheme.shapes.medium,
                contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                modifier = modifierBouton,
            ) {
                Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
                Text(stringResource(R.string.match_pause), modifier = Modifier.padding(start = Dimens.spacingSmall))
            }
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
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ColonneScore(libelle = stringResource(R.string.match_nous), score = scoreNous, modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.match_score_separateur),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.4f),
            modifier = Modifier.padding(top = Dimens.spacingLarge),
        )
        ColonneScore(libelle = stringResource(R.string.match_eux), score = scoreAdversaire, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ColonneScore(libelle: String, score: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = libelle.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.7f),
        )
        AnimatedContent(
            targetState = score,
            transitionSpec = {
                if (targetState > initialState) {
                    (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                } else {
                    (slideInVertically { -it } + fadeIn()) togetherWith (slideOutVertically { it } + fadeOut())
                }
            },
            label = "score",
        ) { valeur ->
            Text(
                text = valeur.toString(),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = MaterialTheme.typography.displayLarge.fontSize * 1.25f),
                textAlign = TextAlign.Center,
            )
        }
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
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
            Button(
                enabled = isStart,
                onClick = onButNous,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.weight(1f).heightIn(min = Dimens.largeTouchTarget),
            ) { Text(stringResource(R.string.match_but_nous), style = MaterialTheme.typography.titleLarge) }
            Button(
                enabled = isStart,
                onClick = onButAdversaire,
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                ),
                modifier = Modifier.weight(1f).heightIn(min = Dimens.largeTouchTarget),
            ) { Text(stringResource(R.string.match_but_eux), style = MaterialTheme.typography.titleLarge) }
        }
        TextButton(
            onClick = onAnnulerBut,
            enabled = annulationPossible,
            modifier = Modifier.heightIn(min = Dimens.minTouchTarget),
        ) {
            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
            Text(stringResource(R.string.match_annuler_but), modifier = Modifier.padding(start = Dimens.spacingSmall))
        }
    }
}

@Composable
private fun MatchChoixButeur(joueurs: List<Player>, onChoisirButeur: (String) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(Dimens.spacingMedium),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
        ) {
            Text(stringResource(R.string.match_buteur_question), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
                verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
            ) {
                joueurs.forEach { joueur ->
                    Button(
                        onClick = { onChoisirButeur(joueur.id) },
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier.heightIn(min = Dimens.minTouchTarget),
                    ) { Text(joueur.prenom, style = MaterialTheme.typography.titleMedium) }
                }
            }
        }
    }
}

@Composable
private fun MatchChrono(tempsEcouleMs: Long, dureePeriodeMs: Long) {
    val progression by animateFloatAsState(
        targetValue = if (dureePeriodeMs > 0L) (tempsEcouleMs.toFloat() / dureePeriodeMs).coerceIn(0f, 1f) else 0f,
        label = "progressionChrono",
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingXSmall),
    ) {
        Text(
            text = stringResource(R.string.match_temps_libelle).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.7f),
        )
        Text(
            text = formaterChrono(tempsEcouleMs),
            style = MaterialTheme.typography.displayMedium,
        )
        LinearProgressIndicator(
            progress = { progression },
            color = MaterialTheme.colorScheme.inversePrimary,
            trackColor = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.15f),
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
            modifier = Modifier.fillMaxWidth(0.7f).padding(vertical = Dimens.spacingXSmall),
        )
        Text(
            text = stringResource(R.string.match_temps_sur, formaterChrono(dureePeriodeMs)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun MatchRotation(alerte: Boolean, rotationRestanteMs: Long, onFermerAlerte: () -> Unit) {
    AnimatedVisibility(visible = alerte, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
        Surface(
            color = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Assertive },
        ) {
            Row(
                modifier = Modifier.padding(Dimens.spacingMedium),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
            ) {
                Icon(Icons.Default.SwapVert, contentDescription = null, modifier = Modifier.size(Dimens.iconMedium + Dimens.spacingSmall))
                Text(
                    text = stringResource(R.string.match_rotation_alerte),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onFermerAlerte,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onError,
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier.heightIn(min = Dimens.minTouchTarget),
                ) { Text(stringResource(R.string.match_rotation_ok), style = MaterialTheme.typography.titleMedium) }
            }
        }
    }
    AnimatedVisibility(visible = !alerte) {
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(Dimens.spacingMedium),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
            ) {
                Icon(Icons.Default.Timer, contentDescription = null)
                Text(
                    text = stringResource(R.string.match_rotation_dans, formaterCompteARebours(rotationRestanteMs)),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun MatchBanc(banc: List<Player>) {
    CarteSection {
        TitreSection(texte = pluralStringResource(R.plurals.match_banc, banc.size, banc.size))
        banc.forEach { joueur ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
            ) {
                PastilleNumero(numero = joueur.numeroMaillot, actif = false, taille = 32.dp)
                Text(joueur.prenom, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1100)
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

@Preview(showBackground = true, heightDp = 1100)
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

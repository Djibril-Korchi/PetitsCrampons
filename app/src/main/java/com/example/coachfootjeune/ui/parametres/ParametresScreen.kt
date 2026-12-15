package com.example.coachfootjeune.ui.parametres

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.Categorie
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Parametres
import com.example.coachfootjeune.domain.validation.ValidationParametres
import com.example.coachfootjeune.ui.commun.CarteSection
import com.example.coachfootjeune.ui.commun.EnTeteEcran
import com.example.coachfootjeune.ui.commun.TitreSection
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val DELAI_RETOUR_MS = 1_200L

@Composable
fun ParametresRoute(
    onRetour: () -> Unit,
    onDeconnexion: () -> Unit,
    viewModel: ParametresViewModel = viewModel(factory = ParametresViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val retour by rememberUpdatedState(onRetour)
    val messageEnregistre = stringResource(R.string.parametres_enregistres)

    LaunchedEffect(state.enregistre) {
        if (state.enregistre) {
            launch { snackbarHostState.showSnackbar(messageEnregistre) }
            delay(DELAI_RETOUR_MS)
            retour()
        }
    }

    ParametresScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onNomEquipe = viewModel::changerNomEquipe,
        onCategorie = viewModel::changerCategorie,
        onFormat = viewModel::changerFormat,
        onNombrePeriodes = viewModel::changerNombrePeriodes,
        onDureePeriode = viewModel::changerDureePeriode,
        onIntervalleRotation = viewModel::changerIntervalleRotation,
        onEnregistrer = viewModel::enregistrer,
        onRetour = onRetour,
        onDeconnexion = onDeconnexion,
    )
}

@Composable
fun ParametresScreen(
    state: ParametresUiState,
    onNomEquipe: (String) -> Unit,
    onCategorie: (Categorie) -> Unit,
    onFormat: (MatchFormat) -> Unit,
    onNombrePeriodes: (Int) -> Unit,
    onDureePeriode: (String) -> Unit,
    onIntervalleRotation: (String) -> Unit,
    onEnregistrer: () -> Unit,
    onRetour: () -> Unit,
    onDeconnexion: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.spacingMedium, vertical = Dimens.spacingSmall),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
        ) {
            EnTeteEcran(titre = stringResource(R.string.parametres_titre), onRetour = onRetour)
            SectionEquipe(state = state, onNomEquipe = onNomEquipe, onCategorie = onCategorie)
            SectionMatch(
                state = state,
                onFormat = onFormat,
                onNombrePeriodes = onNombrePeriodes,
                onDureePeriode = onDureePeriode,
            )
            SectionRotation(state = state, onIntervalleRotation = onIntervalleRotation)
            Button(
                onClick = onEnregistrer,
                enabled = !state.enregistre,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.minTouchTarget),
            ) {
                Text(stringResource(R.string.commun_enregistrer), style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(Dimens.spacingSmall))
            BoutonDeconnexion(onDeconnexion = onDeconnexion)
            Spacer(modifier = Modifier.height(Dimens.spacingSmall))
        }
    }
}

@Composable
private fun SectionEquipe(
    state: ParametresUiState,
    onNomEquipe: (String) -> Unit,
    onCategorie: (Categorie) -> Unit,
) {
    Section(titre = stringResource(R.string.parametres_section_equipe)) {
        OutlinedTextField(
            value = state.nomEquipe,
            onValueChange = onNomEquipe,
            label = { Text(stringResource(R.string.parametres_nom_equipe)) },
            isError = state.erreurNom != null,
            supportingText = { state.erreurNom?.let { Text(messageErreur(it)) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        )
        ChoixParPuces(
            titre = stringResource(R.string.parametres_categorie),
            options = Categorie.entries,
            selection = state.categorie,
            libelle = { it.libelle },
            onChoix = onCategorie,
        )
    }
}

@Composable
private fun SectionMatch(
    state: ParametresUiState,
    onFormat: (MatchFormat) -> Unit,
    onNombrePeriodes: (Int) -> Unit,
    onDureePeriode: (String) -> Unit,
) {
    Section(titre = stringResource(R.string.parametres_section_match)) {
        ChoixParPuces(
            titre = stringResource(R.string.parametres_format_defaut),
            options = MatchFormat.entries,
            selection = state.formatParDefaut,
            libelle = { stringResource(R.string.format_joueurs, it.joueursParEquipe) },
            onChoix = onFormat,
        )
        ChoixParPuces(
            titre = stringResource(R.string.parametres_nombre_periodes),
            options = ValidationParametres.periodesPossibles.toList(),
            selection = state.nombrePeriodes,
            libelle = { it.toString() },
            onChoix = onNombrePeriodes,
        )
        ChampMinutes(
            libelle = stringResource(R.string.parametres_duree_periode),
            valeur = state.dureePeriode,
            erreur = state.erreurDureePeriode,
            onValeur = onDureePeriode,
        )
    }
}

@Composable
private fun SectionRotation(state: ParametresUiState, onIntervalleRotation: (String) -> Unit) {
    Section(titre = stringResource(R.string.parametres_section_rotation)) {
        Text(
            stringResource(R.string.parametres_rotation_description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ChampMinutes(
            libelle = stringResource(R.string.parametres_rotation_libelle),
            valeur = state.intervalleRotation,
            erreur = state.erreurIntervalleRotation,
            onValeur = onIntervalleRotation,
            imeAction = ImeAction.Done,
            aide = state.dureeMatchMinutes?.let { stringResource(R.string.parametres_rotation_aide, it) },
        )
    }
}

@Composable
private fun Section(titre: String, contenu: @Composable () -> Unit) {
    CarteSection {
        TitreSection(texte = titre, couleur = MaterialTheme.colorScheme.primary)
        contenu()
    }
}

@Composable
private fun <T> ChoixParPuces(
    titre: String,
    options: List<T>,
    selection: T,
    libelle: @Composable (T) -> String,
    onChoix: (T) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingXSmall)) {
        Text(titre, style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
            options.forEach { option ->
                FilterChip(
                    selected = option == selection,
                    onClick = { onChoix(option) },
                    label = { Text(libelle(option), style = MaterialTheme.typography.labelLarge) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.heightIn(min = Dimens.minTouchTarget - Dimens.spacingSmall),
                )
            }
        }
    }
}

@Composable
private fun ChampMinutes(
    libelle: String,
    valeur: String,
    erreur: ErreurChamp?,
    onValeur: (String) -> Unit,
    imeAction: ImeAction = ImeAction.Next,
    aide: String? = null,
) {
    OutlinedTextField(
        value = valeur,
        onValueChange = onValeur,
        label = { Text(libelle) },
        suffix = { Text(stringResource(R.string.parametres_minutes_suffixe)) },
        isError = erreur != null,
        supportingText = {
            Text(erreur?.let { messageErreur(it) } ?: aide ?: messageErreur(ErreurChamp.MINUTES_HORS_LIMITES))
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun BoutonDeconnexion(onDeconnexion: () -> Unit) {
    OutlinedButton(
        onClick = onDeconnexion,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        border = BorderStroke(Dimens.borderThin, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.minTouchTarget),
    ) {
        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
        Spacer(modifier = Modifier.size(Dimens.spacingSmall))
        Text(stringResource(R.string.accueil_deconnexion))
    }
}

@Composable
private fun messageErreur(erreur: ErreurChamp): String = when (erreur) {
    ErreurChamp.NOM_VIDE -> stringResource(R.string.parametres_erreur_nom)
    ErreurChamp.MINUTES_HORS_LIMITES ->
        stringResource(R.string.parametres_erreur_minutes, ValidationParametres.MINUTES_MIN, ValidationParametres.MINUTES_MAX)
    ErreurChamp.ROTATION_TROP_LONGUE -> stringResource(R.string.parametres_erreur_rotation)
}

@Composable
private fun ParametresScreenApercu(state: ParametresUiState) {
    CoachFootJeuneTheme {
        ParametresScreen(
            state = state,
            onNomEquipe = {},
            onCategorie = {},
            onFormat = {},
            onNombrePeriodes = {},
            onDureePeriode = {},
            onIntervalleRotation = {},
            onEnregistrer = {},
            onRetour = {},
            onDeconnexion = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ParametresScreenPreview() {
    ParametresScreenApercu(ParametresUiState.depuis(Parametres(nomEquipe = "Les Petits Crampons")))
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun ParametresScreenErreursPreview() {
    ParametresScreenApercu(ParametresUiState.depuis(Parametres()).copy(nomEquipe = "", dureePeriode = "60"))
}

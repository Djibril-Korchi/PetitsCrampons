package com.example.coachfootjeune.ui.parametres

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coachfootjeune.domain.model.Categorie
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Parametres
import com.example.coachfootjeune.domain.validation.ValidationParametres
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Temps laissé à la Snackbar de confirmation avant de revenir en arrière. */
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

    LaunchedEffect(state.enregistre) {
        if (state.enregistre) {
            launch { snackbarHostState.showSnackbar("Paramètres enregistrés") }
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.spacingLarge, vertical = Dimens.spacingSmall),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
        ) {
            EnTeteParametres(onRetour = onRetour)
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
                modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.minTouchTarget),
            ) {
                Text("Enregistrer")
            }
            Spacer(modifier = Modifier.height(Dimens.spacingSmall))
            HorizontalDivider()
            BoutonDeconnexion(onDeconnexion = onDeconnexion)
        }
    }
}

@Composable
private fun EnTeteParametres(onRetour: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onRetour) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
        }
        Text("Paramètres", style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
private fun SectionEquipe(
    state: ParametresUiState,
    onNomEquipe: (String) -> Unit,
    onCategorie: (Categorie) -> Unit,
) {
    Section(titre = "Équipe") {
        OutlinedTextField(
            value = state.nomEquipe,
            onValueChange = onNomEquipe,
            label = { Text("Nom de l'équipe") },
            isError = state.erreurNom != null,
            supportingText = { state.erreurNom?.let { Text(messageErreur(it)) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        ChoixParPuces(
            titre = "Catégorie",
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
    Section(titre = "Match") {
        ChoixParPuces(
            titre = "Format par défaut",
            options = MatchFormat.entries,
            selection = state.formatParDefaut,
            libelle = { "À ${it.joueursParEquipe}" },
            onChoix = onFormat,
        )
        ChoixParPuces(
            titre = "Nombre de périodes",
            options = ValidationParametres.periodesPossibles.toList(),
            selection = state.nombrePeriodes,
            libelle = { it.toString() },
            onChoix = onNombrePeriodes,
        )
        ChampMinutes(
            libelle = "Durée d'une période",
            valeur = state.dureePeriode,
            erreur = state.erreurDureePeriode,
            onValeur = onDureePeriode,
        )
    }
}

@Composable
private fun SectionRotation(state: ParametresUiState, onIntervalleRotation: (String) -> Unit) {
    Section(titre = "Rotation") {
        Text(
            "Pendant le match, un rappel invite à faire tourner les joueurs à cet intervalle.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ChampMinutes(
            libelle = "Rappel de changement toutes les",
            valeur = state.intervalleRotation,
            erreur = state.erreurIntervalleRotation,
            onValeur = onIntervalleRotation,
            imeAction = ImeAction.Done,
            aide = state.dureeMatchMinutes?.let { "Inférieur à la durée du match ($it min)" },
        )
    }
}

@Composable
private fun Section(titre: String, contenu: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
        Text(titre, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        contenu()
    }
}

@Composable
private fun <T> ChoixParPuces(
    titre: String,
    options: List<T>,
    selection: T,
    libelle: (T) -> String,
    onChoix: (T) -> Unit,
) {
    Column {
        Text(titre, style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = option == selection,
                    onClick = { onChoix(option) },
                    label = { Text(libelle(option)) },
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
        suffix = { Text("min") },
        isError = erreur != null,
        supportingText = {
            Text(erreur?.let { messageErreur(it) } ?: aide ?: messageErreur(ErreurChamp.MINUTES_HORS_LIMITES))
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun BoutonDeconnexion(onDeconnexion: () -> Unit) {
    OutlinedButton(
        onClick = onDeconnexion,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.minTouchTarget),
    ) {
        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.size(Dimens.spacingSmall))
        Text("Se déconnecter")
    }
}

private fun messageErreur(erreur: ErreurChamp): String = when (erreur) {
    ErreurChamp.NOM_VIDE -> "Le nom de l'équipe est obligatoire"
    ErreurChamp.MINUTES_HORS_LIMITES ->
        "Entre ${ValidationParametres.MINUTES_MIN} et ${ValidationParametres.MINUTES_MAX} minutes"
    ErreurChamp.ROTATION_TROP_LONGUE -> "Le rappel de changement doit être inférieur à la durée du match"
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

package com.example.coachfootjeune.ui.match

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.Equipe
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.ui.commun.CarteSection
import com.example.coachfootjeune.ui.commun.TitreSection
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens

@Composable
fun BilanMatchScreen(
    resultat: ResultatMatch,
    joueurs: List<Player>,
    onMatchSuivant: (String) -> Unit,
    onTerminerPlateau: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var adversaireSuivant by rememberSaveable { mutableStateOf("") }
    BilanColonne(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingXSmall)) {
            Text(
                text = stringResource(R.string.bilan_match_titre, resultat.numeroMatch),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.match_contre, nomAdversaire(resultat.adversaire)),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Surface(
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.match_score, resultat.scoreNous, resultat.scoreAdversaire),
                style = MaterialTheme.typography.displayLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = Dimens.spacingLarge),
            )
        }
        BilanButeurs(buteurs = listOf(resultat).buteurs(joueurs))
        BilanChangements(changements = resultat.changements, avecNumeroMatch = false)
        CarteSection {
            OutlinedTextField(
                value = adversaireSuivant,
                onValueChange = { adversaireSuivant = it },
                label = { Text(stringResource(R.string.bilan_adversaire_suivant)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { onMatchSuivant(adversaireSuivant) },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.minTouchTarget),
            ) { Text(stringResource(R.string.bilan_match_suivant), style = MaterialTheme.typography.titleMedium) }
        }
        OutlinedButton(
            onClick = onTerminerPlateau,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.minTouchTarget),
        ) { Text(stringResource(R.string.bilan_terminer_plateau)) }
    }
}

@Composable
fun BilanPlateauScreen(
    resultats: List<ResultatMatch>,
    joueurs: List<Player>,
    onTerminer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BilanColonne(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingXSmall)) {
            Text(
                text = stringResource(R.string.bilan_plateau_titre),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(
                    R.string.bilan_separateur,
                    pluralStringResource(R.plurals.bilan_nombre_matchs, resultats.size, resultats.size),
                    pluralStringResource(R.plurals.bilan_nombre_enfants, joueurs.size, joueurs.size),
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        BilanSection(titre = stringResource(R.string.bilan_resultats)) {
            resultats.forEach { resultat ->
                BilanLigne(
                    gauche = stringResource(
                        R.string.bilan_resultat_match,
                        resultat.numeroMatch,
                        nomAdversaire(resultat.adversaire),
                    ),
                    droite = stringResource(R.string.match_score, resultat.scoreNous, resultat.scoreAdversaire),
                    fort = true,
                )
            }
        }
        BilanButeurs(buteurs = resultats.buteurs(joueurs))
        BilanChangements(changements = resultats.changements(), avecNumeroMatch = true)
        Button(
            onClick = onTerminer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.minTouchTarget),
        ) { Text(stringResource(R.string.bilan_terminer), style = MaterialTheme.typography.titleMedium) }
    }
}

@Composable
private fun BilanColonne(modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.spacingMedium, vertical = Dimens.spacingSmall),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
        content = content,
    )
}

@Composable
private fun BilanSection(titre: String, content: @Composable () -> Unit) {
    CarteSection {
        TitreSection(texte = titre)
        content()
    }
}

@Composable
private fun BilanLigne(gauche: String, droite: String, fort: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = Dimens.spacingXSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(gauche, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(
            droite,
            style = if (fort) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyMedium,
            color = if (fort) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BilanButeurs(buteurs: List<ButeurBilan>) {
    BilanSection(titre = stringResource(R.string.bilan_buteurs)) {
        val texte = if (buteurs.isEmpty()) {
            stringResource(R.string.bilan_aucun_buteur)
        } else {
            buteurs.map { stringResource(R.string.bilan_buteur, it.joueur.prenom, it.buts) }
                .joinToString(stringResource(R.string.bilan_separateur_liste))
        }
        Text(
            texte,
            style = MaterialTheme.typography.bodyLarge,
            color = if (buteurs.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun BilanChangements(changements: List<Changement>, avecNumeroMatch: Boolean) {
    BilanSection(
        titre = pluralStringResource(R.plurals.bilan_changements, changements.size, changements.size),
    ) {
        if (changements.isEmpty()) {
            Text(
                stringResource(R.string.bilan_aucun_changement),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        changements.forEach { changement ->
            BilanLigne(
                gauche = stringResource(
                    R.string.bilan_changement_joueurs,
                    changement.entrant.prenom,
                    changement.sortant.prenom,
                ),
                droite = if (avecNumeroMatch) {
                    stringResource(R.string.bilan_changement_match_minute, changement.numeroMatch, changement.minute)
                } else {
                    stringResource(R.string.bilan_changement_minute, changement.minute)
                },
            )
        }
    }
}

@Composable
private fun nomAdversaire(adversaire: String): String =
    adversaire.ifBlank { stringResource(R.string.match_adversaire_inconnu) }

private val resultatsExemple = listOf(
    ResultatMatch(
        numeroMatch = 1,
        adversaire = "FC Voisins",
        buts = listOf(But(Equipe.NOUS, 3, "p-7"), But(Equipe.ADVERSAIRE, 8), But(Equipe.NOUS, 15, "p-7")),
        changements = listOf(
            Changement(joueursMatchExemple[3], joueursMatchExemple[5], 5, 1),
            Changement(joueursMatchExemple[2], joueursMatchExemple[7], 5, 1),
        ),
    ),
    ResultatMatch(
        numeroMatch = 2,
        adversaire = "AS Plaine",
        buts = listOf(But(Equipe.NOUS, 6, "p-8")),
        changements = listOf(Changement(joueursMatchExemple[1], joueursMatchExemple[8], 3, 2)),
    ),
)

@Preview(showBackground = true)
@Composable
private fun BilanMatchScreenPreview() {
    CoachFootJeuneTheme {
        BilanMatchScreen(
            resultat = resultatsExemple.first(),
            joueurs = joueursMatchExemple,
            onMatchSuivant = {},
            onTerminerPlateau = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BilanPlateauScreenPreview() {
    CoachFootJeuneTheme {
        BilanPlateauScreen(resultats = resultatsExemple, joueurs = joueursMatchExemple, onTerminer = {})
    }
}

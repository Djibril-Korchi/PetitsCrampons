package com.example.coachfootjeune.ui.players

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.ui.commun.CarteSection
import com.example.coachfootjeune.ui.commun.EnTeteEcran
import com.example.coachfootjeune.ui.commun.PastilleNumero
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens

@Composable
fun EditPlayerScreen(
    joueur: Player,
    onEnregistrer: (Player) -> Unit,
    onArchiver: () -> Unit,
    onRetour: () -> Unit,
) {
    val prenom = remember(joueur.id) { mutableStateOf(joueur.prenom) }
    val poste = remember(joueur.id) { mutableStateOf(joueur.postePrefere) }
    val estGardien = remember(joueur.id) { mutableStateOf(joueur.estGardien) }
    val erreurPrenom = remember { mutableStateOf(false) }
    val erreurPoste = remember { mutableStateOf(false) }
    val confirmationArchivage = remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.spacingMedium, vertical = Dimens.spacingSmall),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
    ) {
        EnTeteEcran(
            titre = stringResource(R.string.joueur_modifier_titre),
            onRetour = onRetour,
            actions = { PastilleNumero(numero = joueur.numeroMaillot, modifier = Modifier.padding(end = Dimens.spacingSmall)) },
        )
        CarteSection {
            OutlinedTextField(
                value = prenom.value,
                onValueChange = { prenom.value = it; erreurPrenom.value = false },
                label = { Text(stringResource(R.string.joueur_prenom)) },
                isError = erreurPrenom.value,
                supportingText = { if (erreurPrenom.value) Text(stringResource(R.string.joueur_erreur_prenom)) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        CarteSection {
            ChoixPoste(
                poste = poste.value,
                erreur = erreurPoste.value,
                onChoix = { p ->
                    poste.value = p
                    estGardien.value = p == Poste.GARDIEN
                    erreurPoste.value = false
                },
            )
            CaseGardien(estGardien = estGardien.value, onChange = { estGardien.value = it })
        }

        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
            OutlinedButton(
                onClick = onRetour,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f).heightIn(min = Dimens.minTouchTarget),
            ) {
                Text(stringResource(R.string.commun_annuler))
            }
            Button(
                onClick = {
                    val prenomPropre = prenom.value.trim()
                    erreurPrenom.value = prenomPropre.isEmpty()
                    erreurPoste.value = poste.value == null
                    if (!erreurPrenom.value && !erreurPoste.value) {
                        onEnregistrer(
                            joueur.copy(
                                prenom = prenomPropre,
                                postePrefere = poste.value,
                                estGardien = estGardien.value,
                            )
                        )
                    }
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f).heightIn(min = Dimens.minTouchTarget),
            ) {
                Text(stringResource(R.string.commun_enregistrer))
            }
        }
        OutlinedButton(
            onClick = { confirmationArchivage.value = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            border = BorderStroke(Dimens.borderThin, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.minTouchTarget),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
                Icon(Icons.Outlined.Archive, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
                Text(stringResource(R.string.joueur_archiver))
            }
        }
    }

    if (confirmationArchivage.value) {
        AlertDialog(
            onDismissRequest = { confirmationArchivage.value = false },
            icon = { Icon(Icons.Outlined.Archive, contentDescription = null) },
            title = { Text(stringResource(R.string.joueur_archiver_titre, joueur.prenom)) },
            text = { Text(stringResource(R.string.joueur_archiver_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmationArchivage.value = false
                        onArchiver()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(stringResource(R.string.joueur_archiver))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmationArchivage.value = false }) {
                    Text(stringResource(R.string.commun_annuler))
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EditPlayerScreenPreview() {
    CoachFootJeuneTheme {
        EditPlayerScreen(
            joueur = Player(id = "p-3", prenom = "Lina", numeroMaillot = 3, postePrefere = Poste.DEFENSEUR),
            onEnregistrer = {},
            onArchiver = {},
            onRetour = {},
        )
    }
}

package com.example.coachfootjeune.ui.players

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.ui.commun.CarteSection
import com.example.coachfootjeune.ui.commun.EnTeteEcran
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens

@Composable
fun AddPlayerScreen(
    onAjouter: (prenom: String, numeroMaillot: Int, poste: Poste?, estGardien: Boolean) -> Unit,
    onRetour: () -> Unit,
){
    val prenom = remember { mutableStateOf("") }
    val numero = remember { mutableStateOf("") }
    val erreurNumero = remember { mutableStateOf(false) }
    val poste = remember { mutableStateOf<Poste?>(null) }
    val estGardien = remember { mutableStateOf(false) }
    val erreurPrenom = remember { mutableStateOf(false) }
    val erreurPoste = remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.spacingMedium, vertical = Dimens.spacingSmall),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
    ){
        EnTeteEcran(titre = stringResource(R.string.joueur_nouveau_titre), onRetour = onRetour)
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
            OutlinedTextField(
                value = numero.value,
                onValueChange = { saisie ->
                    numero.value = saisie.filter { it.isDigit() }.take(NUMERO_MAILLOT_LONGUEUR_MAX)
                    erreurNumero.value = false
                },
                label = { Text(stringResource(R.string.joueur_numero_label)) },
                isError = erreurNumero.value,
                supportingText = { if (erreurNumero.value) Text(stringResource(R.string.joueur_numero_erreur)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                    val numeroValide = numero.value.toIntOrNull()?.takeIf { it >= 1 }
                    erreurNumero.value = numeroValide == null
                    if (!erreurPrenom.value && !erreurPoste.value && numeroValide != null) {
                        onAjouter(prenomPropre, numeroValide, poste.value, estGardien.value)
                    }
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.weight(1f).heightIn(min = Dimens.minTouchTarget),
            ) {
                Text(stringResource(R.string.joueur_ajouter))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddPlayerScreenPreview() {
    CoachFootJeuneTheme {
        AddPlayerScreen(onAjouter = { _, _, _, _ -> }, onRetour = {})
    }
}

private const val NUMERO_MAILLOT_LONGUEUR_MAX = 2

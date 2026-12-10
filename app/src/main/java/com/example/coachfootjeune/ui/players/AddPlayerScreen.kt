package com.example.coachfootjeune.ui.players
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme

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
            .padding(24.dp)
            .safeDrawingPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ){
        Text("Nouveau joueur", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = prenom.value,
            onValueChange = { prenom.value = it; erreurPrenom.value = false },
            label = { Text("Prénom") },
            isError = erreurPrenom.value,
            supportingText = { if (erreurPrenom.value) Text("Le prénom est obligatoire") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = numero.value,
            onValueChange = { saisie ->
                numero.value = saisie.filter { it.isDigit() }.take(2)
                erreurNumero.value = false
            },
            label = { Text("Numéro de maillot") },
            isError = erreurNumero.value,
            supportingText = { if (erreurNumero.value) Text("Le numéro est obligatoire") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Text("Poste préféré", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Poste.entries.forEach { p ->
                FilterChip(
                    selected = poste.value == p,
                    onClick = {
                        poste.value = p
                        estGardien.value = p == Poste.GARDIEN
                        erreurPoste.value = false
                    },
                    label = { Text(p.libelle) },
                )
            }
        }
        if (erreurPoste.value) {
            Text(
                "Le poste est obligatoire",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = estGardien.value, onCheckedChange = { estGardien.value = it })
            Text("Gardien de but")
        }

        // Boutons
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onRetour, modifier = Modifier.weight(1f)) {
                Text("Annuler")
            }
            Button(
                onClick = {
                    val prenomPropre = prenom.value.trim()
                    erreurPrenom.value = prenomPropre.isEmpty()
                    val numeroMaillot = numero.value.toIntOrNull()
                    erreurNumero.value = numeroMaillot == null
                    erreurPoste.value = poste.value == null
                    if (!erreurPrenom.value && numeroMaillot != null && !erreurPoste.value) {
                        onAjouter(prenomPropre, numeroMaillot, poste.value, estGardien.value)
                    }
                },
                modifier = Modifier.weight(1f),
            ) {
                Text("Ajouter")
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
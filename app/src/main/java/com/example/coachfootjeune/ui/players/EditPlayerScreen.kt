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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme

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
            .padding(24.dp)
            .safeDrawingPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Modifier le joueur", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(
            value = prenom.value,
            onValueChange = { prenom.value = it; erreurPrenom.value = false },
            label = { Text("Prénom") },
            isError = erreurPrenom.value,
            supportingText = { if (erreurPrenom.value) Text("Le prénom est obligatoire") },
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
                modifier = Modifier.weight(1f),
            ) {
                Text("Enregistrer")
            }
        }
        OutlinedButton(
            onClick = { confirmationArchivage.value = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Archiver")
        }
    }

    if (confirmationArchivage.value) {
        AlertDialog(
            onDismissRequest = { confirmationArchivage.value = false },
            title = { Text("Archiver ${joueur.prenom} ?") },
            text = { Text("Le joueur n'apparaîtra plus dans l'effectif.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmationArchivage.value = false
                    onArchiver()
                }) {
                    Text("Archiver")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmationArchivage.value = false }) {
                    Text("Annuler")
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

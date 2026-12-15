package com.example.coachfootjeune.ui.players

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme

@Composable
fun PlayersScreen(
    joueurs: List<Player>,
    nombrePresents: Int,
    onChangerPresence: (String, Boolean) -> Unit,
    onAjouter: () -> Unit = {},
    onOuvrirJoueur: (String) -> Unit = {},
    onComposition: () -> Unit = {},
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$nombrePresents / ${joueurs.size} présents",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onComposition) {
                Text("Composition")
            }
            TextButton(onClick = onAjouter) {
                Text("+ Ajouter")
            }
        }


        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(joueurs, key = { it.id }) { joueur ->
                PlayerRow(
                    joueur = joueur,
                    onChangerPresence = onChangerPresence,
                    onClick = { onOuvrirJoueur(joueur.id) },
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun PlayerRow(
    joueur: Player,
    onChangerPresence: (String, Boolean) -> Unit,
    onClick: () -> Unit,
) {
    val poste = if (joueur.estGardien) "Gardien" else joueur.postePrefere?.libelle.orEmpty()
    val couleurPrenom = if (joueur.estPresent) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = joueur.estPresent,
            onCheckedChange = { coche -> onChangerPresence(joueur.id, coche) },
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = joueur.prenom,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = couleurPrenom,
            )
            Text(
                text = poste,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PlayersScreenPreview() {
    val joueurs = listOf(
        Player(id = "p-1", prenom = "Yanis", numeroMaillot = 1, postePrefere = Poste.GARDIEN, estGardien = true),
        Player(id = "p-2", prenom = "Lina", numeroMaillot = 3, postePrefere = Poste.DEFENSEUR),
        Player(id = "p-3", prenom = "Léo", numeroMaillot = 7, postePrefere = Poste.MILIEU, estPresent = false),
        Player(id = "p-4", prenom = "Sami", numeroMaillot = 9, postePrefere = Poste.ATTAQUANT),
    )
    CoachFootJeuneTheme {
        PlayersScreen(
            joueurs = joueurs,
            nombrePresents = joueurs.count { it.estPresent },
            onChangerPresence = { _, _ -> },
            onAjouter = {},
        )
    }
}

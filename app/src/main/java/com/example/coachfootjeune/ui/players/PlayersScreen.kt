package com.example.coachfootjeune.ui.players

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.ui.commun.PastilleNumero
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens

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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.spacingLarge, vertical = Dimens.spacingSmall),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
        ) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
                Text(
                    text = stringResource(R.string.effectif_presents_nombre, nombrePresents, joueurs.size),
                    style = MaterialTheme.typography.displaySmall,
                )
                Text(
                    text = stringResource(R.string.effectif_presents_libelle),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = Dimens.spacingXSmall),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
                FilledTonalButton(
                    onClick = onComposition,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f).heightIn(min = Dimens.minTouchTarget),
                ) {
                    Icon(Icons.Default.SportsSoccer, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
                    Text(stringResource(R.string.effectif_composition), modifier = Modifier.padding(start = Dimens.spacingSmall))
                }
                Button(
                    onClick = onAjouter,
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                    modifier = Modifier.weight(1f).heightIn(min = Dimens.minTouchTarget),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
                    Text(stringResource(R.string.effectif_ajouter), modifier = Modifier.padding(start = Dimens.spacingSmall))
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = Dimens.spacingMedium),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = MaterialTheme.shapes.large.copy(
                bottomStart = MaterialTheme.shapes.extraSmall.bottomStart,
                bottomEnd = MaterialTheme.shapes.extraSmall.bottomEnd,
            ),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = Dimens.spacingXSmall),
            ) {
                items(joueurs, key = { it.id }) { joueur ->
                    PlayerRow(
                        joueur = joueur,
                        onChangerPresence = onChangerPresence,
                        onClick = { onOuvrirJoueur(joueur.id) },
                    )
                    if (joueur != joueurs.last()) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(start = Dimens.spacingMedium + Dimens.avatar + Dimens.spacingMedium),
                        )
                    }
                }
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
    val poste = if (joueur.estGardien) stringResource(R.string.commun_gardien) else joueur.postePrefere?.libelle.orEmpty()
    val couleurPrenom by animateColorAsState(
        if (joueur.estPresent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "couleurPrenom",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.largeTouchTarget)
            .clickable(onClick = onClick)
            .padding(start = Dimens.spacingMedium, end = Dimens.spacingXSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
    ) {
        PastilleNumero(numero = joueur.numeroMaillot, actif = joueur.estPresent)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = joueur.prenom,
                style = MaterialTheme.typography.titleMedium,
                color = couleurPrenom,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = when {
                    joueur.estPresent -> poste
                    poste.isBlank() -> stringResource(R.string.effectif_absent)
                    else -> stringResource(R.string.effectif_absent_poste, poste)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Checkbox(
            checked = joueur.estPresent,
            onCheckedChange = { coche -> onChangerPresence(joueur.id, coche) },
        )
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

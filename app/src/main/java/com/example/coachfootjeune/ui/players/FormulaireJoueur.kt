package com.example.coachfootjeune.ui.players

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.ui.commun.TitreSection
import com.example.coachfootjeune.ui.theme.Dimens

@Composable
internal fun ChoixPoste(poste: Poste?, erreur: Boolean, onChoix: (Poste) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
        TitreSection(
            texte = stringResource(R.string.joueur_poste_prefere),
            couleur = if (erreur) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
            Poste.entries.forEach { p ->
                FilterChip(
                    selected = poste == p,
                    onClick = { onChoix(p) },
                    label = { Text(p.libelle, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.heightIn(min = Dimens.minTouchTarget - Dimens.spacingSmall),
                )
            }
        }
        if (erreur) {
            Text(
                stringResource(R.string.joueur_erreur_poste),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
internal fun CaseGardien(estGardien: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.minTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = estGardien, onCheckedChange = onChange)
        Spacer(modifier = Modifier.width(Dimens.spacingXSmall))
        Text(stringResource(R.string.joueur_gardien_de_but), style = MaterialTheme.typography.bodyLarge)
    }
}

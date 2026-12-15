package com.example.coachfootjeune.ui.commun

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.example.coachfootjeune.R
import com.example.coachfootjeune.ui.theme.Dimens

@Composable
fun LogoClub(taille: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.logo_club),
        contentDescription = null,
        modifier = modifier.size(taille).clip(CircleShape),
    )
}

@Composable
fun EnTeteEcran(
    titre: String,
    onRetour: (() -> Unit)?,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = Dimens.minTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingXSmall),
    ) {
        if (onRetour != null) {
            IconButton(onClick = onRetour) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.commun_retour))
            }
        }
        Text(
            text = titre,
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        actions()
    }
}

@Composable
fun TitreSection(texte: String, modifier: Modifier = Modifier, couleur: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Text(
        text = texte.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = couleur,
        modifier = modifier,
    )
}

@Composable
fun CarteSection(
    modifier: Modifier = Modifier,
    couleur: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = couleur,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(Dimens.borderThin, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(Dimens.spacingMedium),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
            content = content,
        )
    }
}

@Composable
fun PastilleNumero(
    numero: Int,
    modifier: Modifier = Modifier,
    actif: Boolean = true,
    taille: Dp = Dimens.avatar,
) {
    val fond = if (actif) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val texte = if (actif) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(color = fond, shape = CircleShape, modifier = modifier.size(taille)) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = numero.toString(),
                style = MaterialTheme.typography.titleSmall,
                color = texte,
            )
        }
    }
}

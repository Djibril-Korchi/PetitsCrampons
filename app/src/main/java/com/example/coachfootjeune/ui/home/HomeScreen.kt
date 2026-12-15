package com.example.coachfootjeune.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.coachfootjeune.R
import com.example.coachfootjeune.navigation.OngletAccueil
import com.example.coachfootjeune.ui.commun.LogoClub
import com.example.coachfootjeune.ui.theme.Dimens

@Composable
fun HomeScreen(
    ongletSelectionne: OngletAccueil,
    onSelectOnglet: (OngletAccueil) -> Unit,
    onDeconnexion: (() -> Unit)? = null,
    onParametres: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val titre = when (ongletSelectionne) {
        OngletAccueil.EFFECTIF -> stringResource(R.string.accueil_titre_effectif)
        OngletAccueil.MATCH -> stringResource(R.string.accueil_titre_match)
        OngletAccueil.HISTORIQUE -> stringResource(R.string.accueil_titre_historique)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = Dimens.spacingLarge, end = Dimens.spacingSmall, top = Dimens.spacingMedium, bottom = Dimens.spacingSmall),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium),
            ) {
                LogoClub(taille = Dimens.logoSmall)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.marque).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(titre, style = MaterialTheme.typography.headlineMedium)
                }
                if (onParametres != null) {
                    IconButton(onClick = onParametres) {
                        Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.accueil_parametres))
                    }
                }
                if (onDeconnexion != null) {
                    IconButton(onClick = onDeconnexion) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = stringResource(R.string.accueil_deconnexion))
                    }
                }
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest, tonalElevation = 0.dp) {
                    OngletAccueil.entries.forEach { onglet ->
                        NavigationBarItem(
                            selected = onglet == ongletSelectionne,
                            onClick = { onSelectOnglet(onglet) },
                            icon = { Icon(onglet.icone, contentDescription = null) },
                            label = { Text(libelleOnglet(onglet), style = MaterialTheme.typography.labelLarge) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) { content() }
    }
}

@Composable
private fun libelleOnglet(onglet: OngletAccueil): String = when (onglet) {
    OngletAccueil.EFFECTIF -> stringResource(R.string.onglet_effectif)
    OngletAccueil.MATCH -> stringResource(R.string.onglet_match)
    OngletAccueil.HISTORIQUE -> stringResource(R.string.onglet_historique)
}

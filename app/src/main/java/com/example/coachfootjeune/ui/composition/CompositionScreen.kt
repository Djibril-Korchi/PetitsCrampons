package com.example.coachfootjeune.ui.composition

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.model.Dispositif
import com.example.coachfootjeune.domain.model.MatchFormat
import com.example.coachfootjeune.domain.model.Player
import com.example.coachfootjeune.domain.model.Poste
import com.example.coachfootjeune.ui.commun.EnTeteEcran
import com.example.coachfootjeune.ui.commun.TitreSection
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens

private val VertClair = Color(0xFF3E9A5C)
private val VertFonce = Color(0xFF368C52)
private val Ligne = Color.White.copy(alpha = 0.85f)
private val JauneGardien = Color(0xFFFFD54F)
private val Encre = Color(0xFF0D1620)
private val FormePion = RoundedCornerShape(50)
private val LargeurEmplacement = 76.dp
private val HauteurEmplacement = 40.dp

@Composable
fun CompositionRoute(
    onRetour: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CompositionViewModel = viewModel(factory = CompositionViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CompositionScreen(
        state = state,
        onChangerFormat = viewModel::changerFormat,
        onChangerDispositif = viewModel::changerDispositif,
        onPlacer = viewModel::placer,
        onRetirer = viewModel::retirer,
        onClicJoueurBanc = viewModel::cliquerJoueurBanc,
        onClicEmplacement = viewModel::cliquerEmplacement,
        onClicBanc = viewModel::cliquerBanc,
        onValider = viewModel::valider,
        onRetour = onRetour,
        modifier = modifier,
    )
}

@Composable
fun CompositionScreen(
    state: CompositionUiState,
    onChangerFormat: (MatchFormat) -> Unit,
    onChangerDispositif: (Dispositif) -> Unit,
    onPlacer: (joueurId: String, index: Int) -> Unit,
    onRetirer: (joueurId: String) -> Unit,
    onClicJoueurBanc: (joueurId: String) -> Unit,
    onClicEmplacement: (index: Int) -> Unit,
    onClicBanc: () -> Unit,
    onValider: () -> Unit,
    onRetour: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glisser = remember { EtatGlisser() }
    val deposer: (String, CibleDepot) -> Unit = { joueurId, cible ->
        when (cible) {
            is CibleDepot.Emplacement -> onPlacer(joueurId, cible.index)
            CibleDepot.Banc -> onRetirer(joueurId)
        }
    }

    Box(modifier = modifier.fillMaxSize().onGloballyPositioned { glisser.origineEcran = it.positionInRoot() }) {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = Dimens.spacingMedium),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
        ) {
            EnTeteComposition(onRetour = onRetour)
            SelecteurFormat(format = state.format, onChangerFormat = onChangerFormat)
            SelecteurDispositif(dispositif = state.dispositif, onChangerDispositif = onChangerDispositif)
            AideComposition(state = state)
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Terrain(
                    state = state,
                    glisser = glisser,
                    onDeposer = deposer,
                    onClicEmplacement = onClicEmplacement,
                    modifier = Modifier.aspectRatio(0.68f, matchHeightConstraintsFirst = true),
                )
            }
            Avertissements(state = state)
            Banc(
                joueurs = state.banc,
                joueurSelectionneId = state.joueurSelectionneId,
                glisser = glisser,
                onDeposer = deposer,
                onClicJoueur = onClicJoueurBanc,
                onClicBanc = onClicBanc,
            )
            Button(
                onClick = onValider,
                enabled = !state.estValidee,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.minTouchTarget)
                    .padding(bottom = Dimens.spacingSmall),
            ) {
                if (state.estValidee) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
                }
                Text(
                    stringResource(if (state.estValidee) R.string.composition_validee else R.string.composition_valider),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = if (state.estValidee) Dimens.spacingSmall else 0.dp),
                )
            }
        }
        PionFlottant(glisser = glisser)
    }
}

@Composable
private fun EnTeteComposition(onRetour: () -> Unit) {
    EnTeteEcran(titre = stringResource(R.string.composition_titre), onRetour = onRetour)
}

@Composable
private fun SelecteurFormat(format: MatchFormat, onChangerFormat: (MatchFormat) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)) {
        TitreSection(texte = stringResource(R.string.composition_format))
        MatchFormat.entries.forEach { f ->
            FilterChip(
                selected = f == format,
                onClick = { onChangerFormat(f) },
                label = { Text(stringResource(R.string.format_joueurs, f.joueursParEquipe), style = MaterialTheme.typography.labelLarge) },
                shape = MaterialTheme.shapes.medium,
            )
        }
    }
}

@Composable
private fun SelecteurDispositif(dispositif: Dispositif, onChangerDispositif: (Dispositif) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
    ) {
        TitreSection(texte = stringResource(R.string.composition_dispositif))
        Dispositif.pour(dispositif.format).forEach { d ->
            FilterChip(
                selected = d == dispositif,
                onClick = { onChangerDispositif(d) },
                label = { Text(d.libelle, style = MaterialTheme.typography.labelLarge) },
                shape = MaterialTheme.shapes.medium,
            )
        }
    }
}

@Composable
private fun AideComposition(state: CompositionUiState) {
    val selection = state.joueurSelectionne
    val texte = when {
        selection == null -> stringResource(R.string.composition_aide_defaut)
        state.banc.any { it.id == selection.id } -> stringResource(R.string.composition_aide_entrer, selection.prenom)
        else -> stringResource(R.string.composition_aide_deplacer, selection.prenom)
    }
    Text(
        texte,
        style = MaterialTheme.typography.bodyMedium,
        color = if (selection == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun Terrain(
    state: CompositionUiState,
    glisser: EtatGlisser,
    onDeposer: (String, CibleDepot) -> Unit,
    onClicEmplacement: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.clip(MaterialTheme.shapes.large)) {
        LignesTerrain(modifier = Modifier.fillMaxSize())
        val positions = positionsEmplacements(state.dispositif)
        state.emplacements.forEach { emplacement ->
            val position = positions.getOrElse(emplacement.index) { Offset(0.5f, 0.5f) }
            EmplacementTerrain(
                emplacement = emplacement,
                selectionne = emplacement.joueur != null && emplacement.joueur.id == state.joueurSelectionneId,
                glisser = glisser,
                onDeposer = onDeposer,
                onClick = { onClicEmplacement(emplacement.index) },
                modifier = Modifier.offset(
                    x = maxWidth * position.x - LargeurEmplacement / 2,
                    y = maxHeight * position.y - HauteurEmplacement / 2,
                ),
            )
        }
    }
}

@Composable
private fun LignesTerrain(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val largeur = size.width
        val hauteur = size.height
        val bandes = 8
        repeat(bandes) { i ->
            drawRect(
                color = if (i % 2 == 0) VertClair else VertFonce,
                topLeft = Offset(0f, hauteur * i / bandes),
                size = Size(largeur, hauteur / bandes),
            )
        }
        val epaisseur = 2.dp.toPx()
        val trait = Stroke(width = epaisseur)
        val marge = 10.dp.toPx()
        drawRect(Ligne, topLeft = Offset(marge, marge), size = Size(largeur - 2 * marge, hauteur - 2 * marge), style = trait)
        drawLine(Ligne, Offset(marge, hauteur / 2), Offset(largeur - marge, hauteur / 2), strokeWidth = epaisseur)
        drawCircle(Ligne, radius = largeur * 0.15f, center = center, style = trait)
        drawCircle(Ligne, radius = 3.dp.toPx(), center = center)

        val surfaceLargeur = largeur * 0.55f
        val surfaceHauteur = hauteur * 0.14f
        val butLargeur = largeur * 0.25f
        val butProfondeur = marge * 0.7f
        val gauche = (largeur - surfaceLargeur) / 2
        drawRect(Ligne, topLeft = Offset(gauche, marge), size = Size(surfaceLargeur, surfaceHauteur), style = trait)
        drawRect(Ligne, topLeft = Offset(gauche, hauteur - marge - surfaceHauteur), size = Size(surfaceLargeur, surfaceHauteur), style = trait)
        drawRect(Ligne, topLeft = Offset((largeur - butLargeur) / 2, marge - butProfondeur), size = Size(butLargeur, butProfondeur), style = trait)
        drawRect(Ligne, topLeft = Offset((largeur - butLargeur) / 2, hauteur - marge), size = Size(butLargeur, butProfondeur), style = trait)
    }
}

@Composable
private fun EmplacementTerrain(
    emplacement: EmplacementUi,
    selectionne: Boolean,
    glisser: EtatGlisser,
    onDeposer: (String, CibleDepot) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val index = emplacement.index
    DisposableEffect(glisser, index) {
        onDispose { glisser.zonesEmplacements.remove(index) }
    }
    val survole = glisser.cibleSous() == CibleDepot.Emplacement(index)
    val joueur = emplacement.joueur
    val fond = if (emplacement.estPosteGardien) JauneGardien else Color.White
    val bordure = when {
        selectionne || survole -> MaterialTheme.colorScheme.primary
        joueur != null && emplacement.estPosteGardien && !joueur.estGardien -> MaterialTheme.colorScheme.error
        else -> null
    }

    Box(
        modifier = modifier
            .size(LargeurEmplacement, HauteurEmplacement)
            .onGloballyPositioned { glisser.zonesEmplacements[index] = it.boundsInRoot() },
        contentAlignment = Alignment.Center,
    ) {
        if (joueur != null) {
            PionJoueur(
                joueur = joueur,
                fond = fond,
                bordure = bordure,
                glisser = glisser,
                onDeposer = onDeposer,
                onClick = onClick,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            EmplacementVide(
                estPosteGardien = emplacement.estPosteGardien,
                bordure = bordure ?: if (emplacement.estPosteGardien) JauneGardien else Color.White,
                onClick = onClick,
            )
        }
    }
}

@Composable
private fun EmplacementVide(estPosteGardien: Boolean, bordure: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(FormePion)
            .background(Color.White.copy(alpha = if (estPosteGardien) 0.35f else 0.2f))
            .border(2.dp, bordure, FormePion)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(if (estPosteGardien) R.string.commun_gardien else R.string.composition_emplacement_vide),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}

@Composable
private fun Banc(
    joueurs: List<Player>,
    joueurSelectionneId: String?,
    glisser: EtatGlisser,
    onDeposer: (String, CibleDepot) -> Unit,
    onClicJoueur: (String) -> Unit,
    onClicBanc: () -> Unit,
) {
    val survole = glisser.cibleSous() == CibleDepot.Banc
    val forme = MaterialTheme.shapes.large
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { glisser.zoneBanc = it.boundsInRoot() }
            .clip(forme)
            .background(if (survole) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(
                if (survole) 2.dp else Dimens.borderThin,
                if (survole) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                forme,
            )
            .clickable(onClick = onClicBanc)
            .padding(Dimens.spacingMedium),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
    ) {
        TitreSection(texte = stringResource(R.string.composition_banc, joueurs.size))
        if (joueurs.isEmpty()) {
            Text(
                stringResource(R.string.composition_banc_vide),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            FlowRow(
                modifier = Modifier.heightIn(max = 112.dp).verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
                verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
            ) {
                joueurs.forEach { joueur ->
                    PionJoueur(
                        joueur = joueur,
                        fond = MaterialTheme.colorScheme.surface,
                        bordure = if (joueur.id == joueurSelectionneId) MaterialTheme.colorScheme.primary else null,
                        glisser = glisser,
                        onDeposer = onDeposer,
                        onClick = { onClicJoueur(joueur.id) },
                        modifier = Modifier.heightIn(min = HauteurEmplacement),
                    )
                }
            }
        }
    }
}

@Composable
private fun PionJoueur(
    joueur: Player,
    fond: Color,
    bordure: Color?,
    glisser: EtatGlisser,
    onDeposer: (String, CibleDepot) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val origine = remember { mutableStateOf(Offset.Zero) }
    val deposer by rememberUpdatedState(onDeposer)
    val enCours = glisser.joueur?.id == joueur.id

    EtiquetteJoueur(
        joueur = joueur,
        fond = fond,
        bordure = bordure,
        modifier = modifier
            .alpha(if (enCours) 0.3f else 1f)
            .onGloballyPositioned { origine.value = it.positionInRoot() }
            .pointerInput(joueur.id) {
                detectDragGestures(
                    onDragStart = { depart -> glisser.commencer(joueur, origine.value + depart) },
                    onDragEnd = {
                        glisser.cibleSous()?.let { cible -> deposer(joueur.id, cible) }
                        glisser.arreter()
                    },
                    onDragCancel = { glisser.arreter() },
                    onDrag = { change, deplacement ->
                        change.consume()
                        glisser.deplacer(deplacement)
                    },
                )
            }
            .clickable(onClick = onClick),
    )
}

@Composable
private fun EtiquetteJoueur(joueur: Player, fond: Color, bordure: Color?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(FormePion)
            .background(fond)
            .border(if (bordure != null) 3.dp else Dimens.borderThin, bordure ?: Encre.copy(alpha = 0.12f), FormePion)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (joueur.estGardien) stringResource(R.string.composition_joueur_gardien, joueur.prenom) else joueur.prenom,
            style = MaterialTheme.typography.labelLarge,
            color = Encre,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PionFlottant(glisser: EtatGlisser) {
    val joueur = glisser.joueur ?: return
    EtiquetteJoueur(
        joueur = joueur,
        fond = Color.White,
        bordure = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .offset { (glisser.position - glisser.origineEcran).round() }
            .graphicsLayer {
                translationX = -size.width / 2
                translationY = -size.height / 2
                scaleX = 1.1f
                scaleY = 1.1f
                shadowElevation = 8.dp.toPx()
            },
    )
}

@Composable
private fun Avertissements(state: CompositionUiState) {
    state.avertissements.forEach { avertissement ->
        val texte = when (avertissement) {
            AvertissementComposition.GARDIEN_NON_GARDIEN ->
                stringResource(R.string.composition_avertissement_gardien, state.gardien?.prenom.toString())
            AvertissementComposition.INCOMPLETE ->
                stringResource(R.string.composition_avertissement_incomplete, state.nombreTitulaires, state.emplacements.size)
        }
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = Dimens.spacingSmall + Dimens.spacingXSmall, vertical = Dimens.spacingSmall),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(Dimens.iconSmall))
                Text(texte, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private fun positionsEmplacements(dispositif: Dispositif): List<Offset> {
    val lignes = dispositif.lignes
    val positions = mutableListOf(Offset(0.5f, 0.9f))
    lignes.forEachIndexed { numeroLigne, nombre ->
        val y = if (lignes.size == 1) 0.5f else 0.7f - 0.48f * numeroLigne / (lignes.size - 1)
        val etendue = if (nombre == 2) 0.46f else 0.6f
        repeat(nombre) { i ->
            val x = if (nombre == 1) 0.5f else 0.5f - etendue / 2 + etendue * i / (nombre - 1)
            positions += Offset(x, y)
        }
    }
    return positions
}

private sealed interface CibleDepot {
    data class Emplacement(val index: Int) : CibleDepot
    data object Banc : CibleDepot
}

@Stable
private class EtatGlisser {
    var joueur by mutableStateOf<Player?>(null)
        private set
    var position by mutableStateOf(Offset.Zero)
        private set
    var origineEcran = Offset.Zero
    var zoneBanc = Rect.Zero
    val zonesEmplacements = mutableMapOf<Int, Rect>()

    fun commencer(joueur: Player, depart: Offset) {
        this.joueur = joueur
        position = depart
    }

    fun deplacer(deplacement: Offset) {
        position += deplacement
    }

    fun arreter() {
        joueur = null
    }

    fun cibleSous(): CibleDepot? {
        if (joueur == null) return null
        zonesEmplacements.entries.firstOrNull { it.value.contains(position) }?.let { return CibleDepot.Emplacement(it.key) }
        return if (zoneBanc.contains(position)) CibleDepot.Banc else null
    }
}

private val joueursApercu = listOf(
    Player(id = "p-1", prenom = "Yanis", numeroMaillot = 1, postePrefere = Poste.GARDIEN, estGardien = true),
    Player(id = "p-2", prenom = "Tom", numeroMaillot = 2, postePrefere = Poste.GARDIEN, estGardien = true),
    Player(id = "p-3", prenom = "Lina", numeroMaillot = 3, postePrefere = Poste.DEFENSEUR),
    Player(id = "p-4", prenom = "Adam", numeroMaillot = 4, postePrefere = Poste.DEFENSEUR),
    Player(id = "p-5", prenom = "Jade", numeroMaillot = 5, postePrefere = Poste.DEFENSEUR),
    Player(id = "p-7", prenom = "Léo", numeroMaillot = 7, postePrefere = Poste.MILIEU),
    Player(id = "p-8", prenom = "Inès", numeroMaillot = 8, postePrefere = Poste.MILIEU),
    Player(id = "p-9", prenom = "Ilyès", numeroMaillot = 9, postePrefere = Poste.MILIEU),
    Player(id = "p-10", prenom = "Sami", numeroMaillot = 10, postePrefere = Poste.ATTAQUANT),
)

private fun etatApercu(dispositif: Dispositif, titulaires: List<Player?>): CompositionUiState {
    val emplacements = List(dispositif.format.joueursParEquipe) { EmplacementUi(it, titulaires.getOrNull(it)) }
    val ids = titulaires.mapNotNull { it?.id }
    return CompositionUiState(dispositif = dispositif, emplacements = emplacements, banc = joueursApercu.filter { it.id !in ids })
}

@Composable
private fun CompositionScreenApercu(state: CompositionUiState) {
    CoachFootJeuneTheme {
        CompositionScreen(
            state = state,
            onChangerFormat = {},
            onChangerDispositif = {},
            onPlacer = { _, _ -> },
            onRetirer = {},
            onClicJoueurBanc = {},
            onClicEmplacement = {},
            onClicBanc = {},
            onValider = {},
            onRetour = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun CompositionScreenA5Preview() {
    val j = joueursApercu
    CompositionScreenApercu(etatApercu(Dispositif.CINQ_2_1_1, listOf(j[0], j[2], null, j[5], j[8])))
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun CompositionScreenA8Preview() {
    val j = joueursApercu
    CompositionScreenApercu(etatApercu(Dispositif.HUIT_3_3_1, listOf(j[2], j[3], j[4], null, j[5], j[6], j[7], j[8])))
}

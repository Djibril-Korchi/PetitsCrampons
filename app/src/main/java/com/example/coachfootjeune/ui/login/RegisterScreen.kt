package com.example.coachfootjeune.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.coachfootjeune.R
import com.example.coachfootjeune.domain.validation.RegleMotDePasse
import com.example.coachfootjeune.domain.validation.ValidationAuth
import com.example.coachfootjeune.ui.commun.CarteSection
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens

@Composable
fun RegisterScreen(
    erreur: String?,
    onInscription: (nom: String, email: String, motDePasse: String) -> Unit,
    onAllerConnexion: () -> Unit,
    onSaisie: () -> Unit,
    emailDejaUtilise: (String) -> Boolean = { false },
) {
    val nom = rememberSaveable { mutableStateOf("") }
    val email = rememberSaveable { mutableStateOf("") }
    val motDePasse = rememberSaveable { mutableStateOf("") }
    val confirmation = rememberSaveable { mutableStateOf("") }
    val erreurNom = rememberSaveable { mutableStateOf<String?>(null) }
    val erreurEmail = rememberSaveable { mutableStateOf<String?>(null) }
    val erreurMotDePasse = rememberSaveable { mutableStateOf<String?>(null) }
    val erreurConfirmation = rememberSaveable { mutableStateOf<String?>(null) }
    val consentement = rememberSaveable { mutableStateOf(false) }
    val erreurConsentement = rememberSaveable { mutableStateOf<String?>(null) }

    val messageNomObligatoire = stringResource(R.string.inscription_erreur_nom_obligatoire)
    val messageEmailObligatoire = stringResource(R.string.auth_erreur_email_obligatoire)
    val messageEmailInvalide = stringResource(R.string.auth_erreur_email_invalide)
    val messageEmailUtilise = stringResource(R.string.inscription_erreur_email_utilise)
    val messageMotDePasseRegles = stringResource(R.string.inscription_erreur_mot_de_passe_regles)
    val messageConfirmation = stringResource(R.string.inscription_erreur_confirmation)
    val messageConsentement = stringResource(R.string.inscription_erreur_consentement)

    val valider = {
        erreurNom.value = if (nom.value.isBlank()) messageNomObligatoire else null
        erreurEmail.value = when {
            email.value.isBlank() -> messageEmailObligatoire
            !ValidationAuth.emailValide(email.value) -> messageEmailInvalide
            emailDejaUtilise(email.value) -> messageEmailUtilise
            else -> null
        }
        erreurMotDePasse.value = if (!ValidationAuth.motDePasseValide(motDePasse.value)) {
            messageMotDePasseRegles
        } else {
            null
        }
        erreurConfirmation.value =
            if (confirmation.value != motDePasse.value) messageConfirmation else null
        erreurConsentement.value =
            if (!consentement.value) messageConsentement else null

        val toutEstValide = listOf(erreurNom, erreurEmail, erreurMotDePasse, erreurConfirmation, erreurConsentement)
            .all { it.value == null }
        if (toutEstValide) onInscription(nom.value.trim(), email.value, motDePasse.value)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.spacingLarge, vertical = Dimens.spacingMedium),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
    ) {
        EnTeteAuth(
            titre = stringResource(R.string.inscription_titre),
            sousTitre = stringResource(R.string.inscription_sous_titre),
        )
        OutlinedTextField(
            value = nom.value,
            onValueChange = { nom.value = it; erreurNom.value = null; onSaisie() },
            label = { Text(stringResource(R.string.inscription_nom)) },
            isError = erreurNom.value != null,
            supportingText = { erreurNom.value?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = email.value,
            onValueChange = { email.value = it; erreurEmail.value = null; onSaisie() },
            label = { Text(stringResource(R.string.auth_email)) },
            isError = erreurEmail.value != null,
            supportingText = { erreurEmail.value?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        )
        ChampMotDePasse(
            valeur = motDePasse.value,
            onValeurChange = { motDePasse.value = it; erreurMotDePasse.value = null; onSaisie() },
            libelle = stringResource(R.string.auth_mot_de_passe),
            messageErreur = erreurMotDePasse.value,
            imeAction = ImeAction.Next,
        )
        ReglesMotDePasse(motDePasse.value)
        ChampMotDePasse(
            valeur = confirmation.value,
            onValeurChange = { confirmation.value = it; erreurConfirmation.value = null; onSaisie() },
            libelle = stringResource(R.string.inscription_confirmer_mot_de_passe),
            messageErreur = erreurConfirmation.value,
            imeAction = ImeAction.Done,
        )
        ConsentementRgpd(
            accepte = consentement.value,
            onChange = { consentement.value = it; erreurConsentement.value = null; onSaisie() },
            messageErreur = erreurConsentement.value,
        )
        MessageErreurAuth(erreur)
        Button(
            onClick = valider,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.minTouchTarget),
        ) {
            Text(stringResource(R.string.inscription_bouton), style = MaterialTheme.typography.titleMedium)
        }
        TextButton(
            onClick = onAllerConnexion,
            modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.minTouchTarget),
        ) {
            Text(stringResource(R.string.inscription_aller_connexion))
        }
    }
}

@Composable
private fun ReglesMotDePasse(motDePasse: String) {
    Column(
        modifier = Modifier.padding(horizontal = Dimens.spacingXSmall),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingXSmall),
    ) {
        RegleMotDePasse.entries.forEach { regle ->
            val respectee = regle.estRespectee(motDePasse)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (respectee) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = stringResource(
                        if (respectee) R.string.inscription_regle_respectee else R.string.inscription_regle_non_respectee,
                    ),
                    tint = if (respectee) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(Dimens.iconSmall),
                )
                Spacer(modifier = Modifier.width(Dimens.spacingSmall))
                Text(
                    regle.libelle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (respectee) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ConsentementRgpd(accepte: Boolean, onChange: (Boolean) -> Unit, messageErreur: String?) {
    CarteSection {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = accepte, role = Role.Checkbox, onValueChange = onChange),
        ) {
            Checkbox(checked = accepte, onCheckedChange = null)
            Spacer(modifier = Modifier.width(Dimens.spacingMedium))
            Text(
                stringResource(R.string.inscription_consentement),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Text(
            stringResource(R.string.inscription_rgpd),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (messageErreur != null) {
            Text(messageErreur, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterScreenPreview() {
    CoachFootJeuneTheme {
        RegisterScreen(erreur = null, onInscription = { _, _, _ -> }, onAllerConnexion = {}, onSaisie = {})
    }
}

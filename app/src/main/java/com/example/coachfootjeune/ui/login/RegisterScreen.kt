package com.example.coachfootjeune.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coachfootjeune.domain.validation.RegleMotDePasse
import com.example.coachfootjeune.domain.validation.ValidationAuth
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme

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

    val valider = {
        erreurNom.value = if (nom.value.isBlank()) "Le nom est obligatoire" else null
        erreurEmail.value = when {
            email.value.isBlank() -> "L'e-mail est obligatoire"
            !ValidationAuth.emailValide(email.value) -> "L'adresse e-mail n'est pas valide"
            emailDejaUtilise(email.value) -> "Un compte existe déjà avec cet e-mail"
            else -> null
        }
        erreurMotDePasse.value = if (!ValidationAuth.motDePasseValide(motDePasse.value)) {
            "Le mot de passe ne respecte pas toutes les règles"
        } else {
            null
        }
        erreurConfirmation.value =
            if (confirmation.value != motDePasse.value) "Les mots de passe ne correspondent pas" else null
        erreurConsentement.value =
            if (!consentement.value) "Vous devez accepter le traitement de vos données pour créer un compte" else null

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
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        EnTeteAuth(titre = "Créer un compte", sousTitre = "Gérez votre équipe en quelques secondes.")
        OutlinedTextField(
            value = nom.value,
            onValueChange = { nom.value = it; erreurNom.value = null; onSaisie() },
            label = { Text("Nom du coach") },
            isError = erreurNom.value != null,
            supportingText = { erreurNom.value?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = email.value,
            onValueChange = { email.value = it; erreurEmail.value = null; onSaisie() },
            label = { Text("E-mail") },
            isError = erreurEmail.value != null,
            supportingText = { erreurEmail.value?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        ChampMotDePasse(
            valeur = motDePasse.value,
            onValeurChange = { motDePasse.value = it; erreurMotDePasse.value = null; onSaisie() },
            libelle = "Mot de passe",
            messageErreur = erreurMotDePasse.value,
            imeAction = ImeAction.Next,
        )
        ReglesMotDePasse(motDePasse.value)
        ChampMotDePasse(
            valeur = confirmation.value,
            onValeurChange = { confirmation.value = it; erreurConfirmation.value = null; onSaisie() },
            libelle = "Confirmer le mot de passe",
            messageErreur = erreurConfirmation.value,
            imeAction = ImeAction.Done,
        )
        ConsentementRgpd(
            accepte = consentement.value,
            onChange = { consentement.value = it; erreurConsentement.value = null; onSaisie() },
            messageErreur = erreurConsentement.value,
        )
        MessageErreurAuth(erreur)
        Button(onClick = valider, modifier = Modifier.fillMaxWidth()) {
            Text("Créer mon compte")
        }
        TextButton(onClick = onAllerConnexion, modifier = Modifier.fillMaxWidth()) {
            Text("Déjà un compte ? Se connecter")
        }
    }
}

/** Liste des règles du mot de passe, cochées au fur et à mesure de la saisie. */
@Composable
private fun ReglesMotDePasse(motDePasse: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        RegleMotDePasse.entries.forEach { regle ->
            val respectee = regle.estRespectee(motDePasse)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (respectee) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (respectee) "Règle respectée" else "Règle non respectée",
                    tint = if (respectee) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    regle.libelle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (respectee) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Information et consentement RGPD avant la création du compte. */
@Composable
private fun ConsentementRgpd(accepte: Boolean, onChange: (Boolean) -> Unit, messageErreur: String?) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = accepte, role = Role.Checkbox, onValueChange = onChange),
        ) {
            Checkbox(checked = accepte, onCheckedChange = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "J'accepte que mon nom et mon e-mail soient utilisés uniquement pour gérer mon compte coach.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Text(
            "Conformément au RGPD, votre mot de passe n'est jamais stocké en clair et vos données ne sont pas " +
                "transmises à des tiers. Vous pouvez demander leur consultation ou leur suppression à tout moment.",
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

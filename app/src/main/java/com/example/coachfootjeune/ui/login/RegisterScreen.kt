package com.example.coachfootjeune.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coachfootjeune.domain.validation.ValidationAuth
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme

@Composable
fun RegisterScreen(
    erreur: String?,
    onInscription: (nom: String, email: String, motDePasse: String) -> Unit,
    onAllerConnexion: () -> Unit,
    onSaisie: () -> Unit,
) {
    val nom = rememberSaveable { mutableStateOf("") }
    val email = rememberSaveable { mutableStateOf("") }
    val motDePasse = rememberSaveable { mutableStateOf("") }
    val confirmation = rememberSaveable { mutableStateOf("") }
    val erreurNom = rememberSaveable { mutableStateOf<String?>(null) }
    val erreurEmail = rememberSaveable { mutableStateOf<String?>(null) }
    val erreurMotDePasse = rememberSaveable { mutableStateOf<String?>(null) }
    val erreurConfirmation = rememberSaveable { mutableStateOf<String?>(null) }

    val valider = {
        erreurNom.value = if (nom.value.isBlank()) "Le nom est obligatoire" else null
        erreurEmail.value = when {
            email.value.isBlank() -> "L'e-mail est obligatoire"
            !ValidationAuth.emailValide(email.value) -> "L'adresse e-mail n'est pas valide"
            else -> null
        }
        erreurMotDePasse.value = if (!ValidationAuth.motDePasseValide(motDePasse.value)) {
            "Au moins ${ValidationAuth.LONGUEUR_MIN_MOT_DE_PASSE} caractères"
        } else {
            null
        }
        erreurConfirmation.value =
            if (confirmation.value != motDePasse.value) "Les mots de passe ne correspondent pas" else null

        val toutEstValide = listOf(erreurNom, erreurEmail, erreurMotDePasse, erreurConfirmation).all { it.value == null }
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
        ChampMotDePasse(
            valeur = confirmation.value,
            onValeurChange = { confirmation.value = it; erreurConfirmation.value = null; onSaisie() },
            libelle = "Confirmer le mot de passe",
            messageErreur = erreurConfirmation.value,
            imeAction = ImeAction.Done,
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

@Preview(showBackground = true)
@Composable
private fun RegisterScreenPreview() {
    CoachFootJeuneTheme {
        RegisterScreen(erreur = null, onInscription = { _, _, _ -> }, onAllerConnexion = {}, onSaisie = {})
    }
}

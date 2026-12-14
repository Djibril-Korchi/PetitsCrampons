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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.coachfootjeune.data.repository.InMemoryAuthRepository
import com.example.coachfootjeune.domain.validation.ValidationAuth
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme

@Composable
fun LoginScreen(
    erreur: String?,
    onConnexion: (email: String, motDePasse: String) -> Unit,
    onAllerInscription: () -> Unit,
    onSaisie: () -> Unit,
) {
    val email = rememberSaveable { mutableStateOf("") }
    val motDePasse = rememberSaveable { mutableStateOf("") }
    val erreurEmail = rememberSaveable { mutableStateOf<String?>(null) }
    val erreurMotDePasse = rememberSaveable { mutableStateOf<String?>(null) }

    val valider = {
        erreurEmail.value = when {
            email.value.isBlank() -> "L'e-mail est obligatoire"
            !ValidationAuth.emailValide(email.value) -> "L'adresse e-mail n'est pas valide"
            else -> null
        }
        erreurMotDePasse.value = if (motDePasse.value.isEmpty()) "Le mot de passe est obligatoire" else null
        if (erreurEmail.value == null && erreurMotDePasse.value == null) {
            onConnexion(email.value, motDePasse.value)
        }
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
        EnTeteAuth(titre = "Connexion", sousTitre = "Retrouvez votre effectif et vos matchs.")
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
            imeAction = ImeAction.Done,
        )
        MessageErreurAuth(erreur)
        Button(onClick = valider, modifier = Modifier.fillMaxWidth()) {
            Text("Se connecter")
        }
        TextButton(onClick = onAllerInscription, modifier = Modifier.fillMaxWidth()) {
            Text("Pas encore de compte ? Créer un compte")
        }
        Text(
            "Compte de démonstration : ${InMemoryAuthRepository.EMAIL_DEMO} / ${InMemoryAuthRepository.MOT_DE_PASSE_DEMO}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    CoachFootJeuneTheme {
        LoginScreen(erreur = null, onConnexion = { _, _ -> }, onAllerInscription = {}, onSaisie = {})
    }
}

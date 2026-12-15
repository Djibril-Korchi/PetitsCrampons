package com.example.coachfootjeune.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.coachfootjeune.R
import com.example.coachfootjeune.data.repository.InMemoryAuthRepository
import com.example.coachfootjeune.domain.validation.ValidationAuth
import com.example.coachfootjeune.ui.theme.CoachFootJeuneTheme
import com.example.coachfootjeune.ui.theme.Dimens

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

    val messageEmailObligatoire = stringResource(R.string.auth_erreur_email_obligatoire)
    val messageEmailInvalide = stringResource(R.string.auth_erreur_email_invalide)
    val messageMotDePasseObligatoire = stringResource(R.string.auth_erreur_mot_de_passe_obligatoire)

    val valider = {
        erreurEmail.value = when {
            email.value.isBlank() -> messageEmailObligatoire
            !ValidationAuth.emailValide(email.value) -> messageEmailInvalide
            else -> null
        }
        erreurMotDePasse.value = if (motDePasse.value.isEmpty()) messageMotDePasseObligatoire else null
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
            .padding(horizontal = Dimens.spacingLarge, vertical = Dimens.spacingMedium),
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
    ) {
        EnTeteAuth(
            titre = stringResource(R.string.connexion_titre),
            sousTitre = stringResource(R.string.connexion_sous_titre),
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
            imeAction = ImeAction.Done,
        )
        MessageErreurAuth(erreur)
        Button(
            onClick = valider,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.minTouchTarget),
        ) {
            Text(stringResource(R.string.connexion_bouton), style = MaterialTheme.typography.titleMedium)
        }
        TextButton(
            onClick = onAllerInscription,
            modifier = Modifier.fillMaxWidth().heightIn(min = Dimens.minTouchTarget),
        ) {
            Text(stringResource(R.string.connexion_aller_inscription))
        }
        Text(
            stringResource(
                R.string.connexion_compte_demo,
                InMemoryAuthRepository.EMAIL_DEMO,
                InMemoryAuthRepository.MOT_DE_PASSE_DEMO,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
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

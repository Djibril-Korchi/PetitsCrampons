package com.example.coachfootjeune.ui.match

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class FichierMatchStockageTest {

    @get:Rule
    val dossier = TemporaryFolder()

    private val sauvegarde = MatchUiState(
        adversaire = "FC Voisins",
        terrain = joueursMatchExemple.take(5),
        banc = joueursMatchExemple.drop(5),
    ).versSauvegarde(tempsCumuleMs = 1_000L, debutCourantMs = null, prochaineRotationMs = 300_000L)

    private fun fichier() = File(dossier.root, "match.json")

    @Test
    fun `charger_noFile_returnsNull`() {
        assertNull(FichierMatchStockage(fichier()).charger())
    }

    @Test
    fun `enregistrer_thenCharger_returnsSameSave`() {
        val stockage = FichierMatchStockage(fichier())

        stockage.enregistrer(sauvegarde)

        assertEquals(sauvegarde, stockage.charger())
    }

    @Test
    fun `enregistrer_twice_keepsLatestAndNoTempFile`() {
        val stockage = FichierMatchStockage(fichier())
        stockage.enregistrer(sauvegarde)

        stockage.enregistrer(sauvegarde.copy(numeroMatch = 3))

        assertEquals(3, stockage.charger()?.numeroMatch)
        assertFalse(File(dossier.root, "match.json.tmp").exists())
    }

    @Test
    fun `charger_corruptedFile_returnsNull`() {
        fichier().writeText("{ pas du json")

        assertNull(FichierMatchStockage(fichier()).charger())
    }

    @Test
    fun `charger_incompleteJson_returnsNull`() {
        fichier().writeText("{\"adversaire\":\"FC Voisins\"}")

        assertNull(FichierMatchStockage(fichier()).charger())
    }
}

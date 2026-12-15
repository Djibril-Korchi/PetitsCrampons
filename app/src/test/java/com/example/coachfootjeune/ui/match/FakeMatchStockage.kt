package com.example.coachfootjeune.ui.match

import java.io.IOException

class FakeMatchStockage(var sauvegarde: SauvegardeMatch? = null) : MatchStockage {

    var shouldFail = false
    var enregistrements = 0

    override fun charger(): SauvegardeMatch? = sauvegarde

    override fun enregistrer(sauvegarde: SauvegardeMatch) {
        if (shouldFail) throw IOException("disque plein")
        enregistrements++
        this.sauvegarde = sauvegarde
    }
}

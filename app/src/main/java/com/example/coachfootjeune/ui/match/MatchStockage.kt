package com.example.coachfootjeune.ui.match

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

interface MatchStockage {
    fun charger(): SauvegardeMatch?
    fun enregistrer(sauvegarde: SauvegardeMatch)

    object Aucun : MatchStockage {
        override fun charger(): SauvegardeMatch? = null
        override fun enregistrer(sauvegarde: SauvegardeMatch) = Unit
    }
}

class FichierMatchStockage(
    private val fichier: File,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : MatchStockage {

    override fun charger(): SauvegardeMatch? {
        if (!fichier.exists()) return null
        return try {
            json.decodeFromString(SauvegardeMatch.serializer(), fichier.readText())
        } catch (error: SerializationException) {
            null
        } catch (error: IllegalArgumentException) {
            null
        } catch (error: IOException) {
            null
        }
    }

    override fun enregistrer(sauvegarde: SauvegardeMatch) {
        val temporaire = File(fichier.parentFile, fichier.name + SUFFIXE_TEMPORAIRE)
        temporaire.writeText(json.encodeToString(SauvegardeMatch.serializer(), sauvegarde))
        Files.move(
            temporaire.toPath(),
            fichier.toPath(),
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE,
        )
    }

    private companion object {
        const val SUFFIXE_TEMPORAIRE = ".tmp"
    }
}

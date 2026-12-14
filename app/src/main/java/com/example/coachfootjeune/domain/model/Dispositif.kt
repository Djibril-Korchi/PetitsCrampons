package com.example.coachfootjeune.domain.model

/**
 * Dispositif tactique : nombre de joueurs par ligne, de la défense à l'attaque (gardien non compté).
 * Le premier dispositif de chaque format est celui par défaut.
 */
enum class Dispositif(val format: MatchFormat, val lignes: List<Int>) {
    CINQ_2_1_1(MatchFormat.A_CINQ, listOf(2, 1, 1)),
    CINQ_1_2_1(MatchFormat.A_CINQ, listOf(1, 2, 1)),
    CINQ_2_2(MatchFormat.A_CINQ, listOf(2, 2)),
    CINQ_3_1(MatchFormat.A_CINQ, listOf(3, 1)),
    HUIT_3_3_1(MatchFormat.A_HUIT, listOf(3, 3, 1)),
    HUIT_3_2_2(MatchFormat.A_HUIT, listOf(3, 2, 2)),
    HUIT_2_3_2(MatchFormat.A_HUIT, listOf(2, 3, 2)),
    HUIT_3_1_3(MatchFormat.A_HUIT, listOf(3, 1, 3));

    val libelle: String
        get() = lignes.joinToString("-")

    companion object {
        fun pour(format: MatchFormat): List<Dispositif> = entries.filter { it.format == format }

        fun parDefaut(format: MatchFormat): Dispositif = pour(format).first()
    }
}

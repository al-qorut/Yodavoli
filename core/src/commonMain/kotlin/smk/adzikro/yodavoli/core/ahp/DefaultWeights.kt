package smk.adzikro.yodavoli.core.ahp

/**
 * Bobot default kriteria utama berdasarkan disertasi.
 * Jumlah = 1.0
 */
object DefaultWeights {

    const val ANTHROPOMETRIC = 0.281
    const val PHYSIOLOGICAL = 0.281
    const val TECHNICAL = 0.281
    const val PSYCHOLOGICAL = 0.107
    const val BIOMOTOR = 0.051

    /** Map siap pakai */
    val asMap: Map<String, Double> = mapOf(
        "ANTHROPOMETRIC" to ANTHROPOMETRIC,
        "PHYSIOLOGICAL" to PHYSIOLOGICAL,
        "TECHNICAL" to TECHNICAL,
        "PSYCHOLOGICAL" to PSYCHOLOGICAL,
        "BIOMOTOR" to BIOMOTOR
    )

    /** List kriteria sesuai urutan */
    val criteriaOrder: List<String> = listOf(
        "ANTHROPOMETRIC",
        "PHYSIOLOGICAL",
        "TECHNICAL",
        "PSYCHOLOGICAL",
        "BIOMOTOR"
    )
}
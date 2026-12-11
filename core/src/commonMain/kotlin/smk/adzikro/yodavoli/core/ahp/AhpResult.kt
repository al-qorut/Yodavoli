package smk.adzikro.yodavoli.core.ahp

/**
 * Hasil perhitungan AHP.
 *
 * @param weights Bobot prioritas setiap kriteria (jumlah ≈ 1.0)
 * @param consistencyRatio Nilai CR
 * @param isConsistent true jika CR < 0.10
 * @param lambdaMax Nilai eigenvalue maksimum
 * @param consistencyIndex Nilai CI
 */
data class AhpResult(
    val weights: Map<String, Double>,
    val consistencyRatio: Double,
    val isConsistent: Boolean,
    val lambdaMax: Double = 0.0,
    val consistencyIndex: Double = 0.0
)
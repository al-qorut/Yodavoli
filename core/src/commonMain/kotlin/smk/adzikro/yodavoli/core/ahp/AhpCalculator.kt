package smk.adzikro.yodavoli.core.ahp

import kotlin.math.abs

/**
 * Kalkulator AHP murni Kotlin (tanpa library eksternal).
 *
 * Langkah perhitungan:
 * 1. Normalisasi kolom matriks
 * 2. Rata-rata baris → bobot prioritas (approx. eigenvector)
 * 3. Hitung λ_max
 * 4. CI = (λ_max - n) / (n - 1)
 * 5. CR = CI / RI
 */
object AhpCalculator {

    /** Random Index (Saaty) untuk n = 1..10 */
    private val RANDOM_INDEX = mapOf(
        1 to 0.00,
        2 to 0.00,
        3 to 0.58,
        4 to 0.90,
        5 to 1.12,
        6 to 1.24,
        7 to 1.32,
        8 to 1.41,
        9 to 1.45,
        10 to 1.49
    )

    private const val CONSISTENCY_THRESHOLD = 0.10

    /**
     * Menghitung bobot dan konsistensi dari matriks AHP.
     */
    fun calculate(matrix: AhpMatrix): Result<AhpResult> {
        return try {
            val n = matrix.size
            if (n < 1 || n > 10) {
                return Result.failure(
                    IllegalArgumentException("Ukuran matriks harus antara 1 sampai 10")
                )
            }

            // 1. Hitung jumlah setiap kolom
            val columnSums = DoubleArray(n) { col ->
                (0 until n).sumOf { row -> matrix.values[row][col] }
            }

            // Cegah pembagian dengan nol
            if (columnSums.any { abs(it) < 1e-10 }) {
                return Result.failure(
                    IllegalArgumentException("Matriks mengandung kolom bernilai nol")
                )
            }

            // 2. Normalisasi matriks (bagi setiap elemen dengan jumlah kolomnya)
            val normalized = Array(n) { row ->
                DoubleArray(n) { col ->
                    matrix.values[row][col] / columnSums[col]
                }
            }

            // 3. Bobot = rata-rata setiap baris
            val weightsArray = DoubleArray(n) { row ->
                normalized[row].average()
            }

            // Pastikan jumlah bobot ≈ 1 (normalisasi ulang jika perlu)
            val weightSum = weightsArray.sum()
            val finalWeights = if (abs(weightSum - 1.0) > 1e-6) {
                weightsArray.map { it / weightSum }.toDoubleArray()
            } else {
                weightsArray
            }

            val weightsMap = matrix.criteria.mapIndexed { index, name ->
                name to finalWeights[index]
            }.toMap()

            // 4. Hitung λ_max
            // λ_max ≈ rata-rata dari (Aw / w)
            val lambdaMax = calculateLambdaMax(matrix.values, finalWeights)

            // 5. CI & CR
            val ci = if (n <= 2) 0.0 else (lambdaMax - n) / (n - 1)
            val ri = RANDOM_INDEX[n] ?: 1.49
            val cr = if (ri == 0.0) 0.0 else ci / ri

            val isConsistent = cr < CONSISTENCY_THRESHOLD

            Result.success(
                AhpResult(
                    weights = weightsMap,
                    consistencyRatio = cr,
                    isConsistent = isConsistent,
                    lambdaMax = lambdaMax,
                    consistencyIndex = ci
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Menghitung λ_max = average( (A × w) / w )
     */
    private fun calculateLambdaMax(matrix: Array<DoubleArray>, weights: DoubleArray): Double {
        val n = weights.size
        val aw = DoubleArray(n) { row ->
            (0 until n).sumOf { col -> matrix[row][col] * weights[col] }
        }

        val ratios = DoubleArray(n) { i ->
            if (abs(weights[i]) < 1e-12) 0.0 else aw[i] / weights[i]
        }

        return ratios.average()
    }
}

/**
 * Membangun AhpMatrix dari pairwise comparison.
 *
 * Contoh [pairwise]:
 * mapOf(
 *     ("A" to "B") to 3.0,    // A 3x lebih penting dari B
 *     ("A" to "C") to 5.0,
 *     ("B" to "C") to 2.0
 * )
 *
 * Nilai kebalikan (B vs A = 1/3) akan diisi otomatis.
 * Diagonal diisi 1.0.
 */
fun buildMatrixFromPairwise(
    criteria: List<String>,
    pairwise: Map<Pair<String, String>, Double>
): AhpMatrix {
    val n = criteria.size
    val matrix = Array(n) { DoubleArray(n) { 1.0 } } // diagonal = 1

    val indexOf = criteria.withIndex().associate { it.value to it.index }

    pairwise.forEach { (pair, value) ->
        val (rowName, colName) = pair
        val i = indexOf[rowName] ?: return@forEach
        val j = indexOf[colName] ?: return@forEach

        require(value > 0.0) { "Nilai pairwise harus > 0" }

        matrix[i][j] = value
        matrix[j][i] = 1.0 / value
    }

    return AhpMatrix(criteria = criteria, values = matrix)
}
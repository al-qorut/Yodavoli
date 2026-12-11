package smk.adzikro.yodavoli.core.fuzzy

/**
 * Defuzzifier menggunakan metode Centroid (Center of Gravity).
 */
object Defuzzifier {

    /**
     * Menghitung nilai crisp dari himpunan output yang sudah diagregasi.
     *
     * Pendekatan diskrit:
     * score = Σ (μ(z) * z) / Σ μ(z)
     *
     * @param aggregated   Map<FuzzySet, strength> hasil agregasi rule
     * @param outputMfs    Definisi MF untuk setiap FuzzySet pada variabel output
     * @param universeMin  Batas bawah universe of discourse (default 0)
     * @param universeMax  Batas atas universe of discourse (default 100)
     * @param steps        Jumlah titik sampling
     */
    fun defuzzify(
        aggregated: Map<FuzzySet, Double>,
        outputMfs: Map<FuzzySet, MembershipFunction>,
        universeMin: Double = 0.0,
        universeMax: Double = 100.0,
        steps: Int = 200
    ): Double {
        if (aggregated.isEmpty() || aggregated.values.all { it <= 0.0 }) {
            return 0.0
        }

        val stepSize = (universeMax - universeMin) / steps
        var numerator = 0.0
        var denominator = 0.0

        var z = universeMin
        while (z <= universeMax) {
            // μ_agregat(z) = max( min(strength_i, μ_i(z)) )  → Mamdani
            var mu = 0.0
            for ((set, strength) in aggregated) {
                if (strength <= 0.0) continue
                val mf = outputMfs[set] ?: continue
                val membership = Fuzzifier.fuzzify(z, mf)
                val clipped = minOf(strength, membership)
                if (clipped > mu) mu = clipped
            }

            numerator += mu * z
            denominator += mu
            z += stepSize
        }

        return if (denominator == 0.0) 0.0 else (numerator / denominator)
    }
}
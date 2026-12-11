package smk.adzikro.yodavoli.core.fuzzy

/**
 * Mesin inferensi Mamdani.
 */
object InferenceEngine {

    /**
     * Menjalankan proses fuzzy lengkap.
     *
     * @param inputs     Map<namaVariabel, nilaiCrisp>
     * @param rules      Daftar aturan
     * @param inputMfs   Map<namaVariabel, Map<FuzzySet, MembershipFunction>>
     * @param outputMfs  Map<FuzzySet, MembershipFunction> untuk variabel output
     */
    fun infer(
        inputs: Map<String, Double>,
        rules: List<FuzzyRule>,
        inputMfs: Map<String, Map<FuzzySet, MembershipFunction>>,
        outputMfs: Map<FuzzySet, MembershipFunction>
    ): FuzzyResult {

        // 1. Fuzzifikasi semua input
        val fuzzified = mutableMapOf<String, Map<FuzzySet, Double>>()
        for ((varName, value) in inputs) {
            val mfs = inputMfs[varName] ?: continue
            val degrees = mfs.mapValues { (_, mf) -> Fuzzifier.fuzzify(value, mf) }
            fuzzified[varName] = degrees
        }

        // 2. Evaluasi setiap rule → hitung firing strength
        //    strength = min(μ antecedents)   (AND = min)
        val aggregated = mutableMapOf<FuzzySet, Double>()

        for (rule in rules) {
            var strength = 1.0
            var applicable = true

            for ((varName, expectedSet) in rule.antecedents) {
                val degree = fuzzified[varName]?.get(expectedSet) ?: 0.0
                if (degree <= 0.0) {
                    applicable = false
                    break
                }
                strength = minOf(strength, degree)
            }

            if (!applicable || strength <= 0.0) continue

            // 3. Agregasi (OR = max)
            val current = aggregated[rule.consequent] ?: 0.0
            aggregated[rule.consequent] = maxOf(current, strength)
        }

        // 4. Defuzzifikasi (Centroid)
        val score = Defuzzifier.defuzzify(aggregated, outputMfs)
            .coerceIn(0.0, 100.0)

        val category = TalentCategory.fromScore(score)

        return FuzzyResult(
            score = score,
            category = category,
            membershipDegrees = aggregated
        )
    }
}
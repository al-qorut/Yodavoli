package smk.adzikro.yodavoli.core.usecase

import kotlin.time.Clock
import smk.adzikro.yodavoli.core.ahp.AhpCalculator
import smk.adzikro.yodavoli.core.ahp.DefaultWeights
import smk.adzikro.yodavoli.core.ahp.buildMatrixFromPairwise
import smk.adzikro.yodavoli.core.athlete.PlayerPosition
import smk.adzikro.yodavoli.core.fuzzy.FuzzyResult
import smk.adzikro.yodavoli.core.fuzzy.InferenceEngine
import smk.adzikro.yodavoli.core.fuzzy.MembershipFunctions
import smk.adzikro.yodavoli.core.fuzzy.RuleBase
import smk.adzikro.yodavoli.core.fuzzy.TalentCategory
import smk.adzikro.yodavoli.core.measurement.IndicatorType
import smk.adzikro.yodavoli.core.measurement.Measurement
import smk.adzikro.yodavoli.core.measurement.MeasurementRepository
import smk.adzikro.yodavoli.core.measurement.Norm
import smk.adzikro.yodavoli.core.measurement.NormRange

/**
 * UseCase orkestrasi utama:
 * Data Pengukuran → Fuzzy per Indikator → Pembobotan AHP → Final Score + Rekomendasi Posisi.
 *
 * Hanya bergantung pada interface & engine, tidak pada implementasi konkret.
 */
class IdentifyTalentUseCase(
    private val measurementRepository: MeasurementRepository,
    private val resultRepository: ResultRepository
) {

    /**
     * Menjalankan proses identifikasi keberbakatan.
     *
     * @param athleteId ID atlet
     * @param preferredPosition Posisi yang diinginkan / saat ini (bisa mempengaruhi rekomendasi)
     * @param useDefaultAhpWeights true = pakai DefaultWeights, false = hitung ulang dari pairwise (opsional)
     */
    suspend operator fun invoke(
        athleteId: String,
        preferredPosition: PlayerPosition = PlayerPosition.UNIVERSAL,
        useDefaultAhpWeights: Boolean = true
    ): Result<TalentIdentificationResult> {

        // 1. Ambil data pengukuran terbaru
        val latestResult = measurementRepository.getLatest(athleteId)
        val measurements = latestResult.getOrElse {
            return Result.failure(it)
        }

        if (measurements.isEmpty()) {
            return Result.failure(
                IllegalStateException("Belum ada data pengukuran untuk atlet $athleteId")
            )
        }

        // 2. Hitung skor Fuzzy/Norm per indikator
        val indicatorScores = calculateIndicatorScores(measurements)

        // 3. Ambil bobot AHP
        val (weights, isConsistent, cr) = resolveAhpWeights(useDefaultAhpWeights)

        // 4. Hitung Final Score = Σ (skor_indikator × bobot_AHP)
        val finalScore = calculateFinalScore(indicatorScores, weights)

        // 5. Tentukan kategori
        val category = TalentCategory.fromScore(finalScore)

        // 6. Rekomendasi posisi (sederhana berbasis skor Teknik + preferensi)
        val recommendedPosition = recommendPosition(
            technicalScore = indicatorScores[IndicatorType.TECHNICAL] ?: 0.0,
            preferred = preferredPosition
        )

        val result = TalentIdentificationResult(
            athleteId = athleteId,
            finalScore = finalScore.coerceIn(0.0, 100.0),
            category = category,
            indicatorScores = indicatorScores,
            recommendedPosition = recommendedPosition,
            timestamp = kotlinx.datetime.Instant.fromEpochMilliseconds(Clock.System.now().toEpochMilliseconds()),
            isConsistentAhp = isConsistent,
            consistencyRatio = cr
        )

        // 7. Simpan hasil
        resultRepository.save(result)

        return Result.success(result)
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Menghitung skor Fuzzy/Norm untuk setiap IndicatorType berdasarkan data pengukuran.
     */
    private fun calculateIndicatorScores(
        measurements: List<Measurement>
    ): Map<IndicatorType, Double> {
        val scores = mutableMapOf<IndicatorType, Double>()
        val grouped = measurements.groupBy { it.indicatorType }

        grouped.forEach { (type, typeMeasurements) ->
            if (typeMeasurements.isEmpty()) return@forEach

            var totalSubScore = 0.0
            var count = 0

            typeMeasurements.forEach { m ->
                val norm = NormRange.get(m.subIndicatorCode)
                if (norm != null) {
                    val subScore = calculateSubIndicatorScore(m.subIndicatorCode, m.value, norm)
                    totalSubScore += subScore
                    count++
                }
            }

            val normScore = if (count > 0) totalSubScore / count else 50.0

            if (type == IndicatorType.ANTHROPOMETRIC) {
                val height = typeMeasurements.find { NormRange.normalizeCode(it.subIndicatorCode) == "ANT_TB" }?.value
                val armSpan = typeMeasurements.find { NormRange.normalizeCode(it.subIndicatorCode) == "ANT_PL" }?.value

                if (height != null && armSpan != null) {
                    val fuzzyResult = runAnthropometricFuzzy(height, armSpan)
                    // Gabungkan hasil Fuzzy Mamdani dan skor norma kontinu untuk responsivitas presisi
                    scores[type] = (fuzzyResult.score + normScore) / 2.0
                } else {
                    scores[type] = normScore
                }
            } else {
                scores[type] = normScore
            }
        }

        return scores
    }

    private fun calculateSubIndicatorScore(code: String, value: Double, norm: Norm): Double {
        val normalizedCode = NormRange.normalizeCode(code)
        val isLowerBetter = normalizedCode == "FIS_KR" || normalizedCode == "FIS_WR"
        return if (isLowerBetter) {
            when {
                value >= norm.max -> 0.0
                value <= norm.ideal -> 100.0
                else -> (norm.max - value) / (norm.max - norm.ideal) * 100.0
            }
        } else {
            when {
                value <= norm.min -> 0.0
                value >= norm.ideal -> 100.0
                else -> (value - norm.min) / (norm.ideal - norm.min) * 100.0
            }
        }.coerceIn(0.0, 100.0)
    }

    private fun runAnthropometricFuzzy(height: Double, armSpan: Double): FuzzyResult {
        val inputs = mapOf(
            "TINGGI_BADAN" to height,
            "PANJANG_LENGAN" to armSpan
        )
        val inputMfs = mapOf(
            "TINGGI_BADAN" to MembershipFunctions.tinggiBadan,
            "PANJANG_LENGAN" to MembershipFunctions.panjangLengan
        )
        return InferenceEngine.infer(
            inputs = inputs,
            rules = RuleBase.anthropometricRules,
            inputMfs = inputMfs,
            outputMfs = MembershipFunctions.output
        )
    }

    /**
     * Mengembalikan Triple(weights, isConsistent, consistencyRatio)
     */
    private fun resolveAhpWeights(
        useDefault: Boolean
    ): Triple<Map<String, Double>, Boolean, Double> {
        if (useDefault) {
            return Triple(DefaultWeights.asMap, true, 0.0)
        }

        val criteria = DefaultWeights.criteriaOrder
        val pairwise = mapOf(
            ("ANTHROPOMETRIC" to "PHYSIOLOGICAL") to 1.0,
            ("ANTHROPOMETRIC" to "TECHNICAL") to 1.0,
            ("ANTHROPOMETRIC" to "PSYCHOLOGICAL") to 3.0,
            ("ANTHROPOMETRIC" to "BIOMOTOR") to 5.0,
            ("PHYSIOLOGICAL" to "TECHNICAL") to 1.0,
            ("PHYSIOLOGICAL" to "PSYCHOLOGICAL") to 3.0,
            ("PHYSIOLOGICAL" to "BIOMOTOR") to 5.0,
            ("TECHNICAL" to "PSYCHOLOGICAL") to 3.0,
            ("TECHNICAL" to "BIOMOTOR") to 5.0,
            ("PSYCHOLOGICAL" to "BIOMOTOR") to 2.0
        )

        val matrix = buildMatrixFromPairwise(criteria, pairwise)
        val ahpResult = AhpCalculator.calculate(matrix).getOrElse {
            return Triple(DefaultWeights.asMap, true, 0.0)
        }

        return Triple(ahpResult.weights, ahpResult.isConsistent, ahpResult.consistencyRatio)
    }

    private fun calculateFinalScore(
        indicatorScores: Map<IndicatorType, Double>,
        ahpWeights: Map<String, Double>
    ): Double {
        var total = 0.0
        var weightSum = 0.0

        indicatorScores.forEach { (type, score) ->
            val w = ahpWeights[type.name] ?: 0.0
            total += score * w
            weightSum += w
        }

        return if (weightSum == 0.0) 0.0 else total / weightSum
    }

    /**
     * Rekomendasi posisi sederhana berbasis skor Teknik.
     * Bisa diganti dengan rule yang lebih kaya kemudian.
     */
    private fun recommendPosition(
        technicalScore: Double,
        preferred: PlayerPosition
    ): PlayerPosition {
        return when {
            technicalScore >= 80.0 -> preferred.takeIf { it != PlayerPosition.UNIVERSAL }
                ?: PlayerPosition.OUTSIDE_HITTER
            technicalScore >= 65.0 -> preferred.takeIf { it != PlayerPosition.UNIVERSAL }
                ?: PlayerPosition.SETTER
            technicalScore >= 50.0 -> PlayerPosition.LIBERO
            else -> PlayerPosition.UNIVERSAL
        }
    }
}

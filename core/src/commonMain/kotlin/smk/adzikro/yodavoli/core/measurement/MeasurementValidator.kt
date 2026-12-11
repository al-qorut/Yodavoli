package smk.adzikro.yodavoli.core.measurement

/**
 * Hasil validasi satu nilai pengukuran.
 */
sealed class ValidationResult {
    data object Valid : ValidationResult()
    data class OutOfRange(val message: String) : ValidationResult()
    data class Invalid(val message: String) : ValidationResult()
}

/**
 * Validator nilai pengukuran terhadap norma.
 */
object MeasurementValidator {

    /**
     * Memvalidasi satu nilai berdasarkan kode sub-indikator.
     */
    fun validate(code: String, value: Double): ValidationResult {
        if (value.isNaN() || value.isInfinite() || value <= 0.0) {
            return ValidationResult.Invalid("Nilai harus berupa angka positif yang valid")
        }

        val normalizedCode = NormRange.normalizeCode(code)
        val norm = NormRange.get(normalizedCode)
            ?: return ValidationResult.Invalid("Kode sub-indikator tidak dikenal: $code")

        return when {
            value < norm.min || value > norm.max -> {
                ValidationResult.OutOfRange(
                    "Nilai di luar rentang normal (${norm.min} - ${norm.max} ${norm.unit})"
                )
            }
            else -> ValidationResult.Valid
        }
    }

    /**
     * Memvalidasi seluruh item dalam satu sesi.
     * @return Pair<List<Invalid>, List<OutOfRange>>
     */
    fun validateSession(items: List<MeasurementItemDraft>): Pair<List<String>, List<String>> {
        val invalids = mutableListOf<String>()
        val warnings = mutableListOf<String>()

        items.forEach { item ->
            val normalizedCode = NormRange.normalizeCode(item.subIndicatorCode)
            when (val result = validate(normalizedCode, item.value)) {
                is ValidationResult.Invalid -> {
                    invalids.add("$normalizedCode: ${result.message}")
                }
                is ValidationResult.OutOfRange -> {
                    warnings.add("$normalizedCode: ${result.message}")
                }
                ValidationResult.Valid -> Unit
            }
        }

        return invalids to warnings
    }
}

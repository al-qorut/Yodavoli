package smk.adzikro.yodavoli.core.measurement

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.serialization.Serializable

/**
 * Satu nilai pengukuran sub-indikator.
 */
@Serializable
data class Measurement(
    val id: String,
    val athleteId: String,
    val date: Instant,
    val indicatorType: IndicatorType,
    val subIndicatorCode: String,     // contoh: "ANT_HEIGHT", "BIO_LEG_POWER"
    val value: Double,
    val unit: String
)

/**
 * Draft untuk satu item pengukuran (sebelum disimpan).
 */
@Serializable
data class MeasurementItemDraft(
    val indicatorType: IndicatorType,
    val subIndicatorCode: String,
    val value: Double,
    val unit: String
)

/**
 * Satu sesi pengukuran (bisa berisi banyak sub-indikator sekaligus).
 */
@Serializable
data class MeasurementSessionDraft(
    val athleteId: String,
    val date: Instant,
    val items: List<MeasurementItemDraft>
)
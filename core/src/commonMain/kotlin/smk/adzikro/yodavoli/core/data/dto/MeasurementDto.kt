package smk.adzikro.yodavoli.core.data.dto

import kotlin.time.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import smk.adzikro.yodavoli.core.measurement.IndicatorType
import smk.adzikro.yodavoli.core.measurement.Measurement
import smk.adzikro.yodavoli.core.measurement.MeasurementItemDraft
import smk.adzikro.yodavoli.core.measurement.MeasurementSessionDraft

@Serializable
data class MeasurementDto(
    val id: String,
    @SerialName("athlete_id") val athleteId: String,
    val date: String,
    @SerialName("indicator_type") val indicatorType: String,
    @SerialName("sub_indicator_code") val subIndicatorCode: String,
    val value: Double,
    val unit: String
)

@Serializable
data class MeasurementSessionRequestDto(
    @SerialName("athlete_id") val athleteId: String,
    val date: String,
    val items: List<MeasurementItemDto>
)

@Serializable
data class MeasurementItemDto(
    @SerialName("indicator_type") val indicatorType: String,
    @SerialName("sub_indicator_code") val subIndicatorCode: String,
    val value: Double,
    val unit: String
)

fun MeasurementDto.toDomain(): Measurement = Measurement(
    id = id,
    athleteId = athleteId,
    date = Instant.parse(date),
    indicatorType = IndicatorType.valueOf(indicatorType),
    subIndicatorCode = subIndicatorCode,
    value = value,
    unit = unit
)

fun MeasurementSessionDraft.toDto(): MeasurementSessionRequestDto =
    MeasurementSessionRequestDto(
        athleteId = athleteId,
        date = date.toString(),
        items = items.map {
            MeasurementItemDto(
                indicatorType = it.indicatorType.name,
                subIndicatorCode = it.subIndicatorCode,
                value = it.value,
                unit = it.unit
            )
        }
    )
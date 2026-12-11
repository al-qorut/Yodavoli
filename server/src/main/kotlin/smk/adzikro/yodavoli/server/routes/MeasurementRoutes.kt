package smk.adzikro.yodavoli.server.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import smk.adzikro.yodavoli.core.data.dto.MeasurementDto
import smk.adzikro.yodavoli.core.measurement.IndicatorType
import smk.adzikro.yodavoli.core.measurement.Measurement
import smk.adzikro.yodavoli.core.measurement.MeasurementItemDraft
import smk.adzikro.yodavoli.core.measurement.MeasurementSessionDraft
import smk.adzikro.yodavoli.core.measurement.NormRange
import smk.adzikro.yodavoli.server.repository.ServerMeasurementRepository
import kotlin.time.Instant

@Serializable
data class MeasurementItemRequest(
    @SerialName("indicator_type") val indicatorType: String,
    @SerialName("sub_indicator_code") val subIndicatorCode: String,
    val value: Double,
    val unit: String
)

@Serializable
data class MeasurementSessionRequest(
    @SerialName("athlete_id") val athleteId: String,
    val date: String,
    val items: List<MeasurementItemRequest>
)

fun Route.measurementRoutes() {
    val repository = ServerMeasurementRepository()

    route("/measurements") {

        post("/session") {
            val session = call.receive<MeasurementSessionRequest>()
            if (session.items.isEmpty()) {
                return@post call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Sesi pengukuran tidak boleh kosong")
                )
            }

            val parsedDate = try {
                Instant.parse(session.date)
            } catch (e: Exception) {
                kotlin.time.Clock.System.now()
            }

            val sessionDraft = MeasurementSessionDraft(
                athleteId = session.athleteId,
                date = parsedDate,
                items = session.items.map { item ->
                    val normalizedCode = NormRange.normalizeCode(item.subIndicatorCode)
                    val indicatorType = try {
                        IndicatorType.valueOf(item.indicatorType)
                    } catch (e: Exception) {
                        when {
                            normalizedCode.startsWith("ANT_") -> IndicatorType.ANTHROPOMETRIC
                            normalizedCode.startsWith("FIS_") -> IndicatorType.PHYSIOLOGICAL
                            normalizedCode.startsWith("BIO_") -> IndicatorType.BIOMOTOR
                            normalizedCode.startsWith("PSI_") -> IndicatorType.PSYCHOLOGICAL
                            else -> IndicatorType.TECHNICAL
                        }
                    }
                    MeasurementItemDraft(
                        indicatorType = indicatorType,
                        subIndicatorCode = normalizedCode,
                        value = item.value,
                        unit = item.unit
                    )
                }
            )

            repository.saveSession(sessionDraft).fold(
                onSuccess = { saved ->
                    call.respond(HttpStatusCode.Created, saved.map { it.toDto() })
                },
                onFailure = { e ->
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to (e.message ?: "Gagal menyimpan sesi pengukuran"))
                    )
                }
            )
        }

        get("/history/{athleteId}") {
            val athleteId = call.parameters["athleteId"]!!
            repository.getHistory(athleteId).fold(
                onSuccess = { list -> call.respond(list.map { it.toDto() }) },
                onFailure = { e ->
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to (e.message ?: "Gagal memuat riwayat"))
                    )
                }
            )
        }

        get("/latest/{athleteId}") {
            val athleteId = call.parameters["athleteId"]!!
            repository.getLatest(athleteId).fold(
                onSuccess = { list -> call.respond(list.map { it.toDto() }) },
                onFailure = { e ->
                    call.respond(
                        HttpStatusCode.InternalServerError,
                        mapOf("error" to (e.message ?: "Gagal memuat data terbaru"))
                    )
                }
            )
        }
    }
}

private fun Measurement.toDto() = MeasurementDto(
    id = id,
    athleteId = athleteId,
    date = date.toString(),
    indicatorType = indicatorType.name,
    subIndicatorCode = subIndicatorCode,
    value = value,
    unit = unit
)

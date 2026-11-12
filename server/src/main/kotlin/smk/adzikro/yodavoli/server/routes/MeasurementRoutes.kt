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
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import smk.adzikro.yodavoli.core.data.dto.MeasurementDto
import smk.adzikro.yodavoli.core.measurement.IndicatorType
import smk.adzikro.yodavoli.core.measurement.Measurement
import smk.adzikro.yodavoli.server.database.Measurements
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.UUID
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant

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

            val saved = mutableListOf<Measurement>()
            transaction {
                session.items.forEach { item ->
                    val id = UUID.randomUUID()
                    Measurements.insert {
                        it[Measurements.id] = id
                        it[athleteId] = UUID.fromString(session.athleteId)
                        it[measuredAt] = LocalDateTime.ofInstant(
                            parsedDate.toJavaInstant(),
                            ZoneOffset.UTC
                        )
                        it[indicatorType] = item.indicatorType
                        it[subIndicatorCode] = item.subIndicatorCode
                        it[value] = item.value
                        it[unit] = item.unit
                    }
                    saved.add(
                        Measurement(
                            id = id.toString(),
                            athleteId = session.athleteId,
                            date = parsedDate,
                            indicatorType = IndicatorType.valueOf(item.indicatorType),
                            subIndicatorCode = item.subIndicatorCode,
                            value = item.value,
                            unit = item.unit
                        )
                    )
                }
            }
            call.respond(HttpStatusCode.Created, saved.map { it.toDto() })
        }

        get("/history/{athleteId}") {
            val athleteId = call.parameters["athleteId"]!!
            val list = transaction {
                Measurements.selectAll()
                    .where { Measurements.athleteId eq UUID.fromString(athleteId) }
                    .map { it.toMeasurement() }
                    .sortedByDescending { it.date }
            }
            call.respond(list.map { it.toDto() })
        }

        get("/latest/{athleteId}") {
            val athleteId = call.parameters["athleteId"]!!
            val list = transaction {
                Measurements.selectAll()
                    .where { Measurements.athleteId eq UUID.fromString(athleteId) }
                    .map { it.toMeasurement() }
                    .groupBy { it.subIndicatorCode }
                    .mapValues { (_, v) -> v.maxByOrNull { it.date }!! }
                    .values
                    .toList()
            }
            call.respond(list.map { it.toDto() })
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

private fun org.jetbrains.exposed.sql.ResultRow.toMeasurement() = Measurement(
    id = this[Measurements.id].value.toString(),
    athleteId = this[Measurements.athleteId].toString(),
    date = this[Measurements.measuredAt].toInstant(ZoneOffset.UTC).toKotlinInstant(),
    indicatorType = IndicatorType.valueOf(this[Measurements.indicatorType]),
    subIndicatorCode = this[Measurements.subIndicatorCode],
    value = this[Measurements.value],
    unit = this[Measurements.unit]
)

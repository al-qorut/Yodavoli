package smk.adzikro.yodavoli.server.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.serialization.Serializable
import smk.adzikro.yodavoli.core.athlete.PlayerPosition
import smk.adzikro.yodavoli.core.usecase.IdentifyTalentUseCase
import smk.adzikro.yodavoli.server.repository.ServerMeasurementRepository
import smk.adzikro.yodavoli.server.repository.ServerResultRepository

@Serializable
data class IdentifyRequest(
    val athleteId: String,
    val position: String = "UNIVERSAL"
)

fun Route.analysisRoutes() {
    // Instance repository server-side (Exposed)
    val measurementRepo = ServerMeasurementRepository()
    val resultRepo = ServerResultRepository()
    val identifyUseCase = IdentifyTalentUseCase(measurementRepo, resultRepo)

    route("/analysis") {
        post("/identify") {
            val body = call.receive<IdentifyRequest>()
            val position = try {
                PlayerPosition.valueOf(body.position)
            } catch (e: Exception) {
                PlayerPosition.UNIVERSAL
            }

            identifyUseCase(
                athleteId = body.athleteId,
                preferredPosition = position
            ).fold(
                onSuccess = { result -> call.respond(result) },
                onFailure = { e ->
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to (e.message ?: "Gagal menjalankan analisis"))
                    )
                }
            )
        }
    }
}
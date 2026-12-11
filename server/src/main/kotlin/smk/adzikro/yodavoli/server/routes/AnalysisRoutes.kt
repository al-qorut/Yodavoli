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
import smk.adzikro.yodavoli.core.athlete.PlayerPosition
import smk.adzikro.yodavoli.core.data.dto.TalentIdentificationResultDto
import smk.adzikro.yodavoli.core.fuzzy.TalentCategory
import smk.adzikro.yodavoli.core.usecase.IdentifyTalentUseCase
import smk.adzikro.yodavoli.core.usecase.TalentIdentificationResult
import smk.adzikro.yodavoli.server.repository.ServerMeasurementRepository
import smk.adzikro.yodavoli.server.repository.ServerResultRepository

@Serializable
data class IdentifyRequest(
    @SerialName("athlete_id") val athleteId: String,
    val position: String = "UNIVERSAL"
)

fun Route.analysisRoutes() {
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
                onSuccess = { result -> call.respond(result.toDto()) },
                onFailure = { e ->
                    call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to (e.message ?: "Gagal menjalankan analisis"))
                    )
                }
            )
        }

        get("/result/{athleteId}") {
            val athleteId = call.parameters["athleteId"]!!
            val result = resultRepo.getLatestByAthlete(athleteId).getOrNull()
            if (result != null) {
                call.respond(result.toDto())
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Hasil analisis belum ditemukan"))
            }
        }
    }
}

private fun TalentIdentificationResult.toDto() = TalentIdentificationResultDto(
    athleteId = athleteId,
    finalScore = finalScore,
    category = category.asStringName(),
    indicatorScores = indicatorScores.mapKeys { it.key.name },
    recommendedPosition = recommendedPosition.name,
    timestamp = timestamp.toString(),
    isConsistentAhp = isConsistentAhp,
    consistencyRatio = consistencyRatio
)

private fun TalentCategory.asStringName(): String = when (this) {
    is TalentCategory.TidakBerbakat -> "TidakBerbakat"
    is TalentCategory.KurangBerbakat -> "KurangBerbakat"
    is TalentCategory.Berbakat -> "Berbakat"
    is TalentCategory.SangatBerbakat -> "SangatBerbakat"
    is TalentCategory.LuarBiasa -> "LuarBiasa"
}

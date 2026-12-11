package smk.adzikro.yodavoli.core.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.isSuccess
import smk.adzikro.yodavoli.core.athlete.PlayerPosition
import smk.adzikro.yodavoli.core.data.dto.IdentifyRequestDto
import smk.adzikro.yodavoli.core.data.dto.TalentIdentificationResultDto
import smk.adzikro.yodavoli.core.data.dto.toDomain
import smk.adzikro.yodavoli.core.usecase.TalentIdentificationResult

/**
 * Client khusus untuk endpoint analisis keberbakatan.
 * Bisa dipanggil langsung dari UseCase jika analisis dilakukan di server.
 */
class AnalysisApi(
    private val client: HttpClient
) {

    suspend fun identify(
        athleteId: String,
        position: PlayerPosition = PlayerPosition.UNIVERSAL
    ): Result<TalentIdentificationResult> {
        return try {
            val response = client.post("/api/v1/analysis/identify") {
                setBody(
                    IdentifyRequestDto(
                        athleteId = athleteId,
                        position = position.name
                    )
                )
            }
            if (response.status.isSuccess()) {
                Result.success(response.body<TalentIdentificationResultDto>().toDomain())
            } else {
                response.toResult()
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menjalankan analisis: ${e.message}"))
        }
    }

    suspend fun getLatestResult(athleteId: String): Result<TalentIdentificationResult?> {
        return try {
            val response = client.get("/api/v1/analysis/result/$athleteId")
            if (response.status.isSuccess()) {
                val dto = response.body<TalentIdentificationResultDto?>()
                Result.success(dto?.toDomain())
            } else if (response.status.value == 404) {
                Result.success(null)
            } else {
                response.toResult()
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat hasil analisis: ${e.message}"))
        }
    }
}

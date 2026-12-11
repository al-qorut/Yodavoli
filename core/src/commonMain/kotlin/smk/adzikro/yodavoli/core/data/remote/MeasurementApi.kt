package smk.adzikro.yodavoli.core.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.isSuccess
import smk.adzikro.yodavoli.core.data.dto.MeasurementDto
import smk.adzikro.yodavoli.core.data.dto.toDomain
import smk.adzikro.yodavoli.core.data.dto.toDto
import smk.adzikro.yodavoli.core.measurement.Measurement
import smk.adzikro.yodavoli.core.measurement.MeasurementRepository
import smk.adzikro.yodavoli.core.measurement.MeasurementSessionDraft

class MeasurementApi(
    private val client: HttpClient
) : MeasurementRepository {

    override suspend fun saveSession(session: MeasurementSessionDraft): Result<List<Measurement>> {
        return try {
            val response = client.post("/api/v1/measurements/session") {
                setBody(session.toDto())
            }
            if (response.status.isSuccess()) {
                Result.success(response.body<List<MeasurementDto>>().map { it.toDomain() })
            } else response.toResult()
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan pengukuran: ${e.message}"))
        }
    }

    override suspend fun getHistory(athleteId: String): Result<List<Measurement>> {
        return try {
            val response = client.get("/api/v1/measurements/history/$athleteId")
            if (response.status.isSuccess()) {
                Result.success(response.body<List<MeasurementDto>>().map { it.toDomain() })
            } else response.toResult()
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat riwayat pengukuran: ${e.message}"))
        }
    }

    override suspend fun getLatest(athleteId: String): Result<List<Measurement>> {
        return try {
            val response = client.get("/api/v1/measurements/latest/$athleteId")
            if (response.status.isSuccess()) {
                Result.success(response.body<List<MeasurementDto>>().map { it.toDomain() })
            } else response.toResult()
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat data terbaru: ${e.message}"))
        }
    }
}
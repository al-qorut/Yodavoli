package smk.adzikro.yodavoli.core.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.isSuccess
import smk.adzikro.yodavoli.core.athlete.Athlete
import smk.adzikro.yodavoli.core.athlete.AthleteDraft
import smk.adzikro.yodavoli.core.athlete.AthleteRepository
import smk.adzikro.yodavoli.core.data.dto.AthleteDto
import smk.adzikro.yodavoli.core.data.dto.toDomain
import smk.adzikro.yodavoli.core.data.dto.toDto

class AthleteApi(
    private val client: HttpClient
) : AthleteRepository {

    override suspend fun getAll(clubId: String?): Result<List<Athlete>> {
        return try {
            val response = client.get("/api/v1/athletes") {
                clubId?.let { parameter("clubId", it) }
            }
            if (response.status.isSuccess()) {
                Result.success(response.body<List<AthleteDto>>().map { it.toDomain() })
            } else response.toResult()
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat daftar atlet: ${e.message}"))
        }
    }

    override suspend fun getById(id: String): Result<Athlete> {
        return try {
            val response = client.get("/api/v1/athletes/$id")
            if (response.status.isSuccess()) {
                Result.success(response.body<AthleteDto>().toDomain())
            } else response.toResult()
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat detail atlet: ${e.message}"))
        }
    }

    override suspend fun create(draft: AthleteDraft): Result<Athlete> {
        return try {
            val response = client.post("/api/v1/athletes") {
                setBody(draft.toDto())
            }
            if (response.status.isSuccess()) {
                Result.success(response.body<AthleteDto>().toDomain())
            } else response.toResult()
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menambah atlet: ${e.message}"))
        }
    }

    override suspend fun update(id: String, draft: AthleteDraft): Result<Athlete> {
        return try {
            val response = client.put("/api/v1/athletes/$id") {
                setBody(draft.toDto())
            }
            if (response.status.isSuccess()) {
                Result.success(response.body<AthleteDto>().toDomain())
            } else response.toResult()
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui atlet: ${e.message}"))
        }
    }

    override suspend fun delete(id: String): Result<Unit> {
        return try {
            val response = client.delete("/api/v1/athletes/$id")
            if (response.status.isSuccess()) Result.success(Unit)
            else response.toResult()
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus atlet: ${e.message}"))
        }
    }

    override suspend fun search(query: String): Result<List<Athlete>> {
        return try {
            val response = client.get("/api/v1/athletes/search") {
                parameter("q", query)
            }
            if (response.status.isSuccess()) {
                Result.success(response.body<List<AthleteDto>>().map { it.toDomain() })
            } else response.toResult()
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mencari atlet: ${e.message}"))
        }
    }
}
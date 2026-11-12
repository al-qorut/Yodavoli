package smk.adzikro.yodavoli.core.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.isSuccess
import smk.adzikro.yodavoli.core.auth.AuthRepository
import smk.adzikro.yodavoli.core.auth.UserProfile
import smk.adzikro.yodavoli.core.auth.UserRole
import smk.adzikro.yodavoli.core.data.dto.LoginRequestDto
import smk.adzikro.yodavoli.core.data.dto.LoginResponseDto
import smk.adzikro.yodavoli.core.data.dto.RegisterRequestDto
import smk.adzikro.yodavoli.core.data.dto.UserProfileDto
import smk.adzikro.yodavoli.core.data.dto.toDomain
import smk.adzikro.yodavoli.utils.myDebug

class AuthApi(
    private val client: HttpClient
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<UserProfile> {
        return try {
            val response = client.post("/api/v1/auth/login") {
                setBody(LoginRequestDto(email = email, password = password))
            }

            if (response.status.isSuccess()) {
                val body = response.body<LoginResponseDto>()
                ApiClient.authToken = body.token
                Result.success(body.user.toDomain())
            } else {
                response.toResult<UserProfile>() // akan return failure dengan pesan ramah
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.message}"))
        }
    }

    override suspend fun register(
        email: String,
        password: String,
        fullName: String,
        role: UserRole,
        clubId: String?
    ): Result<UserProfile> {
        return try {
            val response = client.post("/api/v1/auth/register") {
                setBody(
                    RegisterRequestDto(
                        email = email,
                        password = password,
                        fullName = fullName,
                        role = role.name,
                        clubId = clubId
                    )
                )
            }
            myDebug("sebelum regis $response")
            if (response.status.isSuccess()) {
                val body = response.body<LoginResponseDto>()
                myDebug("regis $body")
                ApiClient.authToken = body.token
                Result.success(body.user.toDomain())
            } else {
                myDebug("regis $response")
                response.toResult<UserProfile>()
            }
        } catch (e: Exception) {
            myDebug("regis ${e.message}")
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.message}"))
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            val response = client.post("/api/v1/auth/logout")
            ApiClient.authToken = null
            if (response.status.isSuccess()) Result.success(Unit)
            else response.toResult()
        } catch (e: Exception) {
            ApiClient.authToken = null
            Result.success(Unit) // anggap logout lokal berhasil meski server gagal
        }
    }

    override suspend fun getCurrentSession(): UserProfile? {
        return try {
            val response = client.get("/api/v1/auth/me")
            if (response.status.isSuccess()) {
                response.body<UserProfileDto>().toDomain()
            } else null
        } catch (e: Exception) {
            null
        }
    }
}
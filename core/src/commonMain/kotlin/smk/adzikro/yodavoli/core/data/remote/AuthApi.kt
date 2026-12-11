package smk.adzikro.yodavoli.core.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.isSuccess
import smk.adzikro.yodavoli.core.auth.AuthRepository
import smk.adzikro.yodavoli.core.auth.TokenStorage
import smk.adzikro.yodavoli.core.auth.UserProfile
import smk.adzikro.yodavoli.core.auth.UserRole
import smk.adzikro.yodavoli.core.data.dto.LoginRequestDto
import smk.adzikro.yodavoli.core.data.dto.LoginResponseDto
import smk.adzikro.yodavoli.core.data.dto.RegisterRequestDto
import smk.adzikro.yodavoli.core.data.dto.UserProfileDto
import smk.adzikro.yodavoli.core.data.dto.toDomain

class AuthApi(
    private val client: HttpClient
) : AuthRepository {

    init {
        val savedToken = TokenStorage.getToken()
        if (savedToken != null) {
            ApiClient.authToken = savedToken
        }
    }

    override suspend fun login(email: String, password: String): Result<UserProfile> {
        return try {
            val response = client.post("/api/v1/auth/login") {
                setBody(LoginRequestDto(email = email, password = password))
            }

            if (response.status.isSuccess()) {
                val body = response.body<LoginResponseDto>()
                ApiClient.authToken = body.token
                TokenStorage.saveToken(body.token)
                TokenStorage.saveUser(
                    id = body.user.id,
                    email = body.user.email,
                    fullName = body.user.fullName,
                    role = body.user.role,
                    clubId = body.user.clubId
                )
                Result.success(body.user.toDomain())
            } else {
                response.toResult<UserProfile>()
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
            if (response.status.isSuccess()) {
                val body = response.body<LoginResponseDto>()
                ApiClient.authToken = body.token
                TokenStorage.saveToken(body.token)
                TokenStorage.saveUser(
                    id = body.user.id,
                    email = body.user.email,
                    fullName = body.user.fullName,
                    role = body.user.role,
                    clubId = body.user.clubId
                )
                Result.success(body.user.toDomain())
            } else {
                response.toResult<UserProfile>()
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server: ${e.message}"))
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            val response = client.post("/api/v1/auth/logout")
            ApiClient.authToken = null
            TokenStorage.clearToken()
            if (response.status.isSuccess()) Result.success(Unit)
            else response.toResult()
        } catch (e: Exception) {
            ApiClient.authToken = null
            TokenStorage.clearToken()
            Result.success(Unit)
        }
    }

    override suspend fun getCurrentSession(): UserProfile? {
        val token = TokenStorage.getToken() ?: ApiClient.authToken ?: return null
        ApiClient.authToken = token
        
        // Coba validasi ke server, jika gagal (offline / server mati), gunakan user profile lokal dari TokenStorage
        return try {
            val response = client.get("/api/v1/auth/me")
            if (response.status.isSuccess()) {
                val profile = response.body<UserProfileDto>().toDomain()
                TokenStorage.saveUser(
                    id = profile.id,
                    email = profile.email,
                    fullName = profile.fullName,
                    role = profile.role.name,
                    clubId = profile.clubId
                )
                profile
            } else {
                if (response.status.value == 401) {
                    ApiClient.authToken = null
                    TokenStorage.clearToken()
                    null
                } else {
                    TokenStorage.getUser()
                }
            }
        } catch (e: Exception) {
            // Jika offline / server tidak aktif, tetap berikan session dari cache lokal
            TokenStorage.getUser()
        }
    }
}

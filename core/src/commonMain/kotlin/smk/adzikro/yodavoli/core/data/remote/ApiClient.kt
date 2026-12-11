package smk.adzikro.yodavoli.core.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Factory HttpClient Ktor multiplatform.
 * Engine disediakan dari expect/actual atau di-inject dari platform.
 */
object ApiClient {

    //private const val DEFAULT_BASE_URL = "http://localhost:8080/" // ganti sesuai environment
    private const val DEFAULT_BASE_URL = "https://appointments-lecture-speeds-star.trycloudflare.com"
    val json = Json {
        prettyPrint = true
        isLenient = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /**
     * Token bearer yang sedang aktif (di-set setelah login).
     */
    var authToken: String? = null

    /**
     * Membuat instance HttpClient.
     * @param engine Factory engine (OkHttp / Darwin / CIO) dari platform
     * @param baseUrl Base URL API
     */
    fun create(
        engine: HttpClientEngineFactory<*>,
        baseUrl: String = DEFAULT_BASE_URL
    ): HttpClient {
        return HttpClient(engine) {
            expectSuccess = false          // kita handle status code manual

            defaultRequest {
                url(baseUrl)
                contentType(ContentType.Application.Json)
            }

            install(ContentNegotiation) {
                json(json)
            }

            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.BODY
            }

            install(Auth) {
                bearer {
                    loadTokens {
                        authToken?.let { BearerTokens(it, "") }
                    }
                    refreshTokens {
                        // TODO: implement refresh token jika diperlukan
                        null
                    }
                }
            }

            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
                connectTimeoutMillis = 15_000
            }
        }
    }
}

/**
 * Helper untuk mengubah HttpResponse menjadi Result.
 */
suspend inline fun <reified T> HttpResponse.toResult(): Result<T> {
    return when (status.value) {
        in 200..299 -> {
            try {
                Result.success(body())
            } catch (e: Exception) {
                Result.failure(Exception("Gagal memparse response: ${e.message}"))
            }
        }
        400 -> Result.failure(Exception(extractErrorMessage() ?: "Permintaan tidak valid"))
        401 -> Result.failure(Exception("Sesi berakhir. Silakan login kembali."))
        403 -> Result.failure(Exception("Anda tidak memiliki akses."))
        404 -> Result.failure(Exception("Data tidak ditemukan."))
        in 500..599 -> Result.failure(Exception("Terjadi gangguan pada server. Coba lagi nanti."))
        else -> Result.failure(Exception("Terjadi kesalahan (${status.value})"))
    }
}

suspend fun HttpResponse.extractErrorMessage(): String? {
    return try {
        val body = body<Map<String, String>>()
        body["error"] ?: body["message"]
    } catch (e: Exception) {
        null
    }
}
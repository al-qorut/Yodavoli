package smk.adzikro.yodavoli.server.plugins

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import java.util.Date

object JwtConfig {
  //  private const val SECRET = "sibatvoli-secret-key-ganti-di-production"
    private val SECRET = System.getenv("JWT_SECRET") ?: "sibatvoli-secret-key-ganti-di-production"
    private const val ISSUER = "sibatvoli.app"
    private const val AUDIENCE = "sibatvoli.users"
    const val REALM = "SIBATVOLI Auth"

    private val algorithm = Algorithm.HMAC256(SECRET)

    fun generateToken(userId: String, email: String, role: String): String {
        return JWT.create()
            .withAudience(AUDIENCE)
            .withIssuer(ISSUER)
            .withClaim("userId", userId)
            .withClaim("email", email)
            .withClaim("role", role)
            .withExpiresAt(Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000)) // 24 jam
            .sign(algorithm)
    }

    fun verifier() = JWT
        .require(algorithm)
        .withAudience(AUDIENCE)
        .withIssuer(ISSUER)
        .build()
}

fun Application.configureJwt() {
    install(Authentication) {
        jwt("auth-jwt") {
            realm = JwtConfig.REALM
            verifier(JwtConfig.verifier())
            validate { credential ->
                if (credential.payload.getClaim("userId").asString() != null) {
                    JWTPrincipal(credential.payload)
                } else null
            }
        }
    }
}
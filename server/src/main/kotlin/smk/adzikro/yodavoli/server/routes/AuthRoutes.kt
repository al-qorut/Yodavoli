package smk.adzikro.yodavoli.server.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.mindrot.jbcrypt.BCrypt
import smk.adzikro.yodavoli.core.auth.UserProfile
import smk.adzikro.yodavoli.core.auth.UserRole
import smk.adzikro.yodavoli.server.database.Users
import smk.adzikro.yodavoli.server.plugins.JwtConfig
import java.util.UUID

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    @SerialName("full_name") val fullName: String,
    val role: String = "PELATIH",
    @SerialName("club_id") val clubId: String? = null
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserProfile
)

fun Route.authRoutes() {
    route("/auth") {

        post("/register") {
            val body = call.receive<RegisterRequest>()

            if (body.email.isBlank() || body.password.length < 8) {
                return@post call.respond(
                    HttpStatusCode.BadRequest,
                    mapOf("error" to "Email/password tidak valid (password min 8 karakter)")
                )
            }

            val existing = transaction {
                Users.selectAll().where { Users.email eq body.email.lowercase() }.count()
            }
            if (existing > 0) {
                return@post call.respond(
                    HttpStatusCode.Conflict,
                    mapOf("error" to "Email sudah terdaftar")
                )
            }

            val userId = UUID.randomUUID()
            val hashed = BCrypt.hashpw(body.password, BCrypt.gensalt())

            transaction {
                Users.insert {
                    it[id] = userId
                    it[email] = body.email.lowercase()
                    it[passwordHash] = hashed
                    it[fullName] = body.fullName
                    it[role] = body.role
                    it[clubId] = body.clubId
                }
            }

            val profile = UserProfile(
                id = userId.toString(),
                email = body.email.lowercase(),
                fullName = body.fullName,
                role = UserRole.valueOf(body.role),
                clubId = body.clubId
            )
            val token = JwtConfig.generateToken(profile.id, profile.email, profile.role.name)

            call.respond(HttpStatusCode.Created, AuthResponse(token, profile))
        }

        post("/login") {
            val body = call.receive<LoginRequest>()

            val row = transaction {
                Users.selectAll()
                    .where { Users.email eq body.email.lowercase() }
                    .singleOrNull()
            } ?: return@post call.respond(
                HttpStatusCode.Unauthorized,
                mapOf("error" to "Email atau password salah")
            )

            val hashed = row[Users.passwordHash]
            if (!BCrypt.checkpw(body.password, hashed)) {
                return@post call.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf("error" to "Email atau password salah")
                )
            }

            val userRole = try {
                UserRole.valueOf(row[Users.role].trim().uppercase())
            } catch (e: Exception) {
                UserRole.PELATIH
            }

            val profile = UserProfile(
                id = row[Users.id].value.toString(),
                email = row[Users.email],
                fullName = row[Users.fullName],
                role = userRole,
                clubId = row[Users.clubId]
            )
            val token = JwtConfig.generateToken(profile.id, profile.email, profile.role.name)

            call.respond(AuthResponse(token, profile))
        }

        // Endpoint /me dilindungi JWT (dipanggil dari dalam authenticate block jika diinginkan)
    }
}
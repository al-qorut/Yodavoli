package smk.adzikro.yodavoli.server

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.plugins.cors.routing.*
import kotlinx.serialization.json.Json
import smk.adzikro.yodavoli.sayHello
import smk.adzikro.yodavoli.server.database.DatabaseFactory
import smk.adzikro.yodavoli.server.plugins.configureJwt
import smk.adzikro.yodavoli.server.routes.analysisRoutes
import smk.adzikro.yodavoli.server.routes.athleteRoutes
import smk.adzikro.yodavoli.server.routes.authRoutes
import smk.adzikro.yodavoli.server.routes.measurementRoutes

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // Database
    DatabaseFactory.init()

    // Serialization
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        })
    }

    // CORS
    install(CORS) {
        anyHost() // ganti dengan host spesifik di production
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
    }

    // Status Pages
    install(StatusPages) {
        exception<IllegalArgumentException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                mapOf("error" to (cause.message ?: "Bad Request"))
            )
        }
        exception<NoSuchElementException> { call, cause ->
            call.respond(
                HttpStatusCode.NotFound,
                mapOf("error" to (cause.message ?: "Not Found"))
            )
        }
        exception<Throwable> { call, cause ->
            call.application.log.error("Unhandled error", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                mapOf("error" to (cause.message ?: "Internal Server Error"))
            )
        }
    }

    // JWT Auth
    configureJwt()
    routing {
        get("/") {
            call.respondText(sayHello("SIBATVOLI API v1 is running"))
        }
        route("/api/v1") {
            authRoutes()

            authenticate("auth-jwt") {
                athleteRoutes()
                measurementRoutes()
                analysisRoutes()
            }
        }
    }
}
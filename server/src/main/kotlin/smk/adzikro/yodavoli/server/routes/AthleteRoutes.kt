package smk.adzikro.yodavoli.server.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toKotlinLocalDate
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import smk.adzikro.yodavoli.core.athlete.Athlete
import smk.adzikro.yodavoli.core.athlete.AthleteDraft
import smk.adzikro.yodavoli.core.athlete.Gender
import smk.adzikro.yodavoli.core.athlete.PlayerPosition
import smk.adzikro.yodavoli.server.database.Athletes
import java.time.LocalDateTime
import java.util.UUID

fun Route.athleteRoutes() {
    route("/athletes") {

        get {
            val clubId = call.request.queryParameters["clubId"]
            val list = transaction {
                val query = if (clubId != null) {
                    Athletes.selectAll().where { Athletes.clubId eq clubId }
                } else {
                    Athletes.selectAll()
                }
                query.map { it.toAthlete() }
            }
            call.respond(list)
        }

        get("/{id}") {
            val id = call.parameters["id"] ?: return@get call.respond(HttpStatusCode.BadRequest)
            val athlete = transaction {
                Athletes.selectAll()
                    .where { Athletes.id eq UUID.fromString(id) }
                    .map { it.toAthlete() }
                    .singleOrNull()
            } ?: return@get call.respond(HttpStatusCode.NotFound, mapOf("error" to "Atlet tidak ditemukan"))
            call.respond(athlete)
        }

        post {
            val draft = call.receive<AthleteDraft>()
            val id = UUID.randomUUID()
            transaction {
                Athletes.insert {
                    it[Athletes.id] = id
                    it[name] = draft.name.trim()
                    it[birthDate] = draft.birthDate.toJavaLocalDate()
                    it[gender] = draft.gender.name
                    it[position] = draft.position.name
                    it[clubId] = draft.clubId
                    it[photoUrl] = draft.photoUrl
                }
            }
            call.respond(
                HttpStatusCode.Created,
                Athlete(
                    id = id.toString(),
                    name = draft.name.trim(),
                    birthDate = draft.birthDate,
                    gender = draft.gender,
                    position = draft.position,
                    clubId = draft.clubId,
                    photoUrl = draft.photoUrl
                )
            )
        }

        put("/{id}") {
            val id = call.parameters["id"] ?: return@put call.respond(HttpStatusCode.BadRequest)
            val draft = call.receive<AthleteDraft>()
            val updated = transaction {
                val count = Athletes.update({ Athletes.id eq UUID.fromString(id) }) {
                    it[name] = draft.name.trim()
                    it[birthDate] = draft.birthDate.toJavaLocalDate()
                    it[gender] = draft.gender.name
                    it[position] = draft.position.name
                    it[clubId] = draft.clubId
                    it[photoUrl] = draft.photoUrl
                    it[updatedAt] = LocalDateTime.now()
                }
                count > 0
            }
            if (!updated) {
                return@put call.respond(HttpStatusCode.NotFound, mapOf("error" to "Atlet tidak ditemukan"))
            }
            call.respond(
                Athlete(
                    id = id,
                    name = draft.name.trim(),
                    birthDate = draft.birthDate,
                    gender = draft.gender,
                    position = draft.position,
                    clubId = draft.clubId,
                    photoUrl = draft.photoUrl
                )
            )
        }

        delete("/{id}") {
            val id = call.parameters["id"] ?: return@delete call.respond(HttpStatusCode.BadRequest)
            val deleted = transaction {
                Athletes.deleteWhere { Athletes.id eq UUID.fromString(id) } > 0
            }
            if (!deleted) {
                return@delete call.respond(HttpStatusCode.NotFound, mapOf("error" to "Atlet tidak ditemukan"))
            }
            call.respond(HttpStatusCode.NoContent)
        }

        get("/search") {
            val q = call.request.queryParameters["q"]?.trim()?.lowercase() ?: ""
            val list = transaction {
                Athletes.selectAll()
                    .map { it.toAthlete() }
                    .filter { it.name.lowercase().contains(q) }
            }
            call.respond(list)
        }
    }
}

private fun ResultRow.toAthlete() = Athlete(
    id = this[Athletes.id].value.toString(),
    name = this[Athletes.name],
    birthDate = this[Athletes.birthDate].toKotlinLocalDate(),
    gender = Gender.valueOf(this[Athletes.gender]),
    position = PlayerPosition.valueOf(this[Athletes.position]),
    clubId = this[Athletes.clubId],
    photoUrl = this[Athletes.photoUrl]
)
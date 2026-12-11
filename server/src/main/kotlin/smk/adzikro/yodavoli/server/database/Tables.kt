package smk.adzikro.yodavoli.server.database

import org.jetbrains.exposed.dao.id.UUIDTable
import org.jetbrains.exposed.sql.javatime.date
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

object Users : UUIDTable("users") {
    val email = varchar("email", 255).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val fullName = varchar("full_name", 255)
    val role = varchar("role", 50)
    val clubId = varchar("club_id", 100).nullable()
    val createdAt = datetime("created_at").clientDefault { LocalDateTime.now() }
}

object Athletes : UUIDTable("athletes") {
    val name = varchar("name", 255)
    val birthDate = date("birth_date")
    val gender = varchar("gender", 20)
    val position = varchar("position", 50)
    val clubId = varchar("club_id", 100).nullable()
    val photoUrl = text("photo_url").nullable()
    val createdAt = datetime("created_at").clientDefault { LocalDateTime.now() }
    val updatedAt = datetime("updated_at").clientDefault { LocalDateTime.now() }
}

object Measurements : UUIDTable("measurements") {
    val athleteId = uuid("athlete_id").references(Athletes.id)
    val measuredAt = datetime("measured_at")
    val indicatorType = varchar("indicator_type", 50)
    val subIndicatorCode = varchar("sub_indicator_code", 50)
    val value = double("value")
    val unit = varchar("unit", 20)
    val createdAt = datetime("created_at").clientDefault { LocalDateTime.now() }
}

object TalentResults : UUIDTable("talent_results") {
    val athleteId = uuid("athlete_id").references(Athletes.id)
    val finalScore = double("final_score")
    val category = varchar("category", 50)
    val indicatorScores = text("indicator_scores") // JSON string
    val recommendedPosition = varchar("recommended_position", 50)
    val isConsistentAhp = bool("is_consistent_ahp").default(true)
    val consistencyRatio = double("consistency_ratio").default(0.0)
    val createdAt = datetime("created_at").clientDefault { LocalDateTime.now() }
}
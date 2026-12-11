package smk.adzikro.yodavoli.server.repository

import kotlinx.serialization.json.Json
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import smk.adzikro.yodavoli.core.athlete.PlayerPosition
import smk.adzikro.yodavoli.core.fuzzy.TalentCategory
import smk.adzikro.yodavoli.core.measurement.IndicatorType
import smk.adzikro.yodavoli.core.usecase.ResultRepository
import smk.adzikro.yodavoli.core.usecase.TalentIdentificationResult
import smk.adzikro.yodavoli.server.database.TalentResults
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.UUID
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant

class ServerResultRepository : ResultRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun save(result: TalentIdentificationResult): Result<Unit> {
        return try {
            transaction {
                TalentResults.insert {
                    it[id] = UUID.randomUUID()
                    it[athleteId] = UUID.fromString(result.athleteId)
                    it[finalScore] = result.finalScore
                    it[category] = result.category.toStringName()
                    it[indicatorScores] = json.encodeToString(
                        result.indicatorScores.mapKeys { entry -> entry.key.name }
                    )
                    it[recommendedPosition] = result.recommendedPosition.name
                    it[isConsistentAhp] = result.isConsistentAhp
                    it[consistencyRatio] = result.consistencyRatio
                    it[createdAt] = LocalDateTime.ofInstant(
                        result.timestamp.toJavaInstant(),
                        ZoneOffset.UTC
                    )
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getByAthlete(athleteId: String): Result<List<TalentIdentificationResult>> {
        return try {
            val list = transaction {
                TalentResults.selectAll()
                    .where { TalentResults.athleteId eq UUID.fromString(athleteId) }
                    .orderBy(TalentResults.createdAt, SortOrder.DESC)
                    .map { it.toDomain() }
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getLatestByAthlete(athleteId: String): Result<TalentIdentificationResult?> {
        return try {
            val latest = transaction {
                TalentResults.selectAll()
                    .where { TalentResults.athleteId eq UUID.fromString(athleteId) }
                    .orderBy(TalentResults.createdAt, SortOrder.DESC)
                    .map { it.toDomain() }
                    .firstOrNull()
            }
            Result.success(latest)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getRanking(clubId: String?, limit: Int): Result<List<TalentIdentificationResult>> {
        return try {
            // Ambil hasil terbaru per atlet, lalu urutkan skor tertinggi
            val ranking = transaction {
                TalentResults.selectAll()
                    .orderBy(TalentResults.createdAt, SortOrder.DESC)
                    .map { it.toDomain() }
                    .groupBy { it.athleteId }
                    .mapValues { (_, results) -> results.first() }
                    .values
                    .sortedByDescending { it.finalScore }
                    .take(limit)
            }
            Result.success(ranking)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private fun org.jetbrains.exposed.sql.ResultRow.toDomain(): TalentIdentificationResult {
        val scoresMap: Map<String, Double> = try {
            json.decodeFromString(this[TalentResults.indicatorScores])
        } catch (e: Exception) {
            emptyMap()
        }

        return TalentIdentificationResult(
            athleteId = this[TalentResults.athleteId].toString(),
            finalScore = this[TalentResults.finalScore],
            category = this[TalentResults.category].toTalentCategory(),
            indicatorScores = scoresMap.mapKeys { IndicatorType.valueOf(it.key) },
            recommendedPosition = PlayerPosition.valueOf(this[TalentResults.recommendedPosition]),
            timestamp = this[TalentResults.createdAt]
                .toInstant(ZoneOffset.UTC)
                .toKotlinInstant(),
            isConsistentAhp = this[TalentResults.isConsistentAhp],
            consistencyRatio = this[TalentResults.consistencyRatio]
        )
    }

    private fun TalentCategory.toStringName(): String = when (this) {
        TalentCategory.TidakBerbakat -> "TidakBerbakat"
        TalentCategory.KurangBerbakat -> "KurangBerbakat"
        TalentCategory.Berbakat -> "Berbakat"
        TalentCategory.SangatBerbakat -> "SangatBerbakat"
        TalentCategory.LuarBiasa -> "LuarBiasa"
    }

    private fun String.toTalentCategory(): TalentCategory = when (this) {
        "TidakBerbakat" -> TalentCategory.TidakBerbakat
        "KurangBerbakat" -> TalentCategory.KurangBerbakat
        "Berbakat" -> TalentCategory.Berbakat
        "SangatBerbakat" -> TalentCategory.SangatBerbakat
        "LuarBiasa" -> TalentCategory.LuarBiasa
        else -> TalentCategory.TidakBerbakat
    }
}

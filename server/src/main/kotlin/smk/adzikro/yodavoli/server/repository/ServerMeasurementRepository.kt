package smk.adzikro.yodavoli.server.repository

import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import smk.adzikro.yodavoli.core.measurement.IndicatorType
import smk.adzikro.yodavoli.core.measurement.Measurement
import smk.adzikro.yodavoli.core.measurement.MeasurementRepository
import smk.adzikro.yodavoli.core.measurement.MeasurementSessionDraft
import smk.adzikro.yodavoli.server.database.Measurements
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.util.UUID
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant

class ServerMeasurementRepository : MeasurementRepository {

    override suspend fun saveSession(session: MeasurementSessionDraft): Result<List<Measurement>> {
        return try {
            if (session.items.isEmpty()) {
                return Result.failure(IllegalArgumentException("Sesi pengukuran tidak boleh kosong"))
            }

            val saved = mutableListOf<Measurement>()

            transaction {
                session.items.forEach { item ->
                    val id = UUID.randomUUID()
                    Measurements.insert {
                        it[Measurements.id] = id
                        it[athleteId] = UUID.fromString(session.athleteId)
                        it[measuredAt] = LocalDateTime.ofInstant(
                            session.date.toJavaInstant(),
                            ZoneOffset.UTC
                        )
                        it[indicatorType] = item.indicatorType.name
                        it[subIndicatorCode] = item.subIndicatorCode
                        it[value] = item.value
                        it[unit] = item.unit
                    }

                    saved.add(
                        Measurement(
                            id = id.toString(),
                            athleteId = session.athleteId,
                            date = session.date,
                            indicatorType = item.indicatorType,
                            subIndicatorCode = item.subIndicatorCode,
                            value = item.value,
                            unit = item.unit
                        )
                    )
                }
            }

            Result.success(saved)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getHistory(athleteId: String): Result<List<Measurement>> {
        return try {
            val list = transaction {
                Measurements.selectAll()
                    .where { Measurements.athleteId eq UUID.fromString(athleteId) }
                    .map { row ->
                        Measurement(
                            id = row[Measurements.id].value.toString(),
                            athleteId = row[Measurements.athleteId].toString(),
                            date = row[Measurements.measuredAt]
                                .toInstant(ZoneOffset.UTC)
                                .toKotlinInstant(),
                            indicatorType = IndicatorType.valueOf(row[Measurements.indicatorType]),
                            subIndicatorCode = row[Measurements.subIndicatorCode],
                            value = row[Measurements.value],
                            unit = row[Measurements.unit]
                        )
                    }
                    .sortedByDescending { it.date }
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getLatest(athleteId: String): Result<List<Measurement>> {
        return try {
            val list = transaction {
                Measurements.selectAll()
                    .where { Measurements.athleteId eq UUID.fromString(athleteId) }
                    .map { row ->
                        Measurement(
                            id = row[Measurements.id].value.toString(),
                            athleteId = row[Measurements.athleteId].toString(),
                            date = row[Measurements.measuredAt]
                                .toInstant(ZoneOffset.UTC)
                                .toKotlinInstant(),
                            indicatorType = IndicatorType.valueOf(row[Measurements.indicatorType]),
                            subIndicatorCode = row[Measurements.subIndicatorCode],
                            value = row[Measurements.value],
                            unit = row[Measurements.unit]
                        )
                    }
                    .groupBy { it.subIndicatorCode }
                    .mapValues { (_, measurements) -> measurements.maxByOrNull { it.date }!! }
                    .values
                    .toList()
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
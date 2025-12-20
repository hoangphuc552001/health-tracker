package ie.setu.repository

import ie.setu.domain.RunnerBodyMetric
import ie.setu.model.RunnerBodyMetric as RunnerBodyMetricTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import org.joda.time.DateTime

/**
 * Data Access Object (DAO) for runner body metric-related database operations.
 *
 * This class provides methods to interact with the runner_body_metric table in the database
 * using JetBrains Exposed framework. All database operations are wrapped in
 * transactions to ensure data consistency.
 */
class RunnerBodyMetricDAO {

    /**
     * Create runner body metric record
     *
     * @param userId
     * @return
     */
    fun create(userId: Int): Int? {
        return transaction {
            val now = DateTime.now()
            RunnerBodyMetricTable.insert {
                it[RunnerBodyMetricTable.userId] = userId
                it[createdAt] = now
                it[updatedAt] = now
            } get RunnerBodyMetricTable.userId
        }
    }

    /**
     * Find by user id
     *
     * @param userId
     * @return
     */
    fun findByUserId(userId: Int): RunnerBodyMetric? {
        return transaction {
            RunnerBodyMetricTable
                .selectAll()
                .where { RunnerBodyMetricTable.userId eq userId }
                .map { mapToRunnerBodyMetric(it) }
                .firstOrNull()
        }
    }

    /**
     * Update
     *
     * @param userId
     * @param heightCm
     * @param weightKg
     * @param bodyFatPct
     * @param gender
     * @param dateOfBirth
     * @param profileBio
     * @param primaryClub
     * @param heartRate
     * @param location
     * @return
     */
    fun update(
        userId: Int,
        heightCm: Double? = null,
        weightKg: Double? = null,
        bodyFatPct: Double? = null,
        gender: String? = null,
        dateOfBirth: DateTime? = null,
        profileBio: String? = null,
        primaryClub: String? = null,
        heartRate: Int? = null,
        location: String? = null
    ): Int {
        return transaction {
            RunnerBodyMetricTable.update({ RunnerBodyMetricTable.userId eq userId }) {
                heightCm?.let { value -> it[RunnerBodyMetricTable.heightCm] = value }
                weightKg?.let { value -> it[RunnerBodyMetricTable.weightKg] = value }
                bodyFatPct?.let { value -> it[RunnerBodyMetricTable.bodyFatPct] = value }
                gender?.let { value -> it[RunnerBodyMetricTable.gender] = value }
                dateOfBirth?.let { value -> it[RunnerBodyMetricTable.dateOfBirth] = value }
                profileBio?.let { value -> it[RunnerBodyMetricTable.profileBio] = value }
                primaryClub?.let { value -> it[RunnerBodyMetricTable.primaryClub] = value }
                heartRate?.let { value -> it[RunnerBodyMetricTable.heartRate] = value }
                location?.let { value -> it[RunnerBodyMetricTable.location] = value }
                it[updatedAt] = DateTime.now()
            }
        }
    }

    /**
     * Map to runner body metric
     *
     * @param row
     * @return
     */
    private fun mapToRunnerBodyMetric(row: ResultRow): RunnerBodyMetric {
        return RunnerBodyMetric(
            userId = row[RunnerBodyMetricTable.userId],
            heightCm = row[RunnerBodyMetricTable.heightCm],
            weightKg = row[RunnerBodyMetricTable.weightKg],
            bodyFatPct = row[RunnerBodyMetricTable.bodyFatPct],
            gender = row[RunnerBodyMetricTable.gender],
            dateOfBirth = row[RunnerBodyMetricTable.dateOfBirth],
            profileBio = row[RunnerBodyMetricTable.profileBio],
            primaryClub = row[RunnerBodyMetricTable.primaryClub],
            heartRate = row[RunnerBodyMetricTable.heartRate],
            location = row[RunnerBodyMetricTable.location],
            createdAt = row[RunnerBodyMetricTable.createdAt],
            updatedAt = row[RunnerBodyMetricTable.updatedAt]
        )
    }
}

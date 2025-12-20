package ie.setu.repository

import ie.setu.domain.Plan
import ie.setu.model.Plans
import ie.setu.utils.mapToPlan
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.joda.time.DateTime

/**
 * Data Access Object (DAO) for plan-related database operations.
 *
 * This class provides methods to interact with the plans table in the database
 * using JetBrains Exposed framework. All database operations are wrapped in
 * transactions to ensure data consistency.
 */
class PlanDAO {

    /**
     * Find by user id
     *
     * @param userId
     * @return
     */
    fun findByUserId(userId: Int): List<Plan> {
        return transaction {
            Plans
                .selectAll()
                .where { Plans.userId eq userId }
                .map { mapToPlan(it) }
        }
    }

    /**
     * Save plan
     *
     * @param plan
     * @return
     */
    fun save(plan: Plan): Int? {
        return transaction {
            Plans.insert {
                it[userId] = plan.userId
                it[planName] = plan.name
                it[description] = plan.description
                it[startDate] = plan.startDate
                it[endDate] = plan.endDate
                it[minDistanceKm] = plan.minDistanceKm
                it[minDurationMin] = plan.minDurationMin
                it[minCalories] = plan.minCalories
                it[minActivityCount] = plan.minActivityCount
                it[status] = plan.status
                it[completedAt] = plan.completedAt
                it[createdBy] = plan.createdBy
                it[createdAt] = DateTime.now()
                it[updatedAt] = DateTime.now()
            } get Plans.id
        }
    }
}


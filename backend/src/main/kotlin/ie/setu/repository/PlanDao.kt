package ie.setu.repository

import ie.setu.domain.Plan
import ie.setu.model.Plans
import ie.setu.utils.mapToPlan
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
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

    /**
     * Update plan status
     *
     * @param planId
     * @param status
\     * @return
     */
    fun updatePlanStatus(planId: Int, status: String): Int {
        return transaction {
            Plans.update({ Plans.id eq planId }) {
                it[Plans.status] = status
                it[Plans.completedAt] = DateTime.now()
                it[Plans.updatedAt] = DateTime.now()
            }
        }
    }

    /**
     * Get active plans for user
     *
     * @param userId
     * @return
     */
    fun getPlansByUserIdAndStatus(userId: Int,status: String): List<Plan> {
        return transaction {
            Plans
                .selectAll()
                .where { (Plans.userId eq userId) and (Plans.status eq status) }
                .map { mapToPlan(it) }
        }
    }

    /**
     * Find by plan id
     *
     * @param planId
     * @return
     */
    fun findByPlanId(planId: Int): Plan? {
        return transaction {
            Plans
                .selectAll()
                .where { Plans.id eq planId }
                .map { mapToPlan(it) }
                .firstOrNull()
        }
    }

    /**
     * Update
     *
     * @param planId
     * @param plan
     * @return
     */
    fun update(planId: Int, plan: Plan): Int {
        return transaction {
            Plans.update({ Plans.id eq planId }) {
                it[planName] = plan.name
                it[description] = plan.description
                it[startDate] = plan.startDate
                it[endDate] = plan.endDate
                it[minDistanceKm] = plan.minDistanceKm
                it[minDurationMin] = plan.minDurationMin
                it[minCalories] = plan.minCalories
                it[minActivityCount] = plan.minActivityCount
                it[status] = plan.status
                it[updatedAt] = DateTime.now()
            }
        }
    }

    /**
     * Delete
     *
     * @param planId
     * @return
     */
    fun delete(planId: Int): Int {
        return transaction {
            Plans.deleteWhere { Plans.id eq planId }
        }
    }
}


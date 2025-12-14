package ie.setu.repository

import ie.setu.domain.Goal
import ie.setu.domain.GoalStatus
import ie.setu.model.Activities
import ie.setu.model.GoalActivities
import ie.setu.model.Goals
import ie.setu.utils.mapToGoal
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import org.joda.time.DateTime
import org.joda.time.LocalDate
import java.math.BigDecimal

class GoalDAO {

    fun getAll(): List<Goal> {
        return transaction {
            Goals.selectAll().map { mapToGoal(it) }
        }
    }

    fun findById(id: Int): Goal? {
        return transaction {
            Goals.selectAll()
                .where { Goals.id eq id }
                .map { mapToGoal(it) }
                .firstOrNull()
        }
    }

    fun findByUserId(userId: Int): List<Goal> {
        return transaction {
            Goals.selectAll()
                .where { Goals.userId eq userId }
                .map { mapToGoal(it) }
        }
    }

    fun findActiveGoalsByUserId(userId: Int): List<Goal> {
        return transaction {
            Goals.selectAll()
                .where { (Goals.userId eq userId) and (Goals.status eq GoalStatus.ACTIVE.name) }
                .map { mapToGoal(it) }
        }
    }

    fun findActiveGoalsForActivityDate(userId: Int, activityDate: LocalDate): List<Goal> {
        return transaction {
            Goals.selectAll()
                .where {
                    (Goals.userId eq userId) and
                    (Goals.status eq GoalStatus.ACTIVE.name) and
                    (Goals.startDate lessEq activityDate) and
                    (Goals.endDate greaterEq activityDate)
                }
                .map { mapToGoal(it) }
        }
    }

    fun save(goal: Goal): Int? {
        return transaction {
            Goals.insert {
                it[userId] = goal.userId
                it[name] = goal.name
                it[description] = goal.description
                it[startDate] = goal.startDate
                it[endDate] = goal.endDate
                it[minDistanceKm] = goal.minDistanceKm
                it[minDurationMin] = goal.minDurationMin
                it[minCalories] = goal.minCalories
                it[minActivityCount] = goal.minActivityCount
                it[status] = goal.status.name
                it[completedAt] = goal.completedAt
                it[createdByUserId] = goal.createdByUserId
                it[createdAt] = DateTime.now()
                it[updatedAt] = DateTime.now()
            } get Goals.id
        }
    }

    fun update(id: Int, goal: Goal): Int {
        return transaction {
            Goals.update({ Goals.id eq id }) {
                it[name] = goal.name
                it[description] = goal.description
                it[startDate] = goal.startDate
                it[endDate] = goal.endDate
                it[minDistanceKm] = goal.minDistanceKm
                it[minDurationMin] = goal.minDurationMin
                it[minCalories] = goal.minCalories
                it[minActivityCount] = goal.minActivityCount
                it[updatedAt] = DateTime.now()
            }
        }
    }

    fun updateStatus(id: Int, status: GoalStatus, completedAt: DateTime? = null): Int {
        return transaction {
            Goals.update({ Goals.id eq id }) {
                it[Goals.status] = status.name
                it[Goals.completedAt] = completedAt
                it[updatedAt] = DateTime.now()
            }
        }
    }

    fun delete(id: Int): Int {
        return transaction {
            Goals.deleteWhere { Goals.id eq id }
        }
    }

    fun deleteByUserId(userId: Int): Int {
        return transaction {
            Goals.deleteWhere { Goals.userId eq userId }
        }
    }

    fun linkActivityToGoal(goalId: Int, activityId: Int): Int? {
        return transaction {
            GoalActivities.insert {
                it[GoalActivities.goalId] = goalId
                it[GoalActivities.activityId] = activityId
                it[linkedAt] = DateTime.now()
            } get GoalActivities.id
        }
    }

    fun unlinkActivityFromGoal(goalId: Int, activityId: Int): Int {
        return transaction {
            GoalActivities.deleteWhere {
                (GoalActivities.goalId eq goalId) and (GoalActivities.activityId eq activityId)
            }
        }
    }

    fun getLinkedActivityIds(goalId: Int): List<Int> {
        return transaction {
            GoalActivities.selectAll()
                .where { GoalActivities.goalId eq goalId }
                .map { it[GoalActivities.activityId] }
        }
    }

    fun getGoalProgress(goalId: Int): GoalProgress {
        return transaction {
            val linkedActivities = GoalActivities
                .innerJoin(Activities)
                .selectAll()
                .where { GoalActivities.goalId eq goalId }

            val totalDistance = linkedActivities
                .mapNotNull { it[Activities.distanceKm] }
                .fold(BigDecimal.ZERO) { acc, value -> acc.add(value) }

            val totalDuration = linkedActivities
                .mapNotNull { it[Activities.duration] }
                .sum()

            val totalCalories = linkedActivities
                .mapNotNull { it[Activities.calories] }
                .sum()

            val activityCount = linkedActivities.count().toInt()

            GoalProgress(
                totalDistanceKm = totalDistance,
                totalDurationMin = BigDecimal(totalDuration),
                totalCalories = BigDecimal(totalCalories),
                activityCount = activityCount
            )
        }
    }

    fun evaluateAndUpdateGoalStatus(goalId: Int): GoalStatus {
        return transaction {
            val goal = findById(goalId) ?: return@transaction GoalStatus.ACTIVE
            val progress = getGoalProgress(goalId)
            val today = LocalDate.now()

            val distanceMet = goal.minDistanceKm == null || progress.totalDistanceKm >= goal.minDistanceKm
            val durationMet = goal.minDurationMin == null || progress.totalDurationMin >= goal.minDurationMin
            val caloriesMet = goal.minCalories == null || progress.totalCalories >= goal.minCalories
            val activityCountMet = goal.minActivityCount == null || progress.activityCount >= goal.minActivityCount

            val allRequirementsMet = distanceMet && durationMet && caloriesMet && activityCountMet

            when {
                allRequirementsMet && goal.status == GoalStatus.ACTIVE -> {
                    updateStatus(goalId, GoalStatus.COMPLETED, DateTime.now())
                    GoalStatus.COMPLETED
                }
                today.isAfter(goal.endDate) && !allRequirementsMet && goal.status == GoalStatus.ACTIVE -> {
                    updateStatus(goalId, GoalStatus.FAILED)
                    GoalStatus.FAILED
                }
                else -> goal.status
            }
        }
    }

    fun findExpiredActiveGoals(): List<Goal> {
        val today = LocalDate.now()
        return transaction {
            Goals.selectAll()
                .where {
                    (Goals.status eq GoalStatus.ACTIVE.name) and
                    (Goals.endDate less today)
                }
                .map { mapToGoal(it) }
        }
    }
}

data class GoalProgress(
    val totalDistanceKm: BigDecimal,
    val totalDurationMin: BigDecimal,
    val totalCalories: BigDecimal,
    val activityCount: Int
)



package ie.setu.controller

import ie.setu.domain.Goal
import ie.setu.domain.GoalStatus
import ie.setu.exception.GoalNotFoundException
import ie.setu.exception.UserNotFoundException
import ie.setu.model.repository.UserDAO
import ie.setu.repository.GoalDAO
import ie.setu.utils.jsonToObject
import io.javalin.http.Context
import org.joda.time.DateTime
import org.joda.time.LocalDate

object GoalController {

    private val goalDAO = GoalDAO()
    private val userDAO = UserDAO()

    fun getAllGoals(ctx: Context) {
        val goals = goalDAO.getAll()
        ctx.status(200)
        ctx.json(goals)
    }

    fun getGoalById(ctx: Context) {
        val goalId = ctx.pathParam("goal-id").toInt()
        val goal = goalDAO.findById(goalId)
        if (goal != null) {
            ctx.status(200)
            ctx.json(goal)
        } else {
            throw GoalNotFoundException("Goal with id $goalId not found")
        }
    }

    fun getGoalsByUserId(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val user = userDAO.findById(userId)
        if (user != null) {
            val statusFilter = ctx.queryParam("status")
            val goals = if (statusFilter != null) {
                goalDAO.findByUserId(userId).filter { it.status.name == statusFilter.uppercase() }
            } else {
                goalDAO.findByUserId(userId)
            }
            ctx.status(200)
            ctx.json(goals)
        } else {
            throw UserNotFoundException("User with id $userId not found")
        }
    }

    fun addGoal(ctx: Context) {
        val goalRequest = jsonToObject<GoalRequest>(ctx.body())
        val user = userDAO.findById(goalRequest.userId)
        if (user == null) {
            throw UserNotFoundException("User with id ${goalRequest.userId} not found")
        }

        if (goalRequest.createdByUserId != null) {
            val creator = userDAO.findById(goalRequest.createdByUserId)
            if (creator == null) {
                throw UserNotFoundException("Creator user with id ${goalRequest.createdByUserId} not found")
            }
        }

        val goal = Goal(
            id = 0,
            userId = goalRequest.userId,
            name = goalRequest.name,
            description = goalRequest.description,
            startDate = LocalDate.parse(goalRequest.startDate),
            endDate = LocalDate.parse(goalRequest.endDate),
            minDistanceKm = goalRequest.minDistanceKm,
            minDurationMin = goalRequest.minDurationMin,
            minCalories = goalRequest.minCalories,
            minActivityCount = goalRequest.minActivityCount,
            status = GoalStatus.ACTIVE,
            completedAt = null,
            createdByUserId = goalRequest.createdByUserId,
            createdAt = DateTime.now(),
            updatedAt = DateTime.now()
        )

        val goalId = goalDAO.save(goal)
        if (goalId != null) {
            val savedGoal = goalDAO.findById(goalId)
            ctx.status(201)
            ctx.json(savedGoal!!)
        }
    }

    fun addGoalForUser(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val user = userDAO.findById(userId)
        if (user == null) {
            throw UserNotFoundException("User with id $userId not found")
        }

        val goalRequest = jsonToObject<GoalRequest>(ctx.body())

        val creatorId = goalRequest.createdByUserId
        if (creatorId != null) {
            val creator = userDAO.findById(creatorId)
            if (creator == null) {
                throw UserNotFoundException("Creator user with id $creatorId not found")
            }
        }

        val goal = Goal(
            id = 0,
            userId = userId,
            name = goalRequest.name,
            description = goalRequest.description,
            startDate = LocalDate.parse(goalRequest.startDate),
            endDate = LocalDate.parse(goalRequest.endDate),
            minDistanceKm = goalRequest.minDistanceKm,
            minDurationMin = goalRequest.minDurationMin,
            minCalories = goalRequest.minCalories,
            minActivityCount = goalRequest.minActivityCount,
            status = GoalStatus.ACTIVE,
            completedAt = null,
            createdByUserId = creatorId ?: userId,
            createdAt = DateTime.now(),
            updatedAt = DateTime.now()
        )

        val goalId = goalDAO.save(goal)
        if (goalId != null) {
            val savedGoal = goalDAO.findById(goalId)
            ctx.status(201)
            ctx.json(savedGoal!!)
        }
    }

    fun updateGoal(ctx: Context) {
        val goalId = ctx.pathParam("goal-id").toInt()
        val existingGoal = goalDAO.findById(goalId)
        if (existingGoal == null) {
            throw GoalNotFoundException("Goal with id $goalId not found")
        }

        val goalRequest = jsonToObject<GoalRequest>(ctx.body())
        val updatedGoal = existingGoal.copy(
            name = goalRequest.name,
            description = goalRequest.description,
            startDate = LocalDate.parse(goalRequest.startDate),
            endDate = LocalDate.parse(goalRequest.endDate),
            minDistanceKm = goalRequest.minDistanceKm,
            minDurationMin = goalRequest.minDurationMin,
            minCalories = goalRequest.minCalories,
            minActivityCount = goalRequest.minActivityCount,
            updatedAt = DateTime.now()
        )

        val rowsUpdated = goalDAO.update(goalId, updatedGoal)
        if (rowsUpdated > 0) {
            val goal = goalDAO.findById(goalId)
            ctx.status(200)
            ctx.json(goal!!)
        } else {
            throw GoalNotFoundException("Failed to update goal with id $goalId")
        }
    }

    fun deleteGoal(ctx: Context) {
        val goalId = ctx.pathParam("goal-id").toInt()
        val rowsDeleted = goalDAO.delete(goalId)
        if (rowsDeleted > 0) {
            ctx.status(204)
        } else {
            throw GoalNotFoundException("Goal with id $goalId not found")
        }
    }

    fun cancelGoal(ctx: Context) {
        val goalId = ctx.pathParam("goal-id").toInt()
        val existingGoal = goalDAO.findById(goalId)
        if (existingGoal == null) {
            throw GoalNotFoundException("Goal with id $goalId not found")
        }

        if (existingGoal.status != GoalStatus.ACTIVE) {
            ctx.status(400)
            ctx.json(mapOf("error" to "Cannot cancel a goal that is not active"))
            return
        }

        goalDAO.updateStatus(goalId, GoalStatus.CANCELLED)
        val updatedGoal = goalDAO.findById(goalId)
        ctx.status(200)
        ctx.json(updatedGoal!!)
    }

    fun getGoalProgress(ctx: Context) {
        val goalId = ctx.pathParam("goal-id").toInt()
        val goal = goalDAO.findById(goalId)
        if (goal == null) {
            throw GoalNotFoundException("Goal with id $goalId not found")
        }

        val progress = goalDAO.getGoalProgress(goalId)
        val response = mapOf(
            "goal" to goal,
            "progress" to progress,
            "requirements" to mapOf(
                "minDistanceKm" to goal.minDistanceKm,
                "minDurationMin" to goal.minDurationMin,
                "minCalories" to goal.minCalories,
                "minActivityCount" to goal.minActivityCount
            ),
            "achieved" to mapOf(
                "distanceKm" to progress.totalDistanceKm,
                "durationMin" to progress.totalDurationMin,
                "calories" to progress.totalCalories,
                "activityCount" to progress.activityCount
            ),
            "percentComplete" to calculatePercentComplete(goal, progress)
        )
        ctx.status(200)
        ctx.json(response)
    }

    fun linkActivityToGoal(ctx: Context) {
        val goalId = ctx.pathParam("goal-id").toInt()
        val goal = goalDAO.findById(goalId)
        if (goal == null) {
            throw GoalNotFoundException("Goal with id $goalId not found")
        }

        val request = jsonToObject<LinkActivityRequest>(ctx.body())
        val linkId = goalDAO.linkActivityToGoal(goalId, request.activityId)
        if (linkId != null) {
            goalDAO.evaluateAndUpdateGoalStatus(goalId)
            val updatedGoal = goalDAO.findById(goalId)
            ctx.status(200)
            ctx.json(updatedGoal!!)
        } else {
            ctx.status(400)
            ctx.json(mapOf("error" to "Failed to link activity to goal"))
        }
    }

    fun unlinkActivityFromGoal(ctx: Context) {
        val goalId = ctx.pathParam("goal-id").toInt()
        val activityId = ctx.pathParam("activity-id").toInt()
        val goal = goalDAO.findById(goalId)
        if (goal == null) {
            throw GoalNotFoundException("Goal with id $goalId not found")
        }

        goalDAO.unlinkActivityFromGoal(goalId, activityId)
        ctx.status(204)
    }

    fun getGoalActivities(ctx: Context) {
        val goalId = ctx.pathParam("goal-id").toInt()
        val goal = goalDAO.findById(goalId)
        if (goal == null) {
            throw GoalNotFoundException("Goal with id $goalId not found")
        }

        val activityIds = goalDAO.getLinkedActivityIds(goalId)
        ctx.status(200)
        ctx.json(mapOf("goalId" to goalId, "activityIds" to activityIds))
    }

    fun evaluateGoal(ctx: Context) {
        val goalId = ctx.pathParam("goal-id").toInt()
        val goal = goalDAO.findById(goalId)
        if (goal == null) {
            throw GoalNotFoundException("Goal with id $goalId not found")
        }

        val newStatus = goalDAO.evaluateAndUpdateGoalStatus(goalId)
        val updatedGoal = goalDAO.findById(goalId)
        ctx.status(200)
        ctx.json(mapOf(
            "goal" to updatedGoal,
            "previousStatus" to goal.status,
            "newStatus" to newStatus
        ))
    }

    fun evaluateExpiredGoals(ctx: Context) {
        val expiredGoals = goalDAO.findExpiredActiveGoals()
        val results = expiredGoals.map { goal ->
            val newStatus = goalDAO.evaluateAndUpdateGoalStatus(goal.id)
            mapOf("goalId" to goal.id, "previousStatus" to goal.status, "newStatus" to newStatus)
        }
        ctx.status(200)
        ctx.json(mapOf("evaluated" to results.size, "results" to results))
    }

    private fun calculatePercentComplete(goal: Goal, progress: ie.setu.repository.GoalProgress): Map<String, Double> {
        val percentages = mutableMapOf<String, Double>()

        goal.minDistanceKm?.let {
            if (it.toDouble() > 0) {
                percentages["distanceKm"] = minOf(100.0, (progress.totalDistanceKm.toDouble() / it.toDouble()) * 100)
            }
        }

        goal.minDurationMin?.let {
            if (it.toDouble() > 0) {
                percentages["durationMin"] = minOf(100.0, (progress.totalDurationMin.toDouble() / it.toDouble()) * 100)
            }
        }

        goal.minCalories?.let {
            if (it.toDouble() > 0) {
                percentages["calories"] = minOf(100.0, (progress.totalCalories.toDouble() / it.toDouble()) * 100)
            }
        }

        goal.minActivityCount?.let {
            if (it > 0) {
                percentages["activityCount"] = minOf(100.0, (progress.activityCount.toDouble() / it.toDouble()) * 100)
            }
        }

        return percentages
    }
}

data class GoalRequest(
    val userId: Int = 0,
    val name: String,
    val description: String? = null,
    val startDate: String,
    val endDate: String,
    val minDistanceKm: java.math.BigDecimal? = null,
    val minDurationMin: java.math.BigDecimal? = null,
    val minCalories: java.math.BigDecimal? = null,
    val minActivityCount: Int? = null,
    val createdByUserId: Int? = null
)

data class LinkActivityRequest(
    val activityId: Int
)



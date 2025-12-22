package ie.setu.controller

import ie.setu.domain.Plan
import ie.setu.domain.User
import ie.setu.dto.response.PlanDtoResp
import ie.setu.exception.PlanNotFoundException
import ie.setu.exception.UserNotFoundException
import ie.setu.model.repository.UserDAO
import ie.setu.repository.PlanDAO
import ie.setu.utils.jsonToObject
import io.javalin.http.Context

/**
 * Plan controller
 *
 * @constructor Create empty Plan controller
 */
object PlanController {

    private val planDAO = PlanDAO()
    private val userDAO = UserDAO()

    /**
     * Get plans by user id
     *
     * @param ctx
     */
    fun getPlansByUserId(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val user = userDAO.findById(userId)
        if (user != null) {
            val plans = planDAO.findByUserId(userId)
            val planDtoRespList = mutableListOf<PlanDtoResp>()
            for (plan in plans) {
                val planDto = PlanDtoResp(
                    id = plan.id,
                    userId = plan.userId,
                    name = plan.name,
                    description = plan.description,
                    startDate = plan.startDate,
                    endDate = plan.endDate,
                    minDistanceKm = plan.minDistanceKm,
                    minDurationMin = plan.minDurationMin,
                    minCalories = plan.minCalories,
                    minActivityCount = plan.minActivityCount,
                    status = plan.status,
                    completedAt = plan.completedAt,
                    createdBy = plan.createdBy,
                    createdAt = plan.createdAt,
                    updatedAt = plan.updatedAt,
                    createdByEmail = userDAO.findById(plan.createdBy ?: -1)?.email
                )
                planDtoRespList.add(planDto)
            }
            ctx.status(200)
            ctx.json(planDtoRespList)
        } else {
            throw UserNotFoundException("User with id $userId not found")
        }
    }

    /**
     * Assign plan for user
     *
     * @param ctx
     */
    fun assignPlanForUser(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val user = userDAO.findById(userId)
        val currentUser = ctx.attribute<User>("user")
        if (currentUser == null) {
            ctx.status(401)
            return
        }
        if (user != null) {
            val plan = jsonToObject<Plan>(ctx.body())
            val assignToValue = plan.assignTo
            var assignToId: Int? = null
            if (!assignToValue.isNullOrBlank()) {
                assignToId = assignToValue.toIntOrNull()
            }
            val targetUserId: Int
            if (currentUser.role == "ADMIN" && assignToId != null) {
                targetUserId = assignToId
            } else {
                targetUserId = userId
            }
            val createdByToSet: Int
            if (currentUser.role == "ADMIN") {
                createdByToSet = plan.createdBy ?: currentUser.id
            } else {
                createdByToSet = currentUser.id
            }
            val planWithUserId = plan.copy(userId = targetUserId, createdBy = createdByToSet)
            val planId = planDAO.save(planWithUserId)
            if (planId != null) {
                ctx.status(201)
            } else {
                ctx.status(500)
                ctx.json(mapOf("error" to "Failed to assign plan to user"))
            }
        } else {
            throw UserNotFoundException("User with id $userId not found")
        }
    }

    /**
     * Delete plan for user
     *
     * @param ctx
     */
    fun updatePlanForUser(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val planId = ctx.queryParam("planId")?.toInt()
            ?: throw IllegalArgumentException("planId query parameter is required")
        val user = userDAO.findById(userId)
        if (user != null) {
            val existingPlan = planDAO.findByPlanId(planId)
            if (existingPlan != null && existingPlan.userId == userId) {
                val planUpdates = jsonToObject<Plan>(ctx.body())
                val planWithUserId = planUpdates.copy(userId = userId, id = planId)
                val updatedCount = planDAO.update(planId, planWithUserId)
                if (updatedCount > 0) {
                    ctx.status(200)
                } else {
                    throw PlanNotFoundException("Failed to update plan with id $planId")
                }
            } else {
                throw PlanNotFoundException("Plan with id $planId not found for user $userId")
            }
        } else {
            throw UserNotFoundException("User with id $userId not found")
        }
    }

    /**
     * Delete plan for user
     *
     * @param ctx
     */
    fun deletePlanForUser(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val planId = ctx.queryParam("planId")?.toInt()
            ?: throw IllegalArgumentException("planId query parameter is required")
        
        val user = userDAO.findById(userId)
        if (user != null) {
            val existingPlan = planDAO.findByPlanId(planId)
            if (existingPlan != null && existingPlan.userId == userId) {
                val deletedCount = planDAO.delete(planId)
                if (deletedCount > 0) {
                    ctx.status(204)
                } else {
                    throw PlanNotFoundException("Failed to delete plan with id $planId")
                }
            } else {
                throw PlanNotFoundException("Plan with id $planId not found for user $userId")
            }
        } else {
            throw UserNotFoundException("User with id $userId not found")
        }
    }
}
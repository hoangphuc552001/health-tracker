package ie.setu.controller

import ie.setu.domain.Plan
import ie.setu.dto.response.PlanDtoResp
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
        if (user != null) {
            val plan = jsonToObject<Plan>(ctx.body())
            val planWithUserId = plan.copy(userId = userId)
            val planId = planDAO.save(planWithUserId)
            if (planId != null) {
                val savedPlan = planWithUserId.copy(id = planId)
                ctx.status(201)
                ctx.json(savedPlan)
            }else{
                ctx.status(500)
                ctx.json(mapOf("error" to "Failed to assign plan to user"))
            }
        } else {
            throw UserNotFoundException("User with id $userId not found")
        }
    }
}
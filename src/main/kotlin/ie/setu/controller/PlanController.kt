package ie.setu.controller

import ie.setu.domain.Plan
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

    fun getPlansByUserId(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val user = userDAO.findById(userId)
        if (user != null) {
            val plans = planDAO.findByUserId(userId)
            ctx.status(200)
            ctx.json(plans)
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
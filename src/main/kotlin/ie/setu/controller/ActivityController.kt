package ie.setu.controller

import ie.setu.domain.Activity
import ie.setu.domain.repository.ActivityDAO
import ie.setu.exception.ActivityNotFoundException
import ie.setu.exception.UserNotFoundException
import ie.setu.model.repository.UserDAO
import ie.setu.utils.jsonToObject
import io.javalin.http.Context

object ActivityController {

    private val activityDAO = ActivityDAO()
    private val userDao = UserDAO()

    fun getAllActivities(ctx: Context) {
        val activities = activityDAO.getAll()
        if (activities.isNotEmpty()) {
            ctx.status(200)
        } else {
            throw ActivityNotFoundException("No activities found")
        }
        ctx.json(activities)
    }

    fun getActivitiesByUserId(ctx: Context) {
        val user = userDao.findById(ctx.pathParam("user-id").toInt())
        if (user != null) {
            val activities = activityDAO.findByUserId(ctx.pathParam("user-id").toInt())
            if (activities.isNotEmpty()) {
                ctx.json(activities)
            } else {
                throw ActivityNotFoundException("No activities found for user with id ${ctx.pathParam("user-id")}")
            }
        } else {
            throw UserNotFoundException("User with id ${ctx.pathParam("user-id")} not found")
        }
    }

    fun addActivity(ctx: Context) {
        val activity = jsonToObject<Activity>(ctx.body())
        val activityId = activityDAO.save(activity)
        if (activityId != null) {
            val savedActivity = activity.copy(id = activityId)
            ctx.status(201)
            ctx.json(savedActivity)
        }
    }

    fun getActivityById(ctx: Context) {
        val activity = activityDAO.findByActivityId(ctx.pathParam("activity-id").toInt())
        if (activity != null) {
            ctx.json(activity)
        } else {
            throw ActivityNotFoundException("Activity with id ${ctx.pathParam("activity-id")} not found")
        }
    }

    fun deleteAllActivitiesByUserId(ctx: Context) {
        val deletedCount = activityDAO.deleteByUserId(ctx.pathParam("user-id").toInt())
        if (deletedCount > 0) {
            ctx.status(204)
        } else {
            throw ActivityNotFoundException("No activities found")
        }
    }

    fun deleteActivityById(ctx: Context) {
        val deletedCount = activityDAO.deleteByActivityId(ctx.pathParam("activity-id").toInt())
        if (deletedCount > 0) {
            ctx.status(204)
        } else {
            throw ActivityNotFoundException("No activities found")
        }
    }

    fun updateActivity(ctx: Context) {
        val activityUpdates = jsonToObject<Activity>(ctx.body())
        val updatedCount = activityDAO.updateByActivityId(
            id = ctx.pathParam("activity-id").toInt(),
            activity = activityUpdates
        )
        if (updatedCount > 0) {
            val updatedActivity = activityDAO.findByActivityId(ctx.pathParam("activity-id").toInt())
            if (updatedActivity != null) {
                ctx.status(200)
                ctx.json(updatedActivity)
            }
        } else {
            throw ActivityNotFoundException("Activity with id ${ctx.pathParam("activity-id")} not found")
        }
    }
}

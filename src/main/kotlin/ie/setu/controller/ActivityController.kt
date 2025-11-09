package ie.setu.controller

import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.joda.JodaModule
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import ie.setu.domain.Activity
import ie.setu.domain.repository.ActivityDAO
import ie.setu.exception.ActivityNotFoundException
import ie.setu.exception.UserNotFoundException
import ie.setu.model.repository.UserDAO
import ie.setu.utils.jsonToObject
import io.javalin.http.Context
import org.apache.commons.lang3.Validate
import kotlin.collections.isNotEmpty

object ActivityController {

    private val activityDAO = ActivityDAO()
    private val userDao = UserDAO()

    fun getAllActivities(ctx: Context) {
        val mapper = jacksonObjectMapper()
            .registerModule(JodaModule())
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
        ctx.json(mapper.writeValueAsString(activityDAO.getAll()))
    }

    fun getActivitiesByUserId(ctx: Context) {
        if (userDao.findById(ctx.pathParam("user-id").toInt()) != null) {
            val activities = activityDAO.findByUserId(ctx.pathParam("user-id").toInt())
            if (activities.isNotEmpty()) {
                val mapper = jacksonObjectMapper()
                    .registerModule(JodaModule())
                    .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
                ctx.json(mapper.writeValueAsString(activities))
            }else{
                throw ActivityNotFoundException("No activities found for user with id ${ctx.pathParam("user-id")}")
            }
        }else{
            throw UserNotFoundException("User with id ${ctx.pathParam("user-id")} not found")
        }
    }

    fun addActivity(ctx: Context) {
        val activity = jsonToObject<Activity>(ctx.body())
        activityDAO.save(activity)
        ctx.json(activity)
    }

    fun getActivityById(ctx: Context) {
        val activity = activityDAO.findByActivityId(ctx.pathParam("activity-id").toInt())
        if (activity != null) {
            val mapper = jacksonObjectMapper()
                .registerModule(JodaModule())
                .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
            ctx.json(mapper.writeValueAsString(activity))
        }else{
            throw ActivityNotFoundException("Activity with id ${ctx.pathParam("activity-id")} not found")
        }
    }

    fun deleteAllActivitiesByUserId(ctx: Context) {
        activityDAO.deleteByUserId(ctx.pathParam("user-id").toInt())
        ctx.status(204)
    }

    fun deleteActivityById(ctx: Context) {
        activityDAO.delete(ctx.pathParam("activity-id").toInt())
        ctx.status(204)
    }

    fun updateActivity(ctx: Context) {
        val activityUpdates = jsonToObject<Activity>(ctx.body())
        activityDAO.update(
            id = ctx.pathParam("activity-id").toInt(),
            activity = activityUpdates
        )
        val updatedActivity = activityDAO.findByActivityId(ctx.pathParam("activity-id").toInt())
        if (updatedActivity != null) {
            val mapper = jacksonObjectMapper()
                .registerModule(JodaModule())
                .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
            ctx.json(mapper.writeValueAsString(updatedActivity))
        }
    }
}

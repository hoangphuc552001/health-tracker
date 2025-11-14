package ie.setu.controller

import ie.setu.domain.Activity
import ie.setu.domain.repository.ActivityDAO
import ie.setu.exception.ActivityNotFoundException
import ie.setu.exception.UserNotFoundException
import ie.setu.model.repository.UserDAO
import ie.setu.utils.jsonToObject
import io.javalin.http.Context

/**
 * Controller object for handling activity-related HTTP requests.
 * 
 * This controller provides REST API endpoints for activity management operations:
 * - GET `/api/v1/activities` - Retrieve all activities
 * - GET `/api/v1/activities/{activity-id}` - Retrieve an activity by ID
 * - GET `/api/v1/users/{user-id}/activities` - Retrieve all activities for a user
 * - POST `/api/v1/activities` - Create a new activity
 * - PATCH `/api/v1/activities/{activity-id}` - Update an existing activity
 * - DELETE `/api/v1/activities/{activity-id}` - Delete an activity by ID
 * - DELETE `/api/v1/users/{user-id}/activities` - Delete all activities for a user
 * 
 * All operations use the [ActivityDAO] for database interactions.
 * 
 * @property activityDAO Data access object for activity operations
 * @property userDao Data access object for user operations (for validation)
 */
object ActivityController {

    private val activityDAO = ActivityDAO()
    private val userDao = UserDAO()

    /**
     * Retrieves all activities from the database.
     * 
     * @param ctx Javalin context containing the HTTP request and response
     * @throws ActivityNotFoundException if no activities are found in the database
     */
    fun getAllActivities(ctx: Context) {
        val activities = activityDAO.getAll()
        if (activities.isNotEmpty()) {
            ctx.status(200)
        } else {
            throw ActivityNotFoundException("No activities found")
        }
        ctx.json(activities)
    }

    /**
     * Retrieves all activities for a specific user.
     * 
     * @param ctx Javalin context containing the HTTP request and response
     * The user ID should be provided as a path parameter: `{user-id}`
     * @throws UserNotFoundException if the user with the specified ID is not found
     * @throws ActivityNotFoundException if no activities are found for the user
     */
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

    /**
     * Creates a new activity in the database.
     * 
     * The activity data should be provided in the request body as JSON.
     * Returns the created activity with the generated ID and HTTP status 201.
     * 
     * @param ctx Javalin context containing the HTTP request and response
     * Expected request body format: JSON with `description`, `duration`, `calories`, `started`, and `userId` fields
     */
    fun addActivity(ctx: Context) {
        val activity = jsonToObject<Activity>(ctx.body())
        val activityId = activityDAO.save(activity)
        if (activityId != null) {
            val savedActivity = activity.copy(id = activityId)
            ctx.status(201)
            ctx.json(savedActivity)
        }
    }

    /**
     * Retrieves an activity by its unique ID.
     * 
     * @param ctx Javalin context containing the HTTP request and response
     * The activity ID should be provided as a path parameter: `{activity-id}`
     * @throws ActivityNotFoundException if the activity with the specified ID is not found
     */
    fun getActivityById(ctx: Context) {
        val activity = activityDAO.findByActivityId(ctx.pathParam("activity-id").toInt())
        if (activity != null) {
            ctx.json(activity)
        } else {
            throw ActivityNotFoundException("Activity with id ${ctx.pathParam("activity-id")} not found")
        }
    }

    /**
     * Deletes all activities for a specific user.
     * 
     * @param ctx Javalin context containing the HTTP request and response
     * The user ID should be provided as a path parameter: `{user-id}`
     * Returns HTTP status 204 (No Content) on successful deletion
     * @throws ActivityNotFoundException if no activities are found for the user
     */
    fun deleteAllActivitiesByUserId(ctx: Context) {
        val deletedCount = activityDAO.deleteByUserId(ctx.pathParam("user-id").toInt())
        if (deletedCount > 0) {
            ctx.status(204)
        } else {
            throw ActivityNotFoundException("No activities found")
        }
    }

    /**
     * Deletes an activity by its unique ID.
     * 
     * @param ctx Javalin context containing the HTTP request and response
     * The activity ID should be provided as a path parameter: `{activity-id}`
     * Returns HTTP status 204 (No Content) on successful deletion
     * @throws ActivityNotFoundException if the activity with the specified ID is not found
     */
    fun deleteActivityById(ctx: Context) {
        val deletedCount = activityDAO.deleteByActivityId(ctx.pathParam("activity-id").toInt())
        if (deletedCount > 0) {
            ctx.status(204)
        } else {
            throw ActivityNotFoundException("No activities found")
        }
    }

    /**
     * Updates an existing activity by its unique ID.
     * 
     * The updated activity data should be provided in the request body as JSON.
     * Returns the updated activity and HTTP status 200 on successful update.
     * 
     * @param ctx Javalin context containing the HTTP request and response
     * The activity ID should be provided as a path parameter: `{activity-id}`
     * Expected request body format: JSON with `description`, `duration`, `calories`, `started`, and `userId` fields
     * @throws ActivityNotFoundException if the activity with the specified ID is not found
     */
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

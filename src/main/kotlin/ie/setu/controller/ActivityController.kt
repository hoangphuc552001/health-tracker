package ie.setu.controller

import ie.setu.domain.Activity
import ie.setu.domain.repository.ActivityDAO
import ie.setu.exception.ActivityNotFoundException
import ie.setu.exception.UserNotFoundException
import ie.setu.model.repository.UserDAO
import ie.setu.repository.GoalDAO
import ie.setu.utils.jsonToObject
import io.javalin.http.Context
import org.joda.time.LocalDate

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
    private val goalDAO = GoalDAO()

    /**
     * Retrieves all activities from the database.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * @return Returns an empty list if no activities are found
     */
    fun getAllActivities(ctx: Context) {
        val activities = activityDAO.getAll()
        ctx.status(200)
        ctx.json(activities)
    }

    /**
     * Retrieves all activities for a specific user.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * The user ID should be provided as a path parameter: `{user-id}`
     * @throws UserNotFoundException if the user with the specified ID is not found
     * @return Returns an empty list if no activities are found for the user
     */
    fun getActivitiesByUserId(ctx: Context) {
        val user = userDao.findById(ctx.pathParam("user-id").toInt())
        if (user != null) {
            val activities = activityDAO.findByUserId(ctx.pathParam("user-id").toInt())
            ctx.status(200)
            ctx.json(activities)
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
            linkActivityToMatchingGoals(savedActivity)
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
     * Returns HTTP status 204 (No Content) whether activities exist or not (idempotent)
     */
    fun deleteAllActivitiesByUserId(ctx: Context) {
        activityDAO.deleteByUserId(ctx.pathParam("user-id").toInt())
        ctx.status(204)
    }

    /**
     * Deletes a specific activity for a specific user.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * The user ID should be provided as a path parameter: `{user-id}`
     * Expected query parameter: `activityId` - the ID of the activity to delete
     * @throws UserNotFoundException if the user with the specified ID is not found
     * @throws ActivityNotFoundException if the activity is not found or doesn't belong to the user
     */
    fun deleteActivityByUserId(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val activityIdParam = ctx.queryParam("activityId")
        var activityId: Int
        if (activityIdParam != null) {
            activityId = activityIdParam.toInt()
        } else {
            throw IllegalArgumentException("activityId query parameter is required")
        }
        val user = userDao.findById(userId)
        if (user != null) {
            val existingActivity = activityDAO.findByActivityId(activityId)
            if (existingActivity != null && existingActivity.userId == userId) {
                val deletedCount = activityDAO.deleteByActivityId(activityId)
                if (deletedCount > 0) {
                    ctx.status(204)
                } else {
                    throw ActivityNotFoundException("Failed to delete activity with id $activityId")
                }
            } else {
                throw ActivityNotFoundException("Activity with id $activityId not found for user $userId")
            }
        } else {
            throw UserNotFoundException("User with id $userId not found")
        }
    }


    /**
     * Deletes an activity by its unique ID.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * The activity ID should be provided as a path parameter: `{activity-id}`
     * Returns HTTP status 204 (No Content) whether the activity exists or not (idempotent)
     */
    fun deleteActivityById(ctx: Context) {
        activityDAO.deleteByActivityId(ctx.pathParam("activity-id").toInt())
        ctx.status(204)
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

    /**
     * Creates a new activity for a specific user.
     *
     * The activity data should be provided in the request body as JSON.
     * The userId from the path parameter will be used.
     * Returns the created activity with the generated ID and HTTP status 201.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * The user ID should be provided as a path parameter: `{user-id}`
     * @throws UserNotFoundException if the user with the specified ID is not found
     */
    fun addActivityByUserId(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val user = userDao.findById(userId)
        if (user != null) {
            val activity = jsonToObject<Activity>(ctx.body())
            val activityWithUserId = activity.copy(userId = userId)
            val activityId = activityDAO.save(activityWithUserId)
            if (activityId != null) {
                val savedActivity = activityWithUserId.copy(id = activityId)
                linkActivityToMatchingGoals(savedActivity)
                ctx.status(201)
                ctx.json(savedActivity)
            }
        } else {
            throw UserNotFoundException("User with id $userId not found")
        }
    }

    private fun linkActivityToMatchingGoals(activity: Activity) {
        val activityDate = LocalDate(activity.started)
        val matchingGoals = goalDAO.findActiveGoalsForActivityDate(activity.userId, activityDate)
        for (goal in matchingGoals) {
            try {
                goalDAO.linkActivityToGoal(goal.id, activity.id)
                goalDAO.evaluateAndUpdateGoalStatus(goal.id)
            } catch (e: Exception) {
            }
        }
    }

    /**
     * Updates an existing activity for a specific user.
     *
     * The updated activity data should be provided in the request body as JSON.
     * Returns the updated activity and HTTP status 200 on successful update.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * The user ID should be provided as a path parameter: `{user-id}`
     * Expected query parameter: `activityId` - the ID of the activity to update
     * @throws UserNotFoundException if the user with the specified ID is not found
     * @throws ActivityNotFoundException if the activity is not found or doesn't belong to the user
     */
    fun updateActivityByUserId(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val activityId = ctx.queryParam("activityId")?.toInt()
            ?: throw IllegalArgumentException("activityId query parameter is required")

        val user = userDao.findById(userId)
        if (user != null) {
            val existingActivity = activityDAO.findByActivityId(activityId)
            if (existingActivity != null && existingActivity.userId == userId) {
                val activityUpdates = jsonToObject<Activity>(ctx.body())
                val activityWithUserId = activityUpdates.copy(userId = userId)
                val updatedCount = activityDAO.updateByActivityId(activityId, activityWithUserId)
                if (updatedCount > 0) {
                    val updatedActivity = activityDAO.findByActivityId(activityId)
                    if (updatedActivity != null) {
                        ctx.status(200)
                        ctx.json(updatedActivity)
                    }
                } else {
                    throw ActivityNotFoundException("Failed to update activity with id $activityId")
                }
            } else {
                throw ActivityNotFoundException("Activity with id $activityId not found for user $userId")
            }
        } else {
            throw UserNotFoundException("User with id $userId not found")
        }
    }

    /**
     * Retrieves activity statistics for a specific user.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * The user ID should be provided as a path parameter: `{user-id}`
     * @throws UserNotFoundException if the user with the specified ID is not found
     * @return Returns activity statistics such as total activities, total duration, and total calories
     */
    fun getActivityStatsByUserId(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val user = userDao.findById(userId)
        if (user != null) {
            val stats = activityDAO.getStatsByUser(userId)
            ctx.status(200)
            ctx.json(stats)
        } else {
            throw UserNotFoundException("User with id $userId not found")
        }
    }

    /**
     * Retrieves activity timeline for a specific user within a date range.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * The user ID should be provided as a path parameter: `{user-id}`
     * Expected query parameters: `startDate` and `endDate` in ISO format (e.g., "2024-01-01")
     * @throws UserNotFoundException if the user with the specified ID is not found
     * @return Returns a list of activity timeline data within the specified date range
     */
    fun getActivityTimelineByUserId(ctx: Context) {
        val userId = ctx.pathParam("user-id").toInt()
        val user = userDao.findById(userId)
        if (user != null) {
            val startDate = ctx.queryParam("startDate") 
                ?: throw IllegalArgumentException("startDate query parameter is required")
            val endDate = ctx.queryParam("endDate")
                ?: throw IllegalArgumentException("endDate query parameter is required")
            val timeline = activityDAO.getActivityTimelineByUserId(userId, startDate, endDate)
            ctx.status(200)
            ctx.json(timeline)
        } else {
            throw UserNotFoundException("User with id $userId not found")
        }
    }
}

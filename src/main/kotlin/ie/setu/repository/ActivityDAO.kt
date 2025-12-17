package ie.setu.domain.repository

import ie.setu.domain.Activity
import ie.setu.dto.response.ActivityTimelineDto
import ie.setu.model.Activities
import ie.setu.utils.mapToActivity
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat

/**
 * Data Access Object (DAO) for activity-related database operations.
 *
 * This class provides methods to interact with the activities table in the database
 * using JetBrains Exposed framework. All database operations are wrapped in
 * transactions to ensure data consistency.
 *
 * Supported operations:
 * - Retrieve all activities
 * - Find activity by ID
 * - Find activities by user ID
 * - Create new activity
 * - Update existing activity
 * - Delete activity by ID
 * - Delete all activities for a user
 */
class ActivityDAO {

    /**
     * Retrieves all activities from the database.
     *
     * @return An ArrayList containing all activities in the database
     */
    fun getAll(): ArrayList<Activity> {
        val activitiesList: ArrayList<Activity> = arrayListOf()
        transaction {
            Activities.selectAll().map {
                activitiesList.add(mapToActivity(it))
            }
        }
        return activitiesList
    }

    /**
     * Finds an activity by its unique ID.
     *
     * @param id The activity's unique identifier
     * @return The activity if found, null otherwise
     */
    fun findByActivityId(id: Int): Activity? {
        return transaction {
            Activities
                .selectAll()
                .where { Activities.id eq id }
                .map { row: ResultRow -> mapToActivity(row) }
                .firstOrNull()
        }
    }

    /**
     * Finds all activities for a specific user.
     *
     * @param userId The user's unique identifier
     * @return A list of activities for the specified user
     */
    fun findByUserId(userId: Int): List<Activity> {
        return transaction {
            Activities
                .selectAll().where { Activities.userId eq userId }
                .map { mapToActivity(it) }
        }
    }

    /**
     * Saves a new activity to the database.
     *
     * @param activity The activity object to save
     * @return The generated activity ID if successful, null otherwise
     */
    fun save(activity: Activity): Int? {
        return transaction {
            Activities.insert {
                it[userId] = activity.userId
                it[description] = activity.description
                it[duration] = activity.duration
                it[calories] = activity.calories
                it[started] = activity.started
                it[activityType] = activity.activityType
                it[distanceKm] = activity.distanceKm
                it[paceMinPerKm] = activity.paceMinPerKm
                it[elevationGainM] = activity.elevationGainM
                it[averageHeartRate] = activity.averageHeartRate
                it[maxHeartRate] = activity.maxHeartRate
                it[perceivedEffort] = activity.perceivedEffort
                it[weatherCondition] = activity.weatherCondition
                it[temperatureC] = activity.temperatureC
                it[location] = activity.location
                it[routeData] = activity.routeData
                it[splits] = activity.splits
                it[tags] = activity.tags
                it[notes] = activity.notes
                it[createdAt] = activity.createdAt
                it[updatedAt] = activity.updatedAt
            } get Activities.id
        }
    }

    /**
     * Deletes all activities for a specific user.
     *
     * @param userId The user's unique identifier
     * @return The number of activities deleted
     */
    fun deleteByUserId(userId: Int): Int {
        return transaction {
            Activities.deleteWhere { Activities.userId eq userId }
        }
    }

    /**
     * Deletes an activity from the database by its ID.
     *
     * @param id The activity's unique identifier
     * @return The number of rows deleted (0 if activity not found, 1 if successful)
     */
    fun deleteByActivityId(id: Int): Int {
        return transaction {
            Activities.deleteWhere { Activities.id eq id }
        }
    }

    /**
     * Updates an existing activity in the database.
     *
     * @param id The activity's unique identifier
     * @param activity The activity object containing updated information
     * @return The number of rows updated (0 if activity not found, 1 if successful)
     */
    fun updateByActivityId(id: Int, activity: Activity): Int {
        return transaction {
            Activities.update({ Activities.id eq id }) {
                it[userId] = activity.userId
                it[description] = activity.description
                it[duration] = activity.duration
                it[calories] = activity.calories
                it[started] = activity.started
                it[activityType] = activity.activityType
                it[distanceKm] = activity.distanceKm
                it[paceMinPerKm] = activity.paceMinPerKm
                it[elevationGainM] = activity.elevationGainM
                it[averageHeartRate] = activity.averageHeartRate
                it[maxHeartRate] = activity.maxHeartRate
                it[perceivedEffort] = activity.perceivedEffort
                it[weatherCondition] = activity.weatherCondition
                it[temperatureC] = activity.temperatureC
                it[location] = activity.location
                it[routeData] = activity.routeData
                it[splits] = activity.splits
                it[tags] = activity.tags
                it[notes] = activity.notes
                it[updatedAt] = activity.updatedAt
            }
        }
    }

    /**
     * Retrieves aggregated statistics for a specific user.
     *
     * @param id The user's unique identifier
     * @return A map containing total activities, total distance, total duration,
     *         average pace, and total calories for the user
     */
    fun getStatsByUser(id: Int): Map<String, Any> {
        return transaction {
            val stats = Activities
                .select(
                    Activities.userId.count(),
                    Activities.distanceKm.sum(),
                    Activities.duration.sum(),
                    Activities.paceMinPerKm.avg(),
                    Activities.calories.sum(),
                    Activities.averageHeartRate.avg(),
                )
                .where { Activities.userId eq id }
                .single()

            mapOf(
                "totalActivity" to (stats[Activities.userId.count()]),
                "totalDistance" to (stats[Activities.distanceKm.sum()] ?: 0.0),
                "totalDuration" to (stats[Activities.duration.sum()] ?: 0.0),
                "avgPace" to (stats[Activities.paceMinPerKm.avg()] ?: 0.0),
                "totalCalories" to (stats[Activities.calories.sum()] ?: 0),
                "avgHeartRate" to (stats[Activities.averageHeartRate.avg()] ?: 0.0)
            )
        }
    }

    /**
     * Retrieves activity timeline data for a specific user within a date range.
     *
     * @param userId The user's unique identifier
     * @param startDate The start date of the range (inclusive) in "yyyy-MM-dd" format
     * @param endDate The end date of the range (inclusive) in "yyyy-MM-dd" format
     * @return A list of ActivityTimelineDto containing date and total activities for that date
     */
    fun getActivityTimelineByUserId(
        userId: Int, startDate: String, endDate: String): List<ActivityTimelineDto> {
        return transaction {
            val dateFormat = DateTimeFormat.forPattern("yyyy-MM-dd")
            val startDateTime = DateTime.parse(startDate, dateFormat)
            val endDateTime = DateTime.parse(endDate, dateFormat).plusDays(1).minusMillis(1)
            val activities = Activities
                .selectAll()
                .where { 
                    (Activities.userId eq userId) and 
                    Activities.started.between(startDateTime, endDateTime)
                }
            val groupedByDate = activities
                .map { it[Activities.started].toString("yyyy-MM-dd") }
                .groupBy { it }
                .mapValues { it.value.size}
            groupedByDate.map { (date, count) ->
                ActivityTimelineDto(
                    date = date,
                    totalActivities = count
                )
            }.sortedBy { it.date }
        }
    }

}
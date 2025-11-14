package ie.setu.domain.repository

import ie.setu.domain.Activity
import ie.setu.model.Activities
import ie.setu.utils.mapToActivity
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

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
                activitiesList.add(mapToActivity(it)) }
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
    fun findByUserId(userId: Int): List<Activity>{
        return transaction {
            Activities
                .selectAll().where {Activities.userId eq userId}
                .map {mapToActivity(it)}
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
                it[description] = activity.description
                it[duration] = activity.duration
                it[started] = activity.started
                it[calories] = activity.calories
                it[userId] = activity.userId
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
                it[description] = activity.description
                it[duration] = activity.duration
                it[started] = activity.started
                it[calories] = activity.calories
                it[userId] = activity.userId
            }
        }
    }

}
package ie.setu.model.repository

import ie.setu.domain.User
import ie.setu.model.Users
import ie.setu.utils.mapToUser
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import org.joda.time.DateTime

/**
 * Data Access Object (DAO) for user-related database operations.
 * 
 * This class provides methods to interact with the users table in the database
 * using JetBrains Exposed framework. All database operations are wrapped in
 * transactions to ensure data consistency.
 * 
 * Supported operations:
 * - Retrieve all users
 * - Find user by ID
 * - Find user by email
 * - Create new user
 * - Update existing user
 * - Delete user
 */
class UserDAO {

    /**
     * Retrieves all users from the database.
     * 
     * @return An ArrayList containing all users in the database
     */
    fun getAll(): ArrayList<User> {
        val users = ArrayList<User>()
        transaction {
            Users.selectAll().map {
                users.add(mapToUser(it))
            }
        }
        return users
    }

    /**
     * Finds a user by their unique ID.
     * 
     * @param id The user's unique identifier
     * @return The user if found, null otherwise
     */
    fun findById(id: Int): User? {
        return transaction {
            Users.selectAll().where { Users.id eq id }
                .map { mapToUser(it) }
                .firstOrNull()
        }
    }

    /**
     * Finds a user by their email address.
     * 
     * @param email The user's email address
     * @return The user if found, null otherwise
     */
    fun findByEmail(email: String): User? {
        return transaction {
            Users.selectAll().where { Users.email eq email }
                .map { mapToUser(it) }
                .firstOrNull()
        }
    }

    /**
     * Deletes a user from the database by their ID.
     * 
     * @param id The user's unique identifier
     * @return The number of rows deleted (0 if user not found, 1 if successful)
     */
    fun delete(id: Int): Int {
        return transaction {
            Users.deleteWhere { Users.id eq id }
        }
    }

    /**
     * Saves a new user to the database.
     * 
     * @param user The user object to save
     * @return The generated user ID if successful, null otherwise
     */
    fun save(user: User): Int? {
        return transaction {
            Users.insert {
                it[name] = user.name
                it[email] = user.email
                it[passwordHash] = "test_password_hash"
                it[status] = user.status
                it[role] = user.role
                it[createdAt] = DateTime.now()
                it[updatedAt] = DateTime.now()
            } get Users.id
        }
    }

    /**
     * Updates an existing user in the database.
     * 
     * @param id The user's unique identifier
     * @param user The user object containing updated information
     * @return The number of rows updated (0 if user not found, 1 if successful)
     */
    fun update(id: Int, user: User): Int {
        return transaction {
            Users.update({
                Users.id eq id
            }) {
                it[name] = user.name
                it[email] = user.email
            }
        }
    }

    /**
     * Update user's status (e.g., ACTIVE, INACTIVE)
     *
     * @param id user id
     * @param status new status
     * @return number of rows updated
     */
    fun updateStatus(id: Int, status: String): Int {
        return transaction {
            Users.update({ Users.id eq id }) {
                it[Users.status] = status
                it[Users.updatedAt] = DateTime.now()
            }
        }
    }

}
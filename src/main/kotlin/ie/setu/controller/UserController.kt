package ie.setu.controller

import ie.setu.controller.UserController.userDao
import ie.setu.domain.User
import ie.setu.dto.response.UserResponseDto
import ie.setu.dto.response.UserWithMetricsResponseDto
import ie.setu.exception.UserNotFoundException
import ie.setu.model.repository.UserDAO
import ie.setu.repository.RunnerBodyMetricDAO
import ie.setu.utils.jsonToObject
import io.javalin.http.Context
import org.joda.time.format.DateTimeFormat

/**
 * Controller object for handling user-related HTTP requests.
 *
 * This controller provides REST API endpoints for user management operations:
 * - GET `/api/v1/users` - Retrieve all users
 * - GET `/api/v1/users/{user-id}` - Retrieve a user by ID
 * - GET `/api/v1/users/email/{email}` - Retrieve a user by email
 * - POST `/api/v1/users` - Create a new user
 * - PATCH `/api/v1/users/{user-id}` - Update an existing user
 * - DELETE `/api/v1/users/{user-id}` - Delete a user
 *
 * All operations use the [UserDAO] for database interactions.
 *
 * @property userDao Data access object for user operations
 */
object UserController {

    private val userDao = UserDAO()
    private val runnerMetricsDao = RunnerBodyMetricDAO()

    /**
     * Retrieves all users from the database.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * @throws UserNotFoundException if no users are found in the database
     */
    fun getAllUsers(ctx: Context) {
        val users = userDao.getAll()
        if (users.isNotEmpty()) {
            ctx.status(200)
        } else {
            throw UserNotFoundException("No users found")
        }
        ctx.json(users)
    }

    /**
     * Retrieves a user by their unique ID.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * The user ID should be provided as a path parameter: `{user-id}`
     * @throws UserNotFoundException if the user with the specified ID is not found
     */
    fun getUserByUserId(ctx: Context) {
        val user = userDao.findById(ctx.pathParam("user-id").toInt())
        if (user != null) {
            ctx.json(user)
        } else {
            throw UserNotFoundException("User with id ${ctx.pathParam("user-id")} not found")
        }
    }

    /**
     * Creates a new user in the database.
     *
     * The user data should be provided in the request body as JSON.
     * Returns the created user with the generated ID and HTTP status 201.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * Expected request body format: JSON with `name` and `email` fields
     */
    fun addUser(ctx: Context) {
        val user: User = jsonToObject(ctx.body())
        val userId = userDao.save(user)
        if (userId != null) {
            val userResponse = UserResponseDto.fromUser(
                user.copy(id = userId)
            )
            ctx.json(userResponse)
            ctx.status(201)
        }
    }

    /**
     * Retrieves a user by their email address.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * The email should be provided as a path parameter: `{email}`
     * @throws UserNotFoundException if the user with the specified email is not found
     */
    fun getUserByEmail(ctx: Context) {
        val user = userDao.findByEmail(ctx.pathParam("email"))
        if (user != null) {
            ctx.json(user)
        } else {
            throw UserNotFoundException("User with email ${ctx.pathParam("email")} not found")
        }
    }

    /**
     * Deletes a user by their unique ID.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * The user ID should be provided as a path parameter: `{user-id}`
     * Returns HTTP status 204 (No Content) on successful deletion
     * @throws UserNotFoundException if the user with the specified ID is not found
     */
    fun deleteUser(ctx: Context) {
        if (userDao.delete(ctx.pathParam("user-id").toInt()) != 0)
            ctx.status(204)
        else
            throw UserNotFoundException("No users found")
    }

    /**
     * Updates an existing user by their unique ID.
     *
     * The updated user data should be provided in the request body as JSON.
     * Can include both user fields (name, email) and runner metrics fields.
     * Returns HTTP status 204 (No Content) on successful update.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * The user ID should be provided as a path parameter: `{user-id}`
     * Expected request body format: JSON with optional `name`, `email`, and `runnerMetrics` fields
     * @throws UserNotFoundException if the user with the specified ID is not found
     */
    fun updateUser(ctx: Context) {
        val user = ctx.attribute<User>("user")
        if (user == null) {
            ctx.status(401)
            return
        }

        val userId = user.id
        val body = ctx.body()

        val requestMap = jsonToObject<Map<String, Any>>(body)

        if (requestMap.containsKey("name")) {
            val updatedUser = user.copy(name = requestMap["name"] as String)
            if (userDao.update(id = userId, user = updatedUser) == 0) {
                throw UserNotFoundException("No users found")
            }
        }

        runnerMetricsDao.update(
            userId = userId,
            heightCm = requestMap["heightCm"]?.toString()?.toDoubleOrNull(),
            weightKg = requestMap["weightKg"]?.toString()?.toDoubleOrNull(),
            bodyFatPct = requestMap["bodyFatPct"]?.toString()?.toDoubleOrNull(),
            gender = requestMap["gender"] as? String,
            dateOfBirth = (requestMap["dateOfBirth"] as? String)?.let {
                DateTimeFormat.forPattern("dd-MM-yyyy").parseDateTime(it)
            },
            profileBio = requestMap["profileBio"] as? String,
            primaryClub = requestMap["primaryClub"] as? String,
            heartRate = requestMap["heartRate"]?.toString()?.toIntOrNull(),
            location = requestMap["location"] as? String
        )

        ctx.status(204)
    }

    /**
     * Update a user's status (ADMIN only).
     *
     * Expects JSON body: { "status": "ACTIVE" } or { "status": "INACTIVE" }
     */
    fun updateUserStatus(ctx: Context) {
        val currentUser = ctx.attribute<User>("user")
        if (currentUser == null) {
            ctx.status(401)
            return
        }
        if (currentUser.role != "ADMIN") {
            ctx.status(403)
            return
        }

        val targetUserId = ctx.pathParam("user-id").toInt()
        val requestMap = try {
            jsonToObject<Map<String, String>>(ctx.body())
        } catch (e: Exception) {
            ctx.status(400)
            ctx.json(mapOf("error" to "Invalid request body"))
            return
        }
        val status = requestMap["status"]
        if (status == null || (status != "ACTIVE" && status != "INACTIVE")) {
            ctx.status(400)
            ctx.json(mapOf("error" to "status must be 'ACTIVE' or 'INACTIVE'"))
            return
        }
        val updated = userDao.updateStatus(targetUserId, status)
        if (updated == 0) {
            throw UserNotFoundException("User with id $targetUserId not found")
        }
        ctx.status(204)
    }

    /**
     * Retrieves the currently authenticated user with their runner metrics.
     *
     * @param ctx Javalin context containing the HTTP request and response
     * Expects the authenticated user to be set as a context attribute "user"
     * Returns user information along with runner_metrics field (null if not available)
     * @throws UserNotFoundException if the authenticated user is not found in the database
     */
    fun getCurrentUser(ctx: Context) {
        val user = ctx.attribute<User>("user")
        if (user == null) {
            ctx.status(401)
            return
        }

        val userDB = userDao.findById(user.id)
        if (userDB != null) {
            val runnerMetrics = runnerMetricsDao.findByUserId(user.id)
            val response = UserWithMetricsResponseDto.fromDomain(userDB, runnerMetrics)
            ctx.json(response)
        } else {
            throw UserNotFoundException("User with id ${user.id} not found")
        }
    }
}

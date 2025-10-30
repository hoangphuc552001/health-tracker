package ie.setu.controller

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import ie.setu.dto.response.ApiResponseDto
import ie.setu.dto.request.UserRequestDto
import ie.setu.dto.response.UserResponseDto
import ie.setu.service.UserService
import ie.setu.utils.ValidationUtils
import io.javalin.http.Context
import org.slf4j.LoggerFactory

object HealthTrackerController {

    private val userService = UserService()
    private val mapper = jacksonObjectMapper()
    private val logger = LoggerFactory.getLogger(HealthTrackerController::class.java)

    fun getAllUsers(ctx: Context) {
        try {
            logger.info("Getting all users")
            val users = userService.getAllUsers()
            val userDtos = users.map { UserResponseDto.fromUser(it) }
            ctx.json(ApiResponseDto.success(userDtos, "Users retrieved successfully"))
        } catch (e: Exception) {
            logger.error("Error retrieving users: ${e.message}", e)
            ctx.json(ApiResponseDto.error<List<UserResponseDto>>("Failed to retrieve users"))
        }
    }

    fun getUserById(ctx: Context) {
        try {
            val userId = ValidationUtils.validateUserId(ctx.pathParam("userId"))
            logger.info("Getting user by id: $userId")
            val user = userService.getUserById(userId)
            ctx.json(ApiResponseDto.success(UserResponseDto.fromUser(user), "User retrieved successfully"))
        } catch (e: Exception) {
            logger.error("Error retrieving user: ${e.message}", e)
            throw e
        }
    }

    fun createUser(ctx: Context) {
        try {
            val userRequest = mapper.readValue<UserRequestDto>(ctx.body())
            ValidationUtils.validateUserRequest(userRequest)
            
            logger.info("Creating new user: ${userRequest.name}")
            val user = ie.setu.model.User.fromRequestDto(userRequest)
            val createdUser = userService.createUser(user)
            ctx.status(201).json(ApiResponseDto.success(
                UserResponseDto.fromUser(createdUser), 
                "User created successfully"
            ))
        } catch (e: Exception) {
            logger.error("Error creating user: ${e.message}", e)
            throw e
        }
    }

    fun getUserByEmail(ctx: Context) {
        try {
            val email = ctx.pathParam("email")
            logger.info("Getting user by email: $email")
            val user = userService.getUserByEmail(email)
            ctx.json(ApiResponseDto.success(UserResponseDto.fromUser(user), "User retrieved successfully"))
        } catch (e: Exception) {
            logger.error("Error retrieving user by email: ${e.message}", e)
            throw e
        }
    }

    fun deleteUser(ctx: Context) {
        try {
            val userId = ValidationUtils.validateUserId(ctx.pathParam("userId"))
            logger.info("Deleting user with id: $userId")
            userService.deleteUser(userId)
            ctx.json(ApiResponseDto.success(null, "User deleted successfully"))
        } catch (e: Exception) {
            logger.error("Error deleting user: ${e.message}", e)
            throw e
        }
    }

    fun updateUser(ctx: Context) {
        try {
            val userId = ValidationUtils.validateUserId(ctx.pathParam("userId"))
            val userRequest = mapper.readValue<UserRequestDto>(ctx.body())
            ValidationUtils.validateUserRequest(userRequest)
            
            logger.info("Updating user with id: $userId")
            val user = ie.setu.model.User.fromRequestDto(userRequest, userId)
            val updatedUser = userService.updateUser(userId, user)
            ctx.json(ApiResponseDto.success(
                UserResponseDto.fromUser(updatedUser), 
                "User updated successfully"
            ))
        } catch (e: Exception) {
            logger.error("Error updating user: ${e.message}", e)
            throw e
        }
    }
}
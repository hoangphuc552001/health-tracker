package ie.setu.controller

import ie.setu.dto.request.AuthLoginRequestDto
import ie.setu.dto.request.AuthSignupRequestDto
import ie.setu.dto.response.AuthResponseDto
import ie.setu.dto.response.ApiResponseDto
import ie.setu.dto.response.AuthUserResponseDto
import ie.setu.model.repository.AuthUserDAO
import ie.setu.repository.RunnerBodyMetricDAO
import ie.setu.utils.JwtUtils
import ie.setu.utils.jsonToObject
import io.javalin.http.Context
import org.mindrot.jbcrypt.BCrypt

/**
 * Controller object for handling authentication-related HTTP requests.
 *
 * This controller provides REST API endpoints for user authentication operations:
 * - POST `/api/v1/auth/signup` - User signup
 * - POST `/api/v1/auth/login` - User login
 * - POST `/api/v1/auth/logout` - User logout
 *
 * All operations use the [AuthUserDAO] for database interactions.
 */
object AuthController {
    private val authDao = AuthUserDAO()
    private val runnerMetricsDao = RunnerBodyMetricDAO()

    /**
     * Handles user signup requests.
     *
     * @param ctx Javalin context containing the HTTP request and response
     */
    fun signup(ctx: Context) {
        val req = try {
            jsonToObject<AuthSignupRequestDto>(ctx.body())
        } catch (e: Exception) {
            ctx.status(400)
            ctx.json(ApiResponseDto.error<String>("Invalid request body"))
            return
        }

        try {
            req.validate()
        } catch (e: IllegalArgumentException) {
            ctx.status(400)
            ctx.json(ApiResponseDto.error<String>(e.message ?: "Invalid input"))
            return
        }
        val existing = authDao.findAuthByEmail(req.email)
        if (existing != null) {
            ctx.status(500)
            ctx.json(ApiResponseDto.error<String>("Email already in use"))
            return
        }
        val passwordHash = BCrypt.hashpw(req.password, BCrypt.gensalt())
        val userId = authDao.createUser(req.name, req.email, passwordHash)
        if (userId == null) {
            ctx.status(500)
            ctx.json(ApiResponseDto.error<String>("Could not create user"))
            return
        }
        runnerMetricsDao.create(userId)
        val token = JwtUtils.generateToken(userId, req.email)
        ctx.status(201)
        ctx.json(
            ApiResponseDto.success(
                AuthResponseDto(
                    token = token,
                    user = AuthUserResponseDto(
                        userId = userId,
                        name = req.name,
                        email = req.email,
                        role = "USER"
                    )
                ),
                "Signup successful"
            )
        )
    }

    /**
     * Handles user login requests.
     *
     * @param ctx Javalin context containing the HTTP request and response
     */
    fun login(ctx: Context) {
        val req: AuthLoginRequestDto = try {
            jsonToObject(ctx.body())
        } catch (e: Exception) {
            ctx.status(400)
            ctx.json(ApiResponseDto.error<String>("Invalid request body"))
            return
        }
        val user = authDao.findAuthByEmail(req.email)
        if (user == null) {
            ctx.status(401)
            ctx.json(ApiResponseDto.error<String>("Invalid credentials"))
            return
        }
        if (user.status != "ACTIVE") {
            ctx.status(403)
            ctx.json(ApiResponseDto.error<String>("User account is not active"))
            return
        }
        if (!BCrypt.checkpw(req.password, user.passwordHash)) {
            ctx.status(401)
            ctx.json(ApiResponseDto.error<String>("Invalid credentials"))
            return
        }
        authDao.updateLastLoginAt(user.id)
        val token = JwtUtils.generateToken(user.id, user.email)
        ctx.json(
            ApiResponseDto.success(
                AuthResponseDto(
                    token = token,
                    user = AuthUserResponseDto(
                        userId = user.id,
                        name = user.name,
                        email = user.email,
                        role = user.role
                    )
                ),
                "Login successful"
            )
        )
    }

    /**
     * Handles user logout requests.
     *
     * @param ctx Javalin context containing the HTTP request and response
     */
    fun logout(ctx: Context) {
        val header = ctx.header("Authorization") ?: ""
        if (!header.startsWith("Bearer ")) {
            ctx.status(400)
            ctx.json(ApiResponseDto.error<String>("Missing or invalid Authorization header"))
            return
        }
        val token = header.removePrefix("Bearer ").trim()
        val decoded = try {
            JwtUtils.verifyToken(token)
        } catch (_: Exception) {
            ctx.status(400)
            ctx.json(ApiResponseDto.error<String>("Invalid token"))
            return
        }
        ctx.json(ApiResponseDto.success(true, "Logged out"))
    }
}



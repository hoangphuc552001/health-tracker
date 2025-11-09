package ie.setu.exception

import io.javalin.http.Context
import io.javalin.http.ExceptionHandler
import org.slf4j.LoggerFactory

class GlobalExceptionHandler {
    
    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)
    
    fun handleUserNotFoundException(): ExceptionHandler<UserNotFoundException> {
        return ExceptionHandler { exception: UserNotFoundException, ctx: Context ->
            logger.warn("User not found: ${exception.message}")
            ctx.status(404).json(mapOf(
                "error" to "User not found",
                "message" to exception.message,
                "timestamp" to System.currentTimeMillis()
            ))
        }
    }

    fun handleActivityNotFoundException(): ExceptionHandler<ActivityNotFoundException> {
        return ExceptionHandler { exception: ActivityNotFoundException, ctx: Context ->
            logger.warn("Activity not found: ${exception.message}")
            ctx.status(404).json(mapOf(
                "error" to "Activity not found",
                "message" to exception.message,
                "timestamp" to System.currentTimeMillis()
            ))
        }
    }
    
    fun handleValidationException(): ExceptionHandler<ValidationException> {
        return ExceptionHandler { exception: ValidationException, ctx: Context ->
            logger.warn("Validation error: ${exception.message}")
            ctx.status(400).json(mapOf(
                "error" to "Validation failed",
                "message" to exception.message,
                "timestamp" to System.currentTimeMillis()
            ))
        }
    }
    
    fun handleGenericException(): ExceptionHandler<Exception> {
        return ExceptionHandler { exception: Exception, ctx: Context ->
            logger.error("Unexpected error: ${exception.message}", exception)
            ctx.status(500).json(mapOf(
                "error" to "Internal server error",
                "message" to "An unexpected error occurred",
                "timestamp" to System.currentTimeMillis()
            ))
        }
    }
}


package ie.setu.exception

import io.javalin.http.Context
import io.javalin.http.ExceptionHandler
import org.slf4j.LoggerFactory

/**
 * Global exception handler
 *
 * @constructor Create empty Global exception handler
 */
class GlobalExceptionHandler {
    
    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)
    
    /**
     * Creates an exception handler for [UserNotFoundException].
     * 
     * Returns HTTP 404 status with a JSON error response containing:
     * - error: "User not found"
     * - message: The exception message
     * - timestamp: Current timestamp in milliseconds
     * 
     * @return Exception handler for user not found exceptions
     */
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

    /**
     * Creates an exception handler for [ActivityNotFoundException].
     * 
     * Returns HTTP 404 status with a JSON error response containing:
     * - error: "Activity not found"
     * - message: The exception message
     * - timestamp: Current timestamp in milliseconds
     * 
     * @return Exception handler for activity not found exceptions
     */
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

    fun handlePlanNotFoundException(): ExceptionHandler<PlanNotFoundException> {
        return ExceptionHandler { exception: PlanNotFoundException, ctx: Context ->
            logger.warn("Plan not found: ${exception.message}")
            ctx.status(404).json(mapOf(
                "error" to "Plan not found",
                "message" to exception.message,
                "timestamp" to System.currentTimeMillis()
            ))
        }
    }

    fun handleCampaignNotFoundException(): ExceptionHandler<CampaignNotFoundException> {
        return ExceptionHandler { exception: CampaignNotFoundException, ctx: Context ->
            logger.warn("Campaign not found: ${exception.message}")
            ctx.status(404).json(mapOf(
                "error" to "Campaign not found",
                "message" to exception.message,
                "timestamp" to System.currentTimeMillis()
            ))
        }
    }
    
    /**
     * Creates an exception handler for [ValidationException].
     * 
     * Returns HTTP 400 status with a JSON error response containing:
     * - error: "Validation failed"
     * - message: The exception message
     * - timestamp: Current timestamp in milliseconds
     * 
     * @return Exception handler for validation exceptions
     */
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
    
    /**
     * Creates an exception handler for generic [Exception] instances.
     * 
     * This handler catches all unhandled exceptions and returns HTTP 500 status
     * with a JSON error response containing:
     * - error: "Internal server error"
     * - message: "An unexpected error occurred"
     * - timestamp: Current timestamp in milliseconds
     * 
     * The full exception details are logged for debugging purposes.
     * 
     * @return Exception handler for generic exceptions
     */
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


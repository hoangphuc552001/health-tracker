package ie.setu.config

import ie.setu.controller.HealthTrackerController
import ie.setu.exception.GlobalExceptionHandler
import ie.setu.exception.UserNotFoundException
import ie.setu.exception.ValidationException
import io.javalin.Javalin
import org.slf4j.LoggerFactory

class JavalinConfig {
    
    private val logger = LoggerFactory.getLogger(JavalinConfig::class.java)
    private val exceptionHandler = GlobalExceptionHandler()
    
    fun startJavalinService(): Javalin {
        logger.info("Starting Javalin application on port ${EnvironmentConfig.APP_PORT}")
        
        val app = Javalin.create { config ->
            config.http.defaultContentType = "application/json"
            config.bundledPlugins.enableCors { cors ->
                cors.addRule { it ->
                    it.anyHost()
                }
            }
        }.apply {
            // Register global exception handlers
            exception(UserNotFoundException::class.java, exceptionHandler.handleUserNotFoundException())
            exception(ValidationException::class.java, exceptionHandler.handleValidationException())
            exception(Exception::class.java, exceptionHandler.handleGenericException())
            
            // Register error handlers
            error(404) { ctx -> 
                ctx.status(404).json(mapOf(
                    "error" to "Not Found",
                    "message" to "The requested resource was not found",
                    "timestamp" to System.currentTimeMillis()
                ))
            }
            
            error(500) { ctx -> 
                ctx.status(500).json(mapOf(
                    "error" to "Internal Server Error",
                    "message" to "An unexpected error occurred",
                    "timestamp" to System.currentTimeMillis()
                ))
            }
        }.start(EnvironmentConfig.APP_PORT)

        registerRoutes(app)
        return app
    }

    private fun registerRoutes(app: Javalin) {
        app.get("/api/users", HealthTrackerController::getAllUsers)
        app.get("/api/users/{user-id}", HealthTrackerController::getUserById)
        app.post("/api/users", HealthTrackerController::createUser)
        app.get("/api/users/email/{email}", HealthTrackerController::getUserByEmail)
        app.delete("/api/users/{user-id}", HealthTrackerController::deleteUser)
        app.patch("/api/users/{user-id}", HealthTrackerController::updateUser)
        
        app.get("/health") { ctx ->
            ctx.json(mapOf(
                "status" to "UP",
                "timestamp" to System.currentTimeMillis()
            ))
        }
    }
}
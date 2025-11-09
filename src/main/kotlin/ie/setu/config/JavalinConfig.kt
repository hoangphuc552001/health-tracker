package ie.setu.config

import ie.setu.controller.UserController
import ie.setu.controller.ActivityController
import ie.setu.exception.GlobalExceptionHandler
import ie.setu.exception.UserNotFoundException
import ie.setu.exception.ValidationException
import ie.setu.utils.jsonObjectMapper
import io.javalin.Javalin
import io.javalin.http.ContentType
import io.javalin.http.HttpStatus
import io.javalin.json.JavalinJackson
import org.slf4j.LoggerFactory
import java.io.InputStream

class JavalinConfig {

    private val logger = LoggerFactory.getLogger(JavalinConfig::class.java)
    private val exceptionHandler = GlobalExceptionHandler()

    private val app = Javalin.create { config ->
        config.jsonMapper(JavalinJackson(jsonObjectMapper()))
        config.http.defaultContentType = "application/json"
        config.bundledPlugins.enableCors { cors ->
            cors.addRule { it ->
                it.anyHost()
            }
        }
    }.apply {
        exception(UserNotFoundException::class.java, exceptionHandler.handleUserNotFoundException())
        exception(ValidationException::class.java, exceptionHandler.handleValidationException())
        exception(Exception::class.java, exceptionHandler.handleGenericException())

        error(HttpStatus.NOT_FOUND) { ctx ->
            ctx.status(HttpStatus.NOT_FOUND).json(errorBody("Not Found", "The requested resource was not found"))
        }
        error(HttpStatus.INTERNAL_SERVER_ERROR) { ctx ->
            ctx.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .json(errorBody("Internal Server Error", "An unexpected error occurred"))
        }

    }

    private fun registerRoutes(app: Javalin) {
        app.get("/api/users", UserController::getAllUsers)
        app.get("/api/users/{userId}", UserController::getUserByUserId)
        app.post("/api/users", UserController::addUser)
        app.get("/api/users/email/{email}", UserController::getUserByEmail)
        app.delete("/api/users/{userId}", UserController::deleteUser)
        app.patch("/api/users/{userId}", UserController::updateUser)

        app.get("/api/activities", ActivityController::getAllActivities)
        app.post("/api/activities", ActivityController::addActivity)
        app.get("/api/activities/{activity-id}", ActivityController::getActivityById)
        app.get("/api/users/{user-id}/activities", ActivityController::getActivitiesByUserId)
        app.delete("/api/users/{user-id}/activities", ActivityController::deleteAllActivitiesByUserId)
        app.delete("/api/activities/{activity-id}", ActivityController::deleteActivityById)
        app.patch("/api/activities/{activity-id}", ActivityController::updateActivity)


        app.get("/health") { ctx ->
            ctx.json(
                mapOf(
                    "status" to "UP",
                    "timestamp" to System.currentTimeMillis()
                )
            )
        }

        app.get("/swagger") { ctx ->
            ctx.redirect("/swagger/index.html")
        }

        app.get("/swagger/index.html") { ctx ->
            val htmlStream: InputStream? = javaClass.classLoader.getResourceAsStream("swagger/index.html")
            if (htmlStream != null) {
                ctx.contentType(ContentType.HTML)
                ctx.result(htmlStream.readBytes())
            } else {
                ctx.status(HttpStatus.NOT_FOUND)
            }
        }

        app.get("/swagger/healthtrackerapi.yaml") { ctx ->
            val yamlStream: InputStream? = javaClass.classLoader.getResourceAsStream("healthtrackerapi.yaml")
            if (yamlStream != null) {
                ctx.contentType("application/x-yaml")
                ctx.result(yamlStream.readBytes())
            } else {
                ctx.status(HttpStatus.NOT_FOUND)
            }
        }
    }

    private fun errorBody(error: String, message: String) = mapOf(
        "error" to error,
        "message" to message,
        "timestamp" to System.currentTimeMillis()
    )

    fun startJavalinService(): Javalin {
        logger.info("Starting Javalin application on port ${EnvironmentConfig.APP_PORT}")
        registerRoutes(app)
        app.start(EnvironmentConfig.APP_PORT)
        return app
    }
}
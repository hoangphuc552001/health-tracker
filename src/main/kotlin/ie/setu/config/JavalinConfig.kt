package ie.setu.config

import ie.setu.controller.UserController
import ie.setu.controller.ActivityController
import ie.setu.exception.ActivityNotFoundException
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
import io.javalin.apibuilder.ApiBuilder.*
import io.javalin.vue.VueComponent

class JavalinConfig {

    private val logger = LoggerFactory.getLogger(JavalinConfig::class.java)
    private val exceptionHandler = GlobalExceptionHandler()

    private val app = Javalin.create { config ->
        config.jsonMapper(JavalinJackson(jsonObjectMapper()))
        config.staticFiles.enableWebjars()
        config.vue.vueInstanceNameInJs = "app"
        config.http.defaultContentType = "application/json"
        config.bundledPlugins.enableCors { cors ->
            cors.addRule { it ->
                it.anyHost()
            }
        }
        config.router.apiBuilder {
            path("/") {
                get("/", VueComponent("<home-page></home-page>"))
                get("/users", VueComponent("<user-overview></user-overview>"))
                get("/users/{user-id}", VueComponent("<user-profile></user-profile>"))
                get("/users/{user-id}/activities", VueComponent("<user-activity-overview></user-activity-overview>"))
            }
            path("/api/v1") {
                path("/users") {
                    get(UserController::getAllUsers)
                    post(UserController::addUser)
                    get("/email/{email}", UserController::getUserByEmail)
                    path("/{user-id}") {
                        get(UserController::getUserByUserId)
                        patch(UserController::updateUser)
                        delete(UserController::deleteUser)
                        path("/activities") {
                            get(ActivityController::getActivitiesByUserId)
                            delete(ActivityController::deleteAllActivitiesByUserId)
                        }
                    }
                }
                path("/activities") {
                    get(ActivityController::getAllActivities)
                    post(ActivityController::addActivity)
                    path("/{activity-id}") {
                        get(ActivityController::getActivityById)
                        patch(ActivityController::updateActivity)
                        delete(ActivityController::deleteActivityById)
                    }
                }
            }
            path("/health") {
                get { ctx ->
                    ctx.json(
                        mapOf(
                            "status" to "UP",
                            "timestamp" to System.currentTimeMillis()
                        )
                    )
                }
            }
            path("/swagger") {
                get { ctx ->
                    ctx.redirect("/swagger/index.html")
                }
                get("/index.html") { ctx ->
                    val htmlStream: InputStream? = javaClass.classLoader.getResourceAsStream("swagger/index.html")
                    if (htmlStream != null) {
                        ctx.header("Access-Control-Allow-Origin", "*")
                        ctx.contentType(ContentType.HTML)
                        ctx.result(htmlStream.readBytes())
                    } else {
                        ctx.status(HttpStatus.NOT_FOUND)
                    }
                }
                get("/healthtrackerapi.yaml") { ctx ->
                    val yamlStream: InputStream? = javaClass.classLoader.getResourceAsStream("healthtrackerapi.yaml")
                    if (yamlStream != null) {
                        ctx.header("Access-Control-Allow-Origin", "*")
                        ctx.header("Access-Control-Allow-Methods", "GET, OPTIONS")
                        ctx.header("Access-Control-Allow-Headers", "Content-Type")
                        ctx.contentType("application/x-yaml")
                        ctx.result(yamlStream.readBytes())
                    } else {
                        ctx.status(HttpStatus.NOT_FOUND)
                    }
                }
            }
        }
    }.apply {
        exception(UserNotFoundException::class.java, exceptionHandler.handleUserNotFoundException())
        exception(ActivityNotFoundException::class.java, exceptionHandler.handleActivityNotFoundException())
        exception(ValidationException::class.java, exceptionHandler.handleValidationException())
        exception(Exception::class.java, exceptionHandler.handleGenericException())
    }


    private fun errorBody(error: String, message: String) = mapOf(
        "error" to error,
        "message" to message,
        "timestamp" to System.currentTimeMillis()
    )

    fun startJavalinService(): Javalin {
        logger.info("Starting Javalin application on port ${EnvironmentConfig.APP_PORT}")
        app.start(EnvironmentConfig.APP_PORT)
        return app
    }
}
package ie.setu.config

import ie.setu.controller.UserController
import ie.setu.domain.User
import io.javalin.http.Context
import ie.setu.controller.ActivityController
import ie.setu.controller.AuthController
import ie.setu.controller.CampaignController
import ie.setu.controller.PlanController
import ie.setu.exception.CampaignNotFoundException
import ie.setu.exception.PlanNotFoundException
import ie.setu.dto.response.ApiResponseDto
import ie.setu.exception.ActivityNotFoundException
import ie.setu.exception.GlobalExceptionHandler
import ie.setu.exception.UserNotFoundException
import ie.setu.exception.ValidationException
import ie.setu.model.repository.UserDAO
import ie.setu.utils.JwtUtils
import ie.setu.utils.jsonObjectMapper
import ie.setu.utils.LogClient
import io.javalin.Javalin
import io.javalin.http.ContentType
import io.javalin.http.HttpStatus
import io.javalin.http.UnauthorizedResponse
import io.javalin.json.JavalinJackson
import org.slf4j.LoggerFactory
import java.io.InputStream
import io.javalin.apibuilder.ApiBuilder.*
import io.javalin.http.HandlerType
import io.javalin.vue.VueComponent

/**
 * Javalin config
 *
 * @constructor Create empty Javalin config
 */
class JavalinConfig {

    private val logger = LoggerFactory.getLogger(JavalinConfig::class.java)
    private val exceptionHandler = GlobalExceptionHandler()


    /**
     * Is admin
     *
     * @param action
     * @receiver
     * @return
     */
    private fun isAdmin(action: (Context) -> Unit): (Context) -> Unit {
        return { ctx ->
            val user = ctx.attribute<User>("user")
            if (user == null || user.role != "ADMIN") {
                ctx.status(HttpStatus.FORBIDDEN)
                ctx.json(ApiResponseDto.error<String>("Forbidden"))
            } else {
                action(ctx)
            }
        }
    }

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
                get("/activities", VueComponent("<activity-overview></activity-overview>"))
                get("/activities/{activity-id}", VueComponent("<activity-detail></activity-detail>"))
            }
            path("/api/v1") {
                path("/auth") {
                    post("/signup", AuthController::signup)
                    post("/login", AuthController::login)
                    post("/logout", AuthController::logout)
                }
                path("/me") {
                    get("/", UserController::getCurrentUser)
                }
                path("/users") {
                    get(isAdmin(UserController::getAllUsers))
                    post(isAdmin(UserController::addUser))
                    put(isAdmin(UserController::updateUser))
                    get("/email/{email}", isAdmin(UserController::getUserByEmail))
                    path("/{user-id}") {
                        get(UserController::getUserByUserId)
                        patch(UserController::updateUser)
                        delete(UserController::deleteUser)
                        path("/activities") {
                            get(ActivityController::getActivitiesByUserId)
                            delete(ActivityController::deleteActivityByUserId)
                            post(ActivityController::addActivityByUserId)
                            put(ActivityController::updateActivityByUserId)
                            get("/stats", ActivityController::getActivityStatsByUserId)
                            get("/timeline", ActivityController::getActivityTimelineByUserId)
                        }
                        path("/plans") {
                            get(PlanController::getPlansByUserId)
                            post(PlanController::assignPlanForUser)
                            put(PlanController::updatePlanForUser)
                            delete(PlanController::deletePlanForUser)
                        }
                        patch("/status", isAdmin(UserController::updateUserStatus))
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
                path("/campaigns") {
                    get(CampaignController::getAllCampaigns)
                    post(CampaignController::createCampaign)
                    get("/my", CampaignController::getMyCampaigns)
                    path("/{campaign-id}") {
                        get(CampaignController::getCampaignById)
                        post("/join", CampaignController::joinCampaign)
                        get("/users", CampaignController::getUsersInCampaign)
                        get("/leaderboard", CampaignController::getCampaignLeaderboard)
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
        val userDao = UserDAO()
        val isTestMode = System.getProperty("test.mode") == "true"
        before { ctx ->
            ctx.attribute("startTime", System.currentTimeMillis())
        }
        before { ctx ->
            val path = ctx.path()
            if (!path.startsWith("/api/v1")) {
                return@before
            }
            if (path.startsWith("/api/v1/auth")) {
                return@before
            }
            if (isTestMode) {
                return@before
            }
            if (ctx.method() == HandlerType.OPTIONS) {
                return@before
            }
            val header = ctx.header("Authorization") ?: ""
            if (!header.startsWith("Bearer ")) {
                throw UnauthorizedResponse("Missing or invalid Authorization header")
            }
            val token = header.removePrefix("Bearer ").trim()
            val decoded = try {
                JwtUtils.verifyToken(token)
            } catch (e: Exception) {
                throw UnauthorizedResponse("Invalid token")
            }
            val userId = decoded.subject.toIntOrNull()
            if (userId == null) {
                throw UnauthorizedResponse("Invalid token subject")
            }
            val user = userDao.findById(userId)
            if (user == null) {
                throw UnauthorizedResponse("User not found")
            }
            ctx.attribute("user", user)
        }

        exception(UnauthorizedResponse::class.java) { e, ctx ->
            ctx.status(HttpStatus.UNAUTHORIZED)
            ctx.json(ApiResponseDto.error<String>(e.message ?: "Unauthorized"))
        }
        exception(UserNotFoundException::class.java, exceptionHandler.handleUserNotFoundException())
        exception(ActivityNotFoundException::class.java, exceptionHandler.handleActivityNotFoundException())
        exception(PlanNotFoundException::class.java, exceptionHandler.handlePlanNotFoundException())
        exception(CampaignNotFoundException::class.java, exceptionHandler.handleCampaignNotFoundException())
        exception(ValidationException::class.java, exceptionHandler.handleValidationException())
        exception(Exception::class.java, exceptionHandler.handleGenericException())
        after { ctx ->
            try {
                val start = ctx.attribute<Long>("startTime") ?: System.currentTimeMillis()
                val duration = (System.currentTimeMillis() - start).toInt()
                val status = ctx.res().status
                LogClient.logRequest(ctx, status, duration)
            } catch (e: Exception) {
                println("Failed to log request: ${e.message}")
            }
        }
    }


    /**
     * Error body
     *
     * @param error
     * @param message
     */
    private fun errorBody(error: String, message: String) = mapOf(
        "error" to error,
        "message" to message,
        "timestamp" to System.currentTimeMillis()
    )

    /**
     * Start javalin service
     *
     * @return
     */
    fun startJavalinService(): Javalin {
        logger.info("Starting Javalin application on port ${EnvironmentConfig.APP_PORT}")
        app.start(EnvironmentConfig.APP_PORT)
        return app
    }
}
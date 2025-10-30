package ie.setu

import ie.setu.config.DBConfig
import ie.setu.config.JavalinConfig
import ie.setu.config.EnvironmentConfig
import org.slf4j.LoggerFactory

fun main() {
    val logger = LoggerFactory.getLogger("${EnvironmentConfig.APP_NAME} Main")
    
    logger.info("Starting ${EnvironmentConfig.APP_NAME}")

    try {
        val app = JavalinConfig().startJavalinService()
        logger.info("Application started successfully on port ${EnvironmentConfig.APP_PORT}")

        val db = DBConfig().getDatabaseConnection()
        logger.info("Database connection established successfully")
        Runtime.getRuntime().addShutdownHook(Thread {
            logger.info("Shutting down application...")
            app.stop()
        })
        
    } catch (e: Exception) {
        logger.error("Failed to start application", e)
        System.exit(1)
    }
}

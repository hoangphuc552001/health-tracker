package ie.setu

import ie.setu.config.DBConfig
import ie.setu.config.JavalinConfig
import ie.setu.config.EnvironmentConfig
import org.slf4j.LoggerFactory

/**
 * Main entry point for the Health Tracker REST API application.
 * 
 * This function initializes the database connection, starts the Javalin web server,
 * and sets up a shutdown hook to gracefully close resources when the application terminates.
 * 
 * The application will:
 * - Connect to the PostgreSQL database using configuration from environment variables
 * - Start the Javalin HTTP server on the configured port
 * - Register shutdown hooks for graceful shutdown
 * 
 * @throws Exception if the application fails to start, logs the error and exits with code 1
 */
fun main() {
    val logger = LoggerFactory.getLogger("${EnvironmentConfig.APP_NAME} Main")
    
    logger.info("Starting ${EnvironmentConfig.APP_NAME}")

    val dbConfig = DBConfig()
    
    try {
        val app = JavalinConfig().startJavalinService()
        logger.info("Application started successfully on port ${EnvironmentConfig.APP_PORT}")

        val db = dbConfig.getDatabaseConnection()
        logger.info("Database connection established successfully")
        
        Runtime.getRuntime().addShutdownHook(Thread {
            logger.info("Shutting down application...")
            app.stop()
            dbConfig.closeConnectionPool()
        })
        
    } catch (e: Exception) {
        logger.error("Failed to start application", e)
        dbConfig.closeConnectionPool()
        System.exit(1)
    }
}

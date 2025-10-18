package ie.setu.config

import org.jetbrains.exposed.sql.Database
import org.postgresql.util.PSQLException
import org.slf4j.LoggerFactory


class DBConfig {
    private val logger = LoggerFactory.getLogger(DBConfig::class.java)
    private lateinit var dbConfig: Database

    fun getDatabaseConnection(): Database {
        if (!this::dbConfig.isInitialized) {
            val PGHost = EnvironmentConfig.DB_HOST
            val PGPort = EnvironmentConfig.DB_PORT
            val PGDBName = EnvironmentConfig.DB_NAME
            val PGUser = EnvironmentConfig.DB_USER
            val PGPassword = EnvironmentConfig.DB_PASSWORD
            val dbUrl = "jdbc:postgresql://$PGHost:$PGPort/$PGDBName"
            try {
                dbConfig = Database.connect(
                    url = dbUrl,
                    driver = "org.postgresql.Driver",
                    user = PGUser,
                    password = PGPassword
                )
                logger.info("Connected to PostgreSQL database at $dbUrl")
            } catch (e: PSQLException) {
                logger.error("Error connecting to PostgreSQL database at $dbUrl", e)
                throw e
            }
        }
        return dbConfig
    }
}
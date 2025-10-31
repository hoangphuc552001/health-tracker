package ie.setu.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.postgresql.util.PSQLException
import org.slf4j.LoggerFactory


class DBConfig {
    private val logger = LoggerFactory.getLogger(DBConfig::class.java)
    private lateinit var dbConfig: Database
    private lateinit var dataSource: HikariDataSource

    fun getDatabaseConnection(): Database {
        if (!this::dbConfig.isInitialized) {
            val PGHost = EnvironmentConfig.DB_HOST
            val PGPort = EnvironmentConfig.DB_PORT
            val PGDBName = EnvironmentConfig.DB_NAME
            val PGUser = EnvironmentConfig.DB_USER
            val PGPassword = EnvironmentConfig.DB_PASSWORD
            val dbUrl = "jdbc:postgresql://$PGHost:$PGPort/$PGDBName"
            
            try {
                val hikariConfig = HikariConfig().apply {
                    jdbcUrl = dbUrl
                    driverClassName = "org.postgresql.Driver"
                    username = PGUser
                    password = PGPassword
                    
                    minimumIdle = EnvironmentConfig.DB_POOL_MIN_SIZE
                    maximumPoolSize = EnvironmentConfig.DB_POOL_MAX_SIZE
                    connectionTimeout = EnvironmentConfig.DB_POOL_CONNECTION_TIMEOUT
                    idleTimeout = EnvironmentConfig.DB_POOL_IDLE_TIMEOUT
                    maxLifetime = EnvironmentConfig.DB_POOL_MAX_LIFETIME
                    
                    addDataSourceProperty("cachePrepStmts", "true")
                    addDataSourceProperty("prepStmtCacheSize", "250")
                    addDataSourceProperty("prepStmtCacheSqlLimit", "2048")
                    addDataSourceProperty("useServerPrepStmts", "true")
                    
                    connectionTestQuery = "SELECT 1"
                    validationTimeout = 5000L
                }
                dataSource = HikariDataSource(hikariConfig)
                dbConfig = Database.connect(dataSource)

                logger.info("Connected to PostgreSQL database at $dbUrl")
            } catch (e: PSQLException) {
                logger.error("Error connecting to PostgreSQL database at $dbUrl", e)
                throw e
            } catch (e: Exception) {
                logger.error("Error initializing database connection", e)
                throw e
            }
        }
        return dbConfig
    }
    
    fun closeConnectionPool() {
        if (this::dataSource.isInitialized) {
            logger.info("Closing connection pool...")
            dataSource.close()
            logger.info("Connection pool closed successfully")
        }
    }
}
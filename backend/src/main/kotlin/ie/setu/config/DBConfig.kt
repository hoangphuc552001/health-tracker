package ie.setu.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.postgresql.util.PSQLException
import org.slf4j.LoggerFactory

/**
 * Database configuration class for managing PostgreSQL database connections.
 * 
 * This class uses HikariCP connection pool for efficient database connection management.
 * It provides methods to establish and close database connections with proper
 * connection pooling configuration.
 * 
 * The connection pool settings are configured from environment variables:
 * - Minimum pool size
 * - Maximum pool size
 * - Connection timeout
 * - Idle timeout
 * - Maximum lifetime
 * 
 * @property logger Logger instance for database operations
 * @property dbConfig The Exposed Database instance
 * @property dataSource The HikariCP data source for connection pooling
 */
class DBConfig {
    private val logger = LoggerFactory.getLogger(DBConfig::class.java)
    private lateinit var dbConfig: Database
    private lateinit var dataSource: HikariDataSource

    /**
     * Gets or creates a database connection using HikariCP connection pool.
     * 
     * If the connection is not already initialized, this method will:
     * - Read database configuration from environment variables
     * - Configure HikariCP connection pool with optimized settings
     * - Establish connection to PostgreSQL database
     * - Return the Exposed Database instance
     * 
     * The connection pool is configured with:
     * - Prepared statement caching for better performance
     * - Connection validation queries
     * - Configurable pool sizes and timeouts
     * 
     * @return The Exposed Database instance for database operations
     * @throws PSQLException if connection to PostgreSQL fails
     * @throws Exception if database initialization fails
     */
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
    
    /**
     * Closes the HikariCP connection pool gracefully.
     * 
     * This method should be called during application shutdown to ensure
     * all database connections are properly closed and resources are released.
     * 
     * If the data source is not initialized, this method does nothing.
     */
    fun closeConnectionPool() {
        if (this::dataSource.isInitialized) {
            logger.info("Closing connection pool...")
            dataSource.close()
            logger.info("Connection pool closed successfully")
        }
    }
}
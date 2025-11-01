package ie.setu.config

import io.github.cdimascio.dotenv.dotenv

object EnvironmentConfig {

    private val dotenv = dotenv {
        ignoreIfMissing = true
        systemProperties = true
    }
    
    val APP_PORT: Int = getIntValue("APP_PORT", 8000)
    val APP_HOST: String = getStringValue("APP_HOST", "localhost")
    
    val APP_ENV: String = getStringValue("APP_ENV", "local")
    val APP_NAME: String = getStringValue("APP_NAME", "Health Tracker REST API")

    val DB_HOST: String = getStringValue("DB_HOST", "localhost")
    val DB_PORT: Int = getIntValue("DB_PORT", 5432)
    val DB_NAME: String = getStringValue("DB_NAME", "health_tracker")
    val DB_USER: String = getStringValue("DB_USER", "postgres")
    val DB_PASSWORD: String = getStringValue("DB_PASSWORD", "postgres")
    
    val DB_POOL_MIN_SIZE: Int = getIntValue("DB_POOL_MIN_SIZE", 5)
    val DB_POOL_MAX_SIZE: Int = getIntValue("DB_POOL_MAX_SIZE", 20)
    val DB_POOL_CONNECTION_TIMEOUT: Long = getLongValue("DB_POOL_CONNECTION_TIMEOUT", 30000L)
    val DB_POOL_IDLE_TIMEOUT: Long = getLongValue("DB_POOL_IDLE_TIMEOUT", 600000L)
    val DB_POOL_MAX_LIFETIME: Long = getLongValue("DB_POOL_MAX_LIFETIME", 1800000L)

    private fun getStringValue(key: String, defaultValue: String): String {
        return System.getenv(key) 
            ?: dotenv[key] 
            ?: defaultValue
    }

    private fun getIntValue(key: String, defaultValue: Int): Int {
        return System.getenv(key)?.toIntOrNull()
            ?: dotenv[key]?.toIntOrNull()
            ?: defaultValue
    }

    private fun getLongValue(key: String, defaultValue: Long): Long {
        return System.getenv(key)?.toLongOrNull()
            ?: dotenv[key]?.toLongOrNull()
            ?: defaultValue
    }
}

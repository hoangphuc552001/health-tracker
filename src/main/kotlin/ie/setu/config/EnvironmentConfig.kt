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
}

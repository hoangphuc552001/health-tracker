package ie.setu.config

import io.github.cdimascio.dotenv.dotenv
import org.slf4j.LoggerFactory

object EnvironmentConfig {

    private val dotenv = dotenv {
        ignoreIfMissing = true
        systemProperties = true
    }
    
    val APP_PORT: Int = getIntValue("APP_PORT", 8000)
    val APP_HOST: String = getStringValue("APP_HOST", "localhost")
    
    val APP_ENV: String = getStringValue("APP_ENV", "local")
    val APP_NAME: String = getStringValue("APP_NAME", "Health Tracker REST API")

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

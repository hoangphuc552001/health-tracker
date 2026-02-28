package ie.setu.utils

import com.fasterxml.jackson.databind.ObjectMapper
import ie.setu.domain.User
import io.javalin.http.Context
import org.slf4j.LoggerFactory
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.security.cert.X509Certificate
import java.util.concurrent.Executors
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * Log client
 *
 * @constructor Create empty Log client
 */
object LogClient {
    private val logger = LoggerFactory.getLogger(LogClient::class.java)
    private const val endpoint: String = "https://health-tracker-log-msc-agile-sem1-25-hle.apps.ocp-setu.waltoninstitute.ie/api/v1/logs"
    private val mapper: ObjectMapper = jsonObjectMapper()
    private val executor = Executors.newFixedThreadPool(2)
    private const val serviceName ="health-tracker-rest"

    private val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
        override fun checkClientTrusted(chain: Array<X509Certificate>?, authType: String?) {}
        override fun checkServerTrusted(chain: Array<X509Certificate>?, authType: String?) {}
        override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
    })

    private val sslContext: SSLContext = SSLContext.getInstance("TLS").apply {
        init(null, trustAllCerts, java.security.SecureRandom())
    }
    data class Payload(
        val service: String,
        val requestId: String?,
        val userId: String?,
        val method: String,
        val path: String,
        val statusCode: Int,
        val durationMs: Int,
        val message: String? = null,
        val meta: Map<String, Any>? = null
    )

    /**
     * Log request
     *
     * @param ctx
     * @param statusCode
     * @param durationMs
     * @param message
     * @param meta
     */
    fun logRequest(ctx: Context, statusCode: Int, durationMs: Int, message: String? = null, meta: Map<String, Any>? = null) {
        val requestId = ctx.header("X-Request-Id") ?: ctx.header("Request-Id")
        val userId = (ctx.attribute<Any>("user") as? User)?.id?.toString()
        val payload = Payload(
            service = serviceName,
            requestId = requestId,
            userId = userId,
            method = ctx.method().toString(),
            path = ctx.path(),
            statusCode = statusCode,
            durationMs = durationMs,
            message = message,
            meta = meta
        )
        executor.submit {
            try {
                val url = URL(endpoint)
                val conn = url.openConnection().apply {
                    if (this is HttpsURLConnection) {
                        sslSocketFactory = sslContext.socketFactory
                        setHostnameVerifier { _, _ -> true }
                    }
                    (this as HttpURLConnection).requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = 2000
                    readTimeout = 2000
                } as HttpURLConnection
                val json = mapper.writeValueAsString(payload)
                conn.outputStream.use { os ->
                    OutputStreamWriter(os, Charsets.UTF_8).use { it.write(json) }
                }
                val code = conn.responseCode
                if (code >= 400) {
                    logger.warn("Log service returned HTTP $code for payload: $json")
                }
                conn.disconnect()
            } catch (e: Exception) {
                logger.debug("Failed to send log to $endpoint: ${e.message}")
            }
        }
    }
}



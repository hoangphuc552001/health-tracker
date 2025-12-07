package ie.setu.utils

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.interfaces.DecodedJWT
import ie.setu.config.EnvironmentConfig
import java.util.Date
import java.util.concurrent.ConcurrentHashMap

/**
 * Utility object for handling JWT operations such as token generation, verification, and blacklisting.
 */
object JwtUtils {
    private val algorithm: Algorithm = Algorithm.HMAC256(EnvironmentConfig.JWT_SECRET)
    private val blacklist: MutableMap<String, Long> = ConcurrentHashMap()

    /**
     * Generates a JWT token for the given user ID and email.
     *
     * @param userId The ID of the user
     * @param email The email of the user
     * @return A signed JWT token as a String
     */
    fun generateToken(userId: Int, email: String): String {
        val expiresAt = Date(System.currentTimeMillis() + EnvironmentConfig.JWT_EXPIRES_IN)
        return JWT.create()
            .withSubject(userId.toString())
            .withClaim("email", email)
            .withIssuedAt(Date())
            .withExpiresAt(expiresAt)
            .sign(algorithm)
    }

    /**
     * Verifies the given JWT token and returns the decoded token.
     *
     * @param token The JWT token to verify
     * @return The decoded JWT token
     * @throws com.auth0.jwt.exceptions.JWTVerificationException if the token is invalid
     */
    fun verifyToken(token: String): DecodedJWT {
        return JWT.require(algorithm).build().verify(token)
    }
}



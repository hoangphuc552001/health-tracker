package ie.setu.dto.response

/**
 * Data Transfer Object for authentication responses.
 *
 * This DTO is used to send authentication data in HTTP responses.
 * It includes the authentication token and user details.
 *
 * @property token The authentication token issued upon successful login
 * @property userId Unique identifier for the authenticated user
 * @property name User's full name
 * @property email User's email address
 */
data class AuthResponseDto(
    val token: String,
    val userId: Int,
    val name: String,
    val email: String
)



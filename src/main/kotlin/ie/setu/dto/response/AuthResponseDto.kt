package ie.setu.dto.response

/**
 * Data Transfer Object for authentication responses.
 *
 * This DTO is used to send authentication data in HTTP responses.
 * It includes the authentication token and user details.
 *
 * @property token The authentication token issued upon successful login
 * @property user Details of the authenticated user
 */
data class AuthResponseDto(
    val token: String,
    val user: AuthUserResponseDto
)


/**
 * Data Transfer Object for authenticated user details.
 *
 * This DTO is used to encapsulate user information in authentication responses.
 *
 * @property userId Unique identifier for the authenticated user
 * @property name User's full name
 * @property email User's email address
 */
data class AuthUserResponseDto(
    val userId: Int,
    val name: String,
    val email: String,
    val role: String
)



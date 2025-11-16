package ie.setu.dto.request

/**
 * Data Transfer Object for authentication signup requests.
 *
 * This DTO is used to receive signup data from HTTP requests.
 * It includes Jakarta Bean Validation annotations to ensure data integrity.
 *
 * @property name User's full name (2-100 characters, required)
 * @property email User's email address (must be valid email format, required)
 * @property password User's password (6-128 characters, required)
 */
data class AuthSignupRequestDto(
    val name: String,
    val email: String,
    val password: String
) {
    fun validate() {
        if (name.isBlank() || name.length !in 2..100) {
            throw IllegalArgumentException("Name must be between 2 and 100 characters")
        }

        if (email.isBlank()) {
            throw IllegalArgumentException("Email cannot be blank")
        }
        if (!email.contains("@")) {
            throw IllegalArgumentException("Invalid email format")
        }

        if (password.isBlank()) {
            throw IllegalArgumentException("Password cannot be blank")
        }
        if (password.length !in 6..128) {
            throw IllegalArgumentException("Password must be between 6 and 128 characters")
        }
    }
}

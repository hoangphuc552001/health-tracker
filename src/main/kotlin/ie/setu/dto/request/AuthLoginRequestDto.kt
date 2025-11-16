package ie.setu.dto.request


/**
 * Data Transfer Object for authentication login requests.
 *
 * This DTO is used to receive login data from HTTP requests.
 * It includes Jakarta Bean Validation annotations to ensure data integrity.
 *
 * @property email User's email address (must be valid email format, required)
 * @property password User's password (required)
 */
data class AuthLoginRequestDto(
    val email: String,
    val password: String
){
    fun validate() {
        if (email.isBlank())
            throw IllegalArgumentException("Email cannot be blank")

        if (!email.contains("@"))
            throw IllegalArgumentException("Invalid email format")

        if (password.isBlank())
            throw IllegalArgumentException("Password cannot be blank")

        if (password.length < 6)
            throw IllegalArgumentException("Password must be at least 6 characters long")
    }
}



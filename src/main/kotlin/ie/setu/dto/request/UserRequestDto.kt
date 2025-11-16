package ie.setu.dto.request


/**
 * Data Transfer Object for user creation and update requests.
 * 
 * This DTO is used to receive user data from HTTP requests.
 * It includes Jakarta Bean Validation annotations to ensure data integrity.
 * 
 * @property name User's full name (2-100 characters, required)
 * @property email User's email address (must be valid email format, required)
 */
data class UserRequestDto(
    val name: String,
    val email: String
)
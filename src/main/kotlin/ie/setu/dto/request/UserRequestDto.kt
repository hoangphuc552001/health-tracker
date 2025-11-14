package ie.setu.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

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
    @field:NotBlank(message = "Name is required")
    @field:Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    val name: String,

    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email must be valid")
    val email: String
)
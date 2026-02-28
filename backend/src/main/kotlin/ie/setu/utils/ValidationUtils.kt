package ie.setu.utils

import ie.setu.dto.request.UserRequestDto
import ie.setu.exception.ValidationException

/**
 * Utility object for validating user input and request data.
 * 
 * This object provides validation methods for:
 * - User request validation (name, email)
 * - Email format validation
 * - User ID validation
 * 
 * All validation methods throw [ValidationException] if validation fails.
 */
object ValidationUtils {
    
    /**
     * Validates a user request DTO.
     * 
     * Checks that:
     * - Name is not blank
     * - Email is not blank
     * - Email format is valid
     * 
     * @param userRequest The user request DTO to validate
     * @throws ValidationException if any validation check fails
     */
    fun validateUserRequest(userRequest: UserRequestDto) {
        if (userRequest.name.isBlank()) {
            throw ValidationException("Name cannot be blank")
        }
        
        if (userRequest.email.isBlank()) {
            throw ValidationException("Email cannot be blank")
        }
        
        if (!isValidEmail(userRequest.email)) {
            throw ValidationException("Email format is invalid")
        }
    }
    
    /**
     * Validates and converts a user ID string to an integer.
     * 
     * @param userId The user ID as a string
     * @return The user ID as an integer
     * @throws ValidationException if the string cannot be converted to an integer
     */
    fun validateUserId(userId: String): Int {
        return try {
            userId.toInt()
        } catch (e: NumberFormatException) {
            throw ValidationException("User ID must be a valid number")
        }
    }
    
    /**
     * Validates an email address format using regex pattern.
     * 
     * The email must match the pattern: `[alphanumeric+_.-]+@[alphanumeric.-]+\.[alpha]{2,}`
     * 
     * @param email The email address to validate
     * @return true if the email format is valid, false otherwise
     */
    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        return emailRegex.matches(email)
    }
}


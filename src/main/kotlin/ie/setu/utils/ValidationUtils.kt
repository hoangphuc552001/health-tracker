package ie.setu.utils

import ie.setu.dto.request.UserRequestDto
import ie.setu.exception.ValidationException

object ValidationUtils {
    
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
    
    fun validateUserId(userId: String): Int {
        return try {
            userId.toInt()
        } catch (e: NumberFormatException) {
            throw ValidationException("User ID must be a valid number")
        }
    }
    
    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        return emailRegex.matches(email)
    }
}


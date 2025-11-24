package ie.setu.dto.response

import ie.setu.domain.User
import org.joda.time.DateTime

/**
 * Data Transfer Object for user responses.
 * 
 * This DTO is used to send user data in HTTP responses.
 * It provides a clean API response format separate from the domain model.
 * 
 * @property id Unique identifier for the user
 * @property name User's full name
 * @property email User's email address
 */
data class UserResponseDto(
    val id: Int,
    val name: String,
    val email: String,
    val lastLoginAt: DateTime?,
    val status: String,
    val role: String
) {
    companion object {
        /**
         * Creates a [UserResponseDto] from a [User] domain object.
         * 
         * @param user The user domain object to convert
         * @return A new [UserResponseDto] instance
         */
        fun fromUser(user: User): UserResponseDto {
            return UserResponseDto(
                id = user.id,
                name = user.name,
                email = user.email,
                lastLoginAt = user.lastLoginAt,
                status = user.status,
                role = user.role
            )
        }
    }
}


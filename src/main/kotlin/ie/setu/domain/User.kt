package ie.setu.domain;

import ie.setu.dto.request.UserRequestDto
import org.joda.time.DateTime

/**
 * Domain model representing a user in the health tracker system.
 * 
 * @property id Unique identifier for the user (default: 0 for new users)
 * @property name The user's full name
 * @property email The user's email address (must be unique)
 */
data class User(
    val id: Int = 0,
    val name: String,
    val email: String,
    val lastLoginAt: DateTime? = null,
    val status: String,
    val role: String
) {
    companion object {
        /**
         * Creates a [User] domain object from a [UserRequestDto].
         * 
         * @param dto The request DTO containing user data
         * @param id Optional user ID (default: 0 for new users)
         * @return A new [User] instance
         */
        fun fromRequestDto(dto: UserRequestDto, id: Int = 0): User {
            return User(
                id = id,
                name = dto.name,
                email = dto.email,
                status = "ACTIVE",
                role = "USER"
            )
        }
    }
}

package ie.setu.dto.response

import ie.setu.domain.User


data class UserResponseDto(
    val id: Int,
    val name: String,
    val email: String
) {
    companion object {
        fun fromUser(user: User): UserResponseDto {
            return UserResponseDto(
                id = user.id,
                name = user.name,
                email = user.email
            )
        }
    }
}


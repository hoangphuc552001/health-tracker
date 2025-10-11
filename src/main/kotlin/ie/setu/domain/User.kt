package ie.setu.domain

import ie.setu.dto.UserRequestDto
import java.time.LocalDateTime

data class User(
    val id: Int = 0,
    val name: String,
    val email: String,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        fun fromRequestDto(dto: UserRequestDto, id: Int = 0): User {
            return User(
                id = id,
                name = dto.name,
                email = dto.email
            )
        }
    }
}

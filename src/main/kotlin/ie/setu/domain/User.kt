package ie.setu.domain;

import ie.setu.dto.request.UserRequestDto

data class User(
    val id: Int = 0,
    val name: String,
    val email: String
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

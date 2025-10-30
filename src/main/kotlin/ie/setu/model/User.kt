package ie.setu.model

import ie.setu.dto.request.UserRequestDto
import java.time.LocalDateTime
import org.jetbrains.exposed.sql.Table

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

object Users : Table("users") {
    val id = integer("id").autoIncrement()
    val name = varchar("name", 255)
    val email = varchar("email", 255)

    override val primaryKey = PrimaryKey(id, name = "PK_User_ID")
}

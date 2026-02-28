package ie.setu.model

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.datetime

/**
 * Users
 *
 * @constructor Create empty Users
 */
object Users : Table("users") {
    val id = integer("id").autoIncrement()
    val name = varchar("name", 255)
    val email = varchar("email", 255)
    val passwordHash = varchar("password_hash", 255)
    val lastLoginAt = datetime("last_login_at").nullable()
    val status = varchar("status", 50)
    val role = varchar("role", 50)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")

    override val primaryKey = PrimaryKey(id, name = "PK_User_ID")
}

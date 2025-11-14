package ie.setu.model

import org.jetbrains.exposed.sql.Table

/**
 * Definition of the Users table in the database.
 *
 * This object represents the schema for the users table,
 * including columns for id, name, and email.
 */
object Users : Table("users") {
    val id = integer("id").autoIncrement()
    val name = varchar("name", 255)
    val email = varchar("email", 255)

    override val primaryKey = PrimaryKey(id, name = "PK_User_ID")
}

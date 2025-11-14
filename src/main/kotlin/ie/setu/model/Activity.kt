package ie.setu.model

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.datetime

/**
 * Definition of the Activities table in the database.
 *
 * This object represents the schema for the activities table,
 * including columns for id, description, duration, calories,
 * started timestamp, and a foreign key reference to the user.
 */
object Activities : Table("activities") {
    val id = integer("id").autoIncrement()
    val description = varchar("description", 100)
    val duration = double("duration")
    val calories = integer("calories")
    val started = datetime("started")
    val userId = integer("user_id").references(Users.id, onDelete = ReferenceOption.CASCADE)

    override val primaryKey = PrimaryKey(Activities.id, name = "PK_Activities_ID")
}

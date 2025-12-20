package ie.setu.model

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.datetime

/**
 * Plans
 *
 * @constructor Create empty Plans
 */
object Plans : Table("plans") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(Users.id, onDelete = ReferenceOption.NO_ACTION)
    val planName = text("plan_name")
    val description = text("description").nullable()
    val startDate = datetime("start_date").nullable()
    val endDate = datetime("end_date").nullable()
    val minDistanceKm = decimal("min_distance_km", precision = 10, scale = 2).nullable()
    val minDurationMin = decimal("min_duration_min", precision = 10, scale = 2).nullable()
    val minCalories = decimal("min_calories", precision = 10, scale = 2).nullable()
    val minActivityCount = integer("min_activity_count").nullable()
    val status = text("status").default("ACTIVE")
    val completedAt = datetime("completed_at").nullable()
    val createdBy = integer("created_by").references(Users.id).nullable()
    val createdAt = datetime("created_at").nullable()
    val updatedAt = datetime("updated_at").nullable()

    override val primaryKey = PrimaryKey(id, name = "PK_plans_id")
}

package ie.setu.model

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.date
import org.jetbrains.exposed.sql.jodatime.datetime

object Goals : Table("goals") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(Users.id, onDelete = ReferenceOption.CASCADE)
    val name = text("name")
    val description = text("description").nullable()
    val startDate = date("start_date")
    val endDate = date("end_date")
    val minDistanceKm = decimal("min_distance_km", 10, 2).nullable()
    val minDurationMin = decimal("min_duration_min", 10, 2).nullable()
    val minCalories = decimal("min_calories", 10, 2).nullable()
    val minActivityCount = integer("min_activity_count").nullable()
    val status = text("status").default("ACTIVE")
    val completedAt = datetime("completed_at").nullable()
    val createdByUserId = integer("created_by_user_id").references(Users.id).nullable()
    val createdAt = datetime("created_at").nullable()
    val updatedAt = datetime("updated_at").nullable()

    override val primaryKey = PrimaryKey(id, name = "PK_Goals_ID")
}

object GoalActivities : Table("goal_activities") {
    val id = integer("id").autoIncrement()
    val goalId = integer("goal_id").references(Goals.id, onDelete = ReferenceOption.CASCADE)
    val activityId = integer("activity_id").references(Activities.id, onDelete = ReferenceOption.CASCADE)
    val linkedAt = datetime("linked_at").nullable()

    override val primaryKey = PrimaryKey(id, name = "PK_GoalActivities_ID")
}



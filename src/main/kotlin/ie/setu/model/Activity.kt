package ie.setu.model

import kotlinx.serialization.json.Json
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.datetime
import org.jetbrains.exposed.sql.json.jsonb

/**
 * Definition of the Activities table in the database.
 *
 * This object represents the schema for the activities table,
 * including all activity tracking fields such as type, distance, pace,
 * heart rate metrics, weather conditions, location, and JSON data.
 */
object Activities : Table("activities") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(Users.id, onDelete = ReferenceOption.CASCADE)
    val description = varchar("description", 100)
    val duration = integer("duration")
    val calories = integer("calories").nullable()
    val started = datetime("started")
    val activityType = varchar("activity_type", 50).nullable()
    val distanceKm = decimal("distance_km", 6, 2).nullable()
    val paceMinPerKm = decimal("pace_min_per_km", 5, 2).nullable()
    val elevationGainM = integer("elevation_gain_m").nullable()
    val averageHeartRate = integer("average_heart_rate").nullable()
    val maxHeartRate = integer("max_heart_rate").nullable()
    val perceivedEffort = integer("perceived_effort").nullable()
    val weatherCondition = varchar("weather_condition", 50).nullable()
    val temperatureC = decimal("temperature_c", 4, 1).nullable()
    val location = varchar("location", 255).nullable()
    val routeData = jsonb<String>("route_data", Json.Default).nullable()
    val splits = jsonb<String>("splits", Json.Default).nullable()
    val tags = jsonb<String>("tags", Json.Default).nullable()
    val notes = text("notes").nullable()
    val createdAt = datetime("created_at").nullable()
    val updatedAt = datetime("updated_at").nullable()

    override val primaryKey = PrimaryKey(Activities.id, name = "PK_Activities_ID")
}

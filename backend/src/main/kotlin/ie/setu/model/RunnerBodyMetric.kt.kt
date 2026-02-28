package ie.setu.model

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.datetime

/**
 * Runner body metrics
 *
 * @constructor Create empty Runner body metrics
 */
object RunnerBodyMetric : Table("runner_body_metrics") {
    val userId = integer("user_id")

    val heightCm = double("height_cm").nullable()
    val weightKg = double("weight_kg").nullable()
    val bodyFatPct = double("body_fat_pct").nullable()
    val gender = varchar("gender", 10).nullable()
    val profileBio = text("profile_bio").nullable()
    val primaryClub = varchar("primary_club", 100).nullable()
    val heartRate = integer("heart_rate").nullable()
    val location = varchar("location", 100).nullable()
    val dateOfBirth = datetime("date_of_birth").nullable()
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

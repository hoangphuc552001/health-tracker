package ie.setu.model

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.datetime

object RunnerBodyMetric : Table("runner_body_metrics") {
    val userId = integer("user_id")

    val heightCm = double("height_cm").nullable()
    val weightKg = double("weight_kg").nullable()
    val bodyFatPct = double("body_fat_pct").nullable()
    val gender = varchar("gender", 10).nullable()
    val dateOfBirth = datetime("date_of_birth").nullable()
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at")
}

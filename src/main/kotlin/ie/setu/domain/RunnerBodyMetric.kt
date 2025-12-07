package ie.setu.domain

import org.joda.time.DateTime
import java.math.BigDecimal

/**
 * Domain model representing runner body metrics.
 *
 * @property userId Foreign key to the user
 * @property heightCm Height in centimeters
 * @property weightKg Weight in kilograms
 * @property bodyFatPct Body fat percentage
 * @property gender Gender of the runner
 * @property dateOfBirth Date of birth
 * @property createdAt Timestamp when the record was created
 * @property updatedAt Timestamp when the record was last updated
 */

data class RunnerBodyMetric(
    val userId: Int,
    val heightCm: Double? = null,
    val weightKg: Double? = null,
    val bodyFatPct: Double? = null,
    val gender: String? = null,
    val dateOfBirth: DateTime? = null,
    val profileBio: String? = null,
    val primaryClub: String? = null,
    val heartRate: Int? = null,
    val location: String? = null,
    val createdAt: DateTime,
    val updatedAt: DateTime
)
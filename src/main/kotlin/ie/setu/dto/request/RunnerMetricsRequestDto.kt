package ie.setu.dto.request

import org.joda.time.DateTime
import java.math.BigDecimal

/**
 * Data Transfer Object for runner metrics update requests.
 * All fields are optional - only provided fields will be updated.
 * 
 * @property heightCm Height in centimeters
 * @property weightKg Weight in kilograms
 * @property bodyFatPct Body fat percentage
 * @property gender Gender
 * @property dateOfBirth Date of birth
 */
data class RunnerMetricsRequestDto(
    val heightCm: BigDecimal? = null,
    val weightKg: BigDecimal? = null,
    val bodyFatPct: BigDecimal? = null,
    val gender: String? = null,
    val dateOfBirth: DateTime? = null
)

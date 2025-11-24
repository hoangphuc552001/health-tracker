package ie.setu.dto.response

import ie.setu.domain.RunnerBodyMetric
import org.joda.time.DateTime

/**
 * Data Transfer Object for runner metrics responses.
 *
 * @property heightCm Height in centimeters
 * @property weightKg Weight in kilograms
 * @property bodyFatPct Body fat percentage
 * @property gender Gender
 * @property dateOfBirth Date of birth
 */
data class RunnerMetricsResponseDto(
    val heightCm: Double?,
    val weightKg: Double?,
    val bodyFatPct: Double?,
    val gender: String?,
    val dateOfBirth: DateTime?
) {
    companion object {
        fun fromDomain(metric: RunnerBodyMetric?): RunnerMetricsResponseDto? {
            return metric?.let {
                RunnerMetricsResponseDto(
                    heightCm = it.heightCm,
                    weightKg = it.weightKg,
                    bodyFatPct = it.bodyFatPct,
                    gender = it.gender,
                    dateOfBirth = it.dateOfBirth
                )
            }
        }
    }
}

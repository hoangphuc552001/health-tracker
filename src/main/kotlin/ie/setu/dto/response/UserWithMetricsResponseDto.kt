package ie.setu.dto.response

import ie.setu.domain.RunnerBodyMetric
import ie.setu.domain.User
import org.joda.time.DateTime

/**
 * Data Transfer Object for user with runner metrics responses.
 * Used specifically for the /me endpoint.
 * 
 * @property id User ID
 * @property name User's name
 * @property email User's email
 * @property lastLoginAt Last login timestamp
 * @property status User status
 * @property role User role
 * @property runnerMetrics Runner body metrics (null if not available)
 */
data class UserWithMetricsResponseDto(
    val id: Int,
    val name: String,
    val email: String,
    val lastLoginAt: DateTime?,
    val status: String,
    val role: String,
    val runnerMetrics: RunnerMetricsResponseDto?
) {
    companion object {
        /**
         * Creates a UserWithMetricsResponseDto from User and RunnerBodyMetric domain objects.
         * 
         * @param user The user domain object
         * @param metrics The runner body metrics (can be null)
         * @return A new UserWithMetricsResponseDto instance
         */
        fun fromDomain(user: User, metrics: RunnerBodyMetric?): UserWithMetricsResponseDto {
            return UserWithMetricsResponseDto(
                id = user.id,
                name = user.name,
                email = user.email,
                lastLoginAt = user.lastLoginAt,
                status = user.status,
                role = user.role,
                runnerMetrics = RunnerMetricsResponseDto.fromDomain(metrics)
            )
        }
    }
}

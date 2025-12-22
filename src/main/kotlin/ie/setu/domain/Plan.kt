package ie.setu.domain

import org.joda.time.DateTime
import org.joda.time.LocalDate
import java.math.BigDecimal

/**
 * Plan domain model representing a user's fitness plan.
 *
 * @property id
 * @property userId
 * @property name
 * @property description
 * @property startDate
 * @property endDate
 * @property minDistanceKm
 * @property minDurationMin
 * @property minCalories
 * @property minActivityCount
 * @property status
 * @property completedAt
 * @property createdBy
 * @property createdAt
 * @property updatedAt
 * @constructor Create empty Plan
 */
data class Plan(
    val id: Int,
    val userId: Int,
    val name: String,
    val description: String?,
    val startDate: DateTime?,
    val endDate: DateTime?,
    val minDistanceKm: BigDecimal?,
    val minDurationMin: BigDecimal?,
    val minCalories: BigDecimal?,
    val minActivityCount: Int?,
    val status: String,
    val completedAt: DateTime?,
    val createdBy: Int?,
    val createdAt: DateTime?,
    val updatedAt: DateTime?,
    val assignTo: String?
)



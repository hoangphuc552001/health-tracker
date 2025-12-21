package ie.setu.dto.response

import org.joda.time.DateTime
import java.math.BigDecimal

/**
 * Plan dto resp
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
 * @property createdByEmail
 * @constructor Create empty Plan dto resp
 */
data class PlanDtoResp(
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
    val createdByEmail: String?
)
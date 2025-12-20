package ie.setu.dto.response

import org.joda.time.DateTime
import java.math.BigDecimal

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
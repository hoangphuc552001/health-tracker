package ie.setu.domain

import org.joda.time.DateTime
import org.joda.time.LocalDate
import java.math.BigDecimal

data class Goal(
    val id: Int,
    val userId: Int,
    val name: String,
    val description: String?,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val minDistanceKm: BigDecimal?,
    val minDurationMin: BigDecimal?,
    val minCalories: BigDecimal?,
    val minActivityCount: Int?,
    val status: GoalStatus,
    val completedAt: DateTime?,
    val createdByUserId: Int?,
    val createdAt: DateTime?,
    val updatedAt: DateTime?
)

enum class GoalStatus {
    ACTIVE,
    COMPLETED,
    FAILED,
    CANCELLED
}



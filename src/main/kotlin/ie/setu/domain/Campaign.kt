package ie.setu.domain

import org.joda.time.DateTime

data class Campaign(
    val id: Int = 0,
    val campaignName: String,
    val description: String?,
    val startDate: DateTime,
    val endDate: DateTime,
    val status: String = "ACTIVE",
    val completedAt: DateTime? = null,
    val createdBy: Int?,
    val createdAt: DateTime? = null,
    val updatedAt: DateTime? = null
)

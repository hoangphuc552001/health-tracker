package ie.setu.domain

import org.joda.time.DateTime

data class CampaignUser(
    val campaignId: Int,
    val userId: Int,
    val joinedAt: DateTime
)

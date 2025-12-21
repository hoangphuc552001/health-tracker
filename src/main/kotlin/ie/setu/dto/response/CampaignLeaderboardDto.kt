package ie.setu.dto.response

data class CampaignLeaderboardDto(
    val rank: Int,
    val userId: Int,
    val userName: String,
    val userEmail: String,
    val totalActivities: Long,
)

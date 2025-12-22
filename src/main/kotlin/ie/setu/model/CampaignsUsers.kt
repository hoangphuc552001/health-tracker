package ie.setu.model

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.jodatime.datetime

object CampaignsUsers : Table("campaigns_users") {
    val campaignId = integer("campaign_id").references(Campaigns.id, onDelete = ReferenceOption.CASCADE)
    val userId = integer("user_id").references(Users.id, onDelete = ReferenceOption.CASCADE)
    val joinedAt = datetime("joined_at")

    override val primaryKey = PrimaryKey(campaignId, userId, name = "PK_campaigns_users")
}

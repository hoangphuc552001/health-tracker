package ie.setu.repository

import ie.setu.domain.Campaign
import ie.setu.domain.CampaignUser
import ie.setu.model.Activities
import ie.setu.model.Campaigns
import ie.setu.model.CampaignsUsers
import ie.setu.model.Users
import ie.setu.utils.mapToCampaign
import ie.setu.utils.mapToCampaignUser
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import org.joda.time.DateTime

/**
 * Data Access Object (DAO) for campaign-related database operations.
 *
 * This class provides methods to interact with the campaigns table in the database
 * using JetBrains Exposed framework. All database operations are wrapped in
 * transactions to ensure data consistency.
 */
class CampaignDAO {

    /**
     * Get all campaigns
     *
     * @return
     */
    fun getAll(): List<Campaign> {
        return transaction {
            Campaigns
                .selectAll()
                .map { mapToCampaign(it) }
        }
    }

    /**
     * Find campaign by id
     *
     * @param id
     * @return
     */
    fun findById(id: Int): Campaign? {
        return transaction {
            Campaigns
                .selectAll()
                .where { Campaigns.id eq id }
                .map { mapToCampaign(it) }
                .firstOrNull()
        }
    }

    /**
     * Save campaign
     *
     * @param campaign
     * @return
     */
    fun save(campaign: Campaign): Int? {
        return transaction {
            Campaigns.insert {
                it[campaignName] = campaign.campaignName
                it[description] = campaign.description
                it[startDate] = campaign.startDate
                it[endDate] = campaign.endDate
                it[status] = campaign.status
                it[completedAt] = campaign.completedAt
                it[createdBy] = campaign.createdBy
                it[createdAt] = DateTime.now()
                it[updatedAt] = DateTime.now()
            } get Campaigns.id
        }
    }

    /**
     * Update campaign
     *
     * @param id
     * @param campaign
     * @return
     */
    fun update(id: Int, campaign: Campaign): Int {
        return transaction {
            Campaigns.update({ Campaigns.id eq id }) {
                it[campaignName] = campaign.campaignName
                it[description] = campaign.description
                it[startDate] = campaign.startDate
                it[endDate] = campaign.endDate
                it[status] = campaign.status
                it[completedAt] = campaign.completedAt
                it[updatedAt] = DateTime.now()
            }
        }
    }

    /**
     * Delete campaign
     *
     * @param id
     * @return
     */
    fun delete(id: Int): Int {
        return transaction {
            Campaigns.deleteWhere { Campaigns.id eq id }
        }
    }

    /**
     * Join campaign
     *
     * @param campaignId
     * @param userId
     * @return
     */
    fun joinCampaign(campaignId: Int, userId: Int): Boolean {
        return transaction {
            val existing = CampaignsUsers
                .selectAll()
                .where { (CampaignsUsers.campaignId eq campaignId) and (CampaignsUsers.userId eq userId) }
                .count() > 0
            
            if (existing) {
                false
            } else {
                CampaignsUsers.insert {
                    it[CampaignsUsers.campaignId] = campaignId
                    it[CampaignsUsers.userId] = userId
                    it[joinedAt] = DateTime.now()
                }
                true
            }
        }
    }


    /**
     * Get users in campaign
     *
     * @param campaignId
     * @return
     */
    fun getUsersInCampaign(campaignId: Int): List<CampaignUser> {
        return transaction {
            CampaignsUsers
                .selectAll()
                .where { CampaignsUsers.campaignId eq campaignId }
                .map { mapToCampaignUser(it) }
        }
    }

    /**
     * Get campaigns for user
     *
     * @param userId
     * @return
     */
    fun getCampaignsForUser(userId: Int): List<Campaign> {
        return transaction {
            (Campaigns innerJoin CampaignsUsers)
                .selectAll()
                .where { CampaignsUsers.userId eq userId }
                .map { mapToCampaign(it) }
        }
    }

    /**
     * Get users with activity stats for campaign
     *
     * @param campaignId
     * @return
     */
    fun getUsersWithActivityStats(campaignId: Int): List<Map<String, Any>> {
        return transaction {
            (CampaignsUsers innerJoin Users innerJoin Activities)
                .select(
                    Users.id,
                    Users.name,
                    Users.email,
                    Activities.id.count()
                )
                .where { CampaignsUsers.campaignId eq campaignId }
                .groupBy(Users.id, Users.name, Users.email)
                .map { row ->
                    mapOf(
                        "user_id" to row[Users.id],
                        "user_name" to row[Users.name],
                        "user_email" to row[Users.email],
                        "total_activities" to row[Activities.id.count()]
                    )
                }
        }
    }

}

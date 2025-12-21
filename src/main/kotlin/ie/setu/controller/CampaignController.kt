package ie.setu.controller

import ie.setu.domain.Campaign
import ie.setu.domain.User
import ie.setu.dto.response.CampaignLeaderboardDto
import ie.setu.exception.CampaignNotFoundException
import ie.setu.repository.CampaignDAO
import ie.setu.utils.jsonToObject
import io.javalin.http.Context

/**
 * Campaign controller
 *
 * @constructor Create empty Campaign controller
 */
object CampaignController {

    private val campaignDAO = CampaignDAO()

    /**
     * Get all campaigns
     *
     * @param ctx
     */
    fun getAllCampaigns(ctx: Context) {
        val campaigns = campaignDAO.getAll()
        ctx.status(200)
        ctx.json(campaigns)
    }

    /**
     * Get campaign by id
     *
     * @param ctx
     */
    fun getCampaignById(ctx: Context) {
        val campaign = campaignDAO.findById(ctx.pathParam("campaign-id").toInt())
        if (campaign != null) {
            ctx.json(campaign)
        } else {
            throw CampaignNotFoundException("Campaign with id ${ctx.pathParam("campaign-id")} not found")
        }
    }

    /**
     * Create campaign
     *
     * @param ctx
     */
    fun createCampaign(ctx: Context) {
        val user = ctx.attribute<User>("user")
        if (user == null) {
            ctx.status(401)
            return
        }

        val campaign = jsonToObject<Campaign>(ctx.body())
        val campaignWithCreator = campaign.copy(createdBy = user.id)
        val campaignId = campaignDAO.save(campaignWithCreator)
        if (campaignId != null) {
            val createdCampaign = campaignWithCreator.copy(id = campaignId)
            ctx.status(201)
            ctx.json(createdCampaign)
        }
    }

    /**
     * Join campaign
     *
     * @param ctx
     */
    fun joinCampaign(ctx: Context) {
        val user = ctx.attribute<User>("user")
        if (user == null) {
            ctx.status(401)
            return
        }
        val campaignId = ctx.pathParam("campaign-id").toInt()
        val campaign = campaignDAO.findById(campaignId)
        if (campaign == null) {
            throw CampaignNotFoundException("Campaign with id $campaignId not found")
        }
        val joined = campaignDAO.joinCampaign(campaignId, user.id)
        if (joined) {
            ctx.status(201)
        } else {
            ctx.status(409)
        }
    }

    /**
     * Get campaigns for current user
     *
     * @param ctx
     */
    fun getMyCampaigns(ctx: Context) {
        val user = ctx.attribute<User>("user")
        if (user == null) {
            ctx.status(401)
            return
        }

        val campaigns = campaignDAO.getCampaignsForUser(user.id)
        ctx.status(200)
        ctx.json(campaigns)
    }

    /**
     * Get users in campaign
     *
     * @param ctx
     */
    fun getUsersInCampaign(ctx: Context) {
        val campaignId = ctx.pathParam("campaign-id").toInt()
        val campaign = campaignDAO.findById(campaignId)
        if (campaign == null) {
            throw CampaignNotFoundException("Campaign with id $campaignId not found")
        }

        val users = campaignDAO.getUsersInCampaign(campaignId)
        ctx.status(200)
        ctx.json(users)
    }

    /**
     * Get campaign leaderboard
     *
     * @param ctx
     */
    fun getCampaignLeaderboard(ctx: Context) {
        val campaignId = ctx.pathParam("campaign-id").toInt()
        val campaign = campaignDAO.findById(campaignId)
        if (campaign == null) {
            throw CampaignNotFoundException("Campaign with id $campaignId not found")
        }
        val usersStats = campaignDAO.getUsersWithActivityStats(campaignId)
        val sortedStats = usersStats.sortedWith(
            compareByDescending<Map<String, Any>> { it["total_activities"] as Long }
                .thenByDescending { it["total_duration"] as Int }
        )
        val leaderboard = sortedStats.mapIndexed { index, stats ->
            CampaignLeaderboardDto(
                rank = index + 1,
                userId = (stats["user_id"] as Int),
                userName = stats["user_name"] as String,
                userEmail = stats["user_email"] as String,
                totalActivities = stats["total_activities"] as Long
            )
        }
        ctx.status(200)
        ctx.json(leaderboard)
    }
}

package ie.setu.controllers

import ie.setu.helpers.*
import ie.setu.utils.jsonToObject
import kong.unirest.core.HttpResponse
import kong.unirest.core.JsonNode
import kong.unirest.core.Unirest
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CampaignControllerTest {

    private val app = ServerContainer.instance
    private val origin = "http://localhost:" + app.port()

    private fun getAllCampaigns(): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/campaigns")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    private fun createCampaign(campaignName: String, description: String): HttpResponse<String> {
        return Unirest.post(origin + "/api/v1/campaigns")
            .header("Authorization", "Bearer $adminJwtToken")
            .body(
                """
                {
                    "campaignName": "$campaignName",
                    "description": "$description",
                    "startDate": "2024-01-01T00:00:00",
                    "endDate": "2024-12-31T23:59:59",
                    "status": "ACTIVE"
                }
            """.trimIndent()
            )
            .asString()
    }

    private fun getMyCampaigns(): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/campaigns/my")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    private fun getCampaignById(campaignId: Int): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/campaigns/$campaignId")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    private fun joinCampaign(campaignId: Int): HttpResponse<String> {
        return Unirest.post(origin + "/api/v1/campaigns/$campaignId/join")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    private fun getUsersInCampaign(campaignId: Int): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/campaigns/$campaignId/users")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    private fun getCampaignLeaderboard(campaignId: Int): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/campaigns/$campaignId/leaderboard")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    @Nested
    inner class ReadCampaigns {
        @Test
        fun `get all campaigns returns ok`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populateCampaignTable()
                val response = getAllCampaigns()
                assertEquals(200, response.status)
                val campaigns = jsonToObject<List<Map<String, Any>>>(response.body.toString())
                assert(campaigns.isNotEmpty())
            }
        }

        @Test
        fun `get campaign by id`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populateCampaignTable()
                val response = getCampaignById(1)
                assertEquals(200, response.status)
                val campaign = jsonToObject<Map<String, Any>>(response.body.toString())
                assert(campaign.containsKey("id"))
                assert(campaign.containsKey("campaignName"))
                assert(campaign.containsKey("description"))
            }
        }

        @Test
        fun `get campaign by id does not exist`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populateCampaignTable()
                val campaignId = Integer.MIN_VALUE
                val response = getCampaignById(campaignId)
                assertEquals(404, response.status)
            }
        }

        @Test
        fun `get users in campaign`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populateCampaignTable()
                populateCampaignsUsersTable()
                val responseCreate = createCampaign("New Test Campaign", "Test campaign description")
                val campaignCreated = jsonToObject<Map<String, Any>>(responseCreate.body.toString())
                joinCampaign(campaignCreated["id"] as Int)
                val response = getUsersInCampaign(campaignCreated["id"] as Int)
                assertEquals(200, response.status)
                val users = jsonToObject<List<Map<String, Any>>>(response.body.toString())
                assert(users.isNotEmpty())
            }
        }

        @Test
        fun `get users in campaign does not exist`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populateCampaignTable()
                val campaignId = Integer.MIN_VALUE
                val response = getUsersInCampaign(campaignId)
                assertEquals(404, response.status)
            }
        }

        @Test
        fun `get campaign leaderboard`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populateCampaignTable()
                populateActivityTable()
                populateCampaignsUsersTable()
                populateUserTable()
                populateRunnerMetricTable()
                populateCampaignTable()
                populateCampaignsUsersTable()
                val responseCreate = createCampaign("New Test Campaign", "Test campaign description")
                val campaignCreated = jsonToObject<Map<String, Any>>(responseCreate.body.toString())
                joinCampaign(campaignCreated["id"] as Int)
                val responseLeaderBoard = getCampaignLeaderboard(campaignCreated["id"] as Int)
                val leaderboard = jsonToObject<List<Map<String, Any>>>(responseLeaderBoard.body.toString())
                assert(leaderboard.isNotEmpty())
            }
        }

        @Test
        fun `get campaign leaderboard campaign does not exist`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populateCampaignTable()
                val campaignId = Integer.MIN_VALUE
                val response = getCampaignLeaderboard(campaignId)
                assertEquals(404, response.status)
            }
        }
    }

    @Nested
    inner class CreateCampaigns {
        @Test
        fun `create campaign`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populateCampaignTable()
                val response = createCampaign("New Test Campaign", "Test campaign description")
                assertEquals(201, response.status)
                val campaign = jsonToObject<Map<String, Any>>(response.body.toString())
                assert(campaign.containsKey("id"))
                assertEquals("New Test Campaign", campaign["campaignName"])
            }
        }

        @Test
        fun `join campaign`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populateCampaignTable()
                populateCampaignsUsersTable()
                val responseCreate = createCampaign("New Test Campaign", "Test campaign description")
                val campaignCreated = jsonToObject<Map<String, Any>>(responseCreate.body.toString())
                val response = joinCampaign(campaignCreated["id"] as Int)
                assertEquals(201, response.status)
            }
        }

        @Test
        fun `join campaign does not exist`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populateCampaignTable()
                val campaignId = Integer.MIN_VALUE
                val response = joinCampaign(campaignId)
                assertEquals(404, response.status)
            }
        }
    }

    @Nested
    inner class MyCampaigns {
        @Test
        fun `get my campaigns`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populateCampaignTable()
                populateCampaignsUsersTable()
                val response = getMyCampaigns()
                assertEquals(200, response.status)
            }
        }
    }
}
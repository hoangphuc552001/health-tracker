package ie.setu.repository

import ie.setu.domain.Campaign
import ie.setu.helpers.campaigns
import ie.setu.helpers.populateActivityTable
import ie.setu.helpers.populateCampaignTable
import ie.setu.helpers.populateCampaignsUsersTable
import ie.setu.helpers.populateUserTable
import junit.framework.TestCase.assertEquals
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.transactions.transaction
import org.joda.time.DateTime
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class CampaignDaoTest {

    companion object {
        @BeforeAll
        @JvmStatic
        internal fun setupInMemoryDatabaseConnection() {
            Database.connect("jdbc:h2:mem:test", driver = "org.h2.Driver", user = "root", password = "")
        }
    }

    @Nested
    inner class CreateCampaigns {
        @Test
        fun `multiple campaigns added to table can be retrieved successfully`() {
            transaction {
                populateUserTable()
                val campaignDAO = populateCampaignTable()
                assertEquals(2, campaignDAO.getAll().size)
                val campaign1DB = campaignDAO.findById(campaigns[0].id)
                val campaign2DB = campaignDAO.findById(campaigns[1].id)
                assertEquals(campaigns[0].campaignName, campaign1DB?.campaignName)
                assertEquals(campaigns[1].campaignName, campaign2DB?.campaignName)
            }
        }
    }

    @Nested
    inner class ReadCampaigns {
        @Test
        fun `get campaign by id that exists returns correct campaign`() {
            transaction {
                populateUserTable()
                val campaignDAO = populateCampaignTable()
                val campaignDb = campaignDAO.findById(1)
                assertEquals(campaigns[0].campaignName, campaignDb?.campaignName)
            }
        }

        @Test
        fun `get campaign by id that does not exist returns null`() {
            transaction {
                populateUserTable()
                val campaignDAO = populateCampaignTable()
                assertEquals(null, campaignDAO.findById(3))
            }
        }

        @Test
        fun `get all campaigns returns all campaigns`() {
            transaction {
                populateUserTable()
                val campaignDAO = populateCampaignTable()
                assertEquals(2, campaignDAO.getAll().size)
            }
        }
    }

    @Nested
    inner class UpdateCampaigns {
        @Test
        fun `updating existing campaign results in successful update`() {
            transaction {
                populateUserTable()
                val campaignDAO = populateCampaignTable()
                val updatedCampaign = Campaign(id = 1, campaignName = "Updated Campaign",
                    description = "Updated description",
                    startDate = DateTime.parse("2024-06-01"),
                    endDate = DateTime.parse("2024-08-31"), status = "ACTIVE", createdBy = 1)
                val rowsUpdated = campaignDAO.update(1, updatedCampaign)
                assertEquals(1, rowsUpdated)
            }
        }
    }

    @Nested
    inner class DeleteCampaigns {
        @Test
        fun `deleting existing campaign results in successful deletion`() {
            transaction {
                populateUserTable()
                val campaignDAO = populateCampaignTable()

                assertEquals(2, campaignDAO.getAll().size)
                val rowsDeleted = campaignDAO.delete(1)
                assertEquals(1, rowsDeleted)
                assertEquals(1, campaignDAO.getAll().size)
            }
        }
    }

    @Nested
    inner class JoinCampaign {
        @Test
        fun `joining campaign successfully adds user to campaign`() {
            transaction {
                populateUserTable()
                val campaignDAO = populateCampaignTable()
                populateCampaignsUsersTable()
                val joined = campaignDAO.joinCampaign(1, 1)
                assertEquals(true, joined)
            }
        }
    }

    @Nested
    inner class GetUsersInCampaign {
        @Test
        fun `get users in campaign returns users when they exist`() {
            transaction {
                populateUserTable()
                val campaignDAO = populateCampaignTable()
                populateCampaignsUsersTable()
                campaignDAO.joinCampaign(1, 1)
                val users = campaignDAO.getUsersInCampaign(1)
                assertEquals(1, users.size)
            }
        }
    }

    @Nested
    inner class GetCampaignsForUser {
        @Test
        fun `get campaigns for user returns campaigns when user is joined`() {
            transaction {
                populateUserTable()
                val campaignDAO = populateCampaignTable()
                populateCampaignsUsersTable()
                campaignDAO.joinCampaign(1, 1)
                val userCampaigns = campaignDAO.getCampaignsForUser(1)
                assertEquals(1, userCampaigns.size)
            }
        }
    }

    @Nested
    inner class GetUsersWithActivityStats {
        @Test
        fun `get users with activity stats returns stats when activities exist`() {
            transaction {
                populateUserTable()
                populateActivityTable()
                val campaignDAO = populateCampaignTable()
                populateCampaignsUsersTable()
                campaignDAO.joinCampaign(1, 1)
                val stats = campaignDAO.getUsersWithActivityStats(1)
                assertEquals(true, stats.isNotEmpty())
            }
        }
    }
}

package ie.setu.repository

import ie.setu.domain.Activity
import ie.setu.domain.repository.ActivityDAO
import ie.setu.helpers.activities
import ie.setu.helpers.populateActivityTable
import ie.setu.helpers.populateUserTable
import ie.setu.model.Activities
import ie.setu.model.Users
import junit.framework.TestCase.assertEquals
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.joda.time.DateTime
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class ActivityDAOTest {

    companion object {
        //Make a connection to a local, in memory H2 database.
        @BeforeAll
        @JvmStatic
        internal fun setupInMemoryDatabaseConnection() {
            Database.connect("jdbc:h2:mem:test", driver = "org.h2.Driver", user = "root", password = "")
        }
    }

    //retrieving some test data from Fixtures
    private val activity1 = activities.get(0)
    private val activity2 = activities.get(1)
    private val activity3 = activities.get(2)
    private val activity4 = activities.get(3)


    @Nested
    inner class CreateActivities {

        @Test
        fun `multiple activities added to table can be retrieved successfully`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()
                assertEquals(4, activityDAO.getAll().size)
                assertEquals(activity1, activityDAO.findByActivityId(activity1.id))
                assertEquals(activity2, activityDAO.findByActivityId(activity2.id))
                assertEquals(activity3, activityDAO.findByActivityId(activity3.id))
                assertEquals(activity4, activityDAO.findByActivityId(activity4.id))
            }
        }
    }

    @Nested
    inner class ReadActivities {

        @Test
        fun `getting all activites from a populated table returns all rows`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()
                assertEquals(4, activityDAO.getAll().size)
            }
        }

        @Test
        fun `get activity by user id that has no activities, results in no record returned`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()
                assertEquals(0, activityDAO.findByUserId(3).size)
            }
        }

        @Test
        fun `get activity by user id that exists, results in a correct activitie(s) returned`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()
                assertEquals(activity1, activityDAO.findByUserId(1).get(0))
                assertEquals(activity2, activityDAO.findByUserId(1).get(1))
                assertEquals(activity3, activityDAO.findByUserId(2).get(0))
            }
        }

        @Test
        fun `get all activities over empty table returns none`() {
            transaction {
                SchemaUtils.create(Activities)
                val activityDAO = ActivityDAO()

                assertEquals(0, activityDAO.getAll().size)
            }
        }

        @Test
        fun `get activity by activity id that has no records, results in no record returned`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()
                assertEquals(null, activityDAO.findByActivityId(5))
            }
        }

        @Test
        fun `get activity by activity id that exists, results in a correct activity returned`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()
                assertEquals(activity1, activityDAO.findByActivityId(1))
                assertEquals(activity3, activityDAO.findByActivityId(3))
            }
        }
    }

    @Nested
    inner class UpdateActivities {

        @Test
        fun `updating existing activity in table results in successful update`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()

                val activity3updated = Activity(id = 3, userId = 2, description = "Cardio", duration = 42,
                    calories = 220, started = "2025-11-11T11:00:00".let { DateTime.parse(it) })
                activityDAO.updateByActivityId(activity3updated.id, activity3updated)
                assertEquals(activity3updated, activityDAO.findByActivityId(3))
            }
        }

        @Test
        fun `updating non-existant activity in table results in no updates`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()

                val activity5updated = Activity(id = 5, userId = 2, description = "Cardio", duration = 42,
                    calories = 220, started = "2025-11-11T11:00:00".let { DateTime.parse(it) })
                activityDAO.updateByActivityId(5, activity5updated)
                assertEquals(null, activityDAO.findByActivityId(5))
                assertEquals(4, activityDAO.getAll().size)
            }
        }
    }

    @Nested
    inner class DeleteActivities {

        @Test
        fun `deleting a non-existant activity (by id) in table results in no deletion`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()

                assertEquals(4, activityDAO.getAll().size)
                activityDAO.deleteByActivityId(5)
                assertEquals(4, activityDAO.getAll().size)
            }
        }

        @Test
        fun `deleting an existing activity (by id) in table results in record being deleted`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()

                assertEquals(4, activityDAO.getAll().size)
                activityDAO.deleteByActivityId(activity3.id)
                assertEquals(3, activityDAO.getAll().size)
            }
        }


        @Test
        fun `deleting activities when none exist for user id results in no deletion`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()

                assertEquals(4, activityDAO.getAll().size)
                activityDAO.deleteByUserId(3)
                assertEquals(4, activityDAO.getAll().size)
            }
        }

        @Test
        fun `deleting activities when 1 or more exist for user id results in deletion`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()

                assertEquals(4, activityDAO.getAll().size)
                activityDAO.deleteByUserId(1)
                assertEquals(2, activityDAO.getAll().size)
            }
        }
    }

    @Nested
    inner class GetActivityStats {

        @Test
        fun `getting activity stats for user with multiple activities returns correct aggregated data`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()
                val stats = activityDAO.getStatsByUser(1)
                assertEquals(2L, stats["totalActivity"])
                assertEquals(0.0, stats["totalDistance"])
                assertEquals(75, stats["totalDuration"])
                assertEquals(0.0, stats["avgPace"])
                assertEquals(700, stats["totalCalories"])
                assertEquals(0.0, stats["avgHeartRate"])
            }
        }
    }

    @Nested
    inner class GetActivityTimeline {

        @Test
        fun `getting activity timeline for user within date range returns correct timeline data`() {
            transaction {
                populateUserTable()
                val activityDAO = populateActivityTable()
                val timeline = activityDAO.getActivityTimelineByUserId(1,
                    "2026-01-01", "2026-01-31")
                assertEquals(2, timeline.size)
                assertEquals("2026-01-01", timeline[0].date)
                assertEquals(1, timeline[0].totalActivities)
                assertEquals("2026-01-02", timeline[1].date)
                assertEquals(1, timeline[1].totalActivities)
            }
        }
    }
}
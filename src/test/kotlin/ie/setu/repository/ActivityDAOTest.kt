package ie.setu.repository

import ie.setu.domain.Activity
import ie.setu.domain.repository.ActivityDAO
import ie.setu.helpers.activities
import ie.setu.helpers.users
import ie.setu.model.Activities
import ie.setu.model.Users
import junit.framework.TestCase.assertEquals
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

val activity1 = activities.get(0)
val activity2 = activities.get(1)
val activity3 = activities.get(2)
val activity4 = activities.get(3)

class ActivityDAOTest {
    companion object {
        @BeforeAll
        @JvmStatic
        internal fun setupInMemoryDatabaseConnection() {
            Database.connect("jdbc:h2:mem:test", driver = "org.h2.Driver", user = "root", password = "")
        }
    }

    @Nested
    inner class ReadActivities {
        @Test
        fun `getting all activities from a populated table returns all rows`() {
            transaction {
                val activityDAO = populateActivityTable()

                assertEquals(4, activityDAO.getAll().size)
            }
        }

        @Test
        fun `get activity by id that doesn't exist, results in no activity returned`() {
            transaction {
                val activityDAO = populateActivityTable()

                assertEquals(null, activityDAO.findByActivityId(5))
            }
        }

        @Test
        fun `get activity by id that exists, results in a correct activity returned`() {
            transaction {
                val activityDAO = populateActivityTable()
                val allActivities = activityDAO.getAll()
                val firstActivity = allActivities[0]

                val foundActivity = activityDAO.findByActivityId(firstActivity.id)
                assertEquals(firstActivity.id, foundActivity?.id)
                assertEquals(firstActivity.description, foundActivity?.description)
                assertEquals(firstActivity.duration, foundActivity?.duration)
                assertEquals(firstActivity.calories, foundActivity?.calories)
                assertEquals(firstActivity.userId, foundActivity?.userId)
            }
        }

        @Test
        fun `get all activities over empty table returns none`() {
            transaction {
                SchemaUtils.create(Users, Activities)
                val activityDAO = ActivityDAO()

                assertEquals(0, activityDAO.getAll().size)
            }
        }

        @Test
        fun `get activities by user id that doesn't exist, results in empty list returned`() {
            transaction {
                val activityDAO = populateActivityTable()

                assertEquals(0, activityDAO.findByUserId(99).size)
            }
        }

        @Test
        fun `get activities by user id that exists, results in correct activities returned`() {
            transaction {
                val activityDAO = populateActivityTable()

                val user1Activities = activityDAO.findByUserId(1)
                assertEquals(2, user1Activities.size)
                assertEquals(activity1.description, user1Activities[0].description)
                assertEquals(activity2.description, user1Activities[1].description)
                assertEquals(activity1.userId, user1Activities[0].userId)
                assertEquals(activity2.userId, user1Activities[1].userId)
            }
        }
    }

    @Nested
    inner class CreateActivities {
        @Test
        fun `multiple activities added to table can be retrieved successfully`() {
            transaction {
                val activityDAO = populateActivityTable()

                val allActivities = activityDAO.getAll()
                assertEquals(4, allActivities.size)
                allActivities.forEach { activity ->
                    val found = activityDAO.findByActivityId(activity.id)
                    assertEquals(activity.id, found?.id)
                    assertEquals(activity.description, found?.description)
                }
            }
        }
    }

    @Nested
    inner class DeleteActivities {
        @Test
        fun `deleting a non-existent activity in table results in no deletion`() {
            transaction {
                val activityDAO = populateActivityTable()

                assertEquals(4, activityDAO.getAll().size)
                activityDAO.delete(99)
                assertEquals(4, activityDAO.getAll().size)
            }
        }

        @Test
        fun `deleting an existing activity in table results in record being deleted`() {
            transaction {
                val activityDAO = populateActivityTable()
                val allActivities = activityDAO.getAll()
                val activityToDelete = allActivities.last()

                assertEquals(4, activityDAO.getAll().size)
                activityDAO.delete(activityToDelete.id)
                assertEquals(3, activityDAO.getAll().size)
                assertEquals(null, activityDAO.findByActivityId(activityToDelete.id))
            }
        }

        @Test
        fun `deleting all activities by user id that doesn't exist results in no deletion`() {
            transaction {
                val activityDAO = populateActivityTable()

                assertEquals(4, activityDAO.getAll().size)
                activityDAO.deleteByUserId(99)
                assertEquals(4, activityDAO.getAll().size)
            }
        }

        @Test
        fun `deleting all activities by user id that exists results in all user activities being deleted`() {
            transaction {
                val activityDAO = populateActivityTable()

                assertEquals(4, activityDAO.getAll().size)
                assertEquals(2, activityDAO.findByUserId(1).size)
                activityDAO.deleteByUserId(1)
                assertEquals(2, activityDAO.getAll().size)
                assertEquals(0, activityDAO.findByUserId(1).size)
                assertEquals(2, activityDAO.findByUserId(2).size)
            }
        }
    }

    @Nested
    inner class UpdateActivities {

        @Test
        fun `updating existing activity in table results in successful update`() {
            transaction {
                val activityDAO = populateActivityTable()
                val allActivities = activityDAO.getAll()
                val activityToUpdate = allActivities.first()

                val activityUpdated = Activity(
                    id = activityToUpdate.id,
                    description = "Updated Running",
                    duration = 35.0,
                    calories = 350,
                    started = activityToUpdate.started,
                    userId = activityToUpdate.userId
                )
                activityDAO.update(activityToUpdate.id, activityUpdated)
                val updatedActivity = activityDAO.findByActivityId(activityToUpdate.id)
                assertEquals(activityUpdated.description, updatedActivity?.description)
                assertEquals(activityUpdated.duration, updatedActivity?.duration)
                assertEquals(activityUpdated.calories, updatedActivity?.calories)
            }
        }

        @Test
        fun `updating non-existent activity in table results in no updates`() {
            transaction {

                val activityDAO = populateActivityTable()

                val activity5Updated = Activity(
                    id = 99,
                    description = "New Activity",
                    duration = 25.0,
                    calories = 250,
                    started = activity1.started,
                    userId = 1
                )
                activityDAO.update(99, activity5Updated)
                assertEquals(null, activityDAO.findByActivityId(99))
                assertEquals(4, activityDAO.getAll().size)
            }
        }
    }


    internal fun populateActivityTable(): ActivityDAO {
        SchemaUtils.create(Users, Activities)
        val user1 = users.get(0)
        val user2 = users.get(1)
        transaction {
            Users.insert {
                it[id] = user1.id
                it[name] = user1.name
                it[email] = user1.email
            }
            Users.insert {
                it[id] = user2.id
                it[name] = user2.name
                it[email] = user2.email
            }
        }
        val activityDAO = ActivityDAO()
        activityDAO.save(activity1)
        activityDAO.save(activity2)
        activityDAO.save(activity3)
        activityDAO.save(activity4)
        return activityDAO
    }
}


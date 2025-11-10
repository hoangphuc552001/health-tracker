package ie.setu.controllers

import ie.setu.domain.Activity
import ie.setu.domain.User
import ie.setu.helpers.ServerContainer
import ie.setu.helpers.activities
import ie.setu.helpers.populateActivityTable
import ie.setu.helpers.populateUserTable
import ie.setu.helpers.users
import ie.setu.helpers.validEmail
import ie.setu.helpers.validName
import ie.setu.model.Activities
import ie.setu.model.Users
import ie.setu.utils.jsonToObject
import kong.unirest.core.Unirest
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import kong.unirest.core.HttpResponse
import kong.unirest.core.JsonNode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.Test


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ActivityControllerTest {

    private val app = ServerContainer.instance
    private val origin = "http://localhost:" + app.port()

    companion object {
        @BeforeAll
        @JvmStatic
        fun setupInMemoryDatabase() {
            Database.connect(
                url = "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1",
                driver = "org.h2.Driver",
                user = "sa",
                password = ""
            )
            transaction {
                SchemaUtils.create(Users)
                SchemaUtils.create(Activities)
            }
        }

    }

    private fun addUser(name: String, email: String): HttpResponse<JsonNode> {
        return Unirest.post(origin + "/api/v1/users")
            .body("{\"name\":\"$name\", \"email\":\"$email\"}")
            .asJson()
    }

    private fun deleteUser(id: Int): HttpResponse<String> {
        return Unirest.delete(origin + "/api/v1/users/$id").asString()
    }

    private fun addActivity(
        description: String,
        duration: Double,
        calories: Int,
        started: String,
        userId: Int
    ): HttpResponse<JsonNode> {
        return Unirest.post(origin + "/api/v1/activities")
            .body("{\"description\":\"$description\", \"duration\":$duration, \"calories\":$calories, \"started\":\"$started\", \"userId\":$userId}")
            .asJson()
    }

    private fun deleteActivity(id: Int): HttpResponse<String> {
        return Unirest.delete(origin + "/api/v1/activities/$id").asString()
    }

    private fun updateActivity(
        id: Int,
        description: String,
        duration: Double,
        calories: Int,
        started: String,
        userId: Int
    ): HttpResponse<JsonNode> {
        return Unirest.patch(origin + "/api/v1/activities/$id")
            .body("{\"description\":\"$description\", \"duration\":$duration, \"calories\":$calories, \"started\":\"$started\", \"userId\":$userId}")
            .asJson()
    }

    private fun retrieveActivitiesByUserId(userId: Int): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/users/$userId/activities").asString()
    }

    private fun retrieveActivityById(id: Int): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/activities/$id").asString()
    }

    private fun retrieveAllActivities(): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/activities").asString()
    }

    private fun deleteAllActivitiesByUserId(userId: Int): HttpResponse<String> {
        return Unirest.delete(origin + "/api/v1/users/$userId/activities").asString()
    }

    @Nested
    inner class ReadActivities {
        @Test
        fun `get all activities from the database returns 200 or 404 response`() {
            val response = retrieveAllActivities()
            if (response.status == 200) {
                val retrievedActivities: ArrayList<Activity> = jsonToObject(response.body.toString())
                assertNotEquals(0, retrievedActivities.size)
            } else {
                assertEquals(404, response.status)
            }
        }

        @Test
        fun `get activity by id when activity does not exist returns 404 response`() {
            val id = Integer.MIN_VALUE

            val retrieveResponse = retrieveActivityById(id)

            assertEquals(404, retrieveResponse.status)
        }

        @Test
        fun `getting an activity by id when id exists, returns a 200 response`() {
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())
            val addActivityResponse = addActivity("Running", 30.0, 300, "2024-01-01T10:00:00", addedUser.id)
            val addedActivity: Activity = jsonToObject(addActivityResponse.body.toString())

            val retrieveResponse = retrieveActivityById(addedActivity.id)
            assertEquals(200, retrieveResponse.status)

            deleteActivity(addedActivity.id)
            deleteUser(addedUser.id)
        }

        @Test
        fun `get activities by user id when user does not exist returns 404 response`() {
            val userId = Integer.MIN_VALUE

            val retrieveResponse = retrieveActivitiesByUserId(userId)

            assertEquals(404, retrieveResponse.status)
        }

        @Test
        fun `get activities by user id when user exists but has no activities returns 404 response`() {
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())

            val retrieveResponse = retrieveActivitiesByUserId(addedUser.id)

            assertEquals(404, retrieveResponse.status)

            deleteUser(addedUser.id)
        }

        @Test
        fun `getting activities by user id when user has activities, returns a 200 response`() {
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())
            val addActivityResponse = addActivity("Running", 30.0, 300, "2024-01-01T10:00:00", addedUser.id)
            val addedActivity: Activity = jsonToObject(addActivityResponse.body.toString())

            val retrieveResponse = retrieveActivitiesByUserId(addedUser.id)
            assertEquals(200, retrieveResponse.status)

            deleteActivity(addedActivity.id)
            deleteUser(addedUser.id)
        }
    }

    @Nested
    inner class CreateActivities {
        @Test
        fun `add an activity with correct details returns a 201 response`() {
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())

            val addActivityResponse = addActivity("Running", 30.0, 300, "2024-01-01T10:00:00", addedUser.id)
            assertEquals(201, addActivityResponse.status)

            val addedActivity: Activity = jsonToObject(addActivityResponse.body.toString())
            val retrieveResponse = retrieveActivityById(addedActivity.id)
            assertEquals(200, retrieveResponse.status)

            val retrievedActivity: Activity = jsonToObject(retrieveResponse.body.toString())
            assertEquals("Running", retrievedActivity.description)
            assertEquals(30.0, retrievedActivity.duration)
            assertEquals(300, retrievedActivity.calories)
            assertEquals(addedUser.id, retrievedActivity.userId)

            deleteActivity(addedActivity.id)
            deleteUser(addedUser.id)
        }
    }

    @Nested
    inner class UpdateActivities {
        @Test
        fun `updating an activity when it exists, returns a 200 response`() {
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())
            val addActivityResponse = addActivity("Running", 30.0, 300, "2024-01-01T10:00:00", addedUser.id)
            val addedActivity: Activity = jsonToObject(addActivityResponse.body.toString())

            val updateResponse =
                updateActivity(addedActivity.id, "Updated Running", 35.0, 350, "2024-01-01T10:00:00", addedUser.id)
            assertEquals(200, updateResponse.status)

            val updatedActivityResponse = retrieveActivityById(addedActivity.id)
            val updatedActivity: Activity = jsonToObject(updatedActivityResponse.body.toString())
            assertEquals("Updated Running", updatedActivity.description)
            assertEquals(35.0, updatedActivity.duration)
            assertEquals(350, updatedActivity.calories)

            deleteActivity(addedActivity.id)
            deleteUser(addedUser.id)
        }

        @Test
        fun `updating an activity when it doesn't exist, returns a 404 response`() {
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())

            val updateResponse = updateActivity(
                -1, "Updated Running", 35.0, 350,
                "2024-01-01T10:00:00", addedUser.id
            )
            assertEquals(404, updateResponse.status)

            deleteUser(addedUser.id)
        }
    }

    @Nested
    inner class DeleteActivities {
        @Test
        fun `deleting an activity when it doesn't exist, returns a 404 response`() {
            assertEquals(404, deleteActivity(-1).status)
        }

        @Test
        fun `deleting an activity when it exists, returns a 204 response`() {
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())
            val addActivityResponse = addActivity(
                "Running", 30.0, 300,
                "2024-01-01T10:00:00", addedUser.id
            )
            val addedActivity: Activity = jsonToObject(addActivityResponse.body.toString())

            assertEquals(204, deleteActivity(addedActivity.id).status)

            assertEquals(404, retrieveActivityById(addedActivity.id).status)

            deleteUser(addedUser.id)
        }

        @Test
        fun `deleting all activities for a user when user has no activities, returns a 404 response`() {
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())

            assertEquals(404, deleteAllActivitiesByUserId(addedUser.id).status)

            deleteUser(addedUser.id)
        }

        @Test
        fun `deleting all activities for a user when user has activities, returns a 204 response`() {
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())
            addActivity("Running", 30.0, 300, "2024-01-01T10:00:00", addedUser.id)
            addActivity("Cycling", 45.0, 400, "2024-01-02T14:00:00", addedUser.id)

            assertEquals(204, deleteAllActivitiesByUserId(addedUser.id).status)

            assertEquals(404, retrieveActivitiesByUserId(addedUser.id).status)

            deleteUser(addedUser.id)
        }

        @Test
        fun `deleting all activities for a user when user doesn't exist, returns a 404 response`() {
            val userId = Integer.MIN_VALUE

            assertEquals(404, deleteAllActivitiesByUserId(userId).status)
        }
    }
}


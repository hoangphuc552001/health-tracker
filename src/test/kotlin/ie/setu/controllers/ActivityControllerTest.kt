package ie.setu.controllers

import ie.setu.domain.Activity
import ie.setu.domain.User
import ie.setu.helpers.ServerContainer
import ie.setu.helpers.adminJwtToken
import ie.setu.helpers.populateActivityTable
import ie.setu.helpers.populatePlanTable
import ie.setu.helpers.populateRunnerMetricTable
import ie.setu.helpers.populateUserTable
import ie.setu.helpers.validEmail
import ie.setu.helpers.validName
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
class ActivityControllerTest {

    private val app = ServerContainer.instance
    private val origin = "http://localhost:" + app.port()



    private fun addUser(name: String, email: String): HttpResponse<JsonNode> {
        return Unirest.post(origin + "/api/v1/users")
            .header("Authorization", "Bearer $adminJwtToken")
            .body(
                """
                {
                    "name": "$name",
                    "email": "$email",
                    "lastLoginAt": null,
                    "status": "ACTIVE",
                    "role": "USER"
                }
            """.trimIndent()
            )
            .asJson()
    }

    private fun deleteUser(id: Int): HttpResponse<String> {
        return Unirest.delete(origin + "/api/v1/users/$id")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    private fun addActivityByUserId(
        userId: Int,
        description: String,
        duration: Double,
        calories: Int,
        started: String
    ): HttpResponse<JsonNode> {
        return Unirest.post(origin + "/api/v1/users/$userId/activities")
            .header("Authorization", "Bearer $adminJwtToken")
            .body("{\"description\":\"$description\", \"duration\":$duration, \"calories\":$calories, \"started\":\"$started\"}")
            .asJson()
    }

    private fun deleteActivityByUserId(userId: Int, activityId: Int): HttpResponse<String> {
        return Unirest.delete(origin + "/api/v1/users/$userId/activities?activityId=$activityId")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    private fun updateActivityByUserId(
        userId: Int,
        activityId: Int,
        description: String,
        duration: Double,
        calories: Int,
        started: String
    ): HttpResponse<String> {
        return Unirest.put(origin + "/api/v1/users/$userId/activities?activityId=$activityId")
            .header("Authorization", "Bearer $adminJwtToken")
            .body("{\"description\":\"$description\", \"duration\":$duration, \"calories\":$calories, \"started\":\"$started\"}")
            .asString()
    }

    private fun retrieveActivitiesByUserId(userId: Int): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/users/$userId/activities")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    private fun getActivityStatsByUserId(userId: Int): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/users/$userId/activities/stats")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    private fun getActivityTimelineByUserId(userId: Int, startDate: String, endDate: String): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/users/$userId/activities/timeline?startDate=$startDate&endDate=$endDate")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    @Nested
    inner class ReadActivities {

        @Test
        fun `get activities by user id when user does not exist returns 404 response`() {
            populateUserTable()
            populateRunnerMetricTable()
            populatePlanTable()
            val userId = Integer.MIN_VALUE

            val retrieveResponse = retrieveActivitiesByUserId(userId)

            assertEquals(404, retrieveResponse.status)
        }

        @Test
        fun `get activities by user id when user exists but has no activities returns 200 with empty list response`() {
            populateUserTable()
            populateRunnerMetricTable()
            populatePlanTable()
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())

            val retrieveResponse = retrieveActivitiesByUserId(addedUser.id)

            assertEquals(200, retrieveResponse.status)
            val activities: List<Activity> = jsonToObject(retrieveResponse.body.toString())
            assertEquals(0, activities.size)

            deleteUser(addedUser.id)
        }

        @Test
        fun `getting activities by user id when user has activities, returns a 200 response`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populatePlanTable()
                val addUserResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addUserResponse.body.toString())
                val addActivityResponse = addActivityByUserId(addedUser.id, "Running", 30.0, 300, "2024-01-01T10:00:00")
                val addedActivity: Activity = jsonToObject(addActivityResponse.body.toString())

                val retrieveResponse = retrieveActivitiesByUserId(addedUser.id)
                assertEquals(200, retrieveResponse.status)

                val activities: List<Activity> = jsonToObject(retrieveResponse.body.toString())
                assertEquals(1, activities.size)
                assertEquals("Running", activities[0].description)

                deleteActivityByUserId(addedUser.id, addedActivity.id)
                deleteUser(addedUser.id)
            }
        }

        @Test
        fun `get activity stats by user id when user does not exist returns 404 response`() {
            populateUserTable()
            populateRunnerMetricTable()
            populatePlanTable()
            populateActivityTable()
            val userId = Integer.MIN_VALUE

            val statsResponse = getActivityStatsByUserId(userId)

            assertEquals(404, statsResponse.status)
        }

        @Test
        fun `get activity stats by user id when user exists returns 200 response with stats`() {
            populateUserTable()
            populateRunnerMetricTable()
            populatePlanTable()
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())

            val statsResponse = getActivityStatsByUserId(addedUser.id)
            assertEquals(200, statsResponse.status)

            deleteUser(addedUser.id)
        }

        @Test
        fun `get activity timeline by user id when user does not exist returns 404 response`() {
            populateUserTable()
            populateRunnerMetricTable()
            populatePlanTable()
            val userId = Integer.MIN_VALUE
            val startDate = "2024-01-01"
            val endDate = "2024-01-31"

            val timelineResponse = getActivityTimelineByUserId(userId, startDate, endDate)

            assertEquals(404, timelineResponse.status)
        }

        @Test
        fun `get activity timeline by user id when user exists returns 200 response with timeline data`() {
            populateUserTable()
            populateRunnerMetricTable()
            populatePlanTable()
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())
            val startDate = "2024-01-01"
            val endDate = "2024-01-31"

            val timelineResponse = getActivityTimelineByUserId(addedUser.id, startDate, endDate)
            assertEquals(200, timelineResponse.status)

            deleteUser(addedUser.id)
        }
    }

    @Nested
    inner class CreateActivities {
        @Test
        fun `add an activity for user with correct details returns a 201 response`() {
            transaction {
                populateUserTable() // Add this FIRST to create users that plans reference
                populateRunnerMetricTable()
                populatePlanTable() // Now this can reference existing users
                populateActivityTable()
                val addUserResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addUserResponse.body.toString())
                val addActivityResponse = addActivityByUserId(addedUser.id, "Running", 30.0, 300, "2024-01-01T10:00:00")
                assertEquals(201, addActivityResponse.status)
                val addedActivity: Activity = jsonToObject(addActivityResponse.body.toString())
                assertEquals("Running", addedActivity.description)
                assertEquals(30, addedActivity.duration)
                assertEquals(300, addedActivity.calories)
                assertEquals(addedUser.id, addedActivity.userId)
                deleteActivityByUserId(addedUser.id, addedActivity.id)
                deleteUser(addedUser.id)
            }
        }
    }

    @Nested
    inner class UpdateActivities {
        @Test
        fun `updating an activity by user id when it exists, returns a 200 response`() {
            transaction {
                populateUserTable() // Add this FIRST to create users that plans reference
                populatePlanTable()
                val addUserResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addUserResponse.body.toString())
                val addActivityResponse = addActivityByUserId(addedUser.id, "Running", 30.0, 300, "2024-01-01T10:00:00")
                val addedActivity: Activity = jsonToObject(addActivityResponse.body.toString())
                val updateResponse = updateActivityByUserId(addedUser.id, addedActivity.id, "Updated Running", 35.0, 350, "2024-01-01T10:00:00")
                assertEquals(200, updateResponse.status)
                val retrieveResponse = retrieveActivitiesByUserId(addedUser.id)
                val activities: List<Activity> = jsonToObject(retrieveResponse.body.toString())
                assertEquals(1, activities.size)
                assertEquals("Updated Running", activities[0].description)
                assertEquals(35, activities[0].duration)
                assertEquals(350, activities[0].calories)
                deleteActivityByUserId(addedUser.id, addedActivity.id)
                deleteUser(addedUser.id)
            }
        }

        @Test
        fun `updating an activity by user id when it doesn't exist, returns 404 response`() {
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())
            val updateResponse = updateActivityByUserId(addedUser.id, -1, "Updated Running", 35.0, 350, "2024-01-01T10:00:00")
            assertEquals(404, updateResponse.status)
            deleteUser(addedUser.id)
        }
    }

    @Nested
    inner class DeleteActivities {
        @Test
        fun `deleting an activity by user id when it doesn't exist, returns a 404 response`() {
            val addUserResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addUserResponse.body.toString())
            assertEquals(404, deleteActivityByUserId(addedUser.id, -1).status)
            deleteUser(addedUser.id)
        }

        @Test
        fun `deleting an activity by user id when it exists, returns a 204 response`() {
            transaction {
                populateUserTable() // Add this FIRST to create users that plans reference
                populatePlanTable()
                val addUserResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addUserResponse.body.toString())
                val addActivityResponse = addActivityByUserId(addedUser.id, "Running", 30.0, 300, "2024-01-01T10:00:00")
                val addedActivity: Activity = jsonToObject(addActivityResponse.body.toString())
                assertEquals(204, deleteActivityByUserId(addedUser.id, addedActivity.id).status)
                val retrieveResponse = retrieveActivitiesByUserId(addedUser.id)
                val activities: List<Activity> = jsonToObject(retrieveResponse.body.toString())
                assertEquals(0, activities.size)
                deleteUser(addedUser.id)
            }
        }
    }
}


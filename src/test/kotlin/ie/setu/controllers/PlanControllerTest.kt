package ie.setu.controllers

import ie.setu.domain.User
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
class PlanControllerTest {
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

    private fun getPlansByUserId(userId: Int): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/users/$userId/plans")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    private fun assignPlanForUser(userId: Int, planName: String, description: String):
            HttpResponse<String> {
        return Unirest.post(origin + "/api/v1/users/$userId/plans")
            .header("Authorization", "Bearer $adminJwtToken")
            .body(
                """
                {
                    "userId": $userId,
                    "name": "$planName",
                    "description": "$description",
                    "startDate": "2024-01-01T00:00:00",
                    "endDate": "2024-12-31T23:59:59",
                    "minDistanceKm": 10.0,
                    "minDurationMin": 60.0,
                    "minCalories": 500.0,
                    "minActivityCount": 3,
                    "status": "ACTIVE",
                    "createdBy": 1
                }
            """.trimIndent()
            )
            .asString()
    }

    private fun updatePlanForUser(userId: Int, planId: Int, updatedName: String):
            HttpResponse<String> {
        return Unirest.put(origin + "/api/v1/users/$userId/plans?planId=$planId")
            .header("Authorization", "Bearer $adminJwtToken")
            .body(
                """
                {
                    "name": "$updatedName",
                    "description": "Updated description",
                    "status": "ACTIVE"
                }
            """.trimIndent()
            )
            .asString()
    }

    private fun deletePlanForUser(userId: Int, planId: Int): HttpResponse<String> {
        return Unirest.delete(origin + "/api/v1/users/$userId/plans?planId=$planId")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    @Nested
    inner class ReadPlans {
        @Test
        fun `get plans by user id`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populatePlanTable()
                val addUserResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addUserResponse.body.toString())
                val response = getPlansByUserId(addedUser.id)
                assertEquals(200, response.status)
                val plans = jsonToObject<List<Map<String, Any>>>(response.body.toString())
                assertEquals(0, plans.size)
                deleteUser(addedUser.id)
            }
        }


        @Test
        fun `get plans by user id with populated plans`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populatePlanTable()
                val response = getPlansByUserId(1)
                assertEquals(200, response.status)
            }
        }
    }

    @Nested
    inner class CreatePlans {
        @Test
        fun `assign plan for user`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populatePlanTable()
                val addUserResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addUserResponse.body.toString())
                val response = assignPlanForUser(addedUser.id, "Test Plan", "Test Description")
                assertEquals(201, response.status)
                deleteUser(addedUser.id)
            }
        }
    }

    @Nested
    inner class UpdatePlans {
        @Test
        fun `update plan for user when plan exists`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populatePlanTable()
                val addUserResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addUserResponse.body.toString())
                val assignResponse = assignPlanForUser(addedUser.id, "Original Plan", "Original Description")
                assertEquals(201, assignResponse.status)
                val plansResponse = getPlansByUserId(addedUser.id)
                val plans = jsonToObject<List<Map<String, Any>>>(plansResponse.body.toString())
                val planId = (plans[0]["id"] as Number).toInt()
                val updateResponse = updatePlanForUser(addedUser.id, planId, "Updated Plan Name")
                assertEquals(200, updateResponse.status)
                deleteUser(addedUser.id)
            }
        }

        @Test
        fun `update plan for user when plan does not exist`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populatePlanTable()
                val addUserResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addUserResponse.body.toString())
                val planId = Integer.MIN_VALUE
                val response = updatePlanForUser(addedUser.id, planId, "Updated Plan Name")
                assertEquals(404, response.status)
                deleteUser(addedUser.id)
            }
        }

        @Test
        fun `update plan for user wrong input`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populatePlanTable()
                val addUserResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addUserResponse.body.toString())
                val response = Unirest.put(origin + "/api/v1/users/${addedUser.id}/plans")
                    .header("Authorization", "Bearer $adminJwtToken")
                    .body("""{"name": "Updated Plan"}""")
                    .asString()
                assertEquals(500, response.status)
                deleteUser(addedUser.id)
            }
        }
    }

    @Nested
    inner class DeletePlans {
        @Test
        fun `delete plan for user`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populatePlanTable()
                val addUserResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addUserResponse.body.toString())
                val assignResponse = assignPlanForUser(addedUser.id,
                    "Plan to Delete", "Will be deleted")
                assertEquals(201, assignResponse.status)
                val plansResponse = getPlansByUserId(addedUser.id)
                val plans = jsonToObject<List<Map<String, Any>>>(plansResponse.body.toString())
                val planId = (plans[0]["id"] as Number).toInt()
                val deleteResponse = deletePlanForUser(addedUser.id, planId)
                assertEquals(204, deleteResponse.status)
                deleteUser(addedUser.id)
            }
        }

        @Test
        fun `delete plan for user when plan does not exist`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populatePlanTable()
                val addUserResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addUserResponse.body.toString())
                val planId = Integer.MIN_VALUE
                val response = deletePlanForUser(addedUser.id, planId)
                assertEquals(404, response.status)
                deleteUser(addedUser.id)
            }
        }

        @Test
        fun `delete plan wrong input`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                populatePlanTable()
                val addUserResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addUserResponse.body.toString())
                val response = Unirest.delete(origin + "/api/v1/users/${addedUser.id}/plans")
                    .header("Authorization", "Bearer $adminJwtToken")
                    .asString()
                assertEquals(500, response.status)
                deleteUser(addedUser.id)
            }
        }
    }
}
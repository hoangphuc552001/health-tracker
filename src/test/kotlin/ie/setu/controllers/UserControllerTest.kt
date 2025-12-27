package ie.setu.controllers

import ie.setu.domain.User
import ie.setu.helpers.*
import ie.setu.utils.jsonToObject
import junit.framework.TestCase.assertEquals
import kong.unirest.core.HttpResponse
import kong.unirest.core.JsonNode
import kong.unirest.core.Unirest
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance


@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserControllerTest {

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

    private fun retrieveUserByEmail(email: String): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/users/email/${email}")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    private fun retrieveUserById(id: Int): HttpResponse<String> {
        return Unirest.get(origin + "/api/v1/users/${id}")
            .header("Authorization", "Bearer $adminJwtToken")
            .asString()
    }

    @Nested
    inner class ReadUsers {
        @Test
        fun `get all users from the database returns 200 `() {
            transaction {
                populateUserTable()
                val addResponse = addUser(validName, validEmail)
                assertEquals(201, addResponse.status)
                val response = Unirest.get(origin + "/api/v1/users/")
                    .header("Authorization", "Bearer $adminJwtToken")
                    .asString()
                assertEquals(200, response.status)
                val retrievedUsers: ArrayList<User> = jsonToObject(response.body.toString())
                assertNotEquals(0, retrievedUsers.size)
                val addedUser: User = jsonToObject(addResponse.body.toString())
                deleteUser(addedUser.id)
            }
        }

        @Test
        fun `get all users from the database fail`() {
            val response = Unirest.get(origin + "/api/v1/users/")
                .header("Authorization", "Bearer $adminJwtToken")
                .asString()
            if (response.status == 404) {
                assertEquals(404, response.status)
            } else {
                assertEquals(200, response.status)
            }
        }

        @Test
        fun `get user by id when user does not exist`() {
            val id = Integer.MIN_VALUE
            val retrieveResponse =
                Unirest.get(origin + "/api/v1/users/${id}").header("Authorization", "Bearer $adminJwtToken")
                    .asString()
            assertEquals(404, retrieveResponse.status)
        }

        @Test
        fun `get user by email when user does not exist`() {
            val retrieveResponse = Unirest.get(origin + "/api/v1/users/email/${nonExistingEmail}")
                .header("Authorization", "Bearer $adminJwtToken")
                .asString()
            assertEquals(404, retrieveResponse.status)
        }

        @Test
        fun `get current user returns no auth`() {
            val response = Unirest.get(origin + "/api/v1/me").asString()
            assertEquals(401, response.status)
        }

        @Test
        fun `get current user invalid token`() {
            val response = Unirest.get(origin + "/api/v1/me")
                .header("Authorization", "Bearer invalid_token")
                .asString()
            assertEquals(401, response.status)
        }
        @Test
        fun `get user by email without auth`() {
            val response = Unirest.get(origin + "/api/v1/users/email/${validEmail}").asString()
            assertEquals(401, response.status)
        }

        @Test
        fun `get user by id without auth`() {
            val response = Unirest.get(origin + "/api/v1/users/1").asString()
            assertEquals(401, response.status)
        }

        @Test
        fun `getting a user by id`() {
            transaction {
                populateUserTable()
                val addResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addResponse.body.toString())
                val retrieveResponse = retrieveUserById(addedUser.id)
                assertEquals(200, retrieveResponse.status)
                deleteUser(addedUser.id)
            }
        }

        @Test
        fun `getting a user by email`() {
            transaction {
                populateUserTable()
                addUser(validName, validEmail)
                val retrieveResponse = retrieveUserByEmail(validEmail)
                assertEquals(200, retrieveResponse.status)
                val retrievedUser: User = jsonToObject(retrieveResponse.body.toString())
                deleteUser(retrievedUser.id)
            }
        }
    }

    @Nested
    inner class CreateUsers {
        @Test
        fun `add a user `() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                val addResponse = addUser(validName, validEmail)
                assertEquals(201, addResponse.status)
                val retrieveResponse = retrieveUserByEmail(validEmail)
                assertEquals(200, retrieveResponse.status)
                val retrievedUser: User = jsonToObject(addResponse.body.toString())
                assertEquals(validEmail, retrievedUser.email)
                assertEquals(validName, retrievedUser.name)
                assertEquals("ACTIVE", retrievedUser.status)
                assertEquals("USER", retrievedUser.role)
                val deleteResponse = deleteUser(retrievedUser.id)
                assertEquals(204, deleteResponse.status)
            }
        }

        @Test
        fun `add a user without auth`() {
            val response = Unirest.post(origin + "/api/v1/users")
                .body(
                    """
                    {
                        "name": "$validName",
                        "email": "$validEmail",
                        "lastLoginAt": null,
                        "status": "ACTIVE",
                        "role": "USER"
                    }
                """.trimIndent()
                )
                .asJson()
            assertEquals(401, response.status)
        }
    }

    @Nested
    inner class UpdateUsers {
        @Test
        fun `updating a user`() {
            transaction {
                populateRunnerMetricTable()
                populateUserTable()
                val updatedName = "Updated Name"
                val updatedEmail = "Updated Email"
                val addedResponse = addUser("testnewuser", "hp@gmail.com")
                val addedUser = jsonToObject<Map<String, Any?>>(addedResponse.body.toString())
                val addedUserId = (addedUser["id"] as Number).toInt()
                val userToken = generateUserToken(addedUserId, "hp@gmail.com")
                val updateResponse = Unirest.patch("$origin/api/v1/users/$addedUserId")
                    .header("Authorization", "Bearer $userToken")
                    .body("{\"name\":\"$updatedName\", \"email\":\"$updatedEmail\"}")
                    .asJson()
                assertEquals(204, updateResponse.status)
                deleteUser(addedUserId)
            }
        }

        @Test
        fun `updating user status success`() {
            val addedResponse = addUser(validName, validEmail)
            val addedUser = jsonToObject<Map<String, Any?>>(addedResponse.body.toString())
            val addedUserId = (addedUser["id"] as Number).toInt()
            val statusUpdateResponse = Unirest.patch(origin + "/api/v1/users/$addedUserId/status")
                .header("Authorization", "Bearer $adminJwtToken")
                .body("{\"status\": \"INACTIVE\"}")
                .asString()
            assertEquals(204, statusUpdateResponse.status)
            val retrievedUserResponse = retrieveUserById(addedUserId)
            val retrievedUser = jsonToObject<Map<String, Any?>>(retrievedUserResponse.body.toString())
            assertEquals("INACTIVE", retrievedUser["status"])
            deleteUser(addedUserId)
        }

        @Test
        fun `updating user status without admin privileges`() {
            val addedResponse = addUser(validName, validEmail)
            val addedUser = jsonToObject<Map<String, Any?>>(addedResponse.body.toString())
            val addedUserId = (addedUser["id"] as Number).toInt()
            val userToken = generateUserToken(addedUserId, validEmail)
            val statusUpdateResponse = Unirest.patch(origin + "/api/v1/users/$addedUserId/status")
                .header("Authorization", "Bearer $userToken")
                .body("{\"status\": \"INACTIVE\"}")
                .asString()
            assertEquals(403, statusUpdateResponse.status)
            deleteUser(addedUserId)
        }

        @Test
        fun `updating user status with invalid status`() {
            val statusUpdateResponse = Unirest.patch(origin + "/api/v1/users/1/status")
                .header("Authorization", "Bearer $adminJwtToken")
                .body("{\"status\": \"INVALID_STATUS\"}")
                .asString()
            assertEquals(400, statusUpdateResponse.status)
        }


        @Test
        fun `updating user profile without auth`() {
            val updateResponse = Unirest.patch(origin + "/api/v1/users/1")
                .body("{\"name\":\"Updated Name\"}")
                .asJson()
            assertEquals(401, updateResponse.status)
        }
    }

    @Nested
    inner class DeleteUsers {
        @Test
        fun `deleting a user fail`() {
           transaction {
               populateUserTable()
               assertEquals(404, deleteUser(-1).status)
           }
        }

        @Test
        fun `deleting a user ok`() {
            transaction {
                populateUserTable()
                val addedResponse = addUser(validName, validEmail)
                val addedUser: User = jsonToObject(addedResponse.body.toString())
                assertEquals(204, deleteUser(addedUser.id).status)
                assertEquals(404, retrieveUserById(addedUser.id).status)
            }
        }

        @Test
        fun `deleting a user without auth`() {
            val response = Unirest.delete(origin + "/api/v1/users/1").asString()
            assertEquals(401, response.status)
        }

        @Test
        fun `deleting a user with invalid auth`() {
            val response = Unirest.delete(origin + "/api/v1/users/1")
                .header("Authorization", "Bearer invalid_token")
                .asString()
            assertEquals(401, response.status)
        }
    }

}


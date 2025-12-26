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
        fun `get all users from the database returns 200 response when users exist`() {
            // First ensure we have at least one user
            val addResponse = addUser(validName, validEmail)
            assertEquals(201, addResponse.status)

            val response = Unirest.get(origin + "/api/v1/users/")
                .header("Authorization", "Bearer $adminJwtToken")
                .asString()

            assertEquals(200, response.status)
            val retrievedUsers: ArrayList<User> = jsonToObject(response.body.toString())
            assertNotEquals(0, retrievedUsers.size)

            // Clean up
            val addedUser: User = jsonToObject(addResponse.body.toString())
            deleteUser(addedUser.id)
        }

        @Test
        fun `get all users from the database`() {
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
        fun `get user by id when user does not exist returns 404 response`() {
            val id = Integer.MIN_VALUE
            val retrieveResponse =
                Unirest.get(origin + "/api/v1/users/${id}").header("Authorization", "Bearer $adminJwtToken")
                    .asString()
            assertEquals(404, retrieveResponse.status)
        }

        @Test
        fun `get user by email when user does not exist returns 404 response`() {
            val retrieveResponse = Unirest.get(origin + "/api/v1/users/email/${nonExistingEmail}")
                .header("Authorization", "Bearer $adminJwtToken")
                .asString()
            assertEquals(404, retrieveResponse.status)
        }

        @Test
        fun `get current user returns 401 when no authorization header provided`() {
            val response = Unirest.get(origin + "/api/v1/me").asString()
            assertEquals(401, response.status)
        }

        @Test
        fun `get current user returns 401 when invalid token provided`() {
            val response = Unirest.get(origin + "/api/v1/me")
                .header("Authorization", "Bearer invalid_token")
                .asString()
            assertEquals(401, response.status)
        }

        @Test
        fun `get current user returns 401 when malformed authorization header provided`() {
            val response = Unirest.get(origin + "/api/v1/me")
                .header("Authorization", "InvalidFormat")
                .asString()
            assertEquals(401, response.status)
        }

        @Test
        fun `get user by email without authorization returns 401 response`() {
            val response = Unirest.get(origin + "/api/v1/users/email/${validEmail}").asString()
            assertEquals(401, response.status)
        }

        @Test
        fun `get user by id without authorization returns 401 response`() {
            val response = Unirest.get(origin + "/api/v1/users/1").asString()
            assertEquals(401, response.status)
        }

        @Test
        fun `getting a user by id when id exists, returns a 200 response`() {
            val addResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addResponse.body.toString())

            val retrieveResponse = retrieveUserById(addedUser.id)
            assertEquals(200, retrieveResponse.status)

            deleteUser(addedUser.id)
        }

        @Test
        fun `getting a user by email when email exists, returns a 200 response`() {
            addUser(validName, validEmail)

            val retrieveResponse = retrieveUserByEmail(validEmail)
            assertEquals(200, retrieveResponse.status)

            val retrievedUser: User = jsonToObject(retrieveResponse.body.toString())
            deleteUser(retrievedUser.id)
        }
    }

    @Nested
    inner class CreateUsers {
        @Test
        fun `add a user with correct details returns a 201 response`() {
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

        @Test
        fun `add a user without authorization returns 401 response`() {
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
        fun `updating a user when it exists, returns a 204 response`() {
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
        fun `updating user status as admin succeeds`() {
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
        fun `updating user status without admin privileges returns 403 response`() {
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
        fun `updating user status with invalid status returns 400 response`() {
            val statusUpdateResponse = Unirest.patch(origin + "/api/v1/users/1/status")
                .header("Authorization", "Bearer $adminJwtToken")
                .body("{\"status\": \"INVALID_STATUS\"}")
                .asString()
            assertEquals(400, statusUpdateResponse.status)
        }

        @Test
        fun `updating user status for non-existent user returns 404 response`() {
            val statusUpdateResponse = Unirest.patch(origin + "/api/v1/users/99999/status")
                .header("Authorization", "Bearer $adminJwtToken")
                .body("{\"status\": \"INACTIVE\"}")
                .asString()
            assert(statusUpdateResponse.status in listOf(404, 500))
        }

        @Test
        fun `updating user profile without authorization returns 401 response`() {
            val updateResponse = Unirest.patch(origin + "/api/v1/users/1")
                .body("{\"name\":\"Updated Name\"}")
                .asJson()
            assertEquals(401, updateResponse.status)
        }
    }

    @Nested
    inner class DeleteUsers {
        @Test
        fun `deleting a user when it doesn't exist, returns a 404 response`() {
            assertEquals(404, deleteUser(-1).status)
        }

        @Test
        fun `deleting a user when it exists, returns a 204 response`() {
            val addedResponse = addUser(validName, validEmail)
            val addedUser: User = jsonToObject(addedResponse.body.toString())
            assertEquals(204, deleteUser(addedUser.id).status)
            assertEquals(404, retrieveUserById(addedUser.id).status)
        }

        @Test
        fun `deleting a user without authorization returns 401 response`() {
            val response = Unirest.delete(origin + "/api/v1/users/1").asString()
            assertEquals(401, response.status)
        }

        @Test
        fun `deleting a user with invalid authorization returns 401 response`() {
            val response = Unirest.delete(origin + "/api/v1/users/1")
                .header("Authorization", "Bearer invalid_token")
                .asString()
            assertEquals(401, response.status)
        }
    }

}


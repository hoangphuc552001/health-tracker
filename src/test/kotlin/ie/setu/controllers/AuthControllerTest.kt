package ie.setu.controllers

import ie.setu.helpers.ServerContainer
import ie.setu.helpers.populateRunnerMetricTable
import ie.setu.helpers.populateUserTable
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
class AuthControllerTest {
    private val app = ServerContainer.instance
    private val origin = "http://localhost:" + app.port()
    private fun signupUser(name: String, email: String, password: String): HttpResponse<JsonNode> {
        return Unirest.post(origin + "/api/v1/auth/signup")
            .body(
                """
                {
                    "name": "$name",
                    "email": "$email",
                    "password": "$password"
                }
            """.trimIndent()
            )
            .asJson()
    }

    private fun loginUser(email: String, password: String): HttpResponse<JsonNode> {
        return Unirest.post(origin + "/api/v1/auth/login")
            .body(
                """
                {
                    "email": "$email",
                    "password": "$password"
                }
            """.trimIndent()
            )
            .asJson()
    }

    private fun logoutUser(token: String): HttpResponse<JsonNode> {
        return Unirest.post(origin + "/api/v1/auth/logout")
            .header("Authorization", "Bearer $token")
            .asJson()
    }

    @Nested
    inner class SignupTests {
        @Test
        fun `signup with valid credentials returns ok`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                val response = signupUser(
                    "Test User",
                    "test@example.com", "password123"
                )
                assertEquals(201, response.status)
            }
        }

        @Test
        fun `signup with existing email returns fail`() {
            transaction {
                populateUserTable()
                signupUser("Test User", "existing@example.com", "password123")
                val response = signupUser(
                    "Another User", "existing@example.com",
                    "password456"
                )
                assertEquals(500, response.status)
                val responseBody = jsonToObject<Map<String, Any>>(response.body.toString())
                assertEquals(false, responseBody["success"])
                assertEquals("Email already in use", responseBody["message"])
            }
        }


        @Test
        fun `signup with invalid request body`() {
            val response = Unirest.post(origin + "/api/v1/auth/signup")
                .body("invalid json")
                .asJson()
            assertEquals(400, response.status)
        }
    }

    @Nested
    inner class LoginTests {
        @Test
        fun `login with valid credentials returns ok`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                signupUser("Login Test User", "login@example.com", "password123")
                val response = loginUser("login@example.com", "password123")
                assertEquals(200, response.status)
                val responseBody = jsonToObject<Map<String, Any>>(response.body.toString())
                assertEquals(true, responseBody["success"])
            }
        }

        @Test
        fun `login with invalid cred`() {
            transaction {
                populateUserTable()
                val response = loginUser("nonexistent@example.com", "password123")
                assertEquals(401, response.status)
                val responseBody = jsonToObject<Map<String, Any>>(response.body.toString())
                assertEquals(false, responseBody["success"])
                assertEquals("Invalid credentials", responseBody["message"])
            }
        }

        @Test
        fun `login with wrong password`() {
            transaction {
                populateUserTable()
                signupUser("Wrong Password User", "wrongpass@example.com", "password123")
                val response = loginUser("wrongpass@example.com", "wrongpassword")
                assertEquals(401, response.status)
                val responseBody = jsonToObject<Map<String, Any>>(response.body.toString())
                assertEquals(false, responseBody["success"])
                assertEquals("Invalid credentials", responseBody["message"])
            }
        }

        @Test
        fun `login with inactive user`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                val signupResponse = signupUser("Inactive User", "inactive@example.com", "password123")
                assertEquals(201, signupResponse.status)
                val response = loginUser("inactive@example.com", "password123")
                assertEquals(200, response.status)
            }
        }

        @Test
        fun `login with invalid request body`() {
            val response = Unirest.post(origin + "/api/v1/auth/login")
                .body("invalid json")
                .asJson()
            assertEquals(400, response.status)
        }
    }

    @Nested
    inner class LogoutTests {
        @Test
        fun `logout test`() {
            transaction {
                populateUserTable()
                populateRunnerMetricTable()
                val signupResponse = signupUser("Logout Test User", "logout@example.com", "password123")
                assertEquals(201, signupResponse.status)
                val signupBody = jsonToObject<Map<String, Any>>(signupResponse.body.toString())
                val data = signupBody["data"] as Map<String, Any>
                val token = data["token"] as String
                val response = logoutUser(token)
                assertEquals(200, response.status)
                val responseBody = jsonToObject<Map<String, Any>>(response.body.toString())
                assertEquals(true, responseBody["success"])
            }
        }
    }
}
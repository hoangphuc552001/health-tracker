package ie.setu.mock

import ie.setu.controller.AuthController
import ie.setu.helpers.ServerContainer
import ie.setu.helpers.populateUserTable
import ie.setu.repository.AuthUserDAO
import io.javalin.http.Context
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.mindrot.jbcrypt.BCrypt
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LoginMockTest {

    @BeforeAll
    fun init() {
        ServerContainer.instance
    }

    @Test
    fun `login success returns json`() {
        transaction {
            populateUserTable()
            val dao = AuthUserDAO()
            val password = "password123"
            val hashed = BCrypt.hashpw(password, BCrypt.gensalt())
            dao.createUser("Test User", "user@example.com", hashed)
            val ctx = mock<Context>()
            val jsonBody = """{"email":"user@example.com","password":"$password"}"""
            whenever(ctx.body()).thenReturn(jsonBody)
            AuthController.login(ctx)
            verify(ctx).json(any())
        }
    }
}
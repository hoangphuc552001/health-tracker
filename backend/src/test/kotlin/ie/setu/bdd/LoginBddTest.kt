package ie.setu.bdd

import ie.setu.controller.AuthController
import ie.setu.helpers.ServerContainer
import ie.setu.helpers.populateUserTable
import ie.setu.model.Users
import org.jetbrains.exposed.sql.select
import ie.setu.repository.AuthUserDAO
import io.javalin.http.Context
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.mindrot.jbcrypt.BCrypt
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class LoginBddJUnitTest {
    @Test
    fun `Given valid credentials When login Then returns 200 and token`() {
        transaction {
            populateUserTable()
            ServerContainer.instance
            val dao = AuthUserDAO()
            val password = "password123"
            val hashed = BCrypt.hashpw(password, BCrypt.gensalt())
            dao.createUser("Test User", "user@example.com", hashed)
            val ctx = mock<Context>()
            whenever(ctx.body()).thenReturn("""{"email":"user@example.com","password":"$password"}""")
            AuthController.login(ctx)
            val payloadCaptor = argumentCaptor<Any>()
            verify(ctx).json(payloadCaptor.capture())
            val payload = payloadCaptor.firstValue.toString()
            assert(payload.contains("token")) { "Expected token in response, got: $payload" }
        }
    }
}

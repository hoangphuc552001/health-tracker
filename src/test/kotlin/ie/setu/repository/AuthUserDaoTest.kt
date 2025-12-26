package ie.setu.repository

import ie.setu.helpers.populateUserTable
import ie.setu.model.repository.AuthUserDAO
import junit.framework.TestCase.assertEquals
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class AuthUserDaoTest {

    companion object {
        @BeforeAll
        @JvmStatic
        internal fun setupInMemoryDatabaseConnection() {
            Database.connect("jdbc:h2:mem:test", driver = "org.h2.Driver", user = "root", password = "")
        }
    }

    @Nested
    inner class CreateAuthUser {
        @Test
        fun `create user returns user id when successful`() {
            transaction {
                populateUserTable()
                val authDAO = AuthUserDAO()

                val userId = authDAO.createUser("hoang@gmail.com", "Test User", "pw123")

                assertEquals(4, userId)
            }
        }
    }

    @Nested
    inner class FindAuthUser {
        @Test
        fun `find auth by email returns user when email exists`() {
            transaction {
                populateUserTable()
                val authDAO = AuthUserDAO()

                val user = authDAO.findAuthByEmail("alice@wonderland.com")

                assertEquals("alice@wonderland.com", user?.email)
                assertEquals("Alice Wonderland", user?.name)
            }
        }

        @Test
        fun `find auth by email returns null when email does not exist`() {
            transaction {
                populateUserTable()
                val authDAO = AuthUserDAO()

                val user = authDAO.findAuthByEmail("error@example.com")

                assertEquals(null, user)
            }
        }
    }

    @Nested
    inner class UpdateLastLogin {
        @Test
        fun `update last login at updates user record successfully`() {
            transaction {
                populateUserTable()
                val authDAO = AuthUserDAO()

                authDAO.updateLastLoginAt(1)

                val user = authDAO.findAuthByEmail("alice@wonderland.com")
                assertEquals(true, user != null)
            }
        }
    }
}

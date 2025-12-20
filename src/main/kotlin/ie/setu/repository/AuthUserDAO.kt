package ie.setu.model.repository

import ie.setu.model.Users
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import org.joda.time.DateTime

/**
 * Auth user record
 *
 * @property id
 * @property name
 * @property email
 * @property passwordHash
 * @property status
 * @property role
 * @constructor Create empty Auth user record
 */
data class AuthUserRecord(
    val id: Int,
    val name: String,
    val email: String,
    val passwordHash: String,
    val status: String,
    val role: String
)

/**
 * Auth user d a o
 *
 * @constructor Create empty Auth user d a o
 */
class AuthUserDAO {
    fun createUser(name: String, email: String, passwordHash: String, status: String = "ACTIVE"): Int? {
        return transaction {
            Users.insert {
                it[Users.name] = name
                it[Users.email] = email
                it[Users.passwordHash] = passwordHash
                it[Users.status] = status
                it[Users.role] = "USER"
                val now = DateTime.now()
                it[Users.createdAt] = now
                it[Users.updatedAt] = now
            } get Users.id
        }
    }

    /**
     * Find  auth by email
     *
     * @param email
     * @return
     */
    fun findAuthByEmail(email: String): AuthUserRecord? {
        return transaction {
            Users
                .selectAll()
                .where { Users.email eq email }
                .limit(1)
                .map {
                    AuthUserRecord(
                        id = it[Users.id],
                        name = it[Users.name],
                        email = it[Users.email],
                        passwordHash = it[Users.passwordHash],
                        status = it[Users.status],
                        role = it[Users.role]
                    )
                }
                .firstOrNull()
        }
    }

    /**
     * Update last login at
     *
     * @param userId
     */
    fun updateLastLoginAt(userId: Int) {
        transaction {
            Users.update({ Users.id eq userId }) {
                it[lastLoginAt] = DateTime.now()
                it[updatedAt] = DateTime.now()
            }
        }
    }
}



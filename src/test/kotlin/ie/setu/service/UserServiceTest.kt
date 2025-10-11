package ie.setu.service

import ie.setu.domain.User
import ie.setu.domain.repository.UserDAO
import ie.setu.exception.UserNotFoundException
import org.junit.Test
import org.junit.Assert.*

class UserServiceTest {

    private val userService = UserService()

    @Test
    fun `should get all users`() {
        val users = userService.getAllUsers()
        assertTrue(users.isNotEmpty())
        assertEquals(4, users.size)
    }

    @Test
    fun `should get user by valid id`() {
        val user = userService.getUserById(0)
        assertEquals("Alice", user.name)
        assertEquals("alice@wonderland.com", user.email)
    }

    @Test(expected = UserNotFoundException::class)
    fun `should throw exception when user not found by id`() {
        userService.getUserById(999)
    }

    @Test
    fun `should get user by valid email`() {
        val user = userService.getUserByEmail("bob@cat.ie")
        assertEquals("Bob", user.name)
        assertEquals(1, user.id)
    }

    @Test(expected = UserNotFoundException::class)
    fun `should throw exception when user not found by email`() {
        userService.getUserByEmail("nonexistent@example.com")
    }

    @Test
    fun `should create new user`() {
        val newUser = User(name = "Test User", email = "test@example.com")
        val createdUser = userService.createUser(newUser)
        
        assertEquals("Test User", createdUser.name)
        assertEquals("test@example.com", createdUser.email)
    }

    @Test
    fun `should update existing user`() {
        val updatedUser = User(name = "Updated Alice", email = "updated.alice@wonderland.com")
        val result = userService.updateUser(0, updatedUser)
        
        assertEquals("Updated Alice", result.name)
        assertEquals("updated.alice@wonderland.com", result.email)
    }

    @Test(expected = UserNotFoundException::class)
    fun `should throw exception when updating non-existent user`() {
        val updatedUser = User(name = "Non-existent", email = "nonexistent@example.com")
        userService.updateUser(999, updatedUser)
    }

    @Test
    fun `should delete existing user`() {
        val result = userService.deleteUser(3)
        assertTrue(result)
    }

    @Test(expected = UserNotFoundException::class)
    fun `should throw exception when deleting non-existent user`() {
        userService.deleteUser(999)
    }
}

package ie.setu.utils

import ie.setu.dto.request.UserRequestDto
import ie.setu.exception.ValidationException
import org.junit.Test
import org.junit.Assert.*

class ValidationUtilsTest {

    @Test
    fun `should validate correct user request`() {
        val userRequest = UserRequestDto(
            name = "John Doe",
            email = "john.doe@example.com"
        )
        
        ValidationUtils.validateUserRequest(userRequest)
    }

    @Test(expected = ValidationException::class)
    fun `should throw exception for blank name`() {
        val userRequest = UserRequestDto(
            name = "",
            email = "john.doe@example.com"
        )
        
        ValidationUtils.validateUserRequest(userRequest)
    }

    @Test(expected = ValidationException::class)
    fun `should throw exception for blank email`() {
        val userRequest = UserRequestDto(
            name = "John Doe",
            email = ""
        )
        
        ValidationUtils.validateUserRequest(userRequest)
    }

    @Test(expected = ValidationException::class)
    fun `should throw exception for invalid email format`() {
        val userRequest = UserRequestDto(
            name = "John Doe",
            email = "invalid-email"
        )
        
        ValidationUtils.validateUserRequest(userRequest)
    }

    @Test
    fun `should validate correct user id`() {
        val userId = ValidationUtils.validateUserId("123")
        assertEquals(123, userId)
    }

    @Test(expected = ValidationException::class)
    fun `should throw exception for invalid user id`() {
        ValidationUtils.validateUserId("abc")
    }

    @Test(expected = ValidationException::class)
    fun `should throw exception for empty user id`() {
        ValidationUtils.validateUserId("")
    }
}


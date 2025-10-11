package ie.setu.service

import ie.setu.domain.User
import ie.setu.domain.repository.UserDAO
import ie.setu.exception.UserNotFoundException
import org.slf4j.LoggerFactory

class UserService {
    
    private val userDAO = UserDAO()
    private val logger = LoggerFactory.getLogger(UserService::class.java)
    
    fun getAllUsers(): List<User> {
        logger.info("Retrieving all users")
        return userDAO.getAll()
    }
    
    fun getUserById(id: Int): User {
        logger.info("Retrieving user with id: $id")
        return userDAO.findById(id) 
            ?: throw UserNotFoundException("User with id $id not found")
    }
    
    fun getUserByEmail(email: String): User {
        logger.info("Retrieving user with email: $email")
        return userDAO.findByEmail(email) 
            ?: throw UserNotFoundException("User with email $email not found")
    }
    
    fun createUser(user: User): User {
        logger.info("Creating new user: ${user.name}")
        userDAO.save(user)
        return user
    }
    
    fun updateUser(id: Int, user: User): User {
        logger.info("Updating user with id: $id")
        try {
            userDAO.update(id, user)
            return userDAO.findById(id)!!
        } catch (e: NoSuchElementException) {
            throw UserNotFoundException("User with id $id not found")
        }
    }
    
    fun deleteUser(id: Int): Boolean {
        logger.info("Deleting user with id: $id")
        val userExists = userDAO.findById(id) != null
        if (!userExists) {
            throw UserNotFoundException("User with id $id not found")
        }
        userDAO.delete(id)
        return true
    }
}

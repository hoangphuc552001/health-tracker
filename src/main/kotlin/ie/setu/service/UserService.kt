package ie.setu.service

import ie.setu.model.User
import ie.setu.model.repository.UserRepository
import ie.setu.exception.UserNotFoundException
import org.slf4j.LoggerFactory

class UserService {
    
    private val userRepository = UserRepository()
    private val logger = LoggerFactory.getLogger(UserService::class.java)
    
    fun getAllUsers(): List<User> {
        logger.info("Retrieving all users")
        return userRepository.getAll()
    }
    
    fun getUserById(id: Int): User {
        logger.info("Retrieving user with id: $id")
        return userRepository.findById(id)
            ?: throw UserNotFoundException("User with id $id not found")
    }
    
    fun getUserByEmail(email: String): User {
        logger.info("Retrieving user with email: $email")
        return userRepository.findByEmail(email)
            ?: throw UserNotFoundException("User with email $email not found")
    }
    
    fun createUser(user: User): User {
        logger.info("Creating new user: ${user.name}")
        userRepository.save(user)
        return user
    }
    
    fun updateUser(id: Int, user: User): User {
        logger.info("Updating user with id: $id")
        try {
            userRepository.update(id, user)
            return userRepository.findById(id)!!
        } catch (e: NoSuchElementException) {
            throw UserNotFoundException("User with id $id not found")
        }
    }
    
    fun deleteUser(id: Int): Boolean {
        logger.info("Deleting user with id: $id")
        val userExists = userRepository.findById(id) != null
        if (!userExists) {
            throw UserNotFoundException("User with id $id not found")
        }
        userRepository.delete(id)
        return true
    }
}

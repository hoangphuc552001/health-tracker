package ie.setu.exception

/**
 * Exception thrown when a requested user is not found in the database.
 * 
 * This exception is typically thrown by controllers or services when attempting
 * to retrieve, update, or delete a user that does not exist.
 * 
 * @param message A descriptive message explaining why the user was not found
 */
class UserNotFoundException(message: String) : RuntimeException(message)


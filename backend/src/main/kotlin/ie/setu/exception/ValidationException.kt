package ie.setu.exception

/**
 * Exception thrown when input validation fails.
 * 
 * This exception is typically thrown by validation utilities when user input
 * does not meet the required criteria (e.g., invalid email format, blank fields).
 * 
 * @param message A descriptive message explaining the validation failure
 */
class ValidationException(message: String) : RuntimeException(message)


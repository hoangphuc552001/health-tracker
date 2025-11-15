package ie.setu.exception

/**
 * Exception thrown when a requested activity is not found in the database.
 * 
 * This exception is typically thrown by controllers or services when attempting
 * to retrieve, update, or delete an activity that does not exist.
 * 
 * @param message A descriptive message explaining why the activity was not found
 */
class ActivityNotFoundException(message: String) : RuntimeException(message)


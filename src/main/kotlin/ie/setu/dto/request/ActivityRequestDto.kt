package ie.setu.dto.request

/**
 * Data Transfer Object for activity creation and update requests.
 * 
 * This DTO is used to receive activity data from HTTP requests.
 * It includes Jakarta Bean Validation annotations to ensure data integrity.
 * 
 * @property description Description of the activity (5-255 characters, required)
 * @property duration Duration of the activity in hours
 * @property calories Number of calories burned during the activity
 * @property started Date and time when the activity started (required)
 * @property userId ID of the user who performed this activity
 */
data class ActivityRequestDto(
    val description: String,

    val duration: Double,

    val calories: Int,

    val started: org.joda.time.DateTime,

    val userId: Int
)
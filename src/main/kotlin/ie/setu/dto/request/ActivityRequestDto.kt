package ie.setu.dto.request

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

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
    @field:NotBlank(message = "Description is required")
    @field:Size(min = 5, max = 255, message = "Description must be between 5 and 255 characters")
    val description: String,

    val duration: Double,

    val calories: Int,

    @field:NotBlank(message = "Started time is required")
    val started: org.joda.time.DateTime,

    val userId: Int
)
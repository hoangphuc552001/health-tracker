package ie.setu.domain

import ie.setu.dto.request.ActivityRequestDto
import org.joda.time.DateTime

/**
 * Domain model representing a health activity in the system.
 * 
 * Activities track physical activities performed by users, including details
 * such as description, duration, calories burned, and when the activity started.
 * 
 * @property id Unique identifier for the activity
 * @property description Description of the activity (e.g., "Running", "Cycling")
 * @property duration Duration of the activity in hours
 * @property calories Number of calories burned during the activity
 * @property started Date and time when the activity started
 * @property userId ID of the user who performed this activity
 */
data class Activity (var id: Int,
                     var description:String,
                     var duration: Double,
                     var calories: Int,
                     var started: DateTime,
                     var userId: Int){
    companion object {
        /**
         * Creates an [Activity] domain object from an [ActivityRequestDto].
         * 
         * @param dto The request DTO containing activity data
         * @param id Optional activity ID (default: 0 for new activities)
         * @return A new [Activity] instance
         */
        fun fromRequestDto(dto: ActivityRequestDto, id: Int = 0): Activity {
            return Activity(
                id = id,
                description = dto.description,
                duration = dto.duration,
                calories = dto.calories,
                started = dto.started,
                userId = dto.userId
            )
        }
    }
}
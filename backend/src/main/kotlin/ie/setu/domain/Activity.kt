package ie.setu.domain

import ie.setu.dto.request.ActivityRequestDto
import org.joda.time.DateTime
import java.math.BigDecimal

/**
 * Domain model representing a health activity in the system.
 * 
 * Activities track physical activities performed by users, including comprehensive
 * details such as type, distance, pace, heart rate metrics, weather conditions,
 * location, and additional metadata stored in JSON format.
 * 
 * @property id Unique identifier for the activity
 * @property userId ID of the user who performed this activity
 * @property description Description of the activity (e.g., "Morning run", "Evening cycling")
 * @property duration Duration of the activity in minutes
 * @property calories Number of calories burned during the activity
 * @property started Date and time when the activity started
 * @property activityType Type of activity (e.g., "Running", "Cycling", "Swimming")
 * @property distanceKm Distance covered in kilometers
 * @property paceMinPerKm Average pace in minutes per kilometer
 * @property elevationGainM Elevation gain in meters
 * @property averageHeartRate Average heart rate during the activity
 * @property maxHeartRate Maximum heart rate reached during the activity
 * @property perceivedEffort Subjective effort rating (1-10)
 * @property weatherCondition Weather conditions during the activity
 * @property temperatureC Temperature in Celsius
 * @property location Location where the activity took place
 * @property routeData JSON data containing route information
 * @property splits JSON data containing split times
 * @property tags JSON array of tags/labels for the activity
 * @property notes Additional notes about the activity
 * @property createdAt Timestamp when the activity was created
 * @property updatedAt Timestamp when the activity was last updated
 */
data class Activity (
    var id: Int,
    var userId: Int,
    var description: String,
    var duration: Int,
    var calories: Int?,
    var started: DateTime,
    var activityType: String? = null,
    var distanceKm: BigDecimal? = null,
    var paceMinPerKm: BigDecimal? = null,
    var elevationGainM: Int? = null,
    var averageHeartRate: Int? = null,
    var maxHeartRate: Int? = null,
    var perceivedEffort: Int? = null,
    var weatherCondition: String? = null,
    var temperatureC: BigDecimal? = null,
    var location: String? = null,
    var routeData: String? = null,
    var splits: String? = null,
    var tags: String? = null,
    var notes: String? = null,
    var createdAt: DateTime? = null,
    var updatedAt: DateTime? = null
){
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
                userId = dto.userId,
                description = dto.description,
                duration = dto.duration,
                calories = dto.calories,
                started = dto.started,
                activityType = dto.activityType,
                distanceKm = dto.distanceKm,
                paceMinPerKm = dto.paceMinPerKm,
                elevationGainM = dto.elevationGainM,
                averageHeartRate = dto.averageHeartRate,
                maxHeartRate = dto.maxHeartRate,
                perceivedEffort = dto.perceivedEffort,
                weatherCondition = dto.weatherCondition,
                temperatureC = dto.temperatureC,
                location = dto.location,
                routeData = dto.routeData,
                splits = dto.splits,
                tags = dto.tags,
                notes = dto.notes
            )
        }
    }
}
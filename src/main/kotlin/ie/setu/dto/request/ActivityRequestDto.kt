package ie.setu.dto.request

import java.math.BigDecimal

/**
 * Data Transfer Object for activity creation and update requests.
 * 
 * This DTO is used to receive activity data from HTTP requests.
 * It includes Jakarta Bean Validation annotations to ensure data integrity.
 * 
 * @property userId ID of the user who performed this activity
 * @property description Description of the activity
 * @property duration Duration of the activity in minutes
 * @property calories Number of calories burned during the activity
 * @property started Date and time when the activity started
 * @property activityType Type of activity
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
 */
data class ActivityRequestDto(
    val userId: Int,
    val description: String,
    val duration: Int,
    val calories: Int?,
    val started: org.joda.time.DateTime,
    val activityType: String? = null,
    val distanceKm: BigDecimal? = null,
    val paceMinPerKm: BigDecimal? = null,
    val elevationGainM: Int? = null,
    val averageHeartRate: Int? = null,
    val maxHeartRate: Int? = null,
    val perceivedEffort: Int? = null,
    val weatherCondition: String? = null,
    val temperatureC: BigDecimal? = null,
    val location: String? = null,
    val routeData: String? = null,
    val splits: String? = null,
    val tags: String? = null,
    val notes: String? = null
)
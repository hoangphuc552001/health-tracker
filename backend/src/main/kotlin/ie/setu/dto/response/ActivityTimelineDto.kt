package ie.setu.dto.response

/**
 * Data Transfer Object representing an activity timeline entry.
 *
 * @property date The date of the activities
 * @property totalActivities The total number of activities on that date
 */
data class ActivityTimelineDto(
    val date: String,
    val totalActivities: Int
)
package ie.setu.domain

import ie.setu.dto.request.ActivityRequestDto
import org.joda.time.DateTime

data class Activity (var id: Int,
                     var description:String,
                     var duration: Double,
                     var calories: Int,
                     var started: DateTime,
                     var userId: Int){
    companion object {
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
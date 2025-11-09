package ie.setu.dto.request

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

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
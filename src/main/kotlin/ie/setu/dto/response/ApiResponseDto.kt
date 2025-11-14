package ie.setu.dto.response

/**
 * A generic API response DTO to standardize responses from the API.
 *
 * @param T The type of the data being returned in the response
 * @property success Indicates whether the API operation was successful
 * @property message A descriptive message about the API operation
 * @property data The actual data being returned (if any)
 * @property timestamp The time at which the response was generated
 */
data class ApiResponseDto<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        fun <T> success(data: T, message: String = "Operation successful"): ApiResponseDto<T> {
            return ApiResponseDto(success = true, message = message, data = data)
        }
        
        fun <T> error(message: String): ApiResponseDto<T> {
            return ApiResponseDto(success = false, message = message, data = null)
        }
    }
}


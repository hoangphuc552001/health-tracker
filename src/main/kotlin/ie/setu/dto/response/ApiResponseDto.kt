package ie.setu.dto.response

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


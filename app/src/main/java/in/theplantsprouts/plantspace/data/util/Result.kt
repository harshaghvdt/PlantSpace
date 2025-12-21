package `in`.theplantsprouts.plantspace.data.util

/**
 * A generic class that holds a value with its loading status
 */
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

/**
 * Extension to get data or null
 */
fun <T> Result<T>.getOrNull(): T? {
    return if (this is Result.Success) data else null
}

/**
 * Extension to check if result is success
 */
fun <T> Result<T>.isSuccess(): Boolean {
    return this is Result.Success
}

/**
 * Extension to check if result is error
 */
fun <T> Result<T>.isError(): Boolean {
    return this is Result.Error
}

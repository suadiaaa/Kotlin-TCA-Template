package com.yourapp.core.models

/**
 * Task model
 */
data class Task(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Result wrapper for operations that can fail
 */
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Result<Nothing>()
    
    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error
    
    fun getOrNull(): T? = when (this) {
        is Success -> data
        is Error -> null
    }
    
    fun getOrThrow(): T = when (this) {
        is Success -> data
        is Error -> throw cause ?: Exception(message)
    }
    
    inline fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
    }
    
    inline fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) action(data)
        return this
    }
    
    inline fun onError(action: (String, Throwable?) -> Unit): Result<T> {
        if (this is Error) action(message, cause)
        return this
    }
    
    companion object {
        fun <T> success(data: T): Result<T> = Success(data)
        fun error(message: String, cause: Throwable? = null): Result<Nothing> = Error(message, cause)
    }
}

/**
 * Extension to convert Kotlin Result to custom Result
 */
fun <T> kotlin.Result<T>.toResult(): Result<T> = fold(
    onSuccess = { Result.success(it) },
    onFailure = { Result.error(it.message ?: "Unknown error", it) }
)

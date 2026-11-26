package com.mindcorecontactsx.core.common

/**
 * Generic Result wrapper for Domain and Data operations
 */
sealed class McxResult<out T> {
    data class Success<out T>(val data: T) : McxResult<T>()
    data class Error(val exception: Throwable, val message: String? = exception.localizedMessage) : McxResult<Nothing>()
    object Loading : McxResult<Nothing>()

    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error

    fun getOrNull(): T? = (this as? Success)?.data

    fun getOrElse(onFailure: (Throwable) -> @UnsafeVariance T): T = when (this) {
        is Success -> data
        is Error -> onFailure(exception)
        is Loading -> throw IllegalStateException("Result is Loading")
    }
}

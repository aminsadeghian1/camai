package com.camai.core.common.result

sealed interface AppResult<out T> {
    data class Success<T>(val value: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

sealed interface AppError {
    data object NetworkUnavailable : AppError
    data class Http(val code: Int, val message: String? = null) : AppError
    data class Api(
        val code: String,
        val message: String? = null,
        val httpStatus: Int? = null,
    ) : AppError

    data class Serialization(val message: String? = null) : AppError
    data class Unknown(val message: String? = null) : AppError
}

fun <T> AppResult<T>.getOrNull(): T? = when (this) {
    is AppResult.Success -> value
    is AppResult.Failure -> null
}

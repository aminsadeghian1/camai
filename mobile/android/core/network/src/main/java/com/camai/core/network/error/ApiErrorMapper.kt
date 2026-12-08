package com.camai.core.network.error

import com.camai.core.common.result.AppError
import com.camai.core.common.result.AppResult
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import retrofit2.HttpException

object ApiErrorMapper {
    fun fromLesanError(body: JsonElement?, httpStatus: Int): AppError {
        val message = ((body as? JsonObject)?.get("message") as? JsonPrimitive)?.content
            ?: return AppError.Http(code = httpStatus)

        val separator = message.indexOf(':')
        return if (separator > 0) {
            AppError.Api(
                code = message.substring(0, separator).trim(),
                message = message.substring(separator + 1).trim(),
                httpStatus = httpStatus,
            )
        } else {
            AppError.Api(
                code = "INTERNAL",
                message = message,
                httpStatus = httpStatus,
            )
        }
    }

    fun map(throwable: Throwable): AppError = when (throwable) {
        is HttpException -> AppError.Http(
            code = throwable.code(),
            message = throwable.message(),
        )

        is SerializationException -> AppError.Serialization(throwable.message)
        is IOException -> AppError.NetworkUnavailable
        else -> AppError.Unknown(throwable.message)
    }
}

suspend fun <T> safeApiCall(block: suspend () -> T): AppResult<T> = try {
    AppResult.Success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (throwable: Throwable) {
    AppResult.Failure(ApiErrorMapper.map(throwable))
}

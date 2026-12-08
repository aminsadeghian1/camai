package com.camai.core.network.lesan

import com.camai.core.common.result.AppError
import com.camai.core.common.result.AppResult
import com.camai.core.network.error.ApiErrorMapper
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

class LesanClient internal constructor(
    private val api: LesanApi,
    private val json: Json,
) {
    suspend fun <T> execute(
        request: LesanRequest,
        serializer: KSerializer<T>,
        token: String? = null,
    ): AppResult<T> = try {
        val response = api.post(
            request = request,
            authorization = token?.let { "Bearer $it" },
            actKey = "${request.model}.${request.act}",
        )
        val envelope = response.body()
            ?: response.errorBody()?.string()?.let { raw ->
                runCatching {
                    json.decodeFromString(LesanEnvelope.serializer(), raw)
                }.getOrNull()
            }

        if (envelope == null) {
            AppResult.Failure(
                if (response.isSuccessful) {
                    AppError.Serialization("Lesan response body is missing")
                } else {
                    AppError.Http(code = response.code(), message = response.message())
                },
            )
        } else {
            val body = envelope.body
            when {
                !envelope.success -> AppResult.Failure(
                    ApiErrorMapper.fromLesanError(body, response.code()),
                )

                body == null -> AppResult.Failure(
                    AppError.Serialization("Lesan success body is missing"),
                )

                else -> AppResult.Success(
                    json.decodeFromJsonElement(serializer, body),
                )
            }
        }
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (throwable: Throwable) {
        AppResult.Failure(ApiErrorMapper.map(throwable))
    }
}

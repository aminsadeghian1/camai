package com.camai.core.network

import com.camai.core.network.logging.RedactingHttpLogger
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object NetworkClientFactory {

    fun createJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    fun createOkHttpClient(
        debug: Boolean,
        logSink: (String) -> Unit = {},
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(
            RedactingHttpLogger(
                enabled = debug,
                sink = logSink,
            ),
        )
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .callTimeout(60, TimeUnit.SECONDS)
        .build()

    fun createRetrofit(
        baseUrl: String,
        client: OkHttpClient,
        json: Json,
    ): Retrofit {
        require(baseUrl.endsWith("/")) {
            "Retrofit base URL must end with '/': $baseUrl"
        }

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(
                json.asConverterFactory("application/json".toMediaType()),
            )
            .build()
    }
}

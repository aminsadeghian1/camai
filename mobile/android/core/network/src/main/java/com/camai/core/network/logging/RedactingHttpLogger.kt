package com.camai.core.network.logging

import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Debug-only HTTP logger that emits only the method, origin, status and timing.
 *
 * It never reads headers, bodies or query parameters, so access tokens,
 * passwords, cookies, signed-URL parameters and storage keys cannot reach
 * logcat. The sink defaults to a no-op, so logging fails closed.
 */
internal class RedactingHttpLogger(
    private val enabled: Boolean,
    private val sink: (String) -> Unit = {},
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!enabled) return chain.proceed(request)

        val origin = origin(request.url)
        val startedAtNanos = System.nanoTime()
        sink("--> ${request.method} $origin")

        val response = chain.proceed(request)
        val elapsedMs = (System.nanoTime() - startedAtNanos) / NANOS_PER_MILLI
        sink("<-- ${response.code} $origin (${elapsedMs}ms)")
        return response
    }

    private fun origin(url: HttpUrl): String = "${url.scheme}://${url.host}"

    private companion object {
        const val NANOS_PER_MILLI = 1_000_000L
    }
}

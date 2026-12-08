package com.camai.core.network.auth

import javax.inject.Inject
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor @Inject constructor(
    private val tokenStore: TokenStore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.header(AUTHORIZATION) != null) {
            return chain.proceed(request)
        }

        val actKey = request.tag(String::class.java)
        if (actKey == null || !AuthPolicy.requiresAccessToken(actKey)) {
            return chain.proceed(request)
        }

        val accessToken = tokenStore.read()?.accessToken
            ?: return chain.proceed(request)

        return chain.proceed(
            request.newBuilder()
                .header(AUTHORIZATION, "Bearer $accessToken")
                .build(),
        )
    }

    companion object {
        const val AUTHORIZATION = "Authorization"
    }
}

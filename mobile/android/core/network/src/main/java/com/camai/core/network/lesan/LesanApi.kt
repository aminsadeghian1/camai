package com.camai.core.network.lesan

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Tag

internal interface LesanApi {
    @POST("lesan")
    suspend fun post(
        @Body request: LesanRequest,
        @Header("Authorization") authorization: String?,
        @Tag actKey: String,
    ): Response<LesanEnvelope>
}

package com.camai.data.auth

import com.camai.core.common.result.AppResult
import com.camai.core.network.lesan.LesanClient
import com.camai.core.network.lesan.LesanDetails
import com.camai.core.network.lesan.LesanRequest
import javax.inject.Inject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class LesanAuthRemote @Inject constructor(
    private val lesanClient: LesanClient,
) : AuthRemote {

    override suspend fun login(
        email: String,
        password: String,
    ): AppResult<LoginResponseDto> = lesanClient.execute(
        request = LesanRequest(
            model = "user",
            act = "login",
            details = LesanDetails(
                set = buildJsonObject {
                    put("email", JsonPrimitive(email))
                    put("password", JsonPrimitive(password))
                },
            ),
        ),
        serializer = LoginResponseDto.serializer(),
    )

    override suspend fun register(
        displayName: String,
        email: String,
        password: String,
    ): AppResult<RegisterResponseDto> = lesanClient.execute(
        request = LesanRequest(
            model = "user",
            act = "register",
            details = LesanDetails(
                set = buildJsonObject {
                    put("displayName", JsonPrimitive(displayName))
                    put("email", JsonPrimitive(email))
                    put("password", JsonPrimitive(password))
                },
                get = buildJsonObject {
                    put("_id", JsonPrimitive(1))
                    put("displayName", JsonPrimitive(1))
                    put("email", JsonPrimitive(1))
                    put("roles", JsonPrimitive(1))
                },
            ),
        ),
        serializer = RegisterResponseDto.serializer(),
    )

    override suspend fun forgotPassword(
        email: String,
    ): AppResult<SimpleSuccessDto> = lesanClient.execute(
        request = LesanRequest(
            model = "user",
            act = "forgotPassword",
            details = LesanDetails(
                set = buildJsonObject { put("email", JsonPrimitive(email)) },
            ),
        ),
        serializer = SimpleSuccessDto.serializer(),
    )

    override suspend fun resetPassword(
        token: String,
        password: String,
    ): AppResult<SimpleSuccessDto> = lesanClient.execute(
        request = LesanRequest(
            model = "user",
            act = "resetPassword",
            details = LesanDetails(
                set = buildJsonObject {
                    put("token", JsonPrimitive(token))
                    put("password", JsonPrimitive(password))
                },
            ),
        ),
        serializer = SimpleSuccessDto.serializer(),
    )

    override suspend fun logout(
        activeRoleId: String,
        refreshToken: String,
    ): AppResult<SimpleSuccessDto> = lesanClient.execute(
        request = LesanRequest(
            model = "session",
            act = "logout",
            details = LesanDetails(
                set = buildJsonObject {
                    put("activeRoleId", JsonPrimitive(activeRoleId))
                    put("refreshToken", JsonPrimitive(refreshToken))
                },
                get = buildJsonObject {
                    put("success", JsonPrimitive(1))
                },
            ),
        ),
        serializer = SimpleSuccessDto.serializer(),
    )
}

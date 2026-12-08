package com.camai.core.network.auth

import com.camai.core.network.lesan.LesanEnvelope
import java.io.IOException
import javax.inject.Inject
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator @Inject constructor(
    private val tokenStore: TokenStore,
    private val refreshClient: OkHttpClient,
    private val baseUrl: String,
    private val json: Json,
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val request = response.request
        val actKey = request.tag(String::class.java) ?: return null
        if (!AuthPolicy.requiresAccessToken(actKey)) return null
        if (request.header(RETRY_HEADER) != null) return null

        val failedToken = request.header(AuthInterceptor.AUTHORIZATION)
            ?.removePrefix("Bearer ")

        synchronized(lock) {
            val current = tokenStore.read()
            if (current == null) {
                tokenStore.clear()
                return null
            }

            if (current.accessToken != failedToken) {
                return request.withAccessToken(current.accessToken)
            }

            return when (val outcome = refresh(current)) {
                is RefreshOutcome.Rotated -> {
                    tokenStore.write(outcome.session)
                    request.withAccessToken(outcome.session.accessToken)
                }

                RefreshOutcome.Rejected -> {
                    tokenStore.clear()
                    null
                }

                RefreshOutcome.Unavailable -> null
            }
        }
    }

    private fun refresh(session: StoredSession): RefreshOutcome {
        val payload = buildJsonObject {
            put("service", "main")
            put("model", "session")
            put("act", "refresh")
            putJsonObject("details") {
                putJsonObject("set") {
                    put("refreshToken", session.refreshToken)
                }
            }
        }

        val request = Request.Builder()
            .url(baseUrl + REFRESH_PATH)
            .post(
                json.encodeToString(
                    kotlinx.serialization.json.JsonObject.serializer(),
                    payload,
                ).toRequestBody(JSON_MEDIA_TYPE),
            )
            .build()

        val raw = try {
            refreshClient.newCall(request).execute().use { response ->
                response.body?.string()
            }
        } catch (_: IOException) {
            return RefreshOutcome.Unavailable
        }

        if (raw == null) return RefreshOutcome.Unavailable

        val envelope = runCatching {
            json.decodeFromString(LesanEnvelope.serializer(), raw)
        }.getOrNull() ?: return RefreshOutcome.Unavailable

        if (!envelope.success || envelope.body == null) {
            return RefreshOutcome.Rejected
        }

        val body = runCatching {
            json.decodeFromJsonElement(RefreshBody.serializer(), envelope.body)
        }.getOrNull() ?: return RefreshOutcome.Rejected

        if (body.token.isBlank() || body.refreshToken.isBlank()) {
            return RefreshOutcome.Rejected
        }

        val user = body.user
        return RefreshOutcome.Rotated(
            StoredSession(
                accessToken = body.token,
                refreshToken = body.refreshToken,
                userId = user?.id ?: session.userId,
                displayName = user?.displayName ?: session.displayName,
                email = user?.email ?: session.email,
                activeRoleId = user?.roles?.firstOrNull()?.roleId
                    ?: session.activeRoleId,
            ),
        )
    }

    private sealed interface RefreshOutcome {
        data class Rotated(val session: StoredSession) : RefreshOutcome
        data object Rejected : RefreshOutcome
        data object Unavailable : RefreshOutcome
    }

    private fun Request.withAccessToken(accessToken: String): Request = newBuilder()
        .header(AuthInterceptor.AUTHORIZATION, "Bearer $accessToken")
        .header(RETRY_HEADER, "1")
        .build()

    @Serializable
    private data class RefreshBody(
        val token: String,
        val refreshToken: String,
        val user: RefreshUser? = null,
    )

    @Serializable
    private data class RefreshUser(
        @SerialName("_id") val id: String,
        val displayName: String = "",
        val email: String = "",
        val roles: List<RefreshRole> = emptyList(),
    )

    @Serializable
    private data class RefreshRole(val roleId: String)

    private companion object {
        const val RETRY_HEADER = "X-Camai-Auth-Retry"
        const val REFRESH_PATH = "lesan"
        val JSON_MEDIA_TYPE = "application/json".toMediaType()
    }
}

package com.camai.core.network.auth

import java.util.concurrent.atomic.AtomicInteger
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TokenAuthenticatorTest {

    private lateinit var server: MockWebServer
    private lateinit var store: FakeTokenStore
    private lateinit var client: OkHttpClient
    private val refreshCalls = AtomicInteger(0)

    private val rotatedEnvelope = """
        {"success":true,"body":{"token":"access-2","refreshToken":"refresh-2",
        "user":{"_id":"user-1","displayName":"Ava","email":"ava@example.com",
        "roles":[{"roleId":"role-1"}]}}}
    """.trimIndent()

    @Before
    fun setUp() {
        refreshCalls.set(0)
        server = MockWebServer().apply {
            dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    val body = request.body.readUtf8()
                    return when {
                        body.contains("\"act\":\"refresh\"") -> {
                            refreshCalls.incrementAndGet()
                            MockResponse().setResponseCode(200).setBody(rotatedEnvelope)
                        }

                        request.getHeader("X-Camai-Auth-Retry") != null ->
                            MockResponse().setResponseCode(200)
                                .setBody("""{"success":true,"body":{}}""")

                        else -> MockResponse().setResponseCode(401)
                            .setBody("""{"success":false,"body":{"message":"UNAUTHORIZED: expired"}}""")
                    }
                }
            }
            start()
        }
        store = FakeTokenStore(
            StoredSession(
                accessToken = "access-1",
                refreshToken = "refresh-1",
                userId = "user-1",
                displayName = "Ava",
                email = "ava@example.com",
                activeRoleId = "role-1",
            ),
        )
        client = OkHttpClient.Builder()
            .authenticator(
                TokenAuthenticator(
                    tokenStore = store,
                    refreshClient = OkHttpClient(),
                    baseUrl = server.url("/").toString(),
                    json = Json { ignoreUnknownKeys = true },
                ),
            )
            .build()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `refreshes once and retries with the rotated token`() {
        val response = call("user.getMe")

        assertEquals(200, response.code)
        assertEquals(1, refreshCalls.get())
        assertEquals("access-2", store.read()?.accessToken)
        assertEquals("refresh-2", store.read()?.refreshToken)
        response.close()
    }

    @Test
    fun `reuses a token refreshed by another caller`() {
        store.write(
            StoredSession(
                accessToken = "access-2",
                refreshToken = "refresh-2",
                userId = "user-1",
                displayName = "Ava",
                email = "ava@example.com",
                activeRoleId = "role-1",
            ),
        )

        val response = call("user.getMe", accessToken = "access-1")

        assertEquals(200, response.code)
        assertEquals(0, refreshCalls.get())
        response.close()
    }

    @Test
    fun `clears the session when refresh fails`() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse =
                MockResponse().setResponseCode(401)
                    .setBody("""{"success":false,"body":{"message":"UNAUTHORIZED: reuse"}}""")
        }

        val response = call("user.getMe")

        assertEquals(401, response.code)
        assertNull(store.read())
        response.close()
    }

    @Test
    fun `keeps the session when refresh is unreachable`() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val body = request.body.readUtf8()
                return if (body.contains("\"act\":\"refresh\"")) {
                    MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START)
                } else {
                    MockResponse().setResponseCode(401)
                        .setBody("""{"success":false,"body":{"message":"UNAUTHORIZED: expired"}}""")
                }
            }
        }

        val response = call("user.getMe")

        assertEquals(401, response.code)
        assertEquals("access-1", store.read()?.accessToken)
        response.close()
    }

    @Test
    fun `does not refresh public acts`() {
        val response = call("user.login")

        assertEquals(401, response.code)
        assertEquals(0, refreshCalls.get())
        response.close()
    }

    @Test
    fun `does not loop after one retry`() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val body = request.body.readUtf8()
                return if (body.contains("\"act\":\"refresh\"")) {
                    refreshCalls.incrementAndGet()
                    MockResponse().setResponseCode(200).setBody(rotatedEnvelope)
                } else {
                    MockResponse().setResponseCode(401)
                        .setBody("""{"success":false,"body":{"message":"UNAUTHORIZED: expired"}}""")
                }
            }
        }

        val response = call("user.getMe")

        assertEquals(401, response.code)
        assertEquals(1, refreshCalls.get())
        assertTrue(store.read() != null)
        response.close()
    }

    private fun call(
        actKey: String,
        accessToken: String = "access-1",
    ) = client.newCall(
        Request.Builder()
            .url(server.url("/lesan"))
            .header("Authorization", "Bearer $accessToken")
            .tag(String::class.java, actKey)
            .build(),
    ).execute()
}

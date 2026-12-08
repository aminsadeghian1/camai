package com.camai.core.network.auth

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AuthInterceptorTest {

    private lateinit var server: MockWebServer
    private lateinit var store: FakeTokenStore
    private lateinit var client: OkHttpClient

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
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
            .addInterceptor(AuthInterceptor(store))
            .build()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `adds bearer token to protected acts`() {
        server.enqueue(MockResponse().setResponseCode(200).setBody("{}"))

        client.newCall(
            Request.Builder()
                .url(server.url("/lesan"))
                .tag(String::class.java, "user.getMe")
                .build(),
        ).execute().close()

        assertEquals(
            "Bearer access-1",
            server.takeRequest().getHeader("Authorization"),
        )
    }

    @Test
    fun `does not add bearer token to public acts`() {
        server.enqueue(MockResponse().setResponseCode(200).setBody("{}"))

        client.newCall(
            Request.Builder()
                .url(server.url("/lesan"))
                .tag(String::class.java, "user.login")
                .build(),
        ).execute().close()

        assertNull(server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun `keeps an explicit authorization header`() {
        server.enqueue(MockResponse().setResponseCode(200).setBody("{}"))

        client.newCall(
            Request.Builder()
                .url(server.url("/lesan"))
                .tag(String::class.java, "user.getMe")
                .header("Authorization", "Bearer explicit")
                .build(),
        ).execute().close()

        assertEquals(
            "Bearer explicit",
            server.takeRequest().getHeader("Authorization"),
        )
    }

    @Test
    fun `leaves untagged requests untouched`() {
        server.enqueue(MockResponse().setResponseCode(200).setBody("{}"))

        client.newCall(Request.Builder().url(server.url("/lesan")).build())
            .execute()
            .close()

        assertNull(server.takeRequest().getHeader("Authorization"))
    }
}

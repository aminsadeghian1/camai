package com.camai.core.network

import com.camai.core.common.result.AppError
import com.camai.core.common.result.AppResult
import com.camai.core.network.error.safeApiCall
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.http.GET

class NetworkFoundationTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `decodes a successful json response`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("""{"ok":true}"""),
        )

        val response = testApi().ping()

        assertTrue(response.ok)
    }

    @Test
    fun `maps http failures to app errors`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(500)
                .setBody("server failure"),
        )

        val result = safeApiCall { testApi().ping() }

        assertTrue(result is AppResult.Failure)
        val error = (result as AppResult.Failure).error
        assertTrue(error is AppError.Http)
        assertEquals(500, (error as AppError.Http).code)
    }

    private fun testApi(): TestApi {
        val retrofit = NetworkClientFactory.createRetrofit(
            baseUrl = server.url("/").toString(),
            client = NetworkClientFactory.createOkHttpClient(debug = false),
            json = NetworkClientFactory.createJson(),
        )

        return retrofit.create(TestApi::class.java)
    }
}

private interface TestApi {
    @GET("ping")
    suspend fun ping(): PingResponse
}

@Serializable
private data class PingResponse(val ok: Boolean)

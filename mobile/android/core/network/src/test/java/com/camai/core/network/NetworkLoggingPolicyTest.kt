package com.camai.core.network

import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

class NetworkLoggingPolicyTest {

    private lateinit var server: MockWebServer
    private val captured = CopyOnWriteArrayList<String>()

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
    fun `debug logging never leaks headers bodies signed queries or storage keys`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("""{"ok":true,"echo":"response-body-secret"}"""),
        )

        val client = NetworkClientFactory.createOkHttpClient(
            debug = true,
            logSink = { captured += it },
        )
        val api = retrofit(client).create(LeakTestApi::class.java)

        api.login(
            authorization = "Bearer access-token-secret",
            token = "refresh-token-secret",
            signature = "signed-url-signature-secret",
            body = LeakLoginBody(password = "user-password-secret"),
        )

        val log = captured.joinToString("\n")
        assertTrue("expected safe log summaries, got: $log", captured.isNotEmpty())
        assertTrue("expected method in log, got: $log", log.contains("POST"))
        assertTrue("expected status in log, got: $log", log.contains("200"))

        listOf(
            "access-token-secret",
            "refresh-token-secret",
            "signed-url-signature-secret",
            "user-password-secret",
            "response-body-secret",
            "storage-key-secret",
        ).forEach { secret ->
            assertFalse("log leaked '$secret': $log", log.contains(secret))
        }
    }

    @Test
    fun `logging is silent when debug is disabled`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("""{"ok":true}"""),
        )

        val client = NetworkClientFactory.createOkHttpClient(
            debug = false,
            logSink = { captured += it },
        )
        val api = retrofit(client).create(LeakTestApi::class.java)

        api.login(
            authorization = "Bearer access-token-secret",
            token = "refresh-token-secret",
            signature = "signed-url-signature-secret",
            body = LeakLoginBody(password = "user-password-secret"),
        )

        assertTrue("expected no logs, got: $captured", captured.isEmpty())
    }

    private fun retrofit(client: OkHttpClient): Retrofit =
        NetworkClientFactory.createRetrofit(
            baseUrl = server.url("/").toString(),
            client = client,
            json = NetworkClientFactory.createJson(),
        )
}

private interface LeakTestApi {
    @POST("media/storage-key-secret")
    suspend fun login(
        @Header("Authorization") authorization: String,
        @Header("token") token: String,
        @Query("X-Amz-Signature") signature: String,
        @Body body: LeakLoginBody,
    ): LeakResponse
}

@Serializable
private data class LeakLoginBody(val password: String)

@Serializable
private data class LeakResponse(
    val ok: Boolean,
    val echo: String? = null,
)

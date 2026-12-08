package com.camai.core.network.lesan

import com.camai.core.common.result.AppError
import com.camai.core.common.result.AppResult
import com.camai.core.network.NetworkClientFactory
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit

class LesanClientTest {

    private lateinit var server: MockWebServer
    private lateinit var client: LesanClient
    private val json = NetworkClientFactory.createJson()

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        client = LesanClient(
            api = retrofit().create(LesanApi::class.java),
            json = json,
        )
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `posts the lesan envelope with service model act and details`() = runTest {
        server.enqueue(response(200, """{"success":true,"body":{"ok":true}}"""))

        val request = LesanRequest(
            model = "user",
            act = "getMe",
            details = LesanDetails(
                set = buildJsonObject { put("activeRoleId", "role-1") },
                get = buildJsonObject { put("_id", 1) },
            ),
        )

        val result = client.execute(request, PingResponse.serializer())

        assertTrue(result is AppResult.Success)
        assertTrue((result as AppResult.Success).value.ok)

        val recorded = server.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/lesan", recorded.path)

        val body = json.parseToJsonElement(recorded.body.readUtf8()).jsonObject
        assertEquals("main", body.getValue("service").jsonPrimitive.content)
        assertEquals("user", body.getValue("model").jsonPrimitive.content)
        assertEquals("getMe", body.getValue("act").jsonPrimitive.content)

        val details = body.getValue("details").jsonObject
        assertEquals(
            "role-1",
            details.getValue("set").jsonObject.getValue("activeRoleId").jsonPrimitive.content,
        )
        assertEquals(
            "1",
            details.getValue("get").jsonObject.getValue("_id").jsonPrimitive.content,
        )
    }

    @Test
    fun `sends the access token as a bearer authorization header`() = runTest {
        server.enqueue(response(200, """{"success":true,"body":{"ok":true}}"""))

        client.execute(
            request = LesanRequest(model = "user", act = "getMe"),
            serializer = PingResponse.serializer(),
            token = "access-token",
        )

        assertEquals("Bearer access-token", server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun `maps a stable unauthorized code and removes the code prefix from the message`() = runTest {
        server.enqueue(
            response(
                401,
                """{"success":false,"body":{"message":"UNAUTHORIZED: Invalid email or password"}}""",
            ),
        )

        val result = client.execute(
            request = LesanRequest(model = "user", act = "login"),
            serializer = PingResponse.serializer(),
        )

        val error = (result as AppResult.Failure).error as AppError.Api
        assertEquals("UNAUTHORIZED", error.code)
        assertEquals("Invalid email or password", error.message)
        assertEquals(401, error.httpStatus)
    }

    @Test
    fun `keeps media upload failure distinct from other failures`() = runTest {
        server.enqueue(
            response(
                400,
                """{"success":false,"body":{"message":"MEDIA_UPLOAD_FAILED: Upload failed"}}""",
            ),
        )

        val result = client.execute(
            request = LesanRequest(model = "file", act = "completeUpload"),
            serializer = PingResponse.serializer(),
        )

        val error = (result as AppResult.Failure).error as AppError.Api
        assertEquals("MEDIA_UPLOAD_FAILED", error.code)
        assertEquals(400, error.httpStatus)
    }

    @Test
    fun `maps a success envelope without a body to a serialization error`() = runTest {
        server.enqueue(response(200, """{"success":true}"""))

        val result = client.execute(
            request = LesanRequest(model = "user", act = "getMe"),
            serializer = PingResponse.serializer(),
        )

        assertTrue((result as AppResult.Failure).error is AppError.Serialization)
    }

    @Test
    fun `maps a failure envelope without a message to an http error`() = runTest {
        server.enqueue(response(500, """{"success":false,"body":{}}"""))

        val result = client.execute(
            request = LesanRequest(model = "user", act = "getMe"),
            serializer = PingResponse.serializer(),
        )

        val error = (result as AppResult.Failure).error as AppError.Http
        assertEquals(500, error.code)
    }

    @Test
    fun `maps a non-envelope error body to an http error`() = runTest {
        server.enqueue(response(502, "<html>bad gateway</html>"))

        val result = client.execute(
            request = LesanRequest(model = "user", act = "getMe"),
            serializer = PingResponse.serializer(),
        )

        val error = (result as AppResult.Failure).error as AppError.Http
        assertEquals(502, error.code)
    }

    private fun retrofit(): Retrofit =
        NetworkClientFactory.createRetrofit(
            baseUrl = server.url("/").toString(),
            client = NetworkClientFactory.createOkHttpClient(debug = false),
            json = json,
        )

    private fun response(code: Int, body: String): MockResponse =
        MockResponse()
            .setResponseCode(code)
            .addHeader("Content-Type", "application/json")
            .setBody(body)
}

@Serializable
private data class PingResponse(val ok: Boolean)

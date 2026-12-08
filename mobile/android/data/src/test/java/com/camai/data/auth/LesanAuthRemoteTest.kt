package com.camai.data.auth

import com.camai.core.common.result.AppResult
import com.camai.core.network.lesan.LesanClient
import com.camai.core.network.lesan.LesanRequest
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LesanAuthRemoteTest {

    private val client = mockk<LesanClient>()
    private val request = slot<LesanRequest>()

    @Test
    fun `register sends the projection the backend requires`() = runTest {
        coEvery {
            client.execute(capture(request), any<KSerializer<RegisterResponseDto>>(), any())
        } returns AppResult.Success(
            RegisterResponseDto(id = "user-1", displayName = "Amin", email = "a@b.co"),
        )

        val result = LesanAuthRemote(client).register(
            displayName = "Amin",
            email = "a@b.co",
            password = "password123",
        )

        assertTrue(result is AppResult.Success)
        val body = request.captured
        assertEquals("user", body.model)
        assertEquals("register", body.act)
        val projection = requireNotNull(body.details.get)
        assertEquals(1, requireNotNull(projection["_id"]).jsonPrimitive.int)
        assertEquals(1, requireNotNull(projection["displayName"]).jsonPrimitive.int)
        assertEquals(1, requireNotNull(projection["email"]).jsonPrimitive.int)
        assertEquals(1, requireNotNull(projection["roles"]).jsonPrimitive.int)
    }

    @Test
    fun `login sends credentials without a projection`() = runTest {
        coEvery {
            client.execute(capture(request), any<KSerializer<LoginResponseDto>>(), any())
        } returns AppResult.Success(
            LoginResponseDto(
                token = "access",
                refreshToken = "refresh",
                user = AuthUserDto(id = "user-1", displayName = "Amin", email = "a@b.co"),
            ),
        )

        LesanAuthRemote(client).login(email = "a@b.co", password = "password123")

        val body = request.captured
        assertEquals("login", body.act)
        assertEquals("a@b.co", requireNotNull(body.details.set)["email"]?.jsonPrimitive?.content)
        assertNull(body.details.get)
    }

    @Test
    fun `logout requests the success projection`() = runTest {
        coEvery {
            client.execute(capture(request), any<KSerializer<SimpleSuccessDto>>(), any())
        } returns AppResult.Success(SimpleSuccessDto(success = 1))

        LesanAuthRemote(client).logout(activeRoleId = "role-1", refreshToken = "refresh")

        val body = request.captured
        assertEquals("session", body.model)
        assertEquals("logout", body.act)
        assertEquals(
            "role-1",
            requireNotNull(body.details.set)["activeRoleId"]?.jsonPrimitive?.content,
        )
        assertNotNull(body.details.get)
        assertEquals(
            1,
            requireNotNull(requireNotNull(body.details.get)["success"]).jsonPrimitive.int,
        )
    }
}

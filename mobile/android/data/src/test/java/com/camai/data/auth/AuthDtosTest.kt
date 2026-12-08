package com.camai.data.auth

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthDtosTest {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Test
    fun `decodes a login response`() {
        val raw = """
            {"token":"access","refreshToken":"session-id.secret",
            "user":{"_id":"64b000000000000000000001","displayName":"Ava",
            "email":"ava@example.com","mobile":null,"is_verified":false,
            "status":"active","roles":[{"roleId":"role-1","name":"Learner"}],
            "settings":{"language":"en"},"createdAt":"2026-11-22T10:00:00.000Z"}}
        """.trimIndent()

        val decoded = json.decodeFromString(LoginResponseDto.serializer(), raw)

        assertEquals("access", decoded.token)
        assertEquals("session-id.secret", decoded.refreshToken)
        assertEquals("64b000000000000000000001", decoded.user.id)
        assertEquals("role-1", decoded.user.roles.single().roleId)
    }

    @Test
    fun `decodes a register response without a session`() {
        val raw = """
            {"_id":"64b000000000000000000001","displayName":"Ava",
            "email":"ava@example.com","roles":[{"roleId":"role-1","name":"Learner"}]}
        """.trimIndent()

        val decoded = json.decodeFromString(RegisterResponseDto.serializer(), raw)

        assertEquals("64b000000000000000000001", decoded.id)
        assertEquals("Ava", decoded.displayName)
    }

    @Test
    fun `decodes a success flag`() {
        val decoded = json.decodeFromString(SimpleSuccessDto.serializer(), """{"success":1}""")

        assertEquals(1, decoded.success)
    }
}

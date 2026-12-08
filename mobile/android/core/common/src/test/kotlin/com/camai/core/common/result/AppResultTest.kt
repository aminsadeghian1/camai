package com.camai.core.common.result

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppResultTest {

    @Test
    fun `success exposes value`() {
        val result: AppResult<String> = AppResult.Success("camai")

        assertEquals("camai", result.getOrNull())
    }

    @Test
    fun `failure exposes no value`() {
        val result: AppResult<String> = AppResult.Failure(AppError.NetworkUnavailable)

        assertNull(result.getOrNull())
    }

    @Test
    fun `http error keeps code and message`() {
        val error = AppError.Http(code = 401, message = "Unauthorized")

        assertEquals(401, error.code)
        assertEquals("Unauthorized", error.message)
    }
}

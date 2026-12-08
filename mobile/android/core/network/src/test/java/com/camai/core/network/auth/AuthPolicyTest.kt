package com.camai.core.network.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthPolicyTest {

    @Test
    fun `public acts never require an access token`() {
        listOf(
            "user.register",
            "user.login",
            "user.forgotPassword",
            "user.resetPassword",
            "session.refresh",
        ).forEach { act ->
            assertFalse(act, AuthPolicy.requiresAccessToken(act))
        }
    }

    @Test
    fun `protected acts require an access token`() {
        listOf(
            "user.getMe",
            "session.logout",
            "user.dashboardStatistic",
            "lesson.get",
        ).forEach { act ->
            assertTrue(act, AuthPolicy.requiresAccessToken(act))
        }
    }
}

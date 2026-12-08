package com.camai.android.testing

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.camai.core.network.auth.StoredSession
import com.camai.core.network.auth.TokenStore
import com.camai.data.testing.SessionEntryPoint
import dagger.hilt.android.EntryPointAccessors
import org.junit.rules.ExternalResource

/**
 * Seeds the app's session store before an instrumentation test launches the activity and
 * clears it afterwards, so tests are independent of whatever session the device last held.
 *
 * Pass [authenticated] to start inside the app shell, or `null` to start at the auth gate.
 */
class SessionRule(private val session: StoredSession?) : ExternalResource() {

    override fun before() {
        val store = tokenStore()
        if (session == null) {
            store.clear()
        } else {
            store.write(session)
        }
    }

    override fun after() {
        tokenStore().clear()
    }

    private fun tokenStore(): TokenStore {
        val app = ApplicationProvider.getApplicationContext<Context>()
        return EntryPointAccessors.fromApplication(app, SessionEntryPoint::class.java).tokenStore()
    }

    companion object {
        val authenticated = StoredSession(
            accessToken = "test-access-token",
            refreshToken = "test-refresh-token",
            userId = "test-user",
            displayName = "Test Learner",
            email = "test@example.com",
            activeRoleId = "test-role",
        )
    }
}

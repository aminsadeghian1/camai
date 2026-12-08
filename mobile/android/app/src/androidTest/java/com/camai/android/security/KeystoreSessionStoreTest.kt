package com.camai.android.security

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.camai.core.network.auth.StoredSession
import com.camai.data.auth.KeystoreSessionStore
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KeystoreSessionStoreTest {

    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    private val session = StoredSession(
        accessToken = "access-1",
        refreshToken = "refresh-1",
        userId = "user-1",
        displayName = "Ava",
        email = "ava@example.com",
        activeRoleId = "role-1",
    )

    @Before
    fun setUp() {
        KeystoreSessionStore(context).clear()
    }

    @After
    fun tearDown() {
        KeystoreSessionStore(context).clear()
    }

    @Test
    fun keystoreRoundTripSurvivesANewStoreInstance() {
        KeystoreSessionStore(context).write(session)

        val restored = KeystoreSessionStore(context).read()

        assertEquals(session, restored)
    }

    @Test
    fun clearRemovesTheEncryptedFile() {
        val store = KeystoreSessionStore(context)
        store.write(session)

        store.clear()

        assertNull(KeystoreSessionStore(context).read())
        assertFalse(File(context.noBackupFilesDir, "camai.session").exists())
    }

    @Test
    fun tamperedFileIsDiscarded() {
        File(context.noBackupFilesDir, "camai.session").writeBytes(byteArrayOf(9, 9, 9, 9))

        assertNull(KeystoreSessionStore(context).read())
        assertFalse(File(context.noBackupFilesDir, "camai.session").exists())
    }
}

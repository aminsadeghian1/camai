package com.camai.data.auth

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class KeystoreSessionStoreTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val cipher = ReversingCipher()
    private val session = com.camai.core.network.auth.StoredSession(
        accessToken = "access-1",
        refreshToken = "refresh-1",
        userId = "user-1",
        displayName = "Ava",
        email = "ava@example.com",
        activeRoleId = "role-1",
    )

    @Test
    fun `round trips a session through the encrypted file`() {
        val file = File(folder.root, "session")
        val store = KeystoreSessionStore(file, cipher)

        store.write(session)

        assertTrue(file.exists())
        assertEquals(session, KeystoreSessionStore(file, cipher).read())
    }

    @Test
    fun `clear removes the file and the cached session`() {
        val file = File(folder.root, "session")
        val store = KeystoreSessionStore(file, cipher)
        store.write(session)

        store.clear()

        assertFalse(file.exists())
        assertNull(store.read())
    }

    @Test
    fun `corrupted payload is discarded`() {
        val file = File(folder.root, "session")
        file.writeBytes(byteArrayOf(1, 2, 3))

        val store = KeystoreSessionStore(file, cipher)

        assertNull(store.read())
        assertFalse(file.exists())
    }

    @Test
    fun `undecryptable payload is discarded`() {
        val file = File(folder.root, "session")
        KeystoreSessionStore(file, cipher).write(session)

        val store = KeystoreSessionStore(file, FailingCipher())

        assertNull(store.read())
        assertFalse(file.exists())
    }

    private class ReversingCipher : SessionCipher {
        override fun encrypt(plain: ByteArray): ByteArray = plain.reversedArray()

        override fun decrypt(payload: ByteArray): ByteArray = payload.reversedArray()
    }

    private class FailingCipher : SessionCipher {
        override fun encrypt(plain: ByteArray): ByteArray = plain

        override fun decrypt(payload: ByteArray): ByteArray =
            throw IllegalStateException("key invalidated")
    }
}

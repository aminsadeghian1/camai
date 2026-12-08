package com.camai.data.auth

import android.content.Context
import com.camai.core.network.auth.StoredSession
import com.camai.core.network.auth.TokenStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

@Singleton
class KeystoreSessionStore private constructor(
    private val file: File,
    private val cipher: SessionCipher,
    private val json: Json,
) : TokenStore {

    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : this(
        file = File(context.noBackupFilesDir, FILE_NAME),
        cipher = AndroidKeystoreSessionCipher(),
        json = defaultJson(),
    )

    internal constructor(
        file: File,
        cipher: SessionCipher,
    ) : this(file = file, cipher = cipher, json = defaultJson())

    private val state = MutableStateFlow<StoredSession?>(null)
    private val lock = Any()
    private var hydrated = false

    override fun read(): StoredSession? = synchronized(lock) {
        hydrate()
        state.value
    }

    override fun write(session: StoredSession) = synchronized(lock) {
        persist(session)
        hydrated = true
        state.value = session
    }

    override fun clear() = synchronized(lock) {
        file.delete()
        hydrated = true
        state.value = null
    }

    override fun observe(): Flow<StoredSession?> = flow {
        emit(read())
        emitAll(state)
    }

    private fun hydrate() {
        if (hydrated) return
        hydrated = true

        val loaded = if (!file.exists()) {
            null
        } else {
            runCatching {
                json.decodeFromString(
                    StoredSession.serializer(),
                    cipher.decrypt(file.readBytes()).decodeToString(),
                )
            }.getOrNull()
        }

        if (loaded == null && file.exists()) {
            file.delete()
        }
        state.value = loaded
    }

    private fun persist(session: StoredSession) {
        val plain = json.encodeToString(
            StoredSession.serializer(),
            session,
        ).encodeToByteArray()
        val payload = cipher.encrypt(plain)
        val temp = File(file.parentFile, "${file.name}.tmp")
        temp.writeBytes(payload)
        if (!temp.renameTo(file)) {
            file.writeBytes(payload)
            temp.delete()
        }
    }

    private companion object {
        const val FILE_NAME = "camai.session"

        fun defaultJson(): Json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    }
}

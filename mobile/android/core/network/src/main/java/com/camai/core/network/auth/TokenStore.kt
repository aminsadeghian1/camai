package com.camai.core.network.auth

import kotlinx.coroutines.flow.Flow

interface TokenStore {
    fun read(): StoredSession?
    fun write(session: StoredSession)
    fun clear()
    fun observe(): Flow<StoredSession?>
}

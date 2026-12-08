package com.camai.core.network.auth

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeTokenStore(initial: StoredSession? = null) : TokenStore {

    private val state = MutableStateFlow(initial)

    override fun read(): StoredSession? = state.value

    override fun write(session: StoredSession) {
        state.value = session
    }

    override fun clear() {
        state.value = null
    }

    override fun observe(): Flow<StoredSession?> = state
}

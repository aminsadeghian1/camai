package com.camai.data.testing

import com.camai.core.network.auth.TokenStore
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Debug-only Hilt entry point so instrumentation tests can seed the real, app-scoped
 * [TokenStore] before launching the activity. Kept out of release builds.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface SessionEntryPoint {
    fun tokenStore(): TokenStore
}

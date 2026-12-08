package com.camai.core.network.auth

object AuthPolicy {
    private val publicActs = setOf(
        "user.register",
        "user.login",
        "user.forgotPassword",
        "user.resetPassword",
        "session.refresh",
    )

    fun requiresAccessToken(actKey: String): Boolean = actKey !in publicActs
}

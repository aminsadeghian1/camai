package com.camai.domain.auth

import com.camai.domain.model.SessionUser

sealed interface AuthResult {
    data class Success(val user: SessionUser? = null) : AuthResult
    data class Failure(val reason: AuthFailure) : AuthResult
}

sealed interface AuthFailure {
    data object InvalidCredentials : AuthFailure
    data object EmailInUse : AuthFailure
    data object InvalidToken : AuthFailure
    data object Validation : AuthFailure
    data object NetworkUnavailable : AuthFailure
    data object AccountCreated : AuthFailure
    data object Unknown : AuthFailure
}

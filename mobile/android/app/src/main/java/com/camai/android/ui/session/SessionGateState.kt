package com.camai.android.ui.session

import com.camai.domain.model.SessionUser

sealed interface SessionGateState {
    data object Loading : SessionGateState

    data object Unauthenticated : SessionGateState

    data class Authenticated(val user: SessionUser) : SessionGateState
}

package com.camai.android.ui.home

import com.camai.domain.home.HomeFailure
import com.camai.domain.model.HomeContent

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Content(
        val content: HomeContent,
        val isRefreshing: Boolean = false,
        val refreshFailure: HomeFailure? = null,
        val isOnline: Boolean? = null,
    ) : HomeUiState

    data class Error(
        val failure: HomeFailure,
        val isOnline: Boolean? = null,
    ) : HomeUiState
}

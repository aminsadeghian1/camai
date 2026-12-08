package com.camai.android.ui.learning

import com.camai.domain.learning.LearningFailure
import com.camai.domain.model.LearningCatalog

sealed interface LearningCatalogUiState {
    data object Loading : LearningCatalogUiState

    data class Content(
        val catalog: LearningCatalog,
        val visibleCatalog: LearningCatalog,
        val query: String,
        val durationFilter: LearningDurationFilter,
        val isRefreshing: Boolean = false,
        val refreshFailure: LearningFailure? = null,
        val isOnline: Boolean? = null,
    ) : LearningCatalogUiState {
        val isCatalogEmpty: Boolean get() = catalog.lessonCount == 0

        val isResultEmpty: Boolean
            get() = catalog.lessonCount > 0 && visibleCatalog.lessonCount == 0

        val hasActiveFilters: Boolean
            get() = query.isNotBlank() || durationFilter != LearningDurationFilter.All
    }

    data class Error(
        val failure: LearningFailure,
        val isOnline: Boolean? = null,
    ) : LearningCatalogUiState
}

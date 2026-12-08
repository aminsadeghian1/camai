package com.camai.domain.learning

import com.camai.domain.model.LearningCatalog

sealed interface LearningCatalogResult {
    data class Success(val catalog: LearningCatalog) : LearningCatalogResult

    data class Failure(val reason: LearningFailure) : LearningCatalogResult
}

enum class LearningFailure {
    Unauthorized,
    Offline,
    Unknown,
}

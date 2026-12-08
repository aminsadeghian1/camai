package com.camai.domain.home

import com.camai.domain.model.HomeContent

sealed interface HomeResult {
    data class Success(val content: HomeContent) : HomeResult

    data class Failure(val reason: HomeFailure) : HomeResult
}

enum class HomeFailure {
    Unauthorized,
    Offline,
    Unknown,
}

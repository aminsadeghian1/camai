package com.camai.domain.repository

import com.camai.domain.home.HomeResult

interface HomeRepository {
    suspend fun load(): HomeResult
}

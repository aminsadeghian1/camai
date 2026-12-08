package com.camai.domain.repository

import com.camai.domain.learning.LearningCatalogResult

interface LearningCatalogRepository {
    suspend fun load(): LearningCatalogResult
}

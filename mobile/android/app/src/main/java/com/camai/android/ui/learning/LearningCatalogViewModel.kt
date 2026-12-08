package com.camai.android.ui.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.camai.domain.learning.LearningCatalogResult
import com.camai.domain.learning.LearningFailure
import com.camai.domain.model.LearningCatalog
import com.camai.domain.repository.ConnectivityRepository
import com.camai.domain.repository.LearningCatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LearningCatalogViewModel @Inject constructor(
    private val catalogRepository: LearningCatalogRepository,
    connectivityRepository: ConnectivityRepository,
) : ViewModel() {

    private val loadState = MutableStateFlow<LoadState>(LoadState.Loading)
    private val controls = MutableStateFlow(Controls())
    private val isRefreshing = MutableStateFlow(false)
    private val refreshFailure = MutableStateFlow<LearningFailure?>(null)
    private var loadJob: Job? = null

    val uiState: StateFlow<LearningCatalogUiState> = combine(
        loadState,
        controls,
        isRefreshing,
        refreshFailure,
        connectivityRepository.observeOnline(),
    ) { load, control, refreshing, failure, online ->
        when (load) {
            LoadState.Loading -> LearningCatalogUiState.Loading
            is LoadState.Failed -> LearningCatalogUiState.Error(
                failure = load.failure,
                isOnline = online,
            )

            is LoadState.Loaded -> LearningCatalogUiState.Content(
                catalog = load.catalog,
                visibleCatalog = filterLearningCatalog(
                    catalog = load.catalog,
                    query = control.query,
                    durationFilter = control.durationFilter,
                ),
                query = control.query,
                durationFilter = control.durationFilter,
                isRefreshing = refreshing,
                refreshFailure = failure,
                isOnline = online,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = LearningCatalogUiState.Loading,
    )

    init {
        load(initial = true)
    }

    fun updateQuery(value: String) {
        controls.update { current -> current.copy(query = value) }
    }

    fun setDurationFilter(filter: LearningDurationFilter) {
        controls.update { current -> current.copy(durationFilter = filter) }
    }

    fun clearFilters() {
        controls.value = Controls()
    }

    fun refresh() {
        load(initial = false)
    }

    fun retry() {
        load(initial = true)
    }

    private fun load(initial: Boolean) {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            if (initial) {
                loadState.value = LoadState.Loading
                refreshFailure.value = null
            } else {
                isRefreshing.value = true
            }

            when (val result = catalogRepository.load()) {
                is LearningCatalogResult.Success -> {
                    loadState.value = LoadState.Loaded(result.catalog)
                    refreshFailure.value = null
                }

                is LearningCatalogResult.Failure -> {
                    if (loadState.value is LoadState.Loaded) {
                        refreshFailure.value = result.reason
                    } else {
                        loadState.value = LoadState.Failed(result.reason)
                    }
                }
            }

            isRefreshing.value = false
        }
    }

    private data class Controls(
        val query: String = "",
        val durationFilter: LearningDurationFilter = LearningDurationFilter.All,
    )

    private sealed interface LoadState {
        data object Loading : LoadState

        data class Loaded(val catalog: LearningCatalog) : LoadState

        data class Failed(val failure: LearningFailure) : LoadState
    }
}

package com.camai.android.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.camai.domain.home.HomeFailure
import com.camai.domain.home.HomeResult
import com.camai.domain.model.HomeContent
import com.camai.domain.repository.ConnectivityRepository
import com.camai.domain.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    connectivityRepository: ConnectivityRepository,
) : ViewModel() {

    private val loadState = MutableStateFlow<LoadState>(LoadState.Loading)
    private val isRefreshing = MutableStateFlow(false)
    private val refreshFailure = MutableStateFlow<HomeFailure?>(null)
    private var loadJob: Job? = null

    val uiState: StateFlow<HomeUiState> = combine(
        loadState,
        isRefreshing,
        refreshFailure,
        connectivityRepository.observeOnline(),
    ) { load, refreshing, failure, online ->
        when (load) {
            LoadState.Loading -> HomeUiState.Loading
            is LoadState.Failed -> HomeUiState.Error(
                failure = load.failure,
                isOnline = online,
            )

            is LoadState.Loaded -> HomeUiState.Content(
                content = load.content,
                isRefreshing = refreshing,
                refreshFailure = failure,
                isOnline = online,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = HomeUiState.Loading,
    )

    init {
        load(initial = true)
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

            when (val result = homeRepository.load()) {
                is HomeResult.Success -> {
                    loadState.value = LoadState.Loaded(result.content)
                    refreshFailure.value = null
                }

                is HomeResult.Failure -> {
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

    private sealed interface LoadState {
        data object Loading : LoadState

        data class Loaded(val content: HomeContent) : LoadState

        data class Failed(val failure: HomeFailure) : LoadState
    }
}

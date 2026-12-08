package com.camai.android.ui.home

import com.camai.domain.home.HomeFailure
import com.camai.domain.home.HomeResult
import com.camai.domain.model.HomeContent
import com.camai.domain.model.HomeLessonSummary
import com.camai.domain.repository.ConnectivityRepository
import com.camai.domain.repository.HomeRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val online = MutableStateFlow(true)

    private val content = HomeContent(
        recommendation = null,
        skills = emptyList(),
        lessons = listOf(
            HomeLessonSummary("l1", "Reading light", "Find the light.", 12),
        ),
        notes = emptyList(),
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun connectivity(): ConnectivityRepository =
        mockk<ConnectivityRepository>().also { every { it.observeOnline() } returns online }

    private fun viewModel(repository: HomeRepository): HomeViewModel =
        HomeViewModel(homeRepository = repository, connectivityRepository = connectivity())

    private fun kotlinx.coroutines.test.TestScope.collect(viewModel: HomeViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
    }

    @Test
    fun `loads content on start`() = runTest(dispatcher) {
        val repository = mockk<HomeRepository>()
        coEvery { repository.load() } returns HomeResult.Success(content)

        val viewModel = viewModel(repository)
        collect(viewModel)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Content)
        state as HomeUiState.Content
        assertEquals(content, state.content)
        assertEquals(true, state.isOnline)
        assertNull(state.refreshFailure)
    }

    @Test
    fun `exposes error when initial load fails`() = runTest(dispatcher) {
        online.value = false
        val repository = mockk<HomeRepository>()
        coEvery { repository.load() } returns HomeResult.Failure(HomeFailure.Offline)

        val viewModel = viewModel(repository)
        collect(viewModel)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Error)
        state as HomeUiState.Error
        assertEquals(HomeFailure.Offline, state.failure)
        assertEquals(false, state.isOnline)
    }

    @Test
    fun `refresh failure keeps existing content`() = runTest(dispatcher) {
        val repository = mockk<HomeRepository>()
        coEvery { repository.load() } returns HomeResult.Success(content)

        val viewModel = viewModel(repository)
        collect(viewModel)
        advanceUntilIdle()

        coEvery { repository.load() } returns HomeResult.Failure(HomeFailure.Unknown)
        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Content)
        state as HomeUiState.Content
        assertEquals(content, state.content)
        assertEquals(HomeFailure.Unknown, state.refreshFailure)
    }

    @Test
    fun `retry recovers from error`() = runTest(dispatcher) {
        val repository = mockk<HomeRepository>()
        coEvery { repository.load() } returns HomeResult.Failure(HomeFailure.Unknown)

        val viewModel = viewModel(repository)
        collect(viewModel)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is HomeUiState.Error)

        coEvery { repository.load() } returns HomeResult.Success(content)
        viewModel.retry()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is HomeUiState.Content)
        assertEquals(content, (state as HomeUiState.Content).content)
    }
}

package com.camai.android.ui.learning

import com.camai.domain.learning.LearningCatalogResult
import com.camai.domain.learning.LearningFailure
import com.camai.domain.model.LearningCatalog
import com.camai.domain.model.LearningCourse
import com.camai.domain.model.LearningLesson
import com.camai.domain.model.LearningModule
import com.camai.domain.repository.ConnectivityRepository
import com.camai.domain.repository.LearningCatalogRepository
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
class LearningCatalogViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val online = MutableStateFlow(true)

    private val catalog = LearningCatalog(
        courses = listOf(
            LearningCourse(
                id = "c1",
                title = "Foundations",
                description = null,
                order = 0,
                modules = listOf(
                    LearningModule(
                        id = "m1",
                        title = "Exposure",
                        description = null,
                        order = 0,
                        lessons = listOf(
                            LearningLesson(
                                id = "l1",
                                title = "Reading the meter",
                                objective = "Read the meter.",
                                estimatedMinutes = 8,
                                order = 0,
                                skills = listOf("Exposure"),
                            ),
                            LearningLesson(
                                id = "l2",
                                title = "Balancing shutter",
                                objective = "Trade motion for depth.",
                                estimatedMinutes = 14,
                                order = 1,
                                skills = listOf("Exposure"),
                            ),
                        ),
                    ),
                ),
            ),
        ),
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

    private fun viewModel(repository: LearningCatalogRepository): LearningCatalogViewModel =
        LearningCatalogViewModel(catalogRepository = repository, connectivityRepository = connectivity())

    private fun kotlinx.coroutines.test.TestScope.collect(
        viewModel: LearningCatalogViewModel,
    ) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
    }

    @Test
    fun `loads catalog on start`() = runTest(dispatcher) {
        val repository = mockk<LearningCatalogRepository>()
        coEvery { repository.load() } returns LearningCatalogResult.Success(catalog)

        val viewModel = viewModel(repository)
        collect(viewModel)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is LearningCatalogUiState.Content)
        state as LearningCatalogUiState.Content
        assertEquals(catalog, state.catalog)
        assertEquals(catalog, state.visibleCatalog)
        assertEquals(true, state.isOnline)
        assertNull(state.refreshFailure)
    }

    @Test
    fun `exposes error when initial load fails`() = runTest(dispatcher) {
        online.value = false
        val repository = mockk<LearningCatalogRepository>()
        coEvery { repository.load() } returns LearningCatalogResult.Failure(LearningFailure.Offline)

        val viewModel = viewModel(repository)
        collect(viewModel)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is LearningCatalogUiState.Error)
        state as LearningCatalogUiState.Error
        assertEquals(LearningFailure.Offline, state.failure)
        assertEquals(false, state.isOnline)
    }

    @Test
    fun `refresh failure keeps existing content`() = runTest(dispatcher) {
        val repository = mockk<LearningCatalogRepository>()
        coEvery { repository.load() } returns LearningCatalogResult.Success(catalog)

        val viewModel = viewModel(repository)
        collect(viewModel)
        advanceUntilIdle()

        coEvery { repository.load() } returns LearningCatalogResult.Failure(LearningFailure.Unknown)
        viewModel.refresh()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is LearningCatalogUiState.Content)
        state as LearningCatalogUiState.Content
        assertEquals(catalog, state.catalog)
        assertEquals(LearningFailure.Unknown, state.refreshFailure)
    }

    @Test
    fun `retry recovers from error`() = runTest(dispatcher) {
        val repository = mockk<LearningCatalogRepository>()
        coEvery { repository.load() } returns LearningCatalogResult.Failure(LearningFailure.Unknown)

        val viewModel = viewModel(repository)
        collect(viewModel)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is LearningCatalogUiState.Error)

        coEvery { repository.load() } returns LearningCatalogResult.Success(catalog)
        viewModel.retry()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is LearningCatalogUiState.Content)
        assertEquals(catalog, (state as LearningCatalogUiState.Content).catalog)
    }

    @Test
    fun `search filters the visible catalog`() = runTest(dispatcher) {
        val repository = mockk<LearningCatalogRepository>()
        coEvery { repository.load() } returns LearningCatalogResult.Success(catalog)

        val viewModel = viewModel(repository)
        collect(viewModel)
        advanceUntilIdle()

        viewModel.updateQuery("meter")
        advanceUntilIdle()

        val state = viewModel.uiState.value as LearningCatalogUiState.Content
        assertEquals("meter", state.query)
        assertEquals(1, state.visibleCatalog.lessonCount)
        assertEquals(2, state.catalog.lessonCount)
        assertTrue(state.hasActiveFilters)
    }

    @Test
    fun `duration filter narrows the visible catalog`() = runTest(dispatcher) {
        val repository = mockk<LearningCatalogRepository>()
        coEvery { repository.load() } returns LearningCatalogResult.Success(catalog)

        val viewModel = viewModel(repository)
        collect(viewModel)
        advanceUntilIdle()

        viewModel.setDurationFilter(LearningDurationFilter.Long)
        advanceUntilIdle()

        val state = viewModel.uiState.value as LearningCatalogUiState.Content
        assertEquals(LearningDurationFilter.Long, state.durationFilter)
        assertEquals(1, state.visibleCatalog.lessonCount)
    }

    @Test
    fun `clear filters restores the full catalog`() = runTest(dispatcher) {
        val repository = mockk<LearningCatalogRepository>()
        coEvery { repository.load() } returns LearningCatalogResult.Success(catalog)

        val viewModel = viewModel(repository)
        collect(viewModel)
        advanceUntilIdle()

        viewModel.updateQuery("meter")
        viewModel.setDurationFilter(LearningDurationFilter.Short)
        advanceUntilIdle()

        viewModel.clearFilters()
        advanceUntilIdle()

        val state = viewModel.uiState.value as LearningCatalogUiState.Content
        assertEquals("", state.query)
        assertEquals(LearningDurationFilter.All, state.durationFilter)
        assertEquals(catalog, state.visibleCatalog)
    }
}

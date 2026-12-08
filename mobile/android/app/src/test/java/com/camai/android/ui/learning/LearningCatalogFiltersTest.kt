package com.camai.android.ui.learning

import com.camai.domain.model.LearningCatalog
import com.camai.domain.model.LearningCourse
import com.camai.domain.model.LearningLesson
import com.camai.domain.model.LearningModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningCatalogFiltersTest {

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
                            lesson("l1", "Reading the meter", 8, listOf("Exposure")),
                            lesson("l2", "Balancing shutter", 14, listOf("Exposure")),
                        ),
                    ),
                    LearningModule(
                        id = "m2",
                        title = "Composition",
                        description = null,
                        order = 1,
                        lessons = listOf(
                            lesson("l3", "Framing", 12, listOf("Composition")),
                        ),
                    ),
                ),
            ),
        ),
    )

    @Test
    fun `no filters returns the same catalog`() {
        val filtered = filterLearningCatalog(
            catalog = catalog,
            query = "  ",
            durationFilter = LearningDurationFilter.All,
        )
        assertSame(catalog, filtered)
    }

    @Test
    fun `query matches lesson title`() {
        val filtered = filterLearningCatalog(
            catalog = catalog,
            query = "meter",
            durationFilter = LearningDurationFilter.All,
        )
        assertEquals(listOf("l1"), filtered.lessonIds())
        assertEquals(listOf("m1"), filtered.moduleIds())
        assertEquals(listOf("c1"), filtered.courseIds())
    }

    @Test
    fun `query matches objective`() {
        val filtered = filterLearningCatalog(
            catalog = catalog,
            query = "shutter",
            durationFilter = LearningDurationFilter.All,
        )
        assertEquals(listOf("l2"), filtered.lessonIds())
    }

    @Test
    fun `query matches skill`() {
        val filtered = filterLearningCatalog(
            catalog = catalog,
            query = "composition",
            durationFilter = LearningDurationFilter.All,
        )
        assertEquals(listOf("l3"), filtered.lessonIds())
    }

    @Test
    fun `short duration keeps lessons at ten minutes or less`() {
        val filtered = filterLearningCatalog(
            catalog = catalog,
            query = "",
            durationFilter = LearningDurationFilter.Short,
        )
        assertEquals(listOf("l1"), filtered.lessonIds())
    }

    @Test
    fun `long duration keeps lessons over ten minutes`() {
        val filtered = filterLearningCatalog(
            catalog = catalog,
            query = "",
            durationFilter = LearningDurationFilter.Long,
        )
        assertEquals(listOf("l2", "l3"), filtered.lessonIds())
    }

    @Test
    fun `removes modules and courses left with no lessons`() {
        val filtered = filterLearningCatalog(
            catalog = catalog,
            query = "framing",
            durationFilter = LearningDurationFilter.All,
        )
        assertEquals(listOf("c1"), filtered.courseIds())
        assertEquals(listOf("m2"), filtered.moduleIds())
        assertEquals(listOf("l3"), filtered.lessonIds())
    }

    @Test
    fun `filters that match nothing yield an empty catalog`() {
        val filtered = filterLearningCatalog(
            catalog = catalog,
            query = "nightscape",
            durationFilter = LearningDurationFilter.All,
        )
        assertTrue(filtered.courses.isEmpty())
        assertEquals(0, filtered.lessonCount)
    }

    @Test
    fun `keeps curriculum order`() {
        val filtered = filterLearningCatalog(
            catalog = catalog,
            query = "",
            durationFilter = LearningDurationFilter.All,
        )
        assertEquals(listOf("m1", "m2"), filtered.moduleIds())
        assertEquals(listOf("l1", "l2", "l3"), filtered.lessonIds())
    }

    private fun lesson(
        id: String,
        title: String,
        minutes: Int,
        skills: List<String>,
    ): LearningLesson = LearningLesson(
        id = id,
        title = title,
        objective = null,
        estimatedMinutes = minutes,
        order = 0,
        skills = skills,
    )

    private fun LearningCatalog.lessonIds(): List<String> =
        courses.flatMap { course -> course.modules.flatMap { module -> module.lessons.map { it.id } } }

    private fun LearningCatalog.moduleIds(): List<String> =
        courses.flatMap { course -> course.modules.map { it.id } }

    private fun LearningCatalog.courseIds(): List<String> = courses.map { it.id }
}

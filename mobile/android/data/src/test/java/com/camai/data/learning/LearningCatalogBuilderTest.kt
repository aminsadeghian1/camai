package com.camai.data.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningCatalogBuilderTest {

    @Test
    fun `keeps only published courses and their content`() {
        val catalog = buildLearningCatalog(
            courses = listOf(course(id = "c1", title = "Published")),
            modules = listOf(
                module(id = "m1", title = "Kept", courseId = "c1"),
                module(id = "m2", title = "Hidden", courseId = "c2"),
            ),
            lessons = listOf(
                lesson(id = "l1", title = "Kept lesson", moduleId = "m1"),
                lesson(id = "l2", title = "Hidden lesson", moduleId = "m2"),
            ),
        )

        assertEquals(listOf("c1"), catalog.courses.map { it.id })
        assertEquals(listOf("m1"), catalog.courses.single().modules.map { it.id })
        assertEquals(listOf("l1"), catalog.courses.single().modules.single().lessons.map { it.id })
    }

    @Test
    fun `drops modules and courses with no lessons`() {
        val catalog = buildLearningCatalog(
            courses = listOf(
                course(id = "c1", title = "Empty course"),
                course(id = "c2", title = "Has content"),
            ),
            modules = listOf(
                module(id = "m1", title = "Empty module", courseId = "c1"),
                module(id = "m2", title = "Filled module", courseId = "c2"),
            ),
            lessons = listOf(lesson(id = "l1", title = "Lesson", moduleId = "m2")),
        )

        assertEquals(listOf("c2"), catalog.courses.map { it.id })
        assertEquals(listOf("m2"), catalog.courses.single().modules.map { it.id })
    }

    @Test
    fun `sorts courses modules and lessons by order then title`() {
        val catalog = buildLearningCatalog(
            courses = listOf(
                course(id = "c1", title = "Second", order = 2),
                course(id = "c2", title = "First", order = 1),
            ),
            modules = listOf(
                module(id = "m1", title = "B module", courseId = "c2", order = 1),
                module(id = "m2", title = "A module", courseId = "c2", order = 1),
                module(id = "m3", title = "First module", courseId = "c1", order = 0),
            ),
            lessons = listOf(
                lesson(id = "l1", title = "B lesson", moduleId = "m3", order = 1),
                lesson(id = "l2", title = "A lesson", moduleId = "m3", order = 1),
                lesson(id = "l3", title = "First lesson", moduleId = "m1", order = 0),
                lesson(id = "l4", title = "Another lesson", moduleId = "m2", order = 0),
            ),
        )

        assertEquals(listOf("c2", "c1"), catalog.courses.map { it.id })
        assertEquals(
            listOf("m2", "m1"),
            catalog.courses.first().modules.map { it.id },
        )
        assertEquals(
            listOf("l2", "l1"),
            catalog.courses.last().modules.single().lessons.map { it.id },
        )
    }

    @Test
    fun `maps skills dropping blanks and duplicates`() {
        val catalog = buildLearningCatalog(
            courses = listOf(course(id = "c1", title = "Course")),
            modules = listOf(module(id = "m1", title = "Module", courseId = "c1")),
            lessons = listOf(
                lesson(
                    id = "l1",
                    title = "Lesson",
                    moduleId = "m1",
                    skills = listOf("Exposure", " ", "Exposure", "Light"),
                ),
            ),
        )

        val skills = catalog.courses.single().modules.single().lessons.single().skills
        assertEquals(listOf("Exposure", "Light"), skills)
    }

    @Test
    fun `empty inputs produce an empty catalog`() {
        val catalog = buildLearningCatalog(
            courses = emptyList(),
            modules = emptyList(),
            lessons = emptyList(),
        )
        assertTrue(catalog.courses.isEmpty())
        assertEquals(0, catalog.lessonCount)
    }

    private fun course(
        id: String,
        title: String,
        order: Int = 0,
    ): CourseCatalogDto = CourseCatalogDto(id = id, title = title, order = order)

    private fun module(
        id: String,
        title: String,
        courseId: String,
        order: Int = 0,
    ): ModuleCatalogDto = ModuleCatalogDto(
        id = id,
        title = title,
        order = order,
        course = CourseRefDto(id = courseId),
    )

    private fun lesson(
        id: String,
        title: String,
        moduleId: String,
        order: Int = 0,
        skills: List<String> = emptyList(),
    ): LessonCatalogDto = LessonCatalogDto(
        id = id,
        title = title,
        order = order,
        module = ModuleRefDto(id = moduleId),
        prerequisiteSkills = skills.map { skill -> CatalogSkillDto(title = skill) },
    )
}

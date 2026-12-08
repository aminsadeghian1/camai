package com.camai.android.ui.home

import com.camai.android.navigation.CamaiDestination
import com.camai.domain.model.HomeActivityType
import com.camai.domain.model.HomeSkillState
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeContentHelpersTest {

    @Test
    fun greetingPeriodSplitsTheDay() {
        assertEquals(GreetingPeriod.Evening, greetingPeriod(4))
        assertEquals(GreetingPeriod.Morning, greetingPeriod(5))
        assertEquals(GreetingPeriod.Morning, greetingPeriod(11))
        assertEquals(GreetingPeriod.Afternoon, greetingPeriod(12))
        assertEquals(GreetingPeriod.Afternoon, greetingPeriod(16))
        assertEquals(GreetingPeriod.Evening, greetingPeriod(17))
        assertEquals(GreetingPeriod.Evening, greetingPeriod(23))
    }

    @Test
    fun heroTitleMapsReasonCodes() {
        assertEquals(HeroTitle.Resume, heroTitleFor("RESUME_LESSON"))
        assertEquals(HeroTitle.Practice, heroTitleFor("PENDING_PRACTICE"))
        assertEquals(HeroTitle.WeakSkill, heroTitleFor("WEAK_SKILL"))
        assertEquals(HeroTitle.LowLabScore, heroTitleFor("LOW_LAB_SCORE"))
        assertEquals(HeroTitle.NextLesson, heroTitleFor("NEXT_LESSON"))
        assertEquals(HeroTitle.Review, heroTitleFor("REVIEW_FUNDAMENTALS"))
        assertEquals(HeroTitle.Start, heroTitleFor("UNKNOWN_CODE"))
    }

    @Test
    fun recommendationDestinationMapsActivityTypes() {
        assertEquals(CamaiDestination.Learning, recommendationDestination(HomeActivityType.Lesson))
        assertEquals(CamaiDestination.PhotoLab, recommendationDestination(HomeActivityType.Lab))
        assertEquals(CamaiDestination.Practice, recommendationDestination(HomeActivityType.Practice))
        assertEquals(CamaiDestination.Practice, recommendationDestination(HomeActivityType.Challenge))
        assertEquals(CamaiDestination.Learning, recommendationDestination(HomeActivityType.Review))
        assertEquals(CamaiDestination.Learning, recommendationDestination(HomeActivityType.Unknown))
    }

    @Test
    fun skillSegmentsReflectState() {
        assertEquals(0, skillSegmentCount(HomeSkillState.Unseen))
        assertEquals(1, skillSegmentCount(HomeSkillState.Learning))
        assertEquals(2, skillSegmentCount(HomeSkillState.Practicing))
        assertEquals(3, skillSegmentCount(HomeSkillState.Competent))
        assertEquals(4, skillSegmentCount(HomeSkillState.Mastered))
        assertEquals(0, skillSegmentCount(HomeSkillState.Unknown))
    }

    @Test
    fun wireValuesMapToEnums() {
        assertEquals(HomeSkillState.Mastered, HomeSkillState.fromWire("mastered"))
        assertEquals(HomeSkillState.Unknown, HomeSkillState.fromWire("bogus"))
        assertEquals(HomeActivityType.Lab, HomeActivityType.fromWire("lab"))
        assertEquals(HomeActivityType.Unknown, HomeActivityType.fromWire("bogus"))
    }
}

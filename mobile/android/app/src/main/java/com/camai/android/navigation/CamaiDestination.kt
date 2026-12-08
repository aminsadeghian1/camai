package com.camai.android.navigation

import androidx.annotation.StringRes
import com.camai.android.R

sealed class CamaiDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    @param:StringRes val descriptionRes: Int,
) {
    data object Auth : CamaiDestination(
        route = "auth",
        labelRes = R.string.nav_auth,
        descriptionRes = R.string.nav_auth_description,
    )

    data object Home : CamaiDestination(
        route = "home",
        labelRes = R.string.nav_home,
        descriptionRes = R.string.nav_home_description,
    )

    data object SmartCamera : CamaiDestination(
        route = "smart_camera",
        labelRes = R.string.nav_smart_camera,
        descriptionRes = R.string.nav_smart_camera_description,
    )

    data object Learning : CamaiDestination(
        route = "learning",
        labelRes = R.string.nav_learning,
        descriptionRes = R.string.nav_learning_description,
    )

    data object Practice : CamaiDestination(
        route = "practice",
        labelRes = R.string.nav_practice,
        descriptionRes = R.string.nav_practice_description,
    )

    data object PhotoLab : CamaiDestination(
        route = "photo_lab",
        labelRes = R.string.nav_photo_lab,
        descriptionRes = R.string.nav_photo_lab_description,
    )

    data object PhotoLibrary : CamaiDestination(
        route = "photo_library",
        labelRes = R.string.nav_photo_library,
        descriptionRes = R.string.nav_photo_library_description,
    )

    data object AiTeacher : CamaiDestination(
        route = "ai_teacher",
        labelRes = R.string.nav_ai_teacher,
        descriptionRes = R.string.nav_ai_teacher_description,
    )

    data object Profile : CamaiDestination(
        route = "profile",
        labelRes = R.string.nav_profile,
        descriptionRes = R.string.nav_profile_description,
    )

    data object NotFound : CamaiDestination(
        route = "not_found",
        labelRes = R.string.nav_not_found,
        descriptionRes = R.string.nav_not_found_description,
    )

    companion object {
        val start: CamaiDestination = Home

        val topLevel: List<CamaiDestination> = listOf(
            Home,
            Learning,
            SmartCamera,
            Practice,
            Profile,
        )

        val placeholders: List<CamaiDestination> = listOf(
            SmartCamera,
            Learning,
            Practice,
            PhotoLab,
            PhotoLibrary,
            AiTeacher,
            Profile,
        )

        val all: List<CamaiDestination> = listOf(Home, Auth) + placeholders + NotFound

        private val registry: Map<String, CamaiDestination> =
            all.associateBy { destination -> destination.route }

        fun fromRoute(route: String?): CamaiDestination? =
            route?.let(registry::get)
    }
}

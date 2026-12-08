package com.camai.android.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.camai.android.ui.auth.AuthRoute
import com.camai.android.ui.home.HomeRoute
import com.camai.android.ui.learning.LearningCatalogRoute
import com.camai.android.ui.notfound.NotFoundScreen
import com.camai.android.ui.placeholder.PlaceholderScreen

@Composable
fun CamaiNavHost(
    navController: NavHostController = rememberNavController(),
    contentPadding: PaddingValues = PaddingValues(),
    displayName: String? = null,
) {
    NavHost(
        navController = navController,
        startDestination = CamaiDestination.start.route,
    ) {
        composable(CamaiDestination.Auth.route) {
            AuthRoute(
                onAuthenticated = {
                    navController.navigate(CamaiDestination.Home.route) {
                        popUpTo(CamaiDestination.Auth.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(CamaiDestination.Home.route) {
            HomeRoute(
                displayName = displayName,
                onDestinationSelected = { destination ->
                    navController.navigate(destination.route)
                },
                contentPadding = contentPadding,
            )
        }

        composable(CamaiDestination.Learning.route) {
            LearningCatalogRoute(contentPadding = contentPadding)
        }

        composable(CamaiDestination.NotFound.route) {
            NotFoundScreen(
                onGoHome = {
                    navController.popBackStack(
                        route = CamaiDestination.start.route,
                        inclusive = false,
                    )
                },
                contentPadding = contentPadding,
            )
        }

        CamaiDestination.placeholders
            .filter { destination ->
                destination != CamaiDestination.Auth &&
                    destination != CamaiDestination.Learning
            }
            .forEach { destination ->
                composable(destination.route) {
                    PlaceholderScreen(
                        description = stringResource(destination.descriptionRes),
                        contentPadding = contentPadding,
                    )
                }
            }
    }
}

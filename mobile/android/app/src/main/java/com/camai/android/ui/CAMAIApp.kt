package com.camai.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.camai.android.R
import com.camai.android.navigation.CamaiDeepLink
import com.camai.android.navigation.CamaiDeepLinkResult
import com.camai.android.navigation.CamaiDestination
import com.camai.android.navigation.CamaiNavHost
import com.camai.android.navigation.navigationIcon
import com.camai.android.ui.auth.AuthRoute
import com.camai.android.ui.session.SessionGateState
import com.camai.android.ui.session.SessionGateViewModel
import com.camai.android.ui.session.SessionSplash
import com.camai.android.ui.shell.CamaiAppShell
import com.camai.android.ui.shell.CamaiWindowLayout
import kotlinx.coroutines.flow.first
import com.camai.core.designsystem.component.CamaiBottomBar
import com.camai.core.designsystem.component.CamaiNavigationItem
import com.camai.core.designsystem.component.CamaiLargeTitleBar
import com.camai.core.designsystem.component.CamaiNavigationRail
import com.camai.core.designsystem.component.CamaiTopAppBar
import com.camai.core.designsystem.component.CamaiTopBarVariant
import com.camai.core.designsystem.icon.CamaiIcons
import com.camai.core.designsystem.theme.CamaiTheme

@Composable
fun CAMAIApp(
    deepLinkUri: String? = null,
    sessionViewModel: SessionGateViewModel = hiltViewModel(),
) {
    CamaiTheme {
        val gateState by sessionViewModel.state.collectAsStateWithLifecycle()
        when (val state = gateState) {
            SessionGateState.Loading -> SessionSplash()
            SessionGateState.Unauthenticated -> UnauthenticatedGate()
            is SessionGateState.Authenticated -> AuthenticatedApp(
                deepLinkUri = deepLinkUri,
                displayName = state.user.displayName,
            )
        }
    }
}

@Composable
private fun UnauthenticatedGate() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            AuthRoute(onAuthenticated = {})
        }
    }
}

@Composable
private fun AuthenticatedApp(deepLinkUri: String?, displayName: String?) {
    val navController = rememberNavController()
    val handledDeepLink = rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(deepLinkUri) {
        if (deepLinkUri == null || handledDeepLink.value == deepLinkUri) return@LaunchedEffect
        val route = when (val result = CamaiDeepLink.parse(deepLinkUri)) {
            is CamaiDeepLinkResult.Destination -> result.destination.route
            CamaiDeepLinkResult.Rejected -> CamaiDestination.NotFound.route
        }
        navController.currentBackStackEntryFlow.first()
        navController.navigate(route) { launchSingleTop = true }
        handledDeepLink.value = deepLinkUri
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val destination = when (currentRoute) {
        null -> CamaiDestination.start
        else -> CamaiDestination.fromRoute(currentRoute) ?: CamaiDestination.NotFound
    }
    val topLevel = CamaiDestination.topLevel
    val onTabSelected: (CamaiDestination) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (destination == CamaiDestination.Auth) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                NavigationContent(
                    navController = navController,
                    contentPadding = PaddingValues(),
                    modifier = Modifier.fillMaxSize(),
                    displayName = displayName,
                )
            }
        }
    } else {
        BoxWithConstraints {
            val useRail = CamaiWindowLayout.useNavigationRail(maxWidth)

            CamaiAppShell(
                topBar = {
                    CamaiTopBar(
                        destination = destination,
                        canNavigateBack = navController.previousBackStackEntry != null,
                        onNavigateBack = { navController.popBackStack() },
                    )
                },
                bottomBar = if (useRail) {
                    null
                } else {
                    {
                        CamaiBottomBar(
                            items = topLevel.map { tab -> tab.navigationItem() },
                            selectedIndex = topLevel.indexOf(destination),
                            onSelect = { index -> onTabSelected(topLevel[index]) },
                        )
                    }
                },
            ) { contentPadding ->
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail) {
                        CamaiNavigationRail(
                            items = topLevel
                                .filter { tab -> tab != CamaiDestination.SmartCamera }
                                .map { tab -> tab.navigationItem() },
                            selectedIndex = topLevel
                                .filter { tab -> tab != CamaiDestination.SmartCamera }
                                .indexOf(destination),
                            onSelect = { index ->
                                val railTabs = topLevel.filter { tab ->
                                    tab != CamaiDestination.SmartCamera
                                }
                                onTabSelected(railTabs[index])
                            },
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(top = contentPadding.calculateTopPadding()),
                            header = {
                                CameraRailAction(
                                    selected = destination == CamaiDestination.SmartCamera,
                                    onClick = { onTabSelected(CamaiDestination.SmartCamera) },
                                )
                            },
                        )
                    }
                    NavigationContent(
                        navController = navController,
                        contentPadding = contentPadding,
                        modifier = Modifier.weight(1f),
                        displayName = displayName,
                    )
                }
            }
        }
    }
}

@Composable
private fun CamaiTopBar(
    destination: CamaiDestination,
    canNavigateBack: Boolean,
    onNavigateBack: () -> Unit,
) {
    val label = stringResource(destination.labelRes)
    when (destination) {
        CamaiDestination.Home -> CamaiTopAppBar(
            title = stringResource(R.string.app_name),
            variant = CamaiTopBarVariant.Root,
        )

        CamaiDestination.Learning,
        CamaiDestination.Practice,
        CamaiDestination.Profile,
        -> CamaiLargeTitleBar(title = label)

        CamaiDestination.SmartCamera -> CamaiTopAppBar(
            title = label,
            variant = CamaiTopBarVariant.Root,
            overMedia = true,
        )

        else -> CamaiTopAppBar(
            title = label,
            variant = CamaiTopBarVariant.Detail,
            onNavigation = if (canNavigateBack) onNavigateBack else null,
            navigationContentDescription = stringResource(R.string.action_back),
        )
    }
}

@Composable
private fun NavigationContent(
    navController: NavHostController,
    contentPadding: androidx.compose.foundation.layout.PaddingValues,
    modifier: Modifier = Modifier,
    displayName: String? = null,
) {
    Box(modifier = modifier.fillMaxSize()) {
        CamaiNavHost(
            navController = navController,
            contentPadding = contentPadding,
            displayName = displayName,
        )
    }
}

@Composable
private fun CamaiDestination.navigationItem(): CamaiNavigationItem =
    CamaiNavigationItem(
        label = stringResource(labelRes),
        icon = navigationIcon(),
    )

@Composable
private fun CameraRailAction(
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(if (selected) colors.primary else colors.primaryContainer)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = CamaiIcons.Camera,
            contentDescription = stringResource(R.string.nav_smart_camera),
            tint = if (selected) colors.onPrimary else colors.onPrimaryContainer,
            modifier = Modifier.size(26.dp),
        )
    }
}

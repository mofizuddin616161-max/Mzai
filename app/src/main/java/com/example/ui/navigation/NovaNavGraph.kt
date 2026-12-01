package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.screens.AutomationPreviewScreen
import com.example.ui.screens.ChatPreviewScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LensPreviewScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PermissionsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.MainViewModel

sealed class NovaRoute(val route: String) {
    data object Home : NovaRoute("home")
    data object Chat : NovaRoute("chat")
    data object Lens : NovaRoute("lens")
    data object Automation : NovaRoute("automation")
    data object Settings : NovaRoute("settings")
    data object Permissions : NovaRoute("permissions")
}

private data class BottomNavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomTabs = listOf(
    BottomNavTab(
        route = NovaRoute.Home.route,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_home"
    ),
    BottomNavTab(
        route = NovaRoute.Chat.route,
        labelRes = R.string.nav_chat,
        selectedIcon = Icons.Filled.ChatBubble,
        unselectedIcon = Icons.Outlined.ChatBubbleOutline,
        testTag = "nav_tab_chat"
    ),
    BottomNavTab(
        route = NovaRoute.Lens.route,
        labelRes = R.string.nav_lens,
        selectedIcon = Icons.Filled.CameraAlt,
        unselectedIcon = Icons.Outlined.CameraAlt,
        testTag = "nav_tab_lens"
    ),
    BottomNavTab(
        route = NovaRoute.Automation.route,
        labelRes = R.string.nav_automation,
        selectedIcon = Icons.Filled.Bolt,
        unselectedIcon = Icons.Outlined.Bolt,
        testTag = "nav_tab_automation"
    ),
    BottomNavTab(
        route = NovaRoute.Settings.route,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_tab_settings"
    )
)

@Composable
fun NovaAppRoot(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val navController = rememberNavController()
    val haptic = LocalHapticFeedback.current
    val hapticsEnabled = uiState.preferences.hapticFeedbackEnabled

    if (!uiState.preferences.onboardingCompleted) {
        OnboardingScreen(
            hapticsEnabled = hapticsEnabled,
            onFinish = { viewModel.completeOnboarding() },
            onOpenPermissionsAfterFinish = {
                viewModel.completeOnboarding()
                navController.navigate(NovaRoute.Permissions.route) {
                    launchSingleTop = true
                }
            }
        )
        return
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelRoute = bottomTabs.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    fun navigateTopLevel(route: String) {
        if (hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail && isTopLevelRoute) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            val label = stringResource(id = tab.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(text = label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail && isTopLevelRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            val label = stringResource(id = tab.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(text = label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = NovaRoute.Home.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(NovaRoute.Home.route) {
                        HomeScreen(
                            uiState = uiState,
                            onNavigateToRoute = { route ->
                                if (route == NovaRoute.Permissions.route) {
                                    navController.navigate(route) { launchSingleTop = true }
                                } else {
                                    navigateTopLevel(route)
                                }
                            },
                            onCycleTheme = { nextMode -> viewModel.setThemeMode(nextMode) }
                        )
                    }

                    composable(NovaRoute.Chat.route) {
                        ChatPreviewScreen(
                            uiState = uiState,
                            onOpenPermissions = {
                                navController.navigate(NovaRoute.Permissions.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(NovaRoute.Lens.route) {
                        LensPreviewScreen(
                            uiState = uiState,
                            onOpenPermissions = {
                                navController.navigate(NovaRoute.Permissions.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(NovaRoute.Automation.route) {
                        AutomationPreviewScreen(
                            uiState = uiState,
                            onOpenPermissions = {
                                navController.navigate(NovaRoute.Permissions.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(NovaRoute.Settings.route) {
                        SettingsScreen(
                            uiState = uiState,
                            onSelectTheme = { viewModel.setThemeMode(it) },
                            onToggleDynamicColor = { viewModel.setDynamicColorEnabled(it) },
                            onToggleHaptics = { viewModel.setHapticFeedbackEnabled(it) },
                            onOpenPermissions = {
                                navController.navigate(NovaRoute.Permissions.route) {
                                    launchSingleTop = true
                                }
                            },
                            onReopenOnboarding = { viewModel.reopenOnboarding() }
                        )
                    }

                    composable(NovaRoute.Permissions.route) {
                        PermissionsScreen(
                            uiState = uiState,
                            onRefreshPermissions = { viewModel.refreshPermissions() },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

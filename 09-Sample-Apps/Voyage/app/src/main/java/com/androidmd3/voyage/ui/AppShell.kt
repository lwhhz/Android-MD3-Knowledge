package com.androidmd3.voyage.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.androidmd3.voyage.data.VoyageSettings
import com.androidmd3.voyage.data.ThemeMode
import com.androidmd3.voyage.ui.adaptive.WidthClass
import com.androidmd3.voyage.ui.adaptive.rememberWidthClass
import com.androidmd3.voyage.ui.navigation.Routes
import com.androidmd3.voyage.ui.navigation.TopDestination
import com.androidmd3.voyage.ui.navigation.VoyageNavHost

@Composable
fun VoyageApp(
    settings: VoyageSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onExpressiveMotionChange: (Boolean) -> Unit,
    onSimulateFailureChange: (Boolean) -> Unit,
    onResetData: () -> Unit,
) {
    val navController = rememberNavController()
    val widthClass = rememberWidthClass()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val topLevel = currentRoute in TopDestination.entries.map { it.route }
    val showNavigation = widthClass.isAtLeastMedium || topLevel

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        if (widthClass == WidthClass.Compact) {
            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showNavigation) {
                        VoyageBottomBar(navController, currentRoute)
                    }
                },
            ) { padding ->
                VoyageNavHost(
                    navController = navController,
                    settings = settings,
                    onThemeModeChange = onThemeModeChange,
                    onDynamicColorChange = onDynamicColorChange,
                    onExpressiveMotionChange = onExpressiveMotionChange,
                    onSimulateFailureChange = onSimulateFailureChange,
                    onResetData = onResetData,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .consumeWindowInsets(padding),
                )
            }
        } else {
            Row(modifier = Modifier.fillMaxSize()) {
                VoyageRail(navController, currentRoute)
                // 大屏内容限宽并居中：正文不被拉成全宽长行（D5 / adaptive-layout.md）。
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    VoyageNavHost(
                        navController = navController,
                        settings = settings,
                        onThemeModeChange = onThemeModeChange,
                        onDynamicColorChange = onDynamicColorChange,
                        onExpressiveMotionChange = onExpressiveMotionChange,
                        onSimulateFailureChange = onSimulateFailureChange,
                        onResetData = onResetData,
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun VoyageBottomBar(navController: NavHostController, currentRoute: String?) {
    NavigationBar {
        TopDestination.entries.forEach { destination ->
            val selected = currentRoute == destination.route
            NavigationBarItem(
                selected = selected,
                onClick = { navController.navigateTopLevel(destination.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.icon,
                        contentDescription = null,
                    )
                },
                label = { Text(destination.label) },
            )
        }
    }
}

@Composable
private fun VoyageRail(navController: NavHostController, currentRoute: String?) {
    NavigationRail(modifier = Modifier.fillMaxHeight()) {
        TopDestination.entries.forEach { destination ->
            val selected = currentRoute == destination.route
            NavigationRailItem(
                selected = selected,
                onClick = { navController.navigateTopLevel(destination.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.icon,
                        contentDescription = null,
                    )
                },
                label = { Text(destination.label) },
            )
        }
    }
}

private fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

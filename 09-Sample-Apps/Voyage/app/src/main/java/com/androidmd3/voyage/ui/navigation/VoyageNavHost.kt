package com.androidmd3.voyage.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.androidmd3.voyage.data.ThemeMode
import com.androidmd3.voyage.data.VoyageSettings
import com.androidmd3.voyage.ui.screen.discover.DiscoverScreen
import com.androidmd3.voyage.ui.screen.editor.TripEditorScreen
import com.androidmd3.voyage.ui.screen.home.HomeScreen
import com.androidmd3.voyage.ui.screen.settings.SettingsScreen
import com.androidmd3.voyage.ui.screen.spec.SpecCatalogScreen
import com.androidmd3.voyage.ui.screen.spec.SpecDetailScreen
import com.androidmd3.voyage.ui.screen.trips.TripDetailScreen
import com.androidmd3.voyage.ui.screen.trips.TripsScreen

@Composable
fun VoyageNavHost(
    navController: NavHostController,
    settings: VoyageSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onExpressiveMotionChange: (Boolean) -> Unit,
    onSimulateFailureChange: (Boolean) -> Unit,
    onResetData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier,
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onOpenTrip = { navController.navigate(Routes.tripDetail(it)) },
                onOpenTrips = { navController.navigateTopLevel(Routes.TRIPS) },
                onOpenDiscover = { navController.navigateTopLevel(Routes.DISCOVER) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.TRIPS) {
            TripsScreen(
                onOpenTrip = { navController.navigate(Routes.tripDetail(it)) },
                onNewTrip = { navController.navigate(Routes.TRIP_NEW) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.DISCOVER) {
            DiscoverScreen(
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.SPEC) {
            SpecCatalogScreen(
                onOpenSpec = { navController.navigate(Routes.specDetail(it)) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                settings = settings,
                onThemeModeChange = onThemeModeChange,
                onDynamicColorChange = onDynamicColorChange,
                onExpressiveMotionChange = onExpressiveMotionChange,
                onSimulateFailureChange = onSimulateFailureChange,
                onResetData = onResetData,
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.TRIP_DETAIL,
            arguments = listOf(navArgument("tripId") { type = NavType.StringType }),
        ) { entry ->
            TripDetailScreen(
                tripId = entry.arguments?.getString("tripId").orEmpty(),
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.tripEdit(it)) },
            )
        }
        composable(Routes.TRIP_NEW) {
            TripEditorScreen(
                tripId = null,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.TRIP_EDIT,
            arguments = listOf(navArgument("tripId") { type = NavType.StringType }),
        ) { entry ->
            TripEditorScreen(
                tripId = entry.arguments?.getString("tripId"),
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.SPEC_DETAIL,
            arguments = listOf(navArgument("specId") { type = NavType.StringType }),
        ) { entry ->
            SpecDetailScreen(
                specId = entry.arguments?.getString("specId").orEmpty(),
                onBack = { navController.popBackStack() },
                onOpenRoute = { route -> navController.navigate(route) },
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

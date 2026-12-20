package com.androidmd3.voyage.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Luggage
import androidx.compose.ui.graphics.vector.ImageVector

object Routes {
    const val HOME = "home"
    const val TRIPS = "trips"
    const val DISCOVER = "discover"
    const val SPEC = "spec"
    const val SETTINGS = "settings"

    const val TRIP_DETAIL = "trip/{tripId}"
    const val TRIP_NEW = "trip_new"
    const val TRIP_EDIT = "trip/{tripId}/edit"
    const val SPEC_DETAIL = "spec/{specId}"

    fun tripDetail(tripId: String) = "trip/$tripId"
    fun tripEdit(tripId: String) = "trip/$tripId/edit"
    fun specDetail(specId: String) = "spec/$specId"
}

enum class TopDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    Home(Routes.HOME, "首页", Icons.Outlined.Home, Icons.Filled.Home),
    Trips(Routes.TRIPS, "行程", Icons.Outlined.Luggage, Icons.Filled.Luggage),
    Discover(Routes.DISCOVER, "发现", Icons.Outlined.Explore, Icons.Filled.Explore),
    Spec(Routes.SPEC, "规范", Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Filled.MenuBook),
}

package com.example.plantcarecompanion.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.plantcarecompanion.navigation.PlantCareNavHost
import com.example.plantcarecompanion.navigation.Screen
import com.example.plantcarecompanion.navigation.TopLevelDestination

/**
 * The app shell.
 *
 * Portrait: a NavigationBar at the bottom. Landscape: a NavigationRail on the left,
 * with the "Add plant" button at its top. The bar or rail only shows on the three
 * top-level screens; Detail, Edit, Camera and Light meter are pushed on top with
 * their own back arrow.
 *
 * Orientation is read from LocalConfiguration, so rotating never needs the
 * orientation to be locked.
 */
@Composable
fun PlantCareApp(navController: NavHostController = rememberNavController()) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showNavigation = TopLevelDestination.entries.any { currentDestination.isOn(it) }

    if (isLandscape) {
        Row(Modifier.fillMaxSize()) {
            if (showNavigation) {
                PlantCareNavigationRail(
                    currentDestination = currentDestination,
                    onNavigate = { navController.navigateToTopLevel(it) },
                    onAddPlant = { navController.navigate(Screen.EditPlant.createRoute()) },
                )
            }
            PlantCareNavHost(
                navController = navController,
                showFab = false,
                modifier = Modifier
                    .weight(1f)
                    .then(
                        // The rail already handles the left-hand system inset.
                        if (showNavigation) {
                            Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Start))
                        } else {
                            Modifier
                        },
                    ),
            )
        }
    } else {
        Scaffold(
            // Each screen's own Scaffold handles the status bar; this one only adds the bottom bar.
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showNavigation) {
                    PlantCareNavigationBar(
                        currentDestination = currentDestination,
                        onNavigate = { navController.navigateToTopLevel(it) },
                    )
                }
            },
        ) { innerPadding ->
            PlantCareNavHost(
                navController = navController,
                showFab = true,
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            )
        }
    }
}

@Composable
private fun PlantCareNavigationBar(
    currentDestination: NavDestination?,
    onNavigate: (TopLevelDestination) -> Unit,
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            val selected = currentDestination.isOn(destination)
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(destination) },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = null, // the label below already names the tab
                    )
                },
                label = { Text(destination.label) },
            )
        }
    }
}

@Composable
private fun PlantCareNavigationRail(
    currentDestination: NavDestination?,
    onNavigate: (TopLevelDestination) -> Unit,
    onAddPlant: () -> Unit,
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        header = {
            FloatingActionButton(
                onClick = onAddPlant,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add plant")
            }
            Spacer(Modifier.height(8.dp))
        },
    ) {
        TopLevelDestination.entries.forEach { destination ->
            val selected = currentDestination.isOn(destination)
            NavigationRailItem(
                selected = selected,
                onClick = { onNavigate(destination) },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = null,
                    )
                },
                label = { Text(destination.label) },
            )
        }
    }
}

/** True when this destination is the given tab. */
private fun NavDestination?.isOn(destination: TopLevelDestination): Boolean =
    this?.hierarchy?.any { it.route == destination.screen.route } == true

/**
 * Switch tabs the standard way: keep a single copy of each tab on the back stack,
 * and save and restore each tab's state when moving between them.
 */
private fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.screen.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

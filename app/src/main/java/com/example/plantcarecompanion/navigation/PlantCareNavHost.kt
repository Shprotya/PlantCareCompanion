package com.example.plantcarecompanion.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.plantcarecompanion.data.local.PlantWithDetails
import com.example.plantcarecompanion.ui.screens.CameraScreen
import com.example.plantcarecompanion.ui.screens.EditPlantScreen
import com.example.plantcarecompanion.ui.screens.HomeScreen
import com.example.plantcarecompanion.ui.screens.LightMeterScreen
import com.example.plantcarecompanion.ui.screens.PlantDetailScreen
import com.example.plantcarecompanion.ui.screens.PlantListScreen
import com.example.plantcarecompanion.ui.screens.SettingsScreen

/**
 * The app's navigation graph. Home is the start destination.
 *
 * @param showFab whether screens should show their own "Add plant" button.
 * It's false in landscape, where the button sits at the top of the navigation rail.
 * @param onPlantDeleted shows the Undo snackbar after a plant is deleted.
 */
@Composable
fun PlantCareNavHost(
    navController: NavHostController,
    showFab: Boolean,
    onPlantDeleted: (PlantWithDetails) -> Unit,
    modifier: Modifier = Modifier,
) {
    val plantIdArg = navArgument(Screen.ARG_PLANT_ID) { type = NavType.LongType }
    val goBack: () -> Unit = { navController.popBackStack() }
    val openDetail: (Long) -> Unit = { id -> navController.navigate(Screen.PlantDetail.createRoute(id)) }
    val addPlant: () -> Unit = { navController.navigate(Screen.EditPlant.createRoute()) }

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier,
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onPlantClick = openDetail,
                onAddPlant = addPlant,
                onSeeAllPlants = { navController.navigateToTopLevel(TopLevelDestination.PLANTS) },
                showFab = showFab,
            )
        }

        composable(Screen.PlantList.route) {
            PlantListScreen(onPlantClick = openDetail, onAddPlant = addPlant, showFab = showFab)
        }

        composable(Screen.Settings.route) {
            SettingsScreen()
        }

        composable(Screen.PlantDetail.route, arguments = listOf(plantIdArg)) {
            PlantDetailScreen(
                onBack = goBack,
                onEdit = { id -> navController.navigate(Screen.EditPlant.createRoute(id)) },
                onAddPhoto = { id -> navController.navigate(Screen.Camera.createRoute(id)) },
                onMeasureLight = { id -> navController.navigate(Screen.LightMeter.createRoute(id)) },
                onDeleted = { details ->
                    navController.popBackStack()
                    onPlantDeleted(details)
                },
            )
        }

        composable(
            Screen.EditPlant.route,
            arguments = listOf(
                navArgument(Screen.ARG_PLANT_ID) {
                    type = NavType.LongType
                    defaultValue = Screen.NO_PLANT_ID
                },
            ),
        ) {
            // The ViewModel reads plantId itself, from SavedStateHandle.
            EditPlantScreen(
                onBack = goBack,
                onSaved = { plantId, wasNew ->
                    if (wasNew) {
                        // A new plant: replace the form with its detail screen, so Back goes to where Add was pressed.
                        navController.navigate(Screen.PlantDetail.createRoute(plantId)) {
                            popUpTo(Screen.EditPlant.route) { inclusive = true }
                        }
                    } else {
                        navController.popBackStack()
                    }
                },
            )
        }

        composable(Screen.Camera.route, arguments = listOf(plantIdArg)) { entry ->
            CameraScreen(
                plantId = entry.arguments?.getLong(Screen.ARG_PLANT_ID) ?: Screen.NO_PLANT_ID,
                onBack = goBack,
            )
        }

        composable(Screen.LightMeter.route, arguments = listOf(plantIdArg)) { entry ->
            LightMeterScreen(
                plantId = entry.arguments?.getLong(Screen.ARG_PLANT_ID) ?: Screen.NO_PLANT_ID,
                onBack = goBack,
            )
        }
    }
}

/**
 * Switch tabs the standard way: keep a single copy of each tab on the back stack,
 * and save and restore each tab's state when moving between them.
 */
fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.screen.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

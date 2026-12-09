package com.example.plantcarecompanion.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Every route in the app, defined in one place.
 *
 * Only a plant's ID is passed between screens (never a whole Plant object);
 * each screen loads what it needs by that ID.
 */
sealed class Screen(val route: String) {

    // ----- Top-level destinations (bottom bar / navigation rail) -----
    data object Home : Screen("home")
    data object PlantList : Screen("plant_list")
    data object Settings : Screen("settings")

    // ----- Screens pushed on top, each with a back arrow -----

    /** Plant detail: plantId is required. */
    data object PlantDetail : Screen("plant_detail/{$ARG_PLANT_ID}") {
        fun createRoute(plantId: Long) = "plant_detail/$plantId"
    }

    /** Add or edit a plant: no plantId means "add a new plant". */
    data object EditPlant : Screen("edit_plant?$ARG_PLANT_ID={$ARG_PLANT_ID}") {
        fun createRoute(plantId: Long? = null) =
            if (plantId == null) "edit_plant" else "edit_plant?$ARG_PLANT_ID=$plantId"
    }

    /** Camera for taking a photo of one plant. */
    data object Camera : Screen("camera/{$ARG_PLANT_ID}") {
        fun createRoute(plantId: Long) = "camera/$plantId"
    }

    /** Light meter for one plant's spot. */
    data object LightMeter : Screen("light_meter/{$ARG_PLANT_ID}") {
        fun createRoute(plantId: Long) = "light_meter/$plantId"
    }

    companion object {
        const val ARG_PLANT_ID = "plantId"

        /** Used when no plantId was passed to the optional EditPlant argument. */
        const val NO_PLANT_ID = -1L
    }
}

/** The three tabs shown in the bottom bar (portrait) or navigation rail (landscape). */
enum class TopLevelDestination(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME(Screen.Home, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    PLANTS(Screen.PlantList, "Plants", Icons.AutoMirrored.Filled.List, Icons.AutoMirrored.Filled.List),
    SETTINGS(Screen.Settings, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings),
}

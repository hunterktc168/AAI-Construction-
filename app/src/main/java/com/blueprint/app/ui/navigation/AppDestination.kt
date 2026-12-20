package com.blueprint.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

enum class AppDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val stageCode: String,
    val testTag: String,
) {
    PROJECTS(
        route = "projects",
        labelRes = R.string.nav_projects,
        selectedIcon = Icons.Filled.FolderCopy,
        unselectedIcon = Icons.Outlined.FolderCopy,
        stageCode = "00",
        testTag = "nav_projects",
    ),
    INTAKE(
        route = "intake",
        labelRes = R.string.nav_intake,
        selectedIcon = Icons.Filled.ChatBubble,
        unselectedIcon = Icons.Outlined.ChatBubbleOutline,
        stageCode = "01",
        testTag = "nav_intake",
    ),
    ARCHITECTURE(
        route = "architecture",
        labelRes = R.string.nav_architecture,
        selectedIcon = Icons.Filled.Architecture,
        unselectedIcon = Icons.Outlined.Architecture,
        stageCode = "02",
        testTag = "nav_architecture",
    ),
    BLUEPRINTS(
        route = "blueprints",
        labelRes = R.string.nav_blueprints,
        selectedIcon = Icons.Filled.Description,
        unselectedIcon = Icons.Outlined.Description,
        stageCode = "03",
        testTag = "nav_blueprints",
    ),
    MATERIALS(
        route = "materials",
        labelRes = R.string.nav_materials,
        selectedIcon = Icons.Filled.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2,
        stageCode = "04",
        testTag = "nav_materials",
    ),
    THREE_D(
        route = "three_d",
        labelRes = R.string.nav_3d,
        selectedIcon = Icons.Filled.ViewInAr,
        unselectedIcon = Icons.Outlined.ViewInAr,
        stageCode = "05",
        testTag = "nav_3d",
    ),
    RESEARCH(
        route = "research",
        labelRes = R.string.nav_research,
        selectedIcon = Icons.Filled.TravelExplore,
        unselectedIcon = Icons.Outlined.TravelExplore,
        stageCode = "RX",
        testTag = "nav_research",
    );

    companion object {
        fun fromRoute(route: String?): AppDestination =
            entries.firstOrNull { it.route == route } ?: PROJECTS
    }
}

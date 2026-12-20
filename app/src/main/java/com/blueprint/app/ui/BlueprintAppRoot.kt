package com.blueprint.app.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.blueprint.app.ui.navigation.AppDestination
import com.blueprint.app.ui.navigation.BlueprintBottomBar
import com.blueprint.app.ui.navigation.BlueprintNavigationRail
import com.blueprint.app.ui.intake.IntakeScreen
import com.blueprint.app.ui.screens.ProjectListScreen
import com.blueprint.app.ui.screens.StageStubScreen
import com.example.R

@Composable
fun BlueprintAppRoot(
    viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory),
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = AppDestination.fromRoute(backStackEntry?.destination?.route)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val navigateTo: (AppDestination) -> Unit = { destination ->
        if (destination != currentDestination) {
            navController.navigate(destination.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                BlueprintNavigationRail(
                    currentDestination = currentDestination,
                    onNavigate = navigateTo,
                )
                BlueprintNavHost(
                    navController = navController,
                    uiState = uiState,
                    viewModel = viewModel,
                    onNavigate = navigateTo,
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    BlueprintBottomBar(
                        currentDestination = currentDestination,
                        onNavigate = navigateTo,
                    )
                },
            ) { innerPadding ->
                BlueprintNavHost(
                    navController = navController,
                    uiState = uiState,
                    viewModel = viewModel,
                    onNavigate = navigateTo,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun BlueprintNavHost(
    navController: androidx.navigation.NavHostController,
    uiState: ProjectsUiState,
    viewModel: MainViewModel,
    onNavigate: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = AppDestination.PROJECTS.route,
        modifier = modifier,
    ) {
        composable(AppDestination.PROJECTS.route) {
            ProjectListScreen(
                uiState = uiState,
                onCreateProject = { name -> viewModel.createProject(name) },
                onRenameProject = { id, name -> viewModel.renameProject(id, name) },
                onDeleteProject = { id -> viewModel.deleteProject(id) },
                onOpenProject = { project ->
                    viewModel.openProject(project.id)
                    onNavigate(AppDestination.INTAKE)
                },
            )
        }
        composable(AppDestination.INTAKE.route) {
            IntakeScreen(
                activeProject = uiState.activeProject,
                onSelectProjectClick = { onNavigate(AppDestination.PROJECTS) },
            )
        }
        composable(AppDestination.ARCHITECTURE.route) {
            StageStubScreen(
                destination = AppDestination.ARCHITECTURE,
                subtitleRes = R.string.architecture_subtitle,
                detailRes = R.string.architecture_detail,
                activeProject = uiState.activeProject,
                onSelectProjectClick = { onNavigate(AppDestination.PROJECTS) },
            )
        }
        composable(AppDestination.BLUEPRINTS.route) {
            StageStubScreen(
                destination = AppDestination.BLUEPRINTS,
                subtitleRes = R.string.blueprints_subtitle,
                detailRes = R.string.blueprints_detail,
                activeProject = uiState.activeProject,
                onSelectProjectClick = { onNavigate(AppDestination.PROJECTS) },
            )
        }
        composable(AppDestination.MATERIALS.route) {
            StageStubScreen(
                destination = AppDestination.MATERIALS,
                subtitleRes = R.string.materials_subtitle,
                detailRes = R.string.materials_detail,
                activeProject = uiState.activeProject,
                onSelectProjectClick = { onNavigate(AppDestination.PROJECTS) },
            )
        }
        composable(AppDestination.THREE_D.route) {
            StageStubScreen(
                destination = AppDestination.THREE_D,
                subtitleRes = R.string.render_3d_subtitle,
                detailRes = R.string.render_3d_detail,
                activeProject = uiState.activeProject,
                onSelectProjectClick = { onNavigate(AppDestination.PROJECTS) },
            )
        }
        composable(AppDestination.RESEARCH.route) {
            StageStubScreen(
                destination = AppDestination.RESEARCH,
                subtitleRes = R.string.research_subtitle,
                detailRes = R.string.research_detail,
                activeProject = uiState.activeProject,
                onSelectProjectClick = { onNavigate(AppDestination.PROJECTS) },
            )
        }
    }
}

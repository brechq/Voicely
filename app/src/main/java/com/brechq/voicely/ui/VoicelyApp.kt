package com.brechq.voicely.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.brechq.voicely.AppContainer
import com.brechq.voicely.MainActivity
import com.brechq.voicely.core.design.components.VoicelyBottomNavBar
import com.brechq.voicely.core.design.components.VoicelyNavItem
import com.brechq.voicely.core.design.icons.VoicelyIcons
import com.brechq.voicely.core.design.theme.VoicelyTheme
import com.brechq.voicely.ui.about.AboutScreen
import com.brechq.voicely.ui.models.LocalModelsScreen
import com.brechq.voicely.ui.models.ModelSetupScreen
import com.brechq.voicely.ui.models.ModelsViewModel
import com.brechq.voicely.ui.notes.NotesScreen
import com.brechq.voicely.ui.notes.NotesViewModel
import com.brechq.voicely.ui.record.RecordScreen
import com.brechq.voicely.ui.record.RecordViewModel

object VoicelyRoutes {
    const val RECORD = MainActivity.TAB_RECORD
    const val NOTES = MainActivity.TAB_NOTES
    const val MODELS = MainActivity.TAB_MODELS
    const val MODEL_SETUP = "model_setup"
    const val ABOUT = MainActivity.TAB_ABOUT
}

@Composable
fun VoicelyApp(
    container: AppContainer,
    requestedTab: String?,
    onConsumeRequestedTab: () -> Unit,
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val navItems = remember {
        listOf(
            VoicelyNavItem(VoicelyRoutes.RECORD, "Record", VoicelyIcons.Mic),
            VoicelyNavItem(VoicelyRoutes.NOTES, "Notes", VoicelyIcons.Notes),
            VoicelyNavItem(VoicelyRoutes.MODELS, "Models", VoicelyIcons.Models),
            VoicelyNavItem(VoicelyRoutes.ABOUT, "About", VoicelyIcons.About),
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: VoicelyRoutes.RECORD
    val selectedTabRoute = if (currentRoute == VoicelyRoutes.MODEL_SETUP) {
        VoicelyRoutes.MODELS
    } else {
        currentRoute
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(requestedTab) {
        val target = requestedTab
        if (target != null && target in setOf(
                VoicelyRoutes.RECORD,
                VoicelyRoutes.NOTES,
                VoicelyRoutes.MODELS,
                VoicelyRoutes.ABOUT,
            )
        ) {
            navigateToTab(target)
            onConsumeRequestedTab()
        }
    }

    val recordViewModel: RecordViewModel = viewModel(
        factory = RecordViewModel.factory(container),
    )
    val notesViewModel: NotesViewModel = viewModel(
        factory = NotesViewModel.factory(container.notesRepository),
    )
    val modelsViewModel: ModelsViewModel = viewModel(
        factory = ModelsViewModel.factory(container),
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = VoicelyTheme.colors.stoneCanvas,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            VoicelyBottomNavBar(
                items = navItems,
                selectedRoute = selectedTabRoute,
                onItemSelected = { navigateToTab(it) },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavHost(
                navController = navController,
                startDestination = VoicelyRoutes.RECORD,
            ) {
                composable(VoicelyRoutes.RECORD) {
                    RecordScreen(
                        viewModel = recordViewModel,
                        snackbarHostState = snackbarHostState,
                        onOpenModels = { navigateToTab(VoicelyRoutes.MODELS) },
                    )
                }
                composable(VoicelyRoutes.NOTES) {
                    NotesScreen(
                        viewModel = notesViewModel,
                        snackbarHostState = snackbarHostState,
                    )
                }
                composable(VoicelyRoutes.MODELS) {
                    LocalModelsScreen(
                        viewModel = modelsViewModel,
                        snackbarHostState = snackbarHostState,
                        onOpenSetup = {
                            navController.navigate(VoicelyRoutes.MODEL_SETUP) {
                                launchSingleTop = true
                            }
                        },
                    )
                }
                composable(VoicelyRoutes.MODEL_SETUP) {
                    ModelSetupScreen(
                        viewModel = modelsViewModel,
                        onBackToModels = {
                            navController.popBackStack()
                        },
                    )
                }
                composable(VoicelyRoutes.ABOUT) {
                    AboutScreen(snackbarHostState = snackbarHostState)
                }
            }
        }
    }
}

package com.jbuilds.bingemode.ui

import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jbuilds.bingemode.data.model.Show
import com.jbuilds.bingemode.ui.screens.AddShowScreen
import com.jbuilds.bingemode.ui.screens.ArtworkGalleryScreen
import com.jbuilds.bingemode.ui.screens.BingeDashboardScreen
import com.jbuilds.bingemode.ui.screens.EditShowScreen
import com.jbuilds.bingemode.ui.screens.SectionGridScreen
import com.jbuilds.bingemode.ui.screens.SettingsPage
import com.jbuilds.bingemode.ui.screens.BackupRestoreScreen
import com.jbuilds.bingemode.ui.screens.TmdbSettingsScreen
import com.jbuilds.bingemode.ui.screens.AboutSettingsScreen
import com.jbuilds.bingemode.ui.screens.SettingsScreen
import com.jbuilds.bingemode.ui.screens.ShowChecklistScreen
import com.jbuilds.bingemode.ui.screens.ThemeAndAppearanceScreen
import com.jbuilds.bingemode.ui.theme.BingeModeTheme
import com.jbuilds.bingemode.ui.viewmodel.BingeViewModel

@Composable
fun BingeModeApp(
    viewModel: BingeViewModel,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val displayMode by viewModel.displayMode.collectAsStateWithLifecycle()
    val elementBorders by viewModel.elementBorders.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    val isSystemDark = isSystemInDarkTheme()
    val darkTheme = when (displayMode) {
        "dark", "amoled" -> true
        "light" -> false
        else -> isSystemDark
    }

    SideEffect {
        activity?.window?.let { window ->
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    BingeModeTheme(
        darkTheme = darkTheme,
        themeMode = themeMode,
        isAmoled = displayMode == "amoled",
        elementBorders = elementBorders
    ) {
        val navController = rememberNavController()
        val openArtwork: (Show) -> Unit = { item ->
            val title = Uri.encode(item.title)
            navController.navigate("artwork_gallery/${item.tmdbId ?: 0}/${item.isMovie()}?title=$title")
        }
        val motion = MaterialTheme.motionScheme
        val currentIntent = activity?.intent
        val targetRoute = currentIntent?.getStringExtra("target_route")

        LaunchedEffect(targetRoute) {
            if (!targetRoute.isNullOrEmpty()) {
                navController.navigate(targetRoute) {
                    popUpTo("dashboard") { inclusive = false }
                }
                currentIntent.removeExtra("target_route")
            }
        }

        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            enterTransition = {
                slideInHorizontally(animationSpec = motion.defaultSpatialSpec()) { it / 8 } +
                    fadeIn(animationSpec = motion.defaultEffectsSpec())
            },
            exitTransition = {
                slideOutHorizontally(animationSpec = motion.fastSpatialSpec()) { -it / 8 } +
                    fadeOut(animationSpec = motion.fastEffectsSpec())
            },
            popEnterTransition = {
                slideInHorizontally(animationSpec = motion.defaultSpatialSpec()) { -it / 8 } +
                    fadeIn(animationSpec = motion.defaultEffectsSpec())
            },
            popExitTransition = {
                slideOutHorizontally(animationSpec = motion.fastSpatialSpec()) { it / 8 } +
                    fadeOut(animationSpec = motion.fastEffectsSpec())
            }
        ) {
            composable("dashboard") {
                BingeDashboardScreen(
                    viewModel = viewModel,
                    onNavigateToAddShow = { navController.navigate("add_show") },
                    onNavigateToChecklist = { id -> navController.navigate("checklist/$id") },
                    onNavigateToSectionGrid = { sectionId -> navController.navigate("section_grid/$sectionId") },
                    onOpenSettingsPage = { navController.navigate(it.route) },
                    onNavigateToArtworkGallery = openArtwork
                )
            }
            composable("add_show") {
                AddShowScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("settings") {
                SettingsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onOpenPage = { navController.navigate(it.route) }
                )
            }
            composable(SettingsPage.Appearance.route) {
                ThemeAndAppearanceScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(SettingsPage.Backup.route) {
                BackupRestoreScreen(viewModel, onNavigateBack = { navController.popBackStack() })
            }
            composable(SettingsPage.Tmdb.route) {
                TmdbSettingsScreen(viewModel, onNavigateBack = { navController.popBackStack() })
            }
            composable(SettingsPage.About.route) {
                AboutSettingsScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable("checklist/{showId}") { backStackEntry ->
                val showId = backStackEntry.arguments?.getString("showId")?.toIntOrNull() ?: 0
                ShowChecklistScreen(
                    showId = showId,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEditShow = { id -> navController.navigate("edit_show/$id") }
                )
            }
            composable("edit_show/{showId}") { backStackEntry ->
                val showId = backStackEntry.arguments?.getString("showId")?.toIntOrNull() ?: 0
                EditShowScreen(
                    showId = showId,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("artwork_gallery/{tmdbId}/{isMovie}?title={title}") { backStackEntry ->
                val tmdbId = backStackEntry.arguments?.getString("tmdbId")?.toIntOrNull() ?: 0
                val isMovie = backStackEntry.arguments?.getString("isMovie")?.toBooleanStrictOrNull() ?: false
                val title = backStackEntry.arguments?.getString("title").orEmpty()
                ArtworkGalleryScreen(
                    tmdbId = tmdbId,
                    isMovie = isMovie,
                    title = title,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("section_grid/{sectionId}") { backStackEntry ->
                val sectionId = backStackEntry.arguments?.getString("sectionId") ?: ""
                SectionGridScreen(
                    sectionId = sectionId,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToArtworkGallery = openArtwork
                )
            }
        }
    }
}

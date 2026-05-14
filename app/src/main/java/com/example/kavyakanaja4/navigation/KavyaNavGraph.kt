package com.example.kavyakanaja4.navigation

import android.net.Uri
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.kavyakanaja4.ui.components.KavyaBottomBar
import com.example.kavyakanaja4.ui.screens.FavoritesScreen
import com.example.kavyakanaja4.ui.screens.HomeScreen
import com.example.kavyakanaja4.ui.screens.PoemDetailScreen
import com.example.kavyakanaja4.ui.screens.PoetDetailScreen
import com.example.kavyakanaja4.ui.screens.PoetsScreen
import com.example.kavyakanaja4.ui.screens.SettingsScreen
import com.example.kavyakanaja4.ui.screens.auth.CreateAccountScreen
import com.example.kavyakanaja4.ui.screens.auth.LoginScreen
import com.example.kavyakanaja4.ui.screens.auth.SplashScreen
import com.example.kavyakanaja4.viewmodel.KavyaViewModel

@Composable
fun KavyaNavGraph(viewModel: KavyaViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route
    val showBottomBar = currentRoute in KavyaDestination.bottomItems.map { it.route }

    LaunchedEffect(uiState.session.isLoading, uiState.session.isLoggedIn, currentRoute) {
        if (!uiState.session.isLoading) {
            val authRoutes = setOf(KavyaRoutes.SPLASH, KavyaRoutes.LOGIN, KavyaRoutes.CREATE_ACCOUNT)
            if (uiState.session.isLoggedIn && currentRoute in authRoutes) {
                navController.navigate(KavyaDestination.Home.route) {
                    popUpTo(KavyaRoutes.SPLASH) { inclusive = true }
                    launchSingleTop = true
                }
            }
            if (!uiState.session.isLoggedIn && currentRoute !in setOf(KavyaRoutes.LOGIN, KavyaRoutes.CREATE_ACCOUNT)) {
                navController.navigate(KavyaRoutes.LOGIN) {
                    popUpTo(if (currentRoute == KavyaRoutes.SPLASH) KavyaRoutes.SPLASH else KavyaDestination.Home.route) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                KavyaBottomBar(
                    currentDestination = currentDestination,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = KavyaRoutes.SPLASH,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 5 } },
            exitTransition = { fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { -it / 8 } },
            popEnterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(260)) { -it / 5 } },
            popExitTransition = { fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { it / 8 } }
        ) {
            composable(KavyaRoutes.SPLASH) { SplashScreen() }
            composable(KavyaRoutes.LOGIN) {
                LoginScreen(
                    form = uiState.authForm,
                    onEmailChange = viewModel::updateAuthEmail,
                    onPasswordChange = viewModel::updateAuthPassword,
                    onTogglePassword = viewModel::togglePasswordVisibility,
                    onLogin = viewModel::login,
                    onCreateAccount = {
                        viewModel.clearAuthForm()
                        navController.navigate(KavyaRoutes.CREATE_ACCOUNT)
                    }
                )
            }
            composable(KavyaRoutes.CREATE_ACCOUNT) {
                CreateAccountScreen(
                    form = uiState.authForm,
                    onNameChange = viewModel::updateAuthName,
                    onEmailChange = viewModel::updateAuthEmail,
                    onPasswordChange = viewModel::updateAuthPassword,
                    onTogglePassword = viewModel::togglePasswordVisibility,
                    onCreateAccount = viewModel::createAccount,
                    onLogin = {
                        viewModel.clearAuthForm()
                        navController.popBackStack()
                    }
                )
            }
            composable(KavyaDestination.Home.route) {
                HomeScreen(
                    uiState = uiState,
                    onSearchChange = viewModel::updateSearchQuery,
                    onOpenPoem = { navController.navigateToPoem(it) },
                    onToggleFavorite = viewModel::toggleFavorite
                )
            }
            composable(KavyaDestination.Poets.route) {
                PoetsScreen(poets = uiState.poets, onOpenPoet = { navController.navigateToPoet(it) })
            }
            composable(KavyaDestination.Favorites.route) {
                FavoritesScreen(
                    poems = uiState.favoritePoems,
                    favoritePoemIds = uiState.favoritePoemIds,
                    onOpenPoem = { navController.navigateToPoem(it) },
                    onToggleFavorite = viewModel::toggleFavorite
                )
            }
            composable(KavyaDestination.Settings.route) {
                SettingsScreen(
                    userName = uiState.session.name,
                    darkMode = uiState.darkMode,
                    onDarkModeChange = viewModel::toggleDarkMode,
                    onPreviewPoemDate = viewModel::previewPoemOfTheDayForDate,
                    onBackToToday = viewModel::resetPoemOfTheDayPreview,
                    onLogout = viewModel::logout
                )
            }
            composable(KavyaRoutes.POEM_DETAIL) { entry ->
                val poemId = safeDecodeArgument(entry.arguments?.getString(KavyaRoutes.POEM_ID))
                val poem = uiState.poems.firstOrNull { it.id == poemId }
                PoemDetailScreen(
                    poem = poem,
                    audioState = uiState.audioState,
                    selectedMeaning = uiState.selectedMeaning,
                    isFavorite = poem?.id in uiState.favoritePoemIds,
                    onBack = { navController.popBackStack() },
                    onToggleFavorite = { poem?.let { viewModel.toggleFavorite(it.id) } },
                    onMeaningClick = viewModel::selectMeaning,
                    onDismissMeaning = viewModel::clearMeaning,
                    onPlay = { poem?.let(viewModel::playPoem) },
                    onPause = viewModel::pauseAudio,
                    onSeek = viewModel::seekAudio,
                    onSkip = viewModel::skipAudio
                )
            }
            composable(KavyaRoutes.POET_DETAIL) { entry ->
                val poetId = safeDecodeArgument(entry.arguments?.getString(KavyaRoutes.POET_ID))
                val poet = uiState.poets.firstOrNull { it.id == poetId }
                PoetDetailScreen(
                    poet = poet,
                    poems = uiState.poems.filter { it.poetId == poetId },
                    favoritePoemIds = uiState.favoritePoemIds,
                    onBack = { navController.popBackStack() },
                    onOpenPoem = { navController.navigateToPoem(it) },
                    onToggleFavorite = viewModel::toggleFavorite
                )
            }
        }
    }
}

private fun safeDecodeArgument(value: String?): String? {
    return try {
        value?.takeIf { it.isNotBlank() }?.let(Uri::decode)?.takeIf { it.isNotBlank() }
    } catch (e: Exception) {
        null
    }
}

private fun NavHostController.navigateToPoem(poemId: String?) {
    val safeId = poemId?.takeIf { it.isNotBlank() } ?: return
    try {
        navigate(KavyaRoutes.poemDetail(safeId))
    } catch (e: Exception) {
        // Ignore invalid route arguments so the current screen stays open.
    }
}

private fun NavHostController.navigateToPoet(poetId: String?) {
    val safeId = poetId?.takeIf { it.isNotBlank() } ?: return
    try {
        navigate(KavyaRoutes.poetDetail(safeId))
    } catch (e: Exception) {
        // Ignore invalid route arguments so the current screen stays open.
    }
}

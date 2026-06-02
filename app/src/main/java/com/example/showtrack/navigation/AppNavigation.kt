package com.example.showtrack.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.*
import androidx.navigation.compose.*
import com.example.presentation.about.ui.AboutScreen
import com.example.presentation.favorites.ui.FavoritesScreen
import com.example.presentation.login.ui.LoginScreen
import com.example.presentation.moviedetail.ui.MovieDetailScreen
import com.example.presentation.movielist.ui.MovieListScreen
import com.example.showtrack.firestore.ProfileScreen

private const val MOVIE_DETAIL_ROUTE = "movie_detail/{movieId}"
private fun movieDetailRoute(id: Int) = "movie_detail/$id"

sealed class BottomTab(val route: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val label: String) {
    data object Shows : BottomTab("shows", Icons.Default.Home, "Сериалы")
    data object Favorites : BottomTab("favorites", Icons.Default.Favorite, "Избранное")
    data object About : BottomTab("about", Icons.Default.Info, "О нас")
    data object Profile : BottomTab("profile", Icons.Default.Person, "Профиль")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val bottomTabs = listOf(BottomTab.Shows, BottomTab.Favorites, BottomTab.About, BottomTab.Profile)

    NavHost(navController = navController, startDestination = "login") {

        // Пункт 2: Экран авторизации — стартовый
        composable("login") {
            LoginScreen(onLoginSuccess = {
                navController.navigate("main") {
                    popUpTo("login") { inclusive = true }
                }
            })
        }

        // Основная навигация с Bottom Bar
        composable("main") {
            val innerNavController = rememberNavController()

            Scaffold(
                bottomBar = {
                    NavigationBar {
                        val currentBackStack by innerNavController.currentBackStackEntryAsState()
                        val currentRoute = currentBackStack?.destination?.route
                        bottomTabs.forEach { tab ->
                            NavigationBarItem(
                                icon = { Icon(tab.icon, tab.label) },
                                label = { Text(tab.label) },
                                selected = currentRoute == tab.route,
                                onClick = {
                                    innerNavController.navigate(tab.route) {
                                        popUpTo(innerNavController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                }
            ) { padding ->
                NavHost(
                    navController = innerNavController,
                    startDestination = BottomTab.Shows.route,
                    modifier = Modifier.padding(padding)
                ) {
                    composable(BottomTab.Shows.route) {
                        MovieListScreen(onMovieClick = { id ->
                            innerNavController.navigate(movieDetailRoute(id))
                        })
                    }
                    composable(BottomTab.Favorites.route) {
                        FavoritesScreen(onMovieClick = { id ->
                            innerNavController.navigate(movieDetailRoute(id))
                        })
                    }
                    // Пункт 3: экран О нас с картой
                    composable(BottomTab.About.route) {
                        AboutScreen(onBack = { innerNavController.popBackStack() })
                    }
                    // Пункты 2, 5, 6: FCM-токен, Remote Config, Firestore профиль
                    composable(BottomTab.Profile.route) {
                        ProfileScreen()
                    }
                    composable(
                        route = MOVIE_DETAIL_ROUTE,
                        arguments = listOf(navArgument("movieId") { type = NavType.IntType })
                    ) { back ->
                        val id = back.arguments?.getInt("movieId") ?: return@composable
                        MovieDetailScreen(movieId = id, onBack = { innerNavController.popBackStack() })
                    }
                }
            }
        }
    }
}

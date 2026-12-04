package com.pocketmedia.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pocketmedia.app.ui.screens.*
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

sealed class Screen(val route: String, val title: String) {
    object Home : Screen("home", "Home")
    object MediaHub : Screen("media_hub", "Media")
    object WebsiteHub : Screen("website_hub", "Websites")
    object PublicHost : Screen("publichost", "PublicHost")
    object Settings : Screen("settings", "Settings")

    // Additional Detail Destinations
    object WebsitePreview : Screen("website_preview/{url}/{title}", "Website Preview") {
        fun createRoute(url: String, title: String): String {
            val encodedUrl = URLEncoder.encode(url, StandardCharsets.UTF_8.name())
            val encodedTitle = URLEncoder.encode(title, StandardCharsets.UTF_8.name())
            return "website_preview/$encodedUrl/$encodedTitle"
        }
    }
    object Diagnostics : Screen("diagnostics", "Diagnostics")
    object AccessLogs : Screen("access_logs", "Access Logs")
    object StorageManager : Screen("storage_manager", "Storage Manager")
    object Security : Screen("security", "Security")
    object AppInfo : Screen("app_info", "App Info")
    object Help : Screen("help", "Help")
    object PermissionManager : Screen("permission_manager", "Permissions")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PocketMediaComposeApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomBarRoutes = setOf(
        Screen.Home.route,
        Screen.MediaHub.route,
        Screen.WebsiteHub.route,
        Screen.PublicHost.route,
        Screen.Settings.route
    )

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        selected = currentRoute == Screen.Home.route,
                        onClick = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Media") },
                        label = { Text("Media") },
                        selected = currentRoute == Screen.MediaHub.route,
                        onClick = {
                            navController.navigate(Screen.MediaHub.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Web, contentDescription = "Websites") },
                        label = { Text("Websites") },
                        selected = currentRoute == Screen.WebsiteHub.route,
                        onClick = {
                            navController.navigate(Screen.WebsiteHub.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Cloud, contentDescription = "PublicHost") },
                        label = { Text("PublicHost") },
                        selected = currentRoute == Screen.PublicHost.route,
                        onClick = {
                            navController.navigate(Screen.PublicHost.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") },
                        selected = currentRoute == Screen.Settings.route,
                        onClick = {
                            navController.navigate(Screen.Settings.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(tween(250)) + slideInHorizontally(animationSpec = tween(250), initialOffsetX = { 200 }) },
            exitTransition = { fadeOut(tween(250)) + slideOutHorizontally(animationSpec = tween(250), targetOffsetX = { -200 }) },
            popEnterTransition = { fadeIn(tween(250)) + slideInHorizontally(animationSpec = tween(250), initialOffsetX = { -200 }) },
            popExitTransition = { fadeOut(tween(250)) + slideOutHorizontally(animationSpec = tween(250), targetOffsetX = { 200 }) }
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToPublicHost = { navController.navigate(Screen.PublicHost.route) },
                    onNavigateToMediaHub = { navController.navigate(Screen.MediaHub.route) },
                    onNavigateToWebsiteHub = { navController.navigate(Screen.WebsiteHub.route) },
                    onNavigateToDiagnostics = { navController.navigate(Screen.Diagnostics.route) },
                    onNavigateToLogs = { navController.navigate(Screen.AccessLogs.route) },
                    onNavigateToStorage = { navController.navigate(Screen.StorageManager.route) },
                    onNavigateToPermissions = { navController.navigate(Screen.PermissionManager.route) }
                )
            }
            composable(Screen.MediaHub.route) {
                MediaScreen()
            }
            composable(Screen.WebsiteHub.route) {
                WebsitesScreen(
                    onNavigateToPreview = { url, title ->
                        navController.navigate(Screen.WebsitePreview.createRoute(url, title))
                    }
                )
            }
            composable(
                route = Screen.WebsitePreview.route,
                arguments = listOf(
                    navArgument("url") { type = NavType.StringType },
                    navArgument("title") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val encodedUrl = backStackEntry.arguments?.getString("url") ?: ""
                val encodedTitle = backStackEntry.arguments?.getString("title") ?: "Website Live Preview"
                val decodedUrl = URLDecoder.decode(encodedUrl, StandardCharsets.UTF_8.name())
                val decodedTitle = URLDecoder.decode(encodedTitle, StandardCharsets.UTF_8.name())

                WebsitePreviewScreen(
                    previewUrl = decodedUrl,
                    websiteTitle = decodedTitle,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.PublicHost.route) {
                PublicHostScreen(
                    onNavigateToDiagnostics = { navController.navigate(Screen.Diagnostics.route) }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onNavigateToDiagnostics = { navController.navigate(Screen.Diagnostics.route) },
                    onNavigateToLogs = { navController.navigate(Screen.AccessLogs.route) },
                    onNavigateToSecurity = { navController.navigate(Screen.Security.route) },
                    onNavigateToStorage = { navController.navigate(Screen.StorageManager.route) },
                    onNavigateToAppInfo = { navController.navigate(Screen.AppInfo.route) },
                    onNavigateToHelp = { navController.navigate(Screen.Help.route) },
                    onNavigateToPermissions = { navController.navigate(Screen.PermissionManager.route) }
                )
            }
            composable(Screen.Diagnostics.route) {
                DiagnosticsScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.AccessLogs.route) {
                AccessLogsScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.StorageManager.route) {
                StorageManagerScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Security.route) {
                SecurityScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.AppInfo.route) {
                AppInfoScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.Help.route) {
                HelpScreen(onNavigateBack = { navController.popBackStack() })
            }
            composable(Screen.PermissionManager.route) {
                PermissionManagerScreen(onNavigateBack = { navController.popBackStack() })
            }
        }
    }
}

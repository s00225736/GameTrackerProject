package com.example.gametrackerproject.ui

import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

/**
 * Enum defining the 6 screens in our app (following Google's Cupcake codelab pattern).
 */
enum class GameScreen {
    Home,
    Search,
    Profile,
    Activity,
    LogGame,
    GameDetail
}

data class NavTab(val label: String, val route: String, val icon: ImageVector)

/**
 * Root composable that manages navigation and switches between a Bottom Bar (portrait)
 * and a left-side Navigation Rail (landscape) to match our Penpot wireframes.
 */
@Composable
fun GameTrackerApp(viewModel: GameViewModel) {
    val navController = rememberNavController()

    // Detect screen orientation so the layout adapts cleanly in landscape mode
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val mainTabs = listOf(
        NavTab("Home", GameScreen.Home.name, Icons.Default.Home),
        NavTab("Profile", GameScreen.Profile.name, Icons.Default.Person),
        NavTab("Activity", GameScreen.Activity.name, Icons.Default.DateRange)
    )

    val showMainNav = currentRoute in mainTabs.map { it.route }

    val onTabSelected: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showMainNav && !isLandscape) {
                NavigationBar {
                    mainTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { onTabSelected(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (currentRoute == GameScreen.Home.name) {
                FloatingActionButton(
                    onClick = {
                        navController.navigate(
                            "${GameScreen.LogGame.name}?gameId=-1&prefillTitle=&prefillPlatform="
                        )
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Log a Game")
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showMainNav && isLandscape) {
                NavigationRail {
                    mainTabs.forEach { tab ->
                        NavigationRailItem(
                            selected = currentRoute == tab.route,
                            onClick = { onTabSelected(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }

            NavHost(
                navController = navController,
                startDestination = GameScreen.Home.name,
                modifier = Modifier.weight(1f)
            ) {
                // 1. Home Dashboard (Start Destination)
                composable(GameScreen.Home.name) {
                    HomeScreen(
                        viewModel = viewModel,
                        onSearchClick = { navController.navigate(GameScreen.Search.name) },
                        onGameClick = { gameId ->
                            navController.navigate("${GameScreen.GameDetail.name}/$gameId?gameTitle=")
                        }
                    )
                }

                // 2. Log / Edit Game Form (CREATE & UPDATE)
                composable(
                    route = "${GameScreen.LogGame.name}?gameId={gameId}&prefillTitle={prefillTitle}&prefillPlatform={prefillPlatform}",
                    arguments = listOf(
                        navArgument("gameId") {
                            type = NavType.IntType
                            defaultValue = -1
                        },
                        navArgument("prefillTitle") {
                            type = NavType.StringType
                            defaultValue = ""
                        },
                        navArgument("prefillPlatform") {
                            type = NavType.StringType
                            defaultValue = ""
                        }
                    )
                ) { backStackEntry ->
                    val gameId = backStackEntry.arguments?.getInt("gameId") ?: -1
                    val prefillTitle = backStackEntry.arguments?.getString("prefillTitle") ?: ""
                    val prefillPlatform = backStackEntry.arguments?.getString("prefillPlatform") ?: ""
                    LogGameScreen(
                        gameId = gameId,
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() },
                        prefillTitle = prefillTitle,
                        prefillPlatform = prefillPlatform
                    )
                }

                // 3. Search & Filter Screen
                composable(GameScreen.Search.name) {
                    SearchScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onGameClick = { gameId ->
                            navController.navigate("${GameScreen.GameDetail.name}/$gameId?gameTitle=")
                        },
                        onCatalogGameClick = { title ->
                            val encodedTitle = Uri.encode(title)
                            navController.navigate("${GameScreen.GameDetail.name}/-1?gameTitle=$encodedTitle")
                        }
                    )
                }

                // 4. Activity Diary Feed Screen
                composable(GameScreen.Activity.name) {
                    ActivityScreen(
                        viewModel = viewModel,
                        onGameClick = { gameId ->
                            navController.navigate("${GameScreen.GameDetail.name}/$gameId?gameTitle=")
                        }
                    )
                }

                // 5. Game Detail Screen (Supports both logged games and unlogged catalog games)
                composable(
                    route = "${GameScreen.GameDetail.name}/{gameId}?gameTitle={gameTitle}",
                    arguments = listOf(
                        navArgument("gameId") { type = NavType.IntType },
                        navArgument("gameTitle") {
                            type = NavType.StringType
                            defaultValue = ""
                        }
                    )
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getInt("gameId") ?: -1
                    val gameTitle = backStackEntry.arguments?.getString("gameTitle") ?: ""
                    GameDetailScreen(
                        gameId = id,
                        gameTitle = gameTitle,
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onEditGame = { editId ->
                            navController.navigate(
                                "${GameScreen.LogGame.name}?gameId=$editId&prefillTitle=&prefillPlatform="
                            )
                        },
                        onLogNewGame = { titleToLog, defaultPlatform ->
                            val encodedTitle = Uri.encode(titleToLog)
                            val encodedPlatform = Uri.encode(defaultPlatform)
                            navController.navigate(
                                "${GameScreen.LogGame.name}?gameId=-1&prefillTitle=$encodedTitle&prefillPlatform=$encodedPlatform"
                            )
                        }
                    )
                }

                // 6. Profile & Settings Screen (Stats + Dark Mode Toggle)
                composable(GameScreen.Profile.name) {
                    ProfileScreen(viewModel = viewModel)
                }
            }
        }
    }
}
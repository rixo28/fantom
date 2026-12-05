package com.noshorts.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.noshorts.app.ui.HomeScreen
import com.noshorts.app.ui.PlayerScreen
import com.noshorts.app.ui.SearchScreen
import com.noshorts.app.ui.SettingsScreen
import com.noshorts.app.ui.theme.NoShortsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NoShortsTheme {
                NoShortsApp()
            }
        }
    }
}

object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val PLAYER = "player"
}

@Composable
fun NoShortsApp(viewModel: MainViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Chargement initial de « À la une » si une clé API est déjà enregistrée.
    LaunchedEffect(Unit) { viewModel.refreshIfPossible() }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            // Barre de navigation volontairement SANS onglet « Shorts » :
            // la destination n'existe pas dans le graphe de navigation.
            if (currentRoute != Routes.PLAYER) {
                NavigationBar(containerColor = Color(0xFF0A0A0A)) {
                    BottomItem(
                        label = "Accueil",
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        selected = currentRoute == Routes.HOME,
                        onClick = { navigateTo(navController, Routes.HOME) }
                    )
                    BottomItem(
                        label = "Recherche",
                        icon = { Icon(Icons.Default.Search, contentDescription = null) },
                        selected = currentRoute == Routes.SEARCH,
                        onClick = { navigateTo(navController, Routes.SEARCH) }
                    )
                    BottomItem(
                        label = "Réglages",
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        selected = currentRoute == Routes.SETTINGS,
                        onClick = { navigateTo(navController, Routes.SETTINGS) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) { HomeScreen(viewModel) }
            composable(Routes.SEARCH) { SearchScreen(viewModel) }
            composable(Routes.SETTINGS) { SettingsScreen(viewModel) }
            composable(Routes.PLAYER) {
                // Réinitialise la vidéo sélectionnée quand on quitte le lecteur.
                DisposableEffect(Unit) {
                    onDispose { viewModel.closeVideo() }
                }
                PlayerScreen(viewModel)
            }
        }
    }
}

private fun navigateTo(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun RowScope.BottomItem(
    label: String,
    icon: @Composable () -> Unit,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = icon,
        label = { Text(label, fontSize = 11.sp) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Color.White,
            selectedTextColor = Color.White,
            unselectedIconColor = Color(0xFF8A8A8D),
            unselectedTextColor = Color(0xFF8A8A8D),
            indicatorColor = Color(0xFF2A2A2C)
        )
    )
}

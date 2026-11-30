package com.fantom.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fantom.app.ui.CameraScreen
import com.fantom.app.ui.ChatScreen
import com.fantom.app.ui.ConversationScreen
import com.fantom.app.ui.MapScreen
import com.fantom.app.ui.SendSnapScreen
import com.fantom.app.ui.SnapViewerScreen
import com.fantom.app.ui.theme.FantomTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FantomTheme {
                FantomApp()
            }
        }
    }
}

object Routes {
    const val CAMERA = "camera"
    const val CHAT = "chat"
    const val MAP = "map"
    const val SEND = "send"
    const val CONVERSATION = "chat/{friendId}"
    const val VIEWER = "view/{messageId}"

    fun conversation(friendId: Long) = "chat/$friendId"
    fun viewer(messageId: Long) = "view/$messageId"
}

@Composable
fun FantomApp() {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in setOf(Routes.CAMERA, Routes.CHAT, Routes.MAP)

    Scaffold(
        containerColor = Color.Black,
        bottomBar = { if (showBottomBar) BottomBar(navController, currentRoute) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.CAMERA,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.CAMERA) {
                CameraScreen(
                    viewModel = viewModel,
                    onSnapCaptured = { navController.navigate(Routes.SEND) }
                )
            }
            composable(Routes.CHAT) {
                ChatScreen(
                    viewModel = viewModel,
                    onOpenConversation = { navController.navigate(Routes.conversation(it)) }
                )
            }
            composable(Routes.MAP) {
                MapScreen(
                    viewModel = viewModel,
                    onOpenConversation = { navController.navigate(Routes.conversation(it)) }
                )
            }
            composable(Routes.SEND) {
                SendSnapScreen(
                    viewModel = viewModel,
                    onDone = { navController.popBackStack(Routes.CAMERA, inclusive = false) }
                )
            }
            composable(
                route = Routes.CONVERSATION,
                arguments = listOf(navArgument("friendId") { type = NavType.LongType })
            ) { entry ->
                val friendId = entry.arguments?.getLong("friendId") ?: return@composable
                ConversationScreen(
                    viewModel = viewModel,
                    friendId = friendId,
                    onBack = { navController.popBackStack() },
                    onOpenSnapViewer = { navController.navigate(Routes.viewer(it)) }
                )
            }
            composable(
                route = Routes.VIEWER,
                arguments = listOf(navArgument("messageId") { type = NavType.LongType })
            ) { entry ->
                val messageId = entry.arguments?.getLong("messageId") ?: return@composable
                SnapViewerScreen(
                    viewModel = viewModel,
                    messageId = messageId,
                    onClose = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun BottomBar(navController: NavHostController, currentRoute: String?) {
    NavigationBar(containerColor = Color.Black, tonalElevation = 0.dp) {
        NavigationBarItem(
            selected = currentRoute == Routes.MAP,
            onClick = { navigateToTab(navController, Routes.MAP) },
            icon = {
                Icon(
                    Icons.Filled.LocationOn,
                    contentDescription = "Carte",
                    tint = if (currentRoute == Routes.MAP) Color(0xFFFFFC00) else Color.White
                )
            },
            colors = NavigationBarItemDefaults.colors(indicatorColor = Color(0xFF1F1F1F))
        )
        NavigationBarItem(
            selected = currentRoute == Routes.CAMERA,
            onClick = { navigateToTab(navController, Routes.CAMERA) },
            icon = {
                Text(
                    "👻",
                    modifier = Modifier
                        .clip(
                            if (currentRoute == Routes.CAMERA) CircleShape
                            else RoundedCornerShape(8.dp)
                        )
                        .background(if (currentRoute == Routes.CAMERA) Color(0xFFFFFC00) else Color.Transparent)
                        .padding(6.dp)
                )
            },
            colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
        )
        NavigationBarItem(
            selected = currentRoute == Routes.CHAT,
            onClick = { navigateToTab(navController, Routes.CHAT) },
            icon = {
                Icon(
                    Icons.Filled.ChatBubble,
                    contentDescription = "Discussions",
                    tint = if (currentRoute == Routes.CHAT) Color(0xFFFFFC00) else Color.White
                )
            },
            colors = NavigationBarItemDefaults.colors(indicatorColor = Color(0xFF1F1F1F))
        )
    }
}

private fun navigateToTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

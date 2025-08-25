package com.falahlab.fencedroute.screens

// Imports for layout, icons, navigation, and UI components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.BusAlert
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopWindows
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
import com.falahlab.fencedroute.model.NavItem
import com.falahlab.fencedroute.navigation.Routes
import com.falahlab.fencedroute.ui.components.DrawerContent
import com.falahlab.fencedroute.ui.components.RightDrawerLayout
import com.falahlab.fencedroute.viewmodel.BotViewModel
import com.falahlab.fencedroute.viewmodel.CartViewModel
import com.falahlab.fencedroute.viewmodel.ChatViewModel
import com.falahlab.fencedroute.viewmodel.NotificationViewModel


// Main navigation screen with top and bottom bars and route handling
@Composable
fun Nav(navController: NavHostController,
        botViewModel: BotViewModel,
        cartViewModel: CartViewModel ) {
    val navController1 = rememberNavController() // Create local NavController for this scoped NavHost
    var isDrawerOpen by remember { mutableStateOf(false) }

    RightDrawerLayout(
        isDrawerOpen = isDrawerOpen,
        onCloseDrawer = { isDrawerOpen = false },
        drawerContent = {
            DrawerContent(
                navHostController = navController,
                onItemClick = { item ->
                    isDrawerOpen = false
                },
                onClose = { isDrawerOpen = false }
            )
        },
        mainContent = {
    Scaffold(
        topBar = { TopNavBar(navController1, onMenuClick = { isDrawerOpen = !isDrawerOpen }) },    // Inject TopNavBar
        bottomBar = { BottomNavBar(navController1) } // Inject BottomNavBar
    ) { innerPadding ->
        // Container for actual navigation content between bars
        NavHost(
            navController = navController1,
            startDestination = Routes.Home.routes, // Default route
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) // Accommodate top/bottom bars
        ) {
            // Top NavBar routes
            // Chat list
            composable(Routes.Chat.routes) {
                ChatListScreen(
                    viewModel = viewModel(),
                    onNavigateToChatRoom = { chatId ->
                        navController1.navigate("chatRoom/$chatId")
                    }
                )
            }

// Chat room (with chatId)
            composable(
                route = "chatRoom/{chatId}",
                arguments = listOf(navArgument("chatId") { type = NavType.StringType })
            ) { backStackEntry ->
                val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
                ChatScreen(
                    chatId = chatId,
                    onBack = { navController1.popBackStack() }
                )
            }

            composable(Routes.Search.routes) { Search(navController) }
            composable(Routes.AddPost.routes) { AddPost(navController1) }

            // Main (centered) screen routes
            composable(Routes.Home.routes) { Home(navController, botViewModel) }
            composable(Routes.Friends.routes) { Friends() }
            composable(Routes.Videos.routes) { Videos(navController) }
            composable(Routes.Profile.routes) { Profile(navController) }
            composable(Routes.Notification.routes) { Notification(navController) }

            // Bottom NavBar routes
            composable(Routes.Market.routes) { Market(navController = navController, cartViewModel = cartViewModel) }
        
        }
    }
})
}

// Top navigation bar with app title and action icons
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopNavBar(navController1: NavHostController, onMenuClick: () -> Unit) {
    val viewModel: NotificationViewModel = viewModel()
    val unseenCount by viewModel.unseenCount.observeAsState(0)
    // Right-side action buttons
    val actionNavItems = listOf(
        NavItem("AddPost", Routes.AddPost.routes, Icons.Rounded.AddCircle),
        NavItem("Search", Routes.Search.routes, Icons.Rounded.Search),
        NavItem("Chat", Routes.Chat.routes, Icons.AutoMirrored.Rounded.Chat),
    )

    // Center/main navigation bar icons
    val mainNavItems = listOf(
        NavItem("Home", Routes.Home.routes, Icons.Rounded.Home),
        NavItem("Friends", Routes.Friends.routes, Icons.Rounded.Group),
        NavItem("Videos", Routes.Videos.routes, Icons.Rounded.VideoLibrary),
        NavItem("Profile", Routes.Profile.routes, Icons.Rounded.AccountCircle),
        NavItem("Notification", Routes.Notification.routes, Icons.Rounded.Notifications),
        NavItem("Menu", "menu", Icons.Rounded.Menu),
    )

    val chatViewModel: ChatViewModel = viewModel()
    val singleChats by chatViewModel.singleChats.collectAsState()
    val unseenChatCount = singleChats.count { it.hasUnseenMessages }
    val backStackEntry by navController1.currentBackStackEntryAsState()

    Column(modifier = Modifier.fillMaxWidth()) {

        // Top row: Title + action icons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // App Title
            Text(
                text = "FencedRoute",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp)
            )

            // Action icons (Add, Search, Chat)
            Row {
                actionNavItems.forEach { item ->
                    IconButton(
                        onClick = {
                            navController1.navigate(item.route) {
                                popUpTo(navController1.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    ) {
                        if (item.title == "Chat") {
                            BadgedBox(
                                badge = {
                                    if (unseenChatCount > 0) {
                                        Badge { Text(unseenChatCount.toString()) }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bottom row: Main nav bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            mainNavItems.forEach { item ->
                val selected = item.route == backStackEntry?.destination?.route

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable {
                            if (item.title == "Menu") {
                                onMenuClick()
                            } else {
                                navController1.navigate(item.route) {
                                    popUpTo(navController1.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }

                            }
                        }

                        .padding(horizontal = 8.dp)
                ) {
                    if (item.title == "Notification") {
                        BadgedBox(
                            badge = {
                                if (unseenCount > 0) {
                                    Badge { Text(unseenCount.toString()) }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun BottomNavBar(navController1: NavHostController) {
    val items = listOf(
        NavItem("Market", Routes.Market.routes, Icons.Rounded.BusinessCenter),


    )

    val backStackEntry by navController1.currentBackStackEntryAsState()

    // Horizontal bar with evenly spaced icons
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 32.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            val selected = item.route == backStackEntry?.destination?.route

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable {
                        navController1.navigate(item.route) {
                            popUpTo(navController1.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                    .padding(horizontal = 12.dp)
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )

                // Optional: Add labels
                /*
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                */
            }
        }
    }
}


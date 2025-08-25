package com.falahlab.fencedroute.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.falahlab.fencedroute.screens.AddPost
import com.falahlab.fencedroute.screens.BotInputHomePage
import com.falahlab.fencedroute.screens.BotPage
import com.falahlab.fencedroute.screens.CartScreen
import com.falahlab.fencedroute.screens.ChatListScreen
import com.falahlab.fencedroute.screens.ChatScreen
import com.falahlab.fencedroute.screens.EditPostScreen
import com.falahlab.fencedroute.screens.Friends
import com.falahlab.fencedroute.screens.Home
import com.falahlab.fencedroute.screens.Login
import com.falahlab.fencedroute.screens.Market
import com.falahlab.fencedroute.screens.Nav
import com.falahlab.fencedroute.screens.Notification
import com.falahlab.fencedroute.screens.OrderedProductsScreen
import com.falahlab.fencedroute.screens.OtherUsers
import com.falahlab.fencedroute.screens.PostDetailScreen
import com.falahlab.fencedroute.screens.Profile
import com.falahlab.fencedroute.screens.Register
import com.falahlab.fencedroute.screens.Search
import com.falahlab.fencedroute.screens.SoldProductsScreen
import com.falahlab.fencedroute.screens.Splash
import com.falahlab.fencedroute.screens.VideoPlayerScreen
import com.falahlab.fencedroute.screens.Videos
import com.falahlab.fencedroute.screens.addShopProducts
import com.falahlab.fencedroute.viewmodel.BotViewModel
import com.falahlab.fencedroute.viewmodel.CartViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import com.falahlab.fencedroute.viewmodel.VideoViewModel


@Composable
fun NavGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    val botViewModel: BotViewModel = viewModel()
    val cartViewModel: CartViewModel = viewModel()
    NavHost(
        navController = navController,
        startDestination = Routes.Splash.routes,
        modifier = modifier
    ) {
        composable(Routes.Splash.routes) { Splash(navController) }
        composable(Routes.Home.routes) { Home(navController, botViewModel) }
        composable(Routes.Search.routes) { Search(navController) }
        composable(Routes.AddPost.routes) { AddPost(navController) }
        composable(Routes.Notification.routes) { Notification(navController) }
        composable(Routes.Nav.routes) { Nav(navController, botViewModel, cartViewModel) }
        composable(Routes.Friends.routes) { Friends() }
        composable(Routes.Profile.routes) { Profile(navController) }
        composable(Routes.Market.routes) { Market(navController = navController, cartViewModel = cartViewModel) }
        composable(Routes.Login.routes) { Login(navController) }
        composable(Routes.Register.routes) { Register(navController) }

        composable(Routes.OtherUsers.routes) {
            val data = it.arguments!!.getString("data")
            OtherUsers(navController, data!!) }

        composable(Routes.BotMessageInput.routes) {
            BotInputHomePage(
                viewModel = botViewModel,
                onNavigateToChat = {
                    navController.navigate(Routes.ChatBot.routes)
                }
            )
        }
        composable(Routes.ChatBot.routes) {
            BotPage(
                modifier = Modifier.fillMaxSize(),
                viewModel = botViewModel
            )
        }


        composable("postDetail/{postId}") { backStackEntry ->
            val postId = backStackEntry.arguments?.getString("postId")
            PostDetailScreen(
                postId = postId,
                navHostController = navController // <-- pass it here
            )
        }


        composable("profile/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")
            if (userId != null) {
                OtherUsers(navController, userId)
            }
        }



        composable(
            route = Routes.ChatRoom.routes,
            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: ""

            ChatScreen(
                chatId = chatId,
                viewModel = viewModel(),
                onBack = { navController.popBackStack() }
            )
        }


        composable(Routes.Chat.routes) {
            ChatListScreen(
                viewModel = viewModel(),
                onNavigateToChatRoom = { chatId ->
                    navController.navigate("chatRoom/$chatId")
                }
            )
        }




        composable(Routes.Videos.routes) { Videos(navController) }
        composable(
            route = Routes.VideoPlayer.routes,
            arguments = listOf(navArgument("videoId") { type = NavType.StringType })
        ) { backStackEntry ->
            val videoId = backStackEntry.arguments?.getString("videoId") ?: return@composable

            val videoViewModel: VideoViewModel = viewModel()
            val videos by videoViewModel.videos.collectAsState() // <- need getValue import

            VideoPlayerScreen(
                initialVideoId = videoId,
                suggestedVideos = videos,
                onClose = { navController.popBackStack() }
            )
        }


        composable(Routes.AddShopProducts.routes) {
            addShopProducts(
                onShopCreated = { /* You can show a toast/snackbar or navigate */ },
                onProductAdded = { /* You can show a toast/snackbar or navigate */ }
            )
        }


        composable(Routes.Cart.routes) {
            CartScreen(
                cartViewModel = cartViewModel,
                onBackClick = { navController.popBackStack() },
                navController = navController
            )
        }


        composable(Routes.orderedProducts.routes) {
            OrderedProductsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SoldProducts.routes) {
            SoldProductsScreen(
                onBack = { navController.popBackStack() }
            )
        }


        composable(
            "editPost/{postUserId}/{postId}",
            arguments = listOf(
                navArgument("postUserId") { type = NavType.StringType },
                navArgument("postId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val postUserId = backStackEntry.arguments?.getString("postUserId") ?: ""
            val postId = backStackEntry.arguments?.getString("postId") ?: ""
            EditPostScreen(
                postUserId = postUserId,
                postId = postId,
                navController = navController // ✅ Pass the same navController
            )
        }






    }
}


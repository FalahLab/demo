package com.falahlab.fencedroute.navigation

sealed class Routes(val routes: String) {

    object Home : Routes("home")
    object Search : Routes("search")
    object AddPost : Routes("addpost")
    object Notification : Routes("notification")
    object Profile : Routes("profile")
    object Splash : Routes("splash")
    object Friends : Routes("friends")
    object Nav : Routes("nav")
    object Market : Routes("market")
    object Login : Routes("login")
    object Register : Routes("register")
    object OtherUsers : Routes("other_users/{data}")
    object BotMessageInput : Routes("bot/message_input")
    object ChatBot : Routes("bot/bchat")
    object Chat : Routes("chat")
    object ChatRoom : Routes("chatRoom/{chatId}")
    object Videos : Routes("videos")
    object VideoPlayer : Routes("player/{videoId}") {
        fun createRoute(videoId: String) = "player/$videoId"
    }
    object AddShopProducts : Routes("addShopProducts")
    object Cart : Routes("cart")
    object orderedProducts : Routes("orderedProducts")
    object SoldProducts : Routes("soldProducts")

}

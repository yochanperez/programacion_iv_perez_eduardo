package com.shopapp.presentation.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Catalog : Screen("catalog")
    data object ProductDetail : Screen("productDetail/{productId}") {
        fun createRoute(productId: Int): String = "productDetail/$productId"
    }
    data object Orders : Screen("orders")
    data object Profile : Screen("profile")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Admin : Screen("admin")
}

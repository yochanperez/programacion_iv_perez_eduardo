package com.shopapp.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.shopapp.theme.Accent
import com.shopapp.theme.AccentOnDark
import com.shopapp.theme.Surface
import com.shopapp.theme.Surface2
import com.shopapp.theme.TextSecondary

private data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String? = null,
    val isCart: Boolean = false,
)

private val bottomNavItems = listOf(
    BottomNavItem(label = "Inicio", icon = Icons.Default.Home, route = Screen.Home.route),
    BottomNavItem(label = "Catálogo", icon = Icons.Default.GridView, route = Screen.Catalog.route),
    BottomNavItem(label = "Carrito", icon = Icons.Default.ShoppingCart, isCart = true),
    BottomNavItem(label = "Pedidos", icon = Icons.AutoMirrored.Filled.ReceiptLong, route = Screen.Orders.route),
    BottomNavItem(label = "Perfil", icon = Icons.Default.Person, route = Screen.Profile.route),
)

@Composable
fun BottomNavBar(
    navController: NavController,
    currentRoute: String?,
    cartCount: Int,
    onCartClick: () -> Unit,
) {
    NavigationBar(
        containerColor = Surface,
    ) {
        bottomNavItems.forEach { item ->
            val selected = !item.isCart && currentRoute == item.route

            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (item.isCart) {
                        onCartClick()
                    } else if (item.route != null && currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    if (item.isCart && cartCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(
                                    containerColor = Accent,
                                    contentColor = AccentOnDark,
                                ) {
                                    Text(if (cartCount > 99) "99+" else "$cartCount")
                                }
                            },
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                            )
                        }
                    } else {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                        )
                    }
                },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Accent,
                    selectedTextColor = Accent,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                    indicatorColor = Surface2,
                ),
            )
        }
    }
}

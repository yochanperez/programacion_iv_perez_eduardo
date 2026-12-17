package com.shopapp.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shopapp.presentation.components.LoadingScreen
import com.shopapp.presentation.components.ShopButton
import com.shopapp.presentation.components.ShopOutlinedButton
import com.shopapp.presentation.ui.auth.LoginScreen
import com.shopapp.presentation.ui.auth.RegisterScreen
import com.shopapp.presentation.ui.uipublic.cart.CartBottomSheet
import com.shopapp.presentation.ui.uipublic.catalog.CatalogScreen
import com.shopapp.presentation.ui.uipublic.home.HomeScreen
import com.shopapp.presentation.ui.uipublic.product.ProductDetailScreen
import com.shopapp.presentation.viewmodel.AuthViewModel
import com.shopapp.presentation.viewmodel.CartViewModel
import com.shopapp.presentation.viewmodel.CatalogViewModel
import com.shopapp.theme.Accent
import com.shopapp.theme.Background
import com.shopapp.theme.Border
import com.shopapp.theme.Surface
import com.shopapp.theme.TextPrimary
import com.shopapp.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopAppNavGraph(
    authViewModel: AuthViewModel = hiltViewModel(),
    catalogViewModel: CatalogViewModel = hiltViewModel(),
    cartViewModel: CartViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isAuthenticated by authViewModel.isAuthenticated.collectAsStateWithLifecycle()
    val isStaff by authViewModel.isStaff.collectAsStateWithLifecycle()
    val isCheckingSession by authViewModel.isCheckingSession.collectAsStateWithLifecycle()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val cartCount by cartViewModel.totalItems.collectAsStateWithLifecycle()

    var showCartSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    if (isCheckingSession) {
        LoadingScreen(message = "Verificando sesión...")
        return
    }

    val clientMainRoutes = setOf(
        Screen.Home.route,
        Screen.Catalog.route,
        Screen.Orders.route,
        Screen.Profile.route,
    )
    val showBottomBar = currentRoute in clientMainRoutes
    val showTopBar = currentRoute in clientMainRoutes || currentRoute == Screen.Admin.route

    val topBarTitle = when (currentRoute) {
        Screen.Home.route -> "ShopApp"
        Screen.Catalog.route -> "Catálogo"
        Screen.Orders.route -> "Mis Pedidos"
        Screen.Profile.route -> "Mi Perfil"
        Screen.Admin.route -> "Panel Admin"
        else -> "ShopApp"
    }

    Scaffold(
        containerColor = Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (showTopBar) {
                TopAppBar(
                    title = {
                        Text(
                            text = topBarTitle,
                            color = Accent,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Surface,
                        titleContentColor = Accent,
                    ),
                    actions = {
                        if (isStaff && currentRoute != Screen.Admin.route) {
                            IconButton(
                                onClick = { navController.navigate(Screen.Admin.route) },
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "Panel Admin",
                                    tint = Accent,
                                )
                            }
                        }
                        if (currentRoute != Screen.Admin.route) {
                            IconButton(onClick = { showCartSheet = true }) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Carrito",
                                    tint = TextPrimary,
                                )
                            }
                        }
                    },
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    navController = navController,
                    currentRoute = currentRoute,
                    cartCount = cartCount,
                    onCartClick = { showCartSheet = true },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    catalogViewModel = catalogViewModel,
                    onNavigateToCatalog = { categoryId ->
                        catalogViewModel.onCategorySelected(categoryId)
                        navController.navigate(Screen.Catalog.route) {
                            launchSingleTop = true
                        }
                    },
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    },
                )
            }

            composable(Screen.Catalog.route) {
                CatalogScreen(
                    catalogViewModel = catalogViewModel,
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    },
                )
            }

            composable(
                route = Screen.ProductDetail.route,
                arguments = listOf(navArgument("productId") { type = NavType.IntType }),
            ) {
                ProductDetailScreen(
                    cartViewModel = cartViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Screen.Orders.route) {
                LaunchedEffect(isAuthenticated) {
                    if (!isAuthenticated) {
                        navController.navigate(Screen.Login.route) {
                            launchSingleTop = true
                        }
                    }
                }
                if (isAuthenticated) {
                    OrdersPlaceholderScreen(
                        onBrowseCatalog = { navController.navigate(Screen.Catalog.route) },
                    )
                }
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    isAuthenticated = isAuthenticated,
                    username = currentUser?.username,
                    email = currentUser?.email,
                    isStaff = isStaff,
                    onLoginClick = { navController.navigate(Screen.Login.route) },
                    onAdminClick = { navController.navigate(Screen.Admin.route) },
                    onLogoutClick = {
                        authViewModel.logout()
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    },
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = { staff ->
                        val target = if (staff) Screen.Admin.route else Screen.Home.route
                        navController.navigate(target) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    },
                    onContinueAsGuest = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onRegisterSuccess = { staff ->
                        val target = if (staff) Screen.Admin.route else Screen.Home.route
                        navController.navigate(target) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    },
                )
            }

            composable(Screen.Admin.route) {
                LaunchedEffect(isAuthenticated, isStaff) {
                    if (!isAuthenticated) {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Admin.route) { inclusive = true }
                        }
                    } else if (!isStaff) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Admin.route) { inclusive = true }
                        }
                    }
                }
                if (isAuthenticated && isStaff) {
                    AdminPlaceholderScreen(
                        username = currentUser?.username.orEmpty(),
                        onBackToStore = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Admin.route) { inclusive = true }
                            }
                        },
                        onLogout = {
                            authViewModel.logout()
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Admin.route) { inclusive = true }
                            }
                        },
                    )
                }
            }
        }
    }

    if (showCartSheet) {
        CartBottomSheet(
            cartViewModel = cartViewModel,
            isAuthenticated = isAuthenticated,
            onDismiss = { showCartSheet = false },
            onLoginRequired = {
                showCartSheet = false
                navController.navigate(Screen.Login.route)
            },
            onOrderSuccess = { orderId ->
                showCartSheet = false
                scope.launch {
                    snackbarHostState.showSnackbar("Pedido #$orderId confirmado con éxito")
                }
                navController.navigate(Screen.Orders.route) {
                    launchSingleTop = true
                }
            },
        )
    }
}

@Composable
private fun OrdersPlaceholderScreen(
    onBrowseCatalog: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Historial de Pedidos",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Aquí podrás consultar el estado y detalle de tus pedidos confirmados.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ShopButton(
                text = "Seguir comprando",
                onClick = onBrowseCatalog,
            )
        }
    }
}

@Composable
private fun ProfileScreen(
    isAuthenticated: Boolean,
    username: String?,
    email: String?,
    isStaff: Boolean,
    onLoginClick: () -> Unit,
    onAdminClick: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (isAuthenticated) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface, RoundedCornerShape(16.dp))
                    .border(1.dp, Border, RoundedCornerShape(16.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = username.orEmpty(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                )
                if (!email.isNullOrBlank()) {
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
                Text(
                    text = if (isStaff) "Rol: Administrador" else "Rol: Cliente",
                    style = MaterialTheme.typography.labelLarge,
                    color = Accent,
                )
            }

            if (isStaff) {
                ShopButton(
                    text = "Ir al Panel Admin",
                    onClick = onAdminClick,
                )
            }

            ShopOutlinedButton(
                text = "Cerrar sesión",
                onClick = onLogoutClick,
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface, RoundedCornerShape(16.dp))
                    .border(1.dp, Border, RoundedCornerShape(16.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Invitado",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Inicia sesión para ver tus pedidos y confirmar compras.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                ShopButton(
                    text = "Iniciar sesión",
                    onClick = onLoginClick,
                )
            }
        }
    }
}

@Composable
private fun AdminPlaceholderScreen(
    username: String,
    onBackToStore: () -> Unit,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Bienvenido, $username",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Panel de administración listo para gestionar productos, categorías, pedidos y usuarios.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
        ShopButton(
            text = "Ver tienda pública",
            onClick = onBackToStore,
        )
        ShopOutlinedButton(
            text = "Cerrar sesión",
            onClick = onLogout,
        )
    }
}

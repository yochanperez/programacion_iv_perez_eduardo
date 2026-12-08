// ui/Paso03_Navigation.kt
package com.ute.catalogo.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.ute.catalogo.ui.theme.CatalogoTheme
import com.ute.catalogo.viewmodel.ProductosViewModel

// Sealed class de rutas — evita strings mágicos dispersos en el código
sealed class Ruta(val path: String) {
    object Lista : Ruta("productos")
    object Detalle : Ruta("productos/{productoId}") {
        fun conId(id: Int) = "productos/$id"
    }
    object Categorias : Ruta("categorias")
    object Perfil : Ruta("perfil")
}

// Datos de cada pestaña del Bottom Navigation Bar
data class ItemNav(
    val ruta: Ruta,
    val etiqueta: String,
    val iconoActivo: ImageVector,
    val iconoInactivo: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso03_NavigationScreen(vm: ProductosViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route

    val rutasRaiz = listOf(Ruta.Lista.path, Ruta.Categorias.path, Ruta.Perfil.path)

    val itemsNav = listOf(
        ItemNav(Ruta.Lista, "Productos", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag),
        ItemNav(Ruta.Categorias, "Categorías", Icons.Filled.Category, Icons.Outlined.Category),
        ItemNav(Ruta.Perfil, "Perfil", Icons.Filled.Person, Icons.Outlined.Person)
    )

    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val busqueda by vm.busqueda.collectAsStateWithLifecycle()
    var busquedaLocal by rememberSaveable { mutableStateOf(busqueda) }

    LaunchedEffect(busqueda) {
        if (busquedaLocal != busqueda) {
            busquedaLocal = busqueda
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when {
                            rutaActual == Ruta.Lista.path -> "Catálogo"
                            rutaActual == Ruta.Categorias.path -> "Categorías"
                            rutaActual == Ruta.Perfil.path -> "Perfil"
                            else -> "Detalle"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (rutaActual !in rutasRaiz) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            if (rutaActual in rutasRaiz) {
                NavigationBar {
                    itemsNav.forEach { item ->
                        val seleccionada = rutaActual == item.ruta.path
                        NavigationBarItem(
                            selected = seleccionada,
                            onClick = {
                                navController.navigate(item.ruta.path) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (seleccionada) item.iconoActivo else item.iconoInactivo,
                                    contentDescription = item.etiqueta
                                )
                            },
                            label = { Text(item.etiqueta) }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Ruta.Lista.path,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Ruta.Lista.path) {
                ListaProductosContent(
                    uiState = uiState,
                    busqueda = busquedaLocal,
                    onBusqueda = { texto ->
                        busquedaLocal = texto
                        vm.actualizarBusqueda(texto)
                    },
                    onRecargar = { vm.recargar() },
                    onVerDetalle = { id ->
                        navController.navigate(Ruta.Detalle.conId(id))
                    }
                )
            }

            composable(
                route = Ruta.Detalle.path,
                arguments = listOf(navArgument("productoId") { type = NavType.IntType })
            ) { entry ->
                val productoId = entry.arguments?.getInt("productoId") ?: return@composable
                DetalleProductoSimple(
                    productoId = productoId,
                    onVolver = { navController.popBackStack() }
                )
            }

            composable(Ruta.Categorias.path) {
                PantallaCategoria()
            }

            composable(Ruta.Perfil.path) {
                PantallaPerfilSimple()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso03_Navigation_Preview() {
    CatalogoTheme {
        Paso03_NavigationScreen()
    }
}
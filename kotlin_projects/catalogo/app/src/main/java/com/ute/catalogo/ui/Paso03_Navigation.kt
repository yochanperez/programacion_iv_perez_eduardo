// ui/Paso03_Navigation.kt
package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.ute.catalogo.model.Producto
import com.ute.catalogo.model.productosDeMuestra
import com.ute.catalogo.ui.theme.CatalogoTheme
import com.ute.catalogo.viewmodel.ProductosViewModel
import com.ute.catalogo.viewmodel.UiState

// ── Definición de rutas ──────────────────────────────────────────────────────
sealed class Ruta(val path: String) {
    object Lista : Ruta("productos")
    object Detalle : Ruta("productos/{id}") {
        // Función helper que genera la ruta con el id real
        fun conId(id: Int) = "productos/$id"
    }
    object Perfil : Ruta("perfil")
}

// Modelo del ítem de NavigationBar — separar datos de presentación
data class ItemNav(
    val ruta: Ruta,
    val etiqueta: String,
    val iconoActivo: ImageVector,
    val iconoInactivo: ImageVector
)

// ── Composable raíz del paso 3 ───────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso03_NavigationScreen() {
    // rememberNavController crea el controlador atado a este composable
    val navController = rememberNavController()

    // currentBackStackEntryAsState: State que se actualiza en cada navegación
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route

    val itemsNav = listOf(
        ItemNav(Ruta.Lista, "Productos", Icons.Filled.Inventory, Icons.Outlined.Inventory),
        ItemNav(Ruta.Perfil, "Perfil", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
    )

    // Solo mostramos la NavigationBar en pantallas de nivel raíz
    val rutasConBar = listOf(Ruta.Lista.path, Ruta.Perfil.path)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    // El título cambia según la ruta actual
                    Text(
                        when (rutaActual) {
                            Ruta.Lista.path -> "Catálogo"
                            Ruta.Perfil.path -> "Perfil"
                            else -> "Detalle"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                // Botón atrás — solo en pantallas de detalle
                navigationIcon = {
                    if (rutaActual !in rutasConBar) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, "Volver")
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
            // NavigationBar visible solo en pantallas raíz
            if (rutaActual in rutasConBar) {
                NavigationBar {
                    itemsNav.forEach { item ->
                        val sel = rutaActual == item.ruta.path
                        NavigationBarItem(
                            selected = sel,
                            onClick = {
                                navController.navigate(item.ruta.path) {
                                    // Evita acumular la misma pantalla en el stack
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    if (sel) item.iconoActivo else item.iconoInactivo,
                                    item.etiqueta
                                )
                            },
                            label = { Text(item.etiqueta) }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        // NavHost define el grafo completo de navegación
        NavHost(
            navController = navController,
            startDestination = Ruta.Lista.path,
            modifier = Modifier.padding(paddingValues)
        ) {
            // ── Ruta: lista de productos ───────────────────────────────────
            composable(Ruta.Lista.path) {
                val vm: ProductosViewModel = viewModel()
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                val busqueda by vm.busqueda.collectAsStateWithLifecycle()

                ListaProductosContent(
                    uiState = uiState,
                    busqueda = busqueda,
                    onBusqueda = { vm.actualizarBusqueda(it) },
                    onRecargar = { vm.recargar() },
                    onVerDetalle = { id ->
                        // Navegamos pasando el id en la ruta
                        navController.navigate(Ruta.Detalle.conId(id))
                    }
                )
            }

            // ── Ruta: detalle — recibe 'id' como argumento ─────────────────
            composable(
                route = Ruta.Detalle.path,
                arguments = listOf(
                    navArgument("id") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                // Extraemos el argumento del back stack
                val id = backStackEntry.arguments?.getInt("id") ?: return@composable
                DetalleProductoSimple(
                    productoId = id,
                    onVolver = { navController.popBackStack() }
                )
            }

            // ── Ruta: perfil ───────────────────────────────────────────────
            composable(Ruta.Perfil.path) {
                PantallaPerfilSimple()
            }
        }
    }
}

// ── Pantallas internas del Paso 3 ────────────────────────────────────────────

@Composable
private fun ListaProductosContent(
    uiState: UiState<List<Producto>>,
    busqueda: String,
    onBusqueda: (String) -> Unit,
    onRecargar: () -> Unit,
    onVerDetalle: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = busqueda,
            onValueChange = onBusqueda,
            placeholder = { Text("Buscar...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            trailingIcon = {
                if (busqueda.isNotEmpty())
                    IconButton(onClick = { onBusqueda("") }) {
                        Icon(Icons.Default.Clear, "Limpiar")
                    }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        when (val estado = uiState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(estado.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = onRecargar) { Text("Reintentar") }
                    }
                }
            }
            is UiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(estado.data, key = { it.id }) { producto ->
                        TarjetaProductoSimplePerez(
                            producto = producto,
                            // Al hacer click, navegamos al detalle con el id
                            onClick = { onVerDetalle(producto.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetalleProductoSimple(productoId: Int, onVolver: () -> Unit) {
    // En el Paso 4 esto vendrá de un DetalleViewModel
    val producto = productosDeMuestra.find { it.id == productoId }

    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        if (producto == null) {
            Text("Producto #$productoId no encontrado")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    producto.nombre,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text("Categoría: ${producto.categoria}")
                Text(
                    "Precio: $${"%.2f".format(producto.precio)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Stock: ${producto.stock}")
                OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.ArrowBack, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Volver a la lista")
                }
            }
        }
    }
}

@Composable
fun PantallaPerfilSimple() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Default.AccountCircle,
                null,
                Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                "Mi Perfil",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text("Usuario de ejemplo", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso03_Preview() {
    CatalogoTheme { Paso03_NavigationScreen() }
}
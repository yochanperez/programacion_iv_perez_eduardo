package com.ute.catalogo.ui

// ui/Paso06_Completo.kt

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import coil.compose.AsyncImage
import com.ute.catalogo.model.ProductoApi
import com.ute.catalogo.ui.theme.CatalogoTheme
import com.ute.catalogo.viewmodel.EstadoProductos
import com.ute.catalogo.viewmodel.ProductosViewModelPerezPaso2

// Rutas finales — misma definición que en el Paso 3
sealed class RutaFinal(val path: String) {
    object Catalogo : RutaFinal("catalogo")
    object Detalle : RutaFinal("catalogo/{productoId}") {
        fun conId(id: Int) = "catalogo/$id"
    }
    object Perfil : RutaFinal("perfil")
}

data class ItemNavFinal(
    val ruta: RutaFinal,
    val etiqueta: String,
    val iconoActivo: ImageVector,
    val iconoInactivo: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso06_CompletoScreen() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route
    val rutasRaiz = listOf(RutaFinal.Catalogo.path, RutaFinal.Perfil.path)


    val itemsNav = listOf(
        ItemNavFinal(
            RutaFinal.Catalogo,
            "Catálogo",
            Icons.Filled.Inventory,
            Icons.Outlined.Inventory
        ),
        ItemNavFinal(
            RutaFinal.Perfil,
            "Perfil",
            Icons.Filled.AccountCircle,
            Icons.Outlined.AccountCircle
        ),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            rutaActual == RutaFinal.Catalogo.path -> "Catálogo de Productos"
                            rutaActual == RutaFinal.Perfil.path -> "Mi Perfil"
                            else -> "Detalle"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (rutaActual !in rutasRaiz) {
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
            if (rutaActual in rutasRaiz) {
                NavigationBar {
                    itemsNav.forEach { item ->
                        val sel = rutaActual == item.ruta.path
                        NavigationBarItem(
                            selected = sel,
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
        NavHost(
            navController = navController,
            startDestination = RutaFinal.Catalogo.path,
            modifier = Modifier.padding(paddingValues)
        ) {
            // Catálogo — ViewModel de API
            composable(RutaFinal.Catalogo.path) { entry ->
                val vm: ProductosViewModelPerezPaso2 = viewModel(viewModelStoreOwner = entry)
                val estado by vm.estado.collectAsStateWithLifecycle()
                var busqueda by rememberSaveable { mutableStateOf("") }

                CatalogoContent(
                    estado = estado,
                    busqueda = busqueda,
                    onBusqueda = { busqueda = it; vm.buscar(it) },
                    onAnterior = { vm.paginaAnterior() },
                    onSiguiente = { vm.paginaSiguiente() },
                    onRecargar = { vm.recargar() },
                    onVerDetalle = { id ->
                        navController.navigate(RutaFinal.Detalle.conId(id))
                    }
                )
            }

            // Detalle — recibe productoId de la ruta
            composable(
                route = RutaFinal.Detalle.path,
                arguments = listOf(navArgument("productoId") { type = NavType.IntType })
            ) { entry ->
                val productoId = entry.arguments?.getInt("productoId")
                    ?: return@composable

                val catalogoEntry = remember(entry) {
                    runCatching {
                        navController.getBackStackEntry(RutaFinal.Catalogo.path)
                    }.getOrNull()
                }

                val vm: ProductosViewModelPerezPaso2 = viewModel(
                    viewModelStoreOwner = catalogoEntry ?: entry
                )
                val estado by vm.estado.collectAsStateWithLifecycle()
                val producto = estado.productos.find { it.id == productoId }

                if (producto != null) {
                    DetalleApiContent(
                        producto = producto,
                        onVolver = { navController.popBackStack() }
                    )
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(8.dp))
                            Text("Cargando detalle...")
                        }
                    }
                }
            }

            // Perfil
            composable(RutaFinal.Perfil.path) {
                PantallaPerfilSimple()
            }
        }
    }
}

@Composable
private fun CatalogoContent(
    estado: EstadoProductos,
    busqueda: String,
    onBusqueda: (String) -> Unit,
    onAnterior: () -> Unit,
    onSiguiente: () -> Unit,
    onRecargar: () -> Unit,
    onVerDetalle: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = busqueda,
            onValueChange = onBusqueda,
            placeholder = { Text("Buscar productos...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            trailingIcon = {
                if (busqueda.isNotEmpty())
                    IconButton(onClick = { onBusqueda("") }) {
                        Icon(Icons.Default.Clear, null)
                    }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        estado.error?.let { error ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall
                )
                TextButton(onClick = onRecargar) { Text("Reintentar") }
            }
        }

        if (estado.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(estado.productos, key = { it.id }) { producto ->
                TarjetaProductoApi(
                    producto = producto,
                    onClick = { onVerDetalle(producto.id) }
                )
            }
        }

        if (estado.totalItems > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onAnterior,
                    enabled = estado.paginaActual > 1 && !estado.cargando
                ) { Text("← Anterior") }

                Text(
                    "${estado.paginaActual}/${estado.totalPaginas}",
                    style = MaterialTheme.typography.bodySmall
                )

                Button(
                    onClick = onSiguiente,
                    enabled = estado.hayMasPaginas && !estado.cargando
                ) { Text("Siguiente →") }
            }
        }
    }
}

@Composable
private fun DetalleApiContent(
    producto: ProductoApi,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AsyncImageDetalle(url = producto.url_image, nombre = producto.name)
        Text(
            producto.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        HorizontalDivider()
        FilaDetalleApi("Categoría", producto.category_name)
        FilaDetalleApi("Precio", "$${producto.price}")
        FilaDetalleApi("Stock", "${producto.stock} unidades")
        FilaDetalleApi("Estado", if (producto.is_active) "Activo ✓" else "Inactivo")
        Spacer(Modifier.weight(1f))
        Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.ArrowBack, null)
            Spacer(Modifier.width(8.dp))
            Text("Volver al catálogo")
        }
    }
}

@Composable
private fun AsyncImageDetalle(url: String, nombre: String) {
    AsyncImage(
        model = url,
        contentDescription = nombre,
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(12.dp)),
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun FilaDetalleApi(etiqueta: String, valor: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            etiqueta,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            valor,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun Paso06_Preview() {
    CatalogoTheme { Paso06_CompletoScreen() }
}
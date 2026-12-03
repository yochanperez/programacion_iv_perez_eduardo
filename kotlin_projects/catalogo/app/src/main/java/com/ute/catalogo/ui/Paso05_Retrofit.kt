package com.ute.catalogo.ui

// ui/Paso05_Retrofit.kt

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.ute.catalogo.model.ProductoApi
import com.ute.catalogo.ui.theme.CatalogoTheme
import com.ute.catalogo.viewmodel.ProductosViewModelPerezPaso2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso05_RetrofitScreen(vm: ProductosViewModelPerezPaso2 = viewModel()) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    // rememberSaveable para que la búsqueda sobreviva rotaciones en la UI
    var busqueda by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catálogo API", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // ── Buscador ──────────────────────────────────────────────────
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it; vm.buscar(it) },
                placeholder = { Text("Buscar productos...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (busqueda.isNotEmpty())
                        IconButton(onClick = { busqueda = ""; vm.buscar("") }) {
                            Icon(Icons.Default.Clear, null)
                        }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // ── Error inline (no bloquea la lista) ───────────────────────
            estado.error?.let { mensajeError ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.WifiOff,
                        null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        mensajeError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { vm.recargar() }) { Text("Reintentar") }
                }
            }

            // ── LinearProgressIndicator: no bloquea el contenido ─────────
            if (estado.cargando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // ── Lista de productos de la API ──────────────────────────────
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(estado.productos, key = { it.id }) { producto ->
                    TarjetaProductoApi(producto = producto)
                }
            }

            // ── Paginación ────────────────────────────────────────────────
            if (estado.totalItems > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { vm.paginaAnterior() },
                        enabled = estado.paginaActual > 1 && !estado.cargando
                    ) { Text("← Anterior") }

                    Text(
                        "${estado.paginaActual} / ${estado.totalPaginas}  " +
                                "(${estado.totalItems} total)",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Button(
                        onClick = { vm.paginaSiguiente() },
                        enabled = estado.hayMasPaginas && !estado.cargando
                    ) { Text("Siguiente →") }
                }
            }
        }
    }
}

// AsyncImage: carga imágenes desde URL de forma asíncrona
// Maneja automáticamente: descarga, caché en memoria y disco, y error
@Composable
internal fun TarjetaProductoApi(
    producto: ProductoApi,
    onClick: () -> Unit = {}
) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // AsyncImage de Coil — requiere: implementation("io.coil-kt:coil-compose:2.7.0")
            AsyncImage(
                model = producto.url_image,
                contentDescription = producto.name,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    producto.name,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    producto.category_name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "$${producto.price}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Stock: ${producto.stock}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                if (producto.is_active) "Activo" else "Inactivo",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso05_Preview() {
    CatalogoTheme { Paso05_RetrofitScreen() }
}
package com.ute.componentes.ui.components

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
import com.ute.componentes.models.Asistente_mp
import com.ute.componentes.models.asistentesDeMuestra_mp

data class DestinoNav_mp(
    val ruta:          String,
    val etiqueta:      String,
    val iconoActivo:   ImageVector,
    val iconoInactivo: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso05_NavBarScreen_mp() {
    var destinoActual by remember { mutableStateOf("asistentes") }
    var asistentes    by remember { mutableStateOf(asistentesDeMuestra_mp) }

    val destinos = listOf(
        DestinoNav_mp("asistentes",  "Asistentes",  Icons.Filled.People,        Icons.Outlined.People),
        DestinoNav_mp("confirmados", "Confirmados", Icons.Filled.Favorite,      Icons.Outlined.FavoriteBorder),
        DestinoNav_mp("evento",      "Evento",      Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Congreso y Conferencias (_mp)", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                destinos.forEach { destino ->
                    val seleccionado = destinoActual == destino.ruta
                    NavigationBarItem(
                        selected = seleccionado,
                        onClick  = { destinoActual = destino.ruta },
                        icon     = {
                            Icon(
                                imageVector        = if (seleccionado) destino.iconoActivo
                                else destino.iconoInactivo,
                                contentDescription = destino.etiqueta
                            )
                        },
                        label = { Text(destino.etiqueta) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (destinoActual == "asistentes") {
                FloatingActionButton(onClick = { /* Paso 6 */ }) {
                    Icon(Icons.Default.PersonAdd, "Nuevo asistente")
                }
            }
        }
    ) { paddingValues ->
        when (destinoActual) {
            "asistentes" -> PantallaAsistentesContent_mp(
                asistentes  = asistentes,
                onConfirmar = { id ->
                    asistentes = asistentes.map { item ->
                        if (item.id == id) item.copy(confirmado = !item.confirmado)
                        else item
                    }
                },
                modifier    = Modifier.padding(paddingValues)
            )
            "confirmados" -> PantallaConfirmadosContent_mp(
                confirmados = asistentes.filter { it.confirmado },
                modifier    = Modifier.padding(paddingValues)
            )
            "evento" -> PantallaEventoPerfilContent_mp(
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

@Composable
private fun PantallaAsistentesContent_mp(
    asistentes:  List<Asistente_mp>,
    onConfirmar: (Int) -> Unit,
    modifier:    Modifier = Modifier
) {
    LazyColumn(
        modifier            = modifier,
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(asistentes, key = { it.id }) { asistente ->
            TarjetaAsistente_mp(
                asistente   = asistente,
                onConfirmar = { onConfirmar(asistente.id) }
            )
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
fun PantallaConfirmadosContent_mp(
    confirmados: List<Asistente_mp>,
    modifier:    Modifier = Modifier
) {
    if (confirmados.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.FavoriteBorder, null,
                    Modifier.size(56.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Text("Sin confirmados aún",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Marca el ícono en un asistente o ponente",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    } else {
        LazyColumn(
            modifier            = modifier,
            contentPadding      = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(confirmados, key = { it.id }) { asistente ->
                TarjetaAsistente_mp(asistente = asistente)
            }
        }
    }
}

@Composable
fun PantallaEventoPerfilContent_mp(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.AccountCircle, null, Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            Text("Organización de Conferencias", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold)
            Text("Salas, ponentes y acreditaciones (_mp)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso05_Preview_mp() {
    MaterialTheme { Paso05_NavBarScreen_mp() }
}
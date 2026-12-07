// ui/Paso03_LazyColumn_mp.kt
package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.componentes.models.Asistente_mp
import com.ute.componentes.models.asistentesDeMuestra_mp

@Composable
fun Paso03_LazyColumnScreen_mp() {
    var asistentes by remember { mutableStateOf(asistentesDeMuestra_mp) }
    var busqueda   by remember { mutableStateOf("") }
    var filtro     by remember { mutableStateOf("Todos") }

    val asistentesFiltrados = asistentes
        .filter { a ->
            when (filtro) {
                "Confirmados" -> a.confirmado
                else          -> true
            }
        }
        .filter { a ->
            busqueda.isBlank() ||
                    a.nombre.contains(busqueda, ignoreCase = true) ||
                    a.email.contains(busqueda, ignoreCase = true) ||
                    a.codigoTicket.contains(busqueda, ignoreCase = true)
        }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Paso 3 · LazyColumn + LazyRow (_mp)",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )

        // ── Campo de búsqueda de asistentes / credenciales ────────────────
        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            placeholder = { Text("Buscar asistente, correo o ticket...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (busqueda.isNotEmpty())
                    IconButton(onClick = { busqueda = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                    }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(8.dp))

        // ── LazyRow: filtros de estado de asistencia ───────────────────────
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(listOf("Todos", "Confirmados")) { opcion ->
                FilterChip(
                    selected = filtro == opcion,
                    onClick = { filtro = opcion },
                    label = { Text(opcion) },
                    leadingIcon = if (filtro == opcion) {{
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }} else null
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // ── LazyColumn: lista principal de asistentes de conferencia ────────
        if (asistentesFiltrados.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Sin asistentes encontrados",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "${asistentesFiltrados.size} asistente(s) en registro",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                items(
                    items = asistentesFiltrados,
                    key = { it.id }
                ) { asistente ->
                    TarjetaAsistente_mp(
                        asistente = asistente,
                        onCheckIn = { /* Paso 6: snackbar de acreditación */ },
                        onConfirmar = {
                            asistentes = asistentes.map { item ->
                                if (item.id == asistente.id) item.copy(confirmado = !item.confirmado)
                                else item
                            }
                        }
                    )
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso03_Preview_mp() {
    MaterialTheme { Paso03_LazyColumnScreen_mp() }
}
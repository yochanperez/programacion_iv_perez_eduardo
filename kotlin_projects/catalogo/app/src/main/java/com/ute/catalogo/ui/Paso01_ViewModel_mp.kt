// ui/Paso01_ViewModel_mp.kt
package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ute.catalogo.ui.theme.CatalogoTheme
import com.ute.catalogo.viewmodel.ConferenciasViewModel_mp
import com.ute.catalogo.viewmodel.UiState_mp

@Composable
fun Paso01_ViewModelScreen_mp(
    vm: ConferenciasViewModel_mp = viewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val busqueda by vm.busqueda.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "Paso 1 · Agenda y Ponentes",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(all = 16.dp)
        )

        OutlinedTextField(
            value = busqueda,
            onValueChange = { vm.actualizarBusqueda(it) },
            placeholder = { Text("Buscar conferencia, ponente o sala...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Event, contentDescription = null) },
            trailingIcon = {
                if (busqueda.isNotEmpty()) {
                    IconButton(onClick = { vm.actualizarBusqueda("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        when (val estado = uiState) {
            is UiState_mp.Loading -> {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            is UiState_mp.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(estado.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { vm.recargar() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is UiState_mp.Success -> {
                Text(
                    "${estado.data.size} conferencia(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(estado.data, key = { it.id }) { conferencia ->
                        TarjetaConferencia_mp(
                            conferencia = conferencia,
                            onClick = {}
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso01_mp_Preview() {
    CatalogoTheme { Paso01_ViewModelScreen_mp() }
}
// ui/ListaConferenciasContent_mp.kt
package com.ute.catalogo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.catalogo.model.Conferencia_mp
import com.ute.catalogo.model.conferenciasDeMuestra_mp
import com.ute.catalogo.ui.theme.CatalogoTheme
import com.ute.catalogo.viewmodel.UiState_mp

@Composable
fun ListaConferenciasContent_mp(
    uiState: UiState_mp<List<Conferencia_mp>>,
    busqueda: String,
    onBusqueda: (String) -> Unit,
    onRecargar: () -> Unit,
    onVerDetalle: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = busqueda,
            onValueChange = onBusqueda,
            placeholder = { Text("Buscar conferencia, ponente o sala...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (busqueda.isNotEmpty()) {
                    IconButton(onClick = { onBusqueda("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        when (val estado = uiState) {
            is UiState_mp.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is UiState_mp.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(estado.message, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = onRecargar) { Text("Recargar agenda") }
                    }
                }
            }
            is UiState_mp.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(estado.data, key = { it.id }) { conferencia ->
                        TarjetaConferencia_mp(
                            conferencia = conferencia,
                            onClick = { onVerDetalle(conferencia.id) }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ListaConferenciasContent_mp_Preview() {
    CatalogoTheme {
        ListaConferenciasContent_mp(
            uiState = UiState_mp.Success(conferenciasDeMuestra_mp),
            busqueda = "",
            onBusqueda = {},
            onRecargar = {},
            onVerDetalle = {}
        )
    }
}
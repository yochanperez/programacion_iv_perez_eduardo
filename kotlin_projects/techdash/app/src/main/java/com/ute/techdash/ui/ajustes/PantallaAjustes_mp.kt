package com.ute.techdash.ui.ajustes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

/**
 * Pantalla de ajustes del congreso para coordinadores de sala, umbral de aforo,
 * modo oscuro de auditorio y cierre de turno de staff (versión _mp).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAjustes_mp() {
    val context = LocalContext.current
    val vm: AjustesViewModel_mp = viewModel(factory = AjustesViewModel_mp.factory(context))

    val modoOscuro by vm.modoAuditorioOscuro.collectAsStateWithLifecycle(false)
    val nombre by vm.nombreCoordinador.collectAsStateWithLifecycle("")
    val puerta by vm.puertaSalaAsignada.collectAsStateWithLifecycle("Puerta Norte - Auditorio Magna A")
    val fuenteGafete by vm.tamanioFuenteGafete.collectAsStateWithLifecycle(16)
    val umbralAforo by vm.umbralAlertaAforo.collectAsStateWithLifecycle(85)
    val credencial by vm.credencialStaff.collectAsStateWithLifecycle(null)

    var nombreEdit by remember(nombre) { mutableStateOf(nombre) }
    var puertaEdit by remember(puerta) { mutableStateOf(puerta) }
    var codigoStaffEdit by remember(credencial) { mutableStateOf(credencial ?: "") }

    val snackbarState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajustes del Congreso", fontWeight = FontWeight.Bold) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Sala y Visibilidad",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (modoOscuro) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("Modo auditorio oscuro", fontWeight = FontWeight.Medium)
                                    Text(
                                        text = "Reduce el brillo durante ponencias",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = modoOscuro,
                                onCheckedChange = { vm.toggleModoAuditorioOscuro(it) }
                            )
                        }

                        HorizontalDivider(Modifier.padding(vertical = 12.dp))

                        Text(
                            text = "Fuente de gafete digital: ${fuenteGafete}sp",
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(6.dp))
                        Slider(
                            value = fuenteGafete.toFloat(),
                            onValueChange = { vm.actualizarFuenteGafete(it.toInt()) },
                            valueRange = 12f..24f,
                            steps = 5,
                            modifier = Modifier.fillMaxWidth()
                        )

                        HorizontalDivider(Modifier.padding(vertical = 12.dp))

                        Text(
                            text = "Umbral de alerta de aforo: $umbralAforo%",
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(6.dp))
                        Slider(
                            value = umbralAforo.toFloat(),
                            onValueChange = { vm.actualizarUmbralAforo(it.toInt()) },
                            valueRange = 50f..100f,
                            steps = 9,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Coordinación y Puerta Asignada",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = nombreEdit,
                            onValueChange = { nombreEdit = it },
                            label = { Text("Nombre del coordinador") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = puertaEdit,
                            onValueChange = { puertaEdit = it },
                            label = { Text("Puerta / Sala asignada") },
                            leadingIcon = { Icon(Icons.Default.MeetingRoom, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = codigoStaffEdit,
                            onValueChange = { codigoStaffEdit = it },
                            label = { Text("Credencial de turno (opcional)") },
                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                vm.guardarPerfilCoordinador(nombreEdit, puertaEdit, codigoStaffEdit)
                                scope.launch {
                                    snackbarState.showSnackbar("Datos de coordinación guardados")
                                }
                            },
                            enabled = nombreEdit.isNotBlank() && puertaEdit.isNotBlank(),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Guardar turno")
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        vm.finalizarTurno()
                        scope.launch {
                            snackbarState.showSnackbar("Turno de staff finalizado")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Finalizar turno de staff")
                }
            }
        }
    }
}

package com.ute.componentes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.ute.componentes.models.Asistente_mp
import com.ute.componentes.models.asistentesDeMuestra_mp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso06_DialogosScreen_mp() {
    var asistentes      by remember { mutableStateOf(asistentesDeMuestra_mp) }
    var busqueda        by remember { mutableStateOf("") }
    var filtro          by remember { mutableStateOf("Todos") }
    var destinoActual   by remember { mutableStateOf("asistentes") }

    // Estado de los diálogos para gestión de asistentes y conferencias (_mp)
    var mostrarNuevo        by remember { mutableStateOf(false) }
    var asistenteAEliminar  by remember { mutableStateOf<Asistente_mp?>(null) }

    // Snackbar: un String nullable — null = nada que mostrar
    var mensajeSnack    by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(mensajeSnack) {
        mensajeSnack?.let {
            snackbarHostState.showSnackbar(it)
            mensajeSnack = null
        }
    }

    val asistentesFiltrados = asistentes
        .filter { a -> if (filtro == "Confirmados") a.confirmado else true }
        .filter { a ->
            busqueda.isBlank() ||
                    a.nombre.contains(busqueda, ignoreCase = true) ||
                    a.codigoTicket.contains(busqueda, ignoreCase = true)
        }

    val destinos = listOf(
        DestinoNav_mp("asistentes",  "Asistentes",  Icons.Filled.People,        Icons.Outlined.People),
        DestinoNav_mp("confirmados", "Confirmados", Icons.Filled.Favorite,      Icons.Outlined.FavoriteBorder),
        DestinoNav_mp("evento",      "Evento",      Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Conferencias (${asistentes.size})", fontWeight = FontWeight.Bold)
                },
                actions = {
                    IconButton(onClick = {
                        filtro = if (filtro == "Confirmados") "Todos" else "Confirmados"
                    }) {
                        Icon(
                            imageVector = if (filtro == "Confirmados")
                                Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Filtrar confirmados",
                            tint = if (filtro == "Confirmados")
                                MaterialTheme.colorScheme.error
                            else
                                MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor    = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                destinos.forEach { destino ->
                    val sel = destinoActual == destino.ruta
                    NavigationBarItem(
                        selected = sel,
                        onClick  = { destinoActual = destino.ruta },
                        icon     = {
                            Icon(
                                imageVector        = if (sel) destino.iconoActivo else destino.iconoInactivo,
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
                FloatingActionButton(onClick = { mostrarNuevo = true }) {
                    Icon(Icons.Default.PersonAdd, "Nuevo asistente")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        when (destinoActual) {
            "asistentes" -> ContenidoAsistentes_mp(
                asistentes  = asistentesFiltrados,
                busqueda    = busqueda,
                filtro      = filtro,
                onBusqueda  = { busqueda = it },
                onFiltro    = { filtro = it },
                onConfirmar = { id ->
                    asistentes = asistentes.map { a ->
                        if (a.id == id) a.copy(confirmado = !a.confirmado) else a
                    }
                },
                onAcreditar = { nombre -> mensajeSnack = "🎟 Acreditando a $nombre en conferencia..." },
                onEliminar  = { asistente -> asistenteAEliminar = asistente },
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

    // ── Diálogo 1: Nuevo asistente o ponente (Dialog personalizado) ───────
    if (mostrarNuevo) {
        DialogNuevoAsistente_mp(
            onDismiss = { mostrarNuevo = false },
            onGuardar = { nuevo ->
                asistentes   = asistentes + nuevo
                mostrarNuevo = false
                mensajeSnack = "✅ ${nuevo.nombre} registrado en la conferencia"
            }
        )
    }

    // ── Diálogo 2: Confirmar eliminación (AlertDialog estándar) ─────────────
    asistenteAEliminar?.let { asistente ->
        AlertDialog(
            onDismissRequest = { asistenteAEliminar = null },
            icon = {
                Icon(
                    imageVector        = Icons.Default.Warning,
                    contentDescription = null,
                    tint               = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Eliminar registro de conferencia") },
            text = {
                Text(
                    "¿Seguro que quieres eliminar a ${asistente.nombre} " +
                            "(${asistente.codigoTicket})? Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        asistentes         = asistentes.filter { it.id != asistente.id }
                        mensajeSnack       = "🗑 ${asistente.nombre} eliminado del evento"
                        asistenteAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Eliminar") }
            },
            dismissButton = {
                OutlinedButton(onClick = { asistenteAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// ── Contenido de la pestaña Asistentes (_mp) ────────────────────────────────

@Composable
private fun ContenidoAsistentes_mp(
    asistentes:  List<Asistente_mp>,
    busqueda:    String,
    filtro:      String,
    onBusqueda:  (String) -> Unit,
    onFiltro:    (String) -> Unit,
    onConfirmar: (Int) -> Unit,
    onAcreditar: (String) -> Unit,
    onEliminar:  (Asistente_mp) -> Unit,
    modifier:    Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value         = busqueda,
            onValueChange = onBusqueda,
            placeholder   = { Text("Buscar asistente o ticket...") },
            leadingIcon   = { Icon(Icons.Default.Search, null) },
            trailingIcon  = {
                if (busqueda.isNotEmpty())
                    IconButton(onClick = { onBusqueda("") }) {
                        Icon(Icons.Default.Clear, "Limpiar")
                    }
            },
            singleLine = true,
            modifier   = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding        = PaddingValues(horizontal = 16.dp)
        ) {
            items(listOf("Todos", "Confirmados")) { opcion ->
                FilterChip(
                    selected = filtro == opcion,
                    onClick  = { onFiltro(opcion) },
                    label    = { Text(opcion) },
                    leadingIcon = if (filtro == opcion) {{
                        Icon(
                            imageVector        = Icons.Default.Check,
                            contentDescription = null,
                            modifier           = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }} else null
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        if (asistentes.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector        = Icons.Default.SearchOff,
                        contentDescription = null,
                        modifier           = Modifier.size(56.dp),
                        tint               = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text  = "Sin resultados",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text     = "${asistentes.size} asistente(s)",
                        style    = MaterialTheme.typography.labelSmall,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                items(asistentes, key = { it.id }) { asistente ->
                    TarjetaAsistenteCompleta_mp(
                        asistente   = asistente,
                        onConfirmar = { onConfirmar(asistente.id) },
                        onAcreditar = { onAcreditar(asistente.nombre) },
                        onEliminar  = { onEliminar(asistente) }
                    )
                }
                item { Spacer(Modifier.height(100.dp)) }
            }
        }
    }
}

// TarjetaAsistente extendida con botón de eliminar
@Composable
private fun TarjetaAsistenteCompleta_mp(
    asistente:   Asistente_mp,
    onConfirmar: () -> Unit,
    onAcreditar: () -> Unit,
    onEliminar:  () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier          = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = asistente.nombre.first().uppercase(),
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text       = asistente.nombre,
                    fontWeight = FontWeight.SemiBold,
                    style      = MaterialTheme.typography.titleSmall
                )
                Text(
                    text  = asistente.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text  = asistente.codigoTicket,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onConfirmar) {
                Icon(
                    imageVector        = if (asistente.confirmado) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint               = if (asistente.confirmado) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onAcreditar) {
                Icon(
                    imageVector        = Icons.Default.EventAvailable,
                    contentDescription = null,
                    tint               = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onEliminar) {
                Icon(
                    imageVector        = Icons.Default.Delete,
                    contentDescription = null,
                    tint               = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// ── Diálogo personalizado: formulario de nuevo asistente a conferencia ──────
@Composable
private fun DialogNuevoAsistente_mp(
    onDismiss: () -> Unit,
    onGuardar: (Asistente_mp) -> Unit
) {
    var nombre       by remember { mutableStateOf("") }
    var email        by remember { mutableStateOf("") }
    var codigoTicket by remember { mutableStateOf("") }

    val nombreValido = nombre.trim().length >= 2
    val emailValido  = email.contains("@") && email.contains(".")
    val ticketValido = codigoTicket.trim().length >= 5
    val valido       = nombreValido && emailValido && ticketValido

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier            = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text       = "Nuevo asistente a conferencia",
                    style      = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value           = nombre,
                    onValueChange   = { nombre = it },
                    label           = { Text("Nombre y ponencia/rol") },
                    leadingIcon     = { Icon(Icons.Default.Person, null) },
                    isError         = nombre.isNotEmpty() && !nombreValido,
                    singleLine      = true,
                    modifier        = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                OutlinedTextField(
                    value           = email,
                    onValueChange   = { email = it },
                    label           = { Text("Email") },
                    leadingIcon     = { Icon(Icons.Default.Email, null) },
                    isError         = email.isNotEmpty() && !emailValido,
                    singleLine      = true,
                    modifier        = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction    = ImeAction.Next
                    )
                )

                OutlinedTextField(
                    value           = codigoTicket,
                    onValueChange   = { codigoTicket = it },
                    label           = { Text("Código de pase / credencial") },
                    leadingIcon     = { Icon(Icons.Default.ConfirmationNumber, null) },
                    isError         = codigoTicket.isNotEmpty() && !ticketValido,
                    singleLine      = true,
                    modifier        = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction    = ImeAction.Done
                    )
                )

                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onGuardar(
                                Asistente_mp(
                                    id           = System.currentTimeMillis().toInt(),
                                    nombre       = nombre.trim(),
                                    email        = email.trim(),
                                    codigoTicket = codigoTicket.trim()
                                )
                            )
                        },
                        enabled = valido
                    ) { Text("Guardar") }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso06_Preview_mp() {
    MaterialTheme { Paso06_DialogosScreen_mp() }
}
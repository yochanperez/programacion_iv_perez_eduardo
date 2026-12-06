package com.ute.catalogo.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.ute.catalogo.viewmodel.ConferenciasViewModel_mp

sealed class Ruta_mp(val path: String) {
    data object Lista : Ruta_mp("conferencias_mp")
    data object Detalle : Ruta_mp("conferencias_mp/{conferenciaId}") {
        fun conId(id: Int) = "conferencias_mp/$id"
    }
    data object Salas : Ruta_mp("salas_mp")
    data object Asistente : Ruta_mp("asistente_mp")
}

data class ItemNav_mp(
    val ruta: Ruta_mp,
    val etiqueta: String,
    val iconoActivo: ImageVector,
    val iconoInactivo: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Paso03_NavigationScreen_mp(vm: ConferenciasViewModel_mp = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route

    val rutasRaiz = listOf(Ruta_mp.Lista.path, Ruta_mp.Salas.path, Ruta_mp.Asistente.path)

    val itemsNav = listOf(
        ItemNav_mp(Ruta_mp.Lista, "Agenda", Icons.Filled.Event, Icons.Outlined.Event),
        ItemNav_mp(Ruta_mp.Salas, "Salas", Icons.Filled.MeetingRoom, Icons.Outlined.MeetingRoom),
        ItemNav_mp(Ruta_mp.Asistente, "Tickets", Icons.Filled.ConfirmationNumber, Icons.Outlined.ConfirmationNumber)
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
                            rutaActual == Ruta_mp.Lista.path -> "Agenda de Conferencias"
                            rutaActual == Ruta_mp.Salas.path -> "Salas y Tracks"
                            rutaActual == Ruta_mp.Asistente.path -> "Registro y Tickets"
                            else -> "Detalle de Conferencia"
                        },
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (rutaActual !in rutasRaiz) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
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
            startDestination = Ruta_mp.Lista.path,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Ruta_mp.Lista.path) {
                ListaConferenciasContent_mp(
                    uiState = uiState,
                    busqueda = busquedaLocal,
                    onBusqueda = { texto ->
                        busquedaLocal = texto
                        vm.actualizarBusqueda(texto)
                    },
                    onRecargar = { vm.recargar() },
                    onVerDetalle = { id ->
                        navController.navigate(Ruta_mp.Detalle.conId(id))
                    }
                )
            }

            composable(
                route = Ruta_mp.Detalle.path,
                arguments = listOf(navArgument("conferenciaId") { type = NavType.IntType })
            ) { entry ->
                val conferenciaId = entry.arguments?.getInt("conferenciaId") ?: return@composable
                DetalleConferenciaSimple_mp(
                    conferenciaId = conferenciaId,
                    onVolver = { navController.popBackStack() }
                )
            }

            composable(Ruta_mp.Salas.path) {
                PantallaSalasTracks_mp()
            }

            composable(Ruta_mp.Asistente.path) {
                PantallaAsistenteTicket_mp()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso03_Navigation_mp_Preview() {
    CatalogoTheme {
        Paso03_NavigationScreen_mp()
    }
}
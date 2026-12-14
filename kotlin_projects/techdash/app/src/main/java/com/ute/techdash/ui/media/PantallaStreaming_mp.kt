package com.ute.techdash.ui.media

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private enum class ModoMediaMp { VIDEO, AUDIO }

private data class SesionVideoMp(
    val titulo: String,
    val ponente: String,
    val sala: String,
    val horario: String,
    val url: String,
    val esEnVivo: Boolean
)

/**
 * Pantalla unificada de streaming de conferencias en vivo, sesiones grabadas
 * y podcasts de ponencias (versión _mp).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaStreamingMp() {
    var modo by remember { mutableStateOf(ModoMediaMp.VIDEO) }

    val sesionesVideo = remember {
        listOf(
            SesionVideoMp(
                titulo = "Keynote Inaugural: IA Generativa en Producción",
                ponente = "Dra. Elena Torres",
                sala = "Auditorio Magna A",
                horario = "09:00 - 10:30",
                url = MediaEjemplosMp.SALA_EN_VIVO_HLS,
                esEnVivo = true
            ),
            SesionVideoMp(
                titulo = "Workshop Grabado: Kotlin Multiplatform & Compose",
                ponente = "Ing. Mateo Valdés",
                sala = "Laboratorio Cloud 3",
                horario = "11:00 - 13:00",
                url = MediaEjemplosMp.KEYNOTE_GRABADO_MP4,
                esEnVivo = false
            )
        )
    }

    var sesionSeleccionada by remember { mutableStateOf(sesionesVideo.first()) }

    val playlistAudio = remember {
        listOf(
            SesionAudioMp(
                id = 1,
                tituloPonencia = "Keynote: IA Generativa en Producción",
                ponente = "Dra. Elena Torres",
                sala = "Auditorio Magna A",
                horario = "09:00 - 10:30",
                urlAudio = MediaEjemplosMp.PODCAST_SESION_MP3
            ),
            SesionAudioMp(
                id = 2,
                tituloPonencia = "Kotlin Multiplatform & Compose",
                ponente = "Ing. Mateo Valdés",
                sala = "Laboratorio Cloud 3",
                horario = "11:00 - 13:00",
                urlAudio = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"
            ),
            SesionAudioMp(
                id = 3,
                tituloPonencia = "Arquitecturas Zero-Trust en Eventos",
                ponente = "MSc. Sofía Mendoza",
                sala = "Sala Innovación B",
                horario = "14:30 - 15:30",
                urlAudio = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Streaming de Conferencias", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            TabRow(selectedTabIndex = modo.ordinal) {
                Tab(
                    selected = modo == ModoMediaMp.VIDEO,
                    onClick = { modo = ModoMediaMp.VIDEO },
                    text = { Text("Salas en Vivo / VOD") },
                    icon = { Icon(Icons.Default.LiveTv, contentDescription = null) }
                )
                Tab(
                    selected = modo == ModoMediaMp.AUDIO,
                    onClick = { modo = ModoMediaMp.AUDIO },
                    text = { Text("Audio Ponencias") },
                    icon = { Icon(Icons.Default.LibraryMusic, contentDescription = null) }
                )
            }

            when (modo) {
                ModoMediaMp.VIDEO -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        ReproductorVideoUrlMp(
                            url = sesionSeleccionada.url,
                            tituloSesion = sesionSeleccionada.titulo,
                            sala = sesionSeleccionada.sala,
                            esEnVivo = sesionSeleccionada.esEnVivo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        )

                        Column(Modifier.padding(16.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                sesionesVideo.forEach { sesion ->
                                    FilterChip(
                                        selected = sesionSeleccionada == sesion,
                                        onClick = { sesionSeleccionada = sesion },
                                        label = {
                                            Text(if (sesion.esEnVivo) "En vivo · ${sesion.sala}" else "Grabada · ${sesion.sala}")
                                        }
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = sesionSeleccionada.titulo,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Ponente: ${sesionSeleccionada.ponente}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${sesionSeleccionada.sala} · ${sesionSeleccionada.horario}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.height(8.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AssistChip(
                                    onClick = {},
                                    label = { Text(if (sesionSeleccionada.esEnVivo) "Transmisión HLS" else "Video MP4") }
                                )
                                AssistChip(
                                    onClick = {},
                                    label = { Text(sesionSeleccionada.sala) }
                                )
                            }
                        }
                    }
                }

                ModoMediaMp.AUDIO -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        ReproductorAudioMp(sesiones = playlistAudio)
                    }
                }
            }
        }
    }
}

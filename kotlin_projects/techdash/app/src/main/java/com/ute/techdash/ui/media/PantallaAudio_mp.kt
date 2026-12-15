package com.ute.techdash.ui.media

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Pantalla de audio on-demand con las ponencias y podcasts del congreso (versión _mp).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAudioMp() {
    val sesionesAudio = remember {
        listOf(
            SesionAudioMp(
                id = 1,
                tituloPonencia = "Keynote: IA Generativa en Producción",
                ponente = "Dra. Elena Torres",
                sala = "Auditorio Magna A",
                horario = "09:00 - 10:30",
                urlAudio = MediaEjemplosMp.PODCAST_SESION_MP3,
                tipo = TipoMedia.AUDIO
            ),
            SesionAudioMp(
                id = 2,
                tituloPonencia = "Keynote Grabado: Big Buck Bunny (MP4)",
                ponente = "Ing. Mateo Valdés",
                sala = "Laboratorio Cloud 3",
                horario = "11:00 - 13:00",
                urlAudio = MediaEjemplosMp.KEYNOTE_GRABADO_MP4,
                tipo = TipoMedia.VIDEO
            ),
            SesionAudioMp(
                id = 3,
                tituloPonencia = "Arquitecturas Zero-Trust en Eventos",
                ponente = "MSc. Sofía Mendoza",
                sala = "Sala Innovación B",
                horario = "14:30 - 15:30",
                urlAudio = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
                tipo = TipoMedia.AUDIO
            ),
            SesionAudioMp(
                id = 4,
                tituloPonencia = "Panel VIP: Liderazgo Técnico 2027",
                ponente = "Dr. Carlos Andrade",
                sala = "Salón Ejecutivo VIP",
                horario = "16:00 - 17:15",
                urlAudio = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
                urlPortada = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/BigBuckBunny.jpg",
                tipo = TipoMedia.AUDIO
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Audio de Ponencias", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp)
        ) {
            ReproductorAudioMp(sesiones = sesionesAudio)
        }
    }
}

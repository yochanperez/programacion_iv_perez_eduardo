package com.ute.techdash.ui.media

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/**
 * Modelo de sesión multimedia (audio o video) grabada o podcast técnico del congreso (versión _mp).
 */
data class SesionAudioMp(
    val id: Int,
    val tituloPonencia: String,
    val ponente: String,
    val sala: String,
    val horario: String,
    val urlAudio: String,
    val urlPortada: String? = null,
    val duracion: Long = 0L,
    val tipo: TipoMedia = TipoMedia.AUDIO
)

@Composable
fun ReproductorAudioMp(
    sesiones: List<SesionAudioMp>,
    modifier: Modifier = Modifier
) {
    val items = remember(sesiones) {
        sesiones.map { sesion ->
            ItemMediaUnificado(
                id = sesion.id,
                titulo = sesion.tituloPonencia,
                subtitulo = "${sesion.ponente} · ${sesion.sala}",
                detalleExtra = "Horario: ${sesion.horario}",
                subtituloLista = "${sesion.ponente} · ${sesion.sala} (${sesion.horario})",
                uri = sesion.urlAudio,
                urlPortada = sesion.urlPortada,
                albumTitle = sesion.horario,
                tipo = sesion.tipo
            )
        }
    }

    ReproductorMultimedia(
        items = items,
        tituloLista = "Agenda multimedia del congreso",
        iconoAudioFallback = Icons.Default.Mic,
        modifier = modifier
    )
}

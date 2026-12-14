package com.ute.techdash.ui.media

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

/**
 * Modelo de sesión de audio grabada o podcast técnico del congreso (versión _mp).
 */
data class SesionAudioMp(
    val id: Int,
    val tituloPonencia: String,
    val ponente: String,
    val sala: String,
    val horario: String,
    val urlAudio: String,
    val urlPortada: String? = null,
    val duracion: Long = 0L
)

@Composable
fun ReproductorAudioMp(
    sesiones: List<SesionAudioMp>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val reproductor = remember(sesiones) {
        ExoPlayer.Builder(context).build().apply {
            val items = sesiones.map { sesion ->
                MediaItem.Builder()
                    .setUri(sesion.urlAudio)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(sesion.tituloPonencia)
                            .setArtist("${sesion.ponente} · ${sesion.sala}")
                            .setAlbumTitle(sesion.horario)
                            .setArtworkUri(sesion.urlPortada?.let { Uri.parse(it) })
                            .build()
                    )
                    .build()
            }
            setMediaItems(items)
            prepare()
        }
    }

    DisposableEffect(reproductor) {
        onDispose { reproductor.release() }
    }

    var indiceActual by remember { mutableIntStateOf(0) }
    var reproduciendo by remember { mutableStateOf(false) }
    var progreso by remember { mutableFloatStateOf(0f) }
    var duracion by remember { mutableLongStateOf(0L) }
    var modoRepeticion by remember { mutableIntStateOf(Player.REPEAT_MODE_OFF) }
    var mezclado by remember { mutableStateOf(false) }

    LaunchedEffect(reproductor) {
        while (true) {
            reproduciendo = reproductor.isPlaying
            duracion = reproductor.duration.coerceAtLeast(0L)
            progreso = if (duracion > 0L) {
                reproductor.currentPosition.toFloat() / duracion
            } else {
                0f
            }
            indiceActual = reproductor.currentMediaItemIndex
            delay(500L)
        }
    }

    val sesionActual = sesiones.getOrNull(indiceActual)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Portada de la ponencia / sala
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (sesionActual?.urlPortada != null) {
                AsyncImage(
                    model = sesionActual.urlPortada,
                    contentDescription = "Portada de sesión",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Título de la ponencia, ponente, sala y horario
        Text(
            text = sesionActual?.tituloPonencia ?: "Sin sesión seleccionada",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = sesionActual?.let { "${it.ponente} · ${it.sala}" } ?: "Ponente por confirmar",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
        if (sesionActual != null) {
            Text(
                text = "Horario: ${sesionActual.horario}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(16.dp))

        // Barra de progreso
        Slider(
            value = progreso,
            onValueChange = {
                if (duracion > 0L) {
                    reproductor.seekTo((it * duracion).toLong())
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatearTiempoMp(reproductor.currentPosition),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatearTiempoMp(duracion),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(8.dp))

        // Controles de reproducción
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                mezclado = !mezclado
                reproductor.shuffleModeEnabled = mezclado
            }) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Orden aleatorio",
                    tint = if (mezclado) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = { reproductor.seekToPreviousMediaItem() },
                enabled = reproductor.hasPreviousMediaItem()
            ) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Sesión anterior",
                    modifier = Modifier.size(36.dp)
                )
            }

            FilledIconButton(
                onClick = {
                    if (reproductor.isPlaying) reproductor.pause()
                    else reproductor.play()
                },
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    imageVector = if (reproduciendo) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (reproduciendo) "Pausar" else "Reproducir",
                    modifier = Modifier.size(36.dp)
                )
            }

            IconButton(
                onClick = { reproductor.seekToNextMediaItem() },
                enabled = reproductor.hasNextMediaItem()
            ) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Siguiente sesión",
                    modifier = Modifier.size(36.dp)
                )
            }

            IconButton(onClick = {
                modoRepeticion = when (modoRepeticion) {
                    Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ONE
                    Player.REPEAT_MODE_ONE -> Player.REPEAT_MODE_ALL
                    else -> Player.REPEAT_MODE_OFF
                }
                reproductor.repeatMode = modoRepeticion
            }) {
                Icon(
                    imageVector = when (modoRepeticion) {
                        Player.REPEAT_MODE_ONE -> Icons.Default.RepeatOne
                        else -> Icons.Default.Repeat
                    },
                    contentDescription = "Repetir sesión",
                    tint = if (modoRepeticion != Player.REPEAT_MODE_OFF)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Agenda de audio del congreso",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))

        sesiones.forEachIndexed { index, sesion ->
            val esActual = index == indiceActual
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (esActual) MaterialTheme.colorScheme.primaryContainer
                        else Color.Transparent
                    )
                    .clickable { reproductor.seekToMediaItem(index) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (esActual && reproduciendo) {
                    Icon(
                        imageVector = Icons.Default.Equalizer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(20.dp)
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = sesion.tituloPonencia,
                        fontWeight = if (esActual) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (esActual) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${sesion.ponente} · ${sesion.sala} (${sesion.horario})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

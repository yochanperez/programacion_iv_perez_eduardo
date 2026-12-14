package com.ute.techdash.ui.media

import android.view.ViewGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

/**
 * Reproductor de video para sesiones y transmisiones de sala con manejo de errores
 * de red/stream y botón de reconexión (versión _mp).
 */
@Composable
fun ReproductorConManejadorErroresMp(
    url: String,
    sala: String = "Auditorio Magna A",
    esEnVivo: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var estadoError by remember { mutableStateOf<String?>(null) }
    var intentos by remember { mutableIntStateOf(0) }

    val reproductor = remember(url, intentos) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(reproductor) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                estadoError = when (error.errorCode) {
                    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ->
                        "Sin conexión con la transmisión de $sala"
                    PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
                        "Grabación o stream de $sala no disponible"
                    PlaybackException.ERROR_CODE_TIMEOUT ->
                        "Tiempo de espera agotado al conectar con $sala"
                    else ->
                        "Error en transmisión de $sala: ${error.message}"
                }
            }
        }
        reproductor.addListener(listener)
        onDispose {
            reproductor.removeListener(listener)
            reproductor.release()
        }
    }

    if (estadoError != null) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Text(
                text = estadoError!!,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
            Button(onClick = {
                estadoError = null
                intentos++
            }) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null
                )
                Spacer(Modifier.width(4.dp))
                Text("Reconectar sala")
            }
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = reproductor
                        useController = false
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    view.player = reproductor
                },
                modifier = Modifier.fillMaxSize()
            )
            ControlesReproductorMp(
                reproductor = reproductor,
                sala = sala,
                esEnVivo = esEnVivo
            )
        }
    }
}
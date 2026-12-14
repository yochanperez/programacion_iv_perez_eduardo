package com.ute.techdash.ui.multimedia

import android.net.Uri
import android.view.TextureView
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay

/**
 * Reproductor de clips locales de ponencias y recorridos de sala (versión _mp).
 */
@Composable
fun ReproductorVideo_mp(
    uri: Uri,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val reproductor = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(reproductor) {
        onDispose { reproductor.release() }
    }

    DisposableEffect(lifecycleOwner, reproductor) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> reproductor.pause()
                Lifecycle.Event.ON_RESUME -> reproductor.play()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = modifier.background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                TextureView(ctx).also { tv ->
                    reproductor.setVideoTextureView(tv)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        ControlesVideo_mp(reproductor = reproductor)
    }
}

@Composable
fun ControlesVideo_mp(reproductor: Player) {
    var reproduciendo by remember { mutableStateOf(reproductor.isPlaying) }
    var progreso by remember { mutableFloatStateOf(0f) }
    var duracion by remember { mutableLongStateOf(0L) }

    LaunchedEffect(reproductor) {
        while (true) {
            reproduciendo = reproductor.isPlaying
            val dur = reproductor.duration.coerceAtLeast(0L)
            duracion = dur
            progreso = if (dur > 0L) {
                reproductor.currentPosition.toFloat() / dur
            } else {
                0f
            }
            delay(500L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(12.dp)
        ) {
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier.fillMaxWidth(),
                color = Color.White
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatearTiempoVideoMp(reproductor.currentPosition)} / ${formatearTiempoVideoMp(duracion)}",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = {
                        reproductor.seekTo((reproductor.currentPosition - 10_000L).coerceAtLeast(0L))
                    }) {
                        Icon(Icons.Default.Replay10, contentDescription = null, tint = Color.White)
                    }

                    IconButton(onClick = {
                        if (reproductor.isPlaying) reproductor.pause()
                        else reproductor.play()
                    }) {
                        Icon(
                            imageVector = if (reproduciendo) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    IconButton(onClick = {
                        val destino = reproductor.currentPosition + 10_000L
                        reproductor.seekTo(if (duracion > 0L) destino.coerceAtMost(duracion) else destino)
                    }) {
                        Icon(Icons.Default.Forward10, contentDescription = null, tint = Color.White)
                    }
                }
            }
        }
    }
}

fun formatearTiempoVideoMp(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val seg = (ms / 1000) % 60
    val min = (ms / 1000) / 60
    val hora = min / 60
    return if (hora > 0) "%d:%02d:%02d".format(hora, min % 60, seg)
    else "%d:%02d".format(min, seg)
}

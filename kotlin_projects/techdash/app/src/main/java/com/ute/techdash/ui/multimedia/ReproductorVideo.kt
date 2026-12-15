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
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay

@Composable
fun ReproductorVideo(
    uri: Uri,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val reproductor = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            playWhenReady = true
            prepare()
        }
    }

    var wasPlayingBeforePause by remember(uri) { mutableStateOf(false) }

    DisposableEffect(reproductor) {
        onDispose {
            reproductor.release()
        }
    }

    DisposableEffect(lifecycleOwner, reproductor) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    wasPlayingBeforePause = reproductor.isPlaying || reproductor.playWhenReady
                    reproductor.pause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (wasPlayingBeforePause) {
                        reproductor.play()
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(modifier = modifier.background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                TextureView(ctx).apply {
                    reproductor.setVideoTextureView(this)
                }
            },
            update = { tv ->
                reproductor.setVideoTextureView(tv)
            },
            onRelease = { tv ->
                reproductor.clearVideoTextureView(tv)
            },
            modifier = Modifier.fillMaxSize()
        )

        ControlesVideo(reproductor = reproductor)
    }
}

@Composable
fun ControlesVideo(reproductor: Player) {
    var reproduciendo by remember(reproductor) { mutableStateOf(reproductor.isPlaying) }
    var progreso by remember(reproductor) { mutableFloatStateOf(0f) }
    var duracion by remember(reproductor) { mutableLongStateOf(0L) }
    var posicion by remember(reproductor) { mutableLongStateOf(0L) }

    LaunchedEffect(reproductor) {
        while (true) {
            reproduciendo = reproductor.isPlaying
            val rawDuration = reproductor.duration
            val validDuration = if (rawDuration != C.TIME_UNSET && rawDuration > 0L) rawDuration else 0L
            val currentPos = reproductor.currentPosition.coerceAtLeast(0L)

            duracion = validDuration
            posicion = currentPos
            progreso = if (validDuration > 0L) {
                (currentPos.toFloat() / validDuration.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            delay(500)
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
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${formatearTiempo(posicion)} / ${formatearTiempo(duracion)}",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = {
                        reproductor.seekTo((reproductor.currentPosition - 10_000L).coerceAtLeast(0L))
                    }) {
                        Icon(Icons.Default.Replay10, null, tint = Color.White)
                    }

                    IconButton(onClick = {
                        if (reproductor.isPlaying) {
                            reproductor.pause()
                        } else {
                            reproductor.play()
                        }
                    }) {
                        Icon(
                            if (reproduciendo) Icons.Default.Pause else Icons.Default.PlayArrow,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    IconButton(onClick = {
                        if (duracion > 0L) {
                            reproductor.seekTo((reproductor.currentPosition + 10_000L).coerceAtMost(duracion))
                        }
                    }) {
                        Icon(Icons.Default.Forward10, null, tint = Color.White)
                    }
                }
            }
        }
    }
}

fun formatearTiempo(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val seg = (ms / 1000L) % 60L
    val min = (ms / 1000L) / 60L
    val hora = min / 60L
    return if (hora > 0L) "%d:%02d:%02d".format(hora, min % 60L, seg)
    else "%d:%02d".format(min, seg)
}
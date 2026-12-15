package com.ute.techdash.ui.media

import android.view.TextureView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay

@Composable
fun ReproductorVideoUrl(
    url: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var mensajeError by remember(url) { mutableStateOf<String?>(null) }
    var reproduciaAntes by remember(url) { mutableStateOf(false) }

    val reproductor = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            val item = MediaItem.Builder()
                .setUri(url)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("Video en streaming")
                        .build()
                )
                .build()
            setMediaItem(item)
            playWhenReady = true
            prepare()
        }
    }

    DisposableEffect(reproductor) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                mensajeError = error.localizedMessage ?: "Error al cargar el video"
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    mensajeError = null
                }
            }
        }
        reproductor.addListener(listener)
        onDispose {
            reproductor.removeListener(listener)
            reproductor.release()
        }
    }

    DisposableEffect(lifecycleOwner, reproductor) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    reproduciaAntes = reproductor.isPlaying || reproductor.playWhenReady
                    reproductor.pause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (reproduciaAntes) {
                        reproductor.play()
                    }
                }
                else -> Unit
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

        ControlesReproductor(
            reproductor = reproductor,
            mensajeError = mensajeError,
            onReintentar = {
                mensajeError = null
                reproductor.seekTo(0L)
                reproductor.playWhenReady = true
                reproductor.prepare()
            }
        )
    }
}

@Composable
fun ControlesReproductor(
    reproductor: Player,
    mensajeError: String? = null,
    onReintentar: (() -> Unit)? = null
) {
    var reproduciendo by remember(reproductor) { mutableStateOf(reproductor.isPlaying) }
    var progreso by remember(reproductor) { mutableFloatStateOf(0f) }
    var buffering by remember(reproductor) { mutableStateOf(false) }
    var duracion by remember(reproductor) { mutableLongStateOf(0L) }
    var posicion by remember(reproductor) { mutableLongStateOf(0L) }
    var visible by remember { mutableStateOf(true) }

    LaunchedEffect(visible, reproduciendo) {
        if (visible && reproduciendo) {
            delay(3_000L)
            visible = false
        }
    }

    LaunchedEffect(reproductor) {
        while (true) {
            reproduciendo = reproductor.isPlaying
            buffering = reproductor.playbackState == Player.STATE_BUFFERING
            val rawDuration = reproductor.duration
            duracion = if (rawDuration != C.TIME_UNSET && rawDuration > 0L) rawDuration else 0L
            posicion = reproductor.currentPosition.coerceAtLeast(0L)
            progreso = if (duracion > 0L) {
                (posicion.toFloat() / duracion.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            delay(500L)
        }
    }

    DisposableEffect(reproductor) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                buffering = state == Player.STATE_BUFFERING
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                reproduciendo = isPlaying
            }
        }
        reproductor.addListener(listener)
        onDispose { reproductor.removeListener(listener) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable { visible = !visible }
    ) {
        if (buffering && mensajeError == null) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
            )
        }

        if (mensajeError != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = mensajeError,
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
                if (onReintentar != null) {
                    Text(
                        text = "Reintentar",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f))
                            .clickable { onReintentar() }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = visible && mensajeError == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
                    .padding(16.dp)
            ) {
                Slider(
                    value = progreso,
                    onValueChange = { valor ->
                        if (duracion > 0L) {
                            reproductor.seekTo((valor * duracion).toLong())
                        }
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${formatearTiempo(posicion)} / ${formatearTiempo(duracion)}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = {
                            reproductor.seekTo(
                                (reproductor.currentPosition - 10_000L).coerceAtLeast(0L)
                            )
                        }) {
                            Icon(
                                imageVector = Icons.Default.Replay10,
                                contentDescription = "Retroceder 10 segundos",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                if (reproductor.isPlaying) reproductor.pause()
                                else reproductor.play()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = if (reproduciendo) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (reproduciendo) "Pausar" else "Reproducir",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        IconButton(onClick = {
                            if (duracion > 0L) {
                                reproductor.seekTo(
                                    (reproductor.currentPosition + 10_000L).coerceAtMost(duracion)
                                )
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Forward10,
                                contentDescription = "Adelantar 10 segundos",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    IconButton(onClick = {
                        reproductor.volume = if (reproductor.volume > 0f) 0f else 1f
                    }) {
                        Icon(
                            imageVector = if (reproductor.volume > 0f) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Silenciar o activar audio",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

fun formatearTiempo(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val seg = (ms / 1000) % 60
    val min = (ms / 1000) / 60
    val hora = min / 60
    return if (hora > 0) "%d:%02d:%02d".format(hora, min % 60, seg)
    else "%d:%02d".format(min, seg)
}
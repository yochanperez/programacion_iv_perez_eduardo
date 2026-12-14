package com.ute.techdash.ui.media

import android.view.ViewGroup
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.Surface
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
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

/**
 * Reproductor de video en streaming para sesiones grabadas o salas en vivo
 * de conferencias (versión _mp).
 */
@Composable
fun ReproductorVideoUrlMp(
    url: String,
    tituloSesion: String = "Transmisión de Sala",
    sala: String = "Auditorio Magna A",
    esEnVivo: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val reproductor = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            val item = MediaItem.Builder()
                .setUri(url)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(tituloSesion)
                        .setSubtitle(sala)
                        .build()
                )
                .build()
            setMediaItem(item)
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(lifecycleOwner, reproductor) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> reproductor.play()
                Lifecycle.Event.ON_PAUSE -> reproductor.pause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            reproductor.release()
        }
    }

    Box(modifier = modifier.background(Color.Black)) {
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

@Composable
fun ControlesReproductorMp(
    reproductor: Player,
    sala: String = "Auditorio Magna A",
    esEnVivo: Boolean = false
) {
    var reproduciendo by remember { mutableStateOf(reproductor.isPlaying) }
    var progreso by remember { mutableFloatStateOf(0f) }
    var buffering by remember { mutableStateOf(false) }
    var duracion by remember { mutableLongStateOf(0L) }
    var visible by remember { mutableStateOf(true) }

    LaunchedEffect(visible) {
        if (visible) {
            delay(3_000L)
            visible = false
        }
    }

    LaunchedEffect(reproductor) {
        while (true) {
            reproduciendo = reproductor.isPlaying
            buffering = reproductor.playbackState == Player.STATE_BUFFERING
            duracion = reproductor.duration.coerceAtLeast(0L)
            progreso = if (duracion > 0L) {
                reproductor.currentPosition.toFloat() / duracion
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
        if (buffering) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (esEnVivo) {
                    Surface(
                        color = Color(0xFFD32F2F),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "EN VIVO",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = sala,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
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
                        text = if (esEnVivo && duracion <= 0L) {
                            "Directo"
                        } else {
                            "${formatearTiempoMp(reproductor.currentPosition)} / ${formatearTiempoMp(duracion)}"
                        },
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
                            val destino = reproductor.currentPosition + 10_000L
                            reproductor.seekTo(
                                if (duracion > 0L) destino.coerceAtMost(duracion) else destino
                            )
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

fun formatearTiempoMp(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val seg = (ms / 1000) % 60
    val min = (ms / 1000) / 60
    val hora = min / 60
    return if (hora > 0) "%d:%02d:%02d".format(hora, min % 60, seg)
    else "%d:%02d".format(min, seg)
}
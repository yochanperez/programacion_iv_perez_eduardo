package com.ute.techdash.ui.media

import android.net.Uri
import android.view.TextureView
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
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

enum class TipoMedia {
    AUDIO,
    VIDEO
}

data class PistaAudio(
    val id: Int,
    val titulo: String,
    val artista: String,
    val urlAudio: String,
    val urlPortada: String? = null,
    val duracion: Long = 0L,
    val tipo: TipoMedia = TipoMedia.AUDIO
)

internal data class ItemMediaUnificado(
    val id: Int,
    val titulo: String,
    val subtitulo: String,
    val detalleExtra: String? = null,
    val subtituloLista: String = subtitulo,
    val uri: String,
    val urlPortada: String? = null,
    val albumTitle: String? = null,
    val tipo: TipoMedia = TipoMedia.AUDIO
)

@Composable
fun ReproductorAudio(
    playlist: List<PistaAudio>,
    modifier: Modifier = Modifier
) {
    val items = remember(playlist) {
        playlist.map { pista ->
            ItemMediaUnificado(
                id = pista.id,
                titulo = pista.titulo,
                subtitulo = pista.artista,
                uri = pista.urlAudio,
                urlPortada = pista.urlPortada,
                tipo = pista.tipo
            )
        }
    }

    ReproductorMultimedia(
        items = items,
        tituloLista = "Lista de reproducción",
        iconoAudioFallback = Icons.Default.MusicNote,
        modifier = modifier
    )
}

@Composable
internal fun ReproductorMultimedia(
    items: List<ItemMediaUnificado>,
    tituloLista: String,
    iconoAudioFallback: ImageVector,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val reproductor = remember {
        ExoPlayer.Builder(context).build()
    }

    var indiceActual by remember { mutableIntStateOf(0) }
    var reproduciendo by remember { mutableStateOf(false) }
    var buffering by remember { mutableStateOf(false) }
    var posicionActual by remember { mutableLongStateOf(0L) }
    var duracion by remember { mutableLongStateOf(0L) }
    var puedeAnterior by remember { mutableStateOf(false) }
    var puedeSiguiente by remember { mutableStateOf(false) }
    var modoRepeticion by remember { mutableIntStateOf(Player.REPEAT_MODE_OFF) }
    var mezclado by remember { mutableStateOf(false) }
    var errorReproduccion by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(items) {
        errorReproduccion = null
        if (items.isNotEmpty()) {
            val mediaItems = items.map { item ->
                MediaItem.Builder()
                    .setUri(item.uri)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(item.titulo)
                            .setArtist(item.subtitulo)
                            .setAlbumTitle(item.albumTitle)
                            .setArtworkUri(item.urlPortada?.let { Uri.parse(it) })
                            .build()
                    )
                    .build()
            }
            reproductor.setMediaItems(mediaItems)
            reproductor.prepare()
        } else {
            reproductor.clearMediaItems()
        }
    }

    DisposableEffect(lifecycleOwner, reproductor) {
        var reanudarEnResume = false

        val sincronizarEstado = {
            reproduciendo = reproductor.isPlaying
            buffering = reproductor.playbackState == Player.STATE_BUFFERING
            duracion = reproductor.duration.coerceAtLeast(0L)
            posicionActual = reproductor.currentPosition.coerceAtLeast(0L)
            indiceActual = reproductor.currentMediaItemIndex.coerceAtLeast(0)
            puedeAnterior = reproductor.hasPreviousMediaItem()
            puedeSiguiente = reproductor.hasNextMediaItem()
        }

        val playerListener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                reproduciendo = isPlaying
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    errorReproduccion = null
                }
                sincronizarEstado()
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                errorReproduccion = null
                sincronizarEstado()
            }

            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                sincronizarEstado()
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                puedeAnterior = reproductor.hasPreviousMediaItem()
                puedeSiguiente = reproductor.hasNextMediaItem()
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                puedeAnterior = reproductor.hasPreviousMediaItem()
                puedeSiguiente = reproductor.hasNextMediaItem()
            }

            override fun onPlayerError(error: PlaybackException) {
                reproduciendo = false
                buffering = false
                errorReproduccion = error.localizedMessage ?: "Error al reproducir el contenido"
            }
        }

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    reanudarEnResume = reproductor.isPlaying || reproductor.playWhenReady
                    reproductor.pause()
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (reanudarEnResume) {
                        reproductor.play()
                        reanudarEnResume = false
                    }
                }
                else -> Unit
            }
        }

        reproductor.addListener(playerListener)
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        sincronizarEstado()

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            reproductor.removeListener(playerListener)
            reproductor.release()
        }
    }

    LaunchedEffect(reproductor, reproduciendo) {
        while (reproduciendo) {
            posicionActual = reproductor.currentPosition.coerceAtLeast(0L)
            duracion = reproductor.duration.coerceAtLeast(0L)
            indiceActual = reproductor.currentMediaItemIndex.coerceAtLeast(0)
            delay(300L)
        }
    }

    val itemActual = items.getOrNull(indiceActual)
    val esVideo = itemActual?.tipo == TipoMedia.VIDEO
    val progreso = if (duracion > 0L) {
        (posicionActual.toFloat() / duracion).coerceIn(0f, 1f)
    } else {
        0f
    }

    fun reproducirIndice(index: Int) {
        errorReproduccion = null
        indiceActual = index
        reproductor.seekTo(index, 0L)
        if (reproductor.playbackState == Player.STATE_IDLE || reproductor.playbackState == Player.STATE_ENDED) {
            reproductor.prepare()
        }
        reproductor.playWhenReady = true
        reproductor.play()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (esVideo) Color.Black else MaterialTheme.colorScheme.surfaceVariant
                ),
            contentAlignment = Alignment.Center
        ) {
            if (esVideo) {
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
            } else if (itemActual?.urlPortada != null) {
                AsyncImage(
                    model = itemActual.urlPortada,
                    contentDescription = "Portada",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = iconoAudioFallback,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (buffering && errorReproduccion == null) {
                CircularProgressIndicator(
                    color = if (esVideo) Color.White else MaterialTheme.colorScheme.primary
                )
            }

            if (errorReproduccion != null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.75f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = errorReproduccion!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = itemActual?.titulo ?: "Sin título",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (itemActual != null) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (esVideo) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = if (esVideo) "VIDEO" else "AUDIO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (esVideo) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
        Text(
            text = itemActual?.subtitulo ?: "Artista desconocido",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!itemActual?.detalleExtra.isNullOrBlank()) {
            Text(
                text = itemActual!!.detalleExtra!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(16.dp))

        Slider(
            value = progreso,
            enabled = duracion > 0L,
            onValueChange = { valor ->
                if (duracion > 0L) {
                    val nuevaPosicion = (valor * duracion).toLong()
                    posicionActual = nuevaPosicion
                    reproductor.seekTo(nuevaPosicion)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatearTiempo(posicionActual),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatearTiempo(duracion),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(8.dp))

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
                    contentDescription = "Mezclar",
                    tint = if (mezclado) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = { reproductor.seekToPreviousMediaItem() },
                enabled = puedeAnterior
            ) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Anterior",
                    modifier = Modifier.size(36.dp)
                )
            }

            FilledIconButton(
                onClick = {
                    if (reproductor.isPlaying) {
                        reproductor.pause()
                    } else {
                        errorReproduccion = null
                        if (reproductor.playbackState == Player.STATE_IDLE || reproductor.playbackState == Player.STATE_ENDED) {
                            reproductor.prepare()
                        }
                        reproductor.playWhenReady = true
                        reproductor.play()
                    }
                },
                enabled = items.isNotEmpty(),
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
                enabled = puedeSiguiente
            ) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Siguiente",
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
                    contentDescription = "Repetir",
                    tint = if (modoRepeticion != Player.REPEAT_MODE_OFF)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = tituloLista,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))

        items.forEachIndexed { index, item ->
            val esActual = index == indiceActual
            val itemEsVideo = item.tipo == TipoMedia.VIDEO
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (esActual) MaterialTheme.colorScheme.primaryContainer
                        else Color.Transparent
                    )
                    .clickable { reproducirIndice(index) }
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
                        text = item.titulo,
                        fontWeight = if (esActual) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (esActual) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = item.subtituloLista,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (itemEsVideo) Icons.Default.Videocam else iconoAudioFallback,
                    contentDescription = if (itemEsVideo) "Video" else "Audio",
                    tint = if (esActual) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
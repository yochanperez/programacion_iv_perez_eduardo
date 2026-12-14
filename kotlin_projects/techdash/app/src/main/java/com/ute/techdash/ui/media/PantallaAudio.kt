package com.ute.techdash.ui.media

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaAudio() {
    val miPlaylist = remember {
        listOf(
            PistaAudio(
                id = 1,
                titulo = "SoundHelix Song 1",
                artista = "SoundHelix",
                urlAudio = MediaEjemplos.AUDIO_MP3
            ),
            PistaAudio(
                id = 2,
                titulo = "SoundHelix Song 2",
                artista = "SoundHelix",
                urlAudio = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"
            ),
            PistaAudio(
                id = 3,
                titulo = "SoundHelix Song 3",
                artista = "SoundHelix",
                urlAudio = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"
            ),
            PistaAudio(
                id = 4,
                titulo = "SoundHelix Song 4 (Con Portada)",
                artista = "SoundHelix",
                urlAudio = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
                urlPortada = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/BigBuckBunny.jpg"
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp)
    ) {
        ReproductorAudio(playlist = miPlaylist)
    }
}
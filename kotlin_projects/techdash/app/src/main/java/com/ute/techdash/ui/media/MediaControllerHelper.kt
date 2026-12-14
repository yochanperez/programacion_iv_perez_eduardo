package com.ute.techdash.ui.media

import android.content.ComponentName
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors

@Composable
fun rememberMediaController(): MediaController? {
    val context = LocalContext.current
    var controlador by remember { mutableStateOf<MediaController?>(null) }

    DisposableEffect(context) {
        val token = SessionToken(
            context,
            ComponentName(context, ReproduccionService::class.java)
        )

        val futuro = MediaController.Builder(context, token)
            .buildAsync()

        futuro.addListener(
            {
                if (!futuro.isCancelled) {
                    controlador = futuro.get()
                }
            },
            MoreExecutors.directExecutor()
        )

        onDispose {
            futuro.cancel(true)
            controlador?.release()
            controlador = null
        }
    }

    return controlador
}
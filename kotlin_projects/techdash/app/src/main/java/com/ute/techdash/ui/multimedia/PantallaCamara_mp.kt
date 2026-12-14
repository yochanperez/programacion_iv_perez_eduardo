package com.ute.techdash.ui.multimedia

import android.net.Uri
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Cámara CameraX para capturar credenciales de asistentes, gafetes y evidencia
 * fotográfica de salas durante el congreso (versión _mp).
 */
@Composable
fun PantallaCamara_mp(
    onFotoTomada: (Uri) -> Unit,
    onCerrar: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var capturaImagen by remember { mutableStateOf<ImageCapture?>(null) }
    var usarCamaraFrontal by remember { mutableStateOf(false) }
    var flashActivo by remember { mutableStateOf(false) }
    var tomandoFoto by remember { mutableStateOf(false) }

    val vistaPreviaView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    LaunchedEffect(usarCamaraFrontal, flashActivo) {
        val proveedorFuturo = ProcessCameraProvider.getInstance(context)
        proveedorFuturo.addListener({
            try {
                val proveedor = proveedorFuturo.get()

                val selectorCamara = if (usarCamaraFrontal) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = vistaPreviaView.surfaceProvider
                }

                val imageCapture = ImageCapture.Builder()
                    .setFlashMode(
                        if (flashActivo) ImageCapture.FLASH_MODE_ON
                        else ImageCapture.FLASH_MODE_OFF
                    )
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .build()

                capturaImagen = imageCapture

                proveedor.unbindAll()

                if (proveedor.hasCamera(selectorCamara)) {
                    proveedor.bindToLifecycle(
                        lifecycleOwner,
                        selectorCamara,
                        preview,
                        imageCapture
                    )
                } else {
                    Log.e("TechDashMp", "Cámara no disponible en este dispositivo")
                    if (usarCamaraFrontal) usarCamaraFrontal = false
                }
            } catch (e: Exception) {
                Log.e("TechDashMp", "Error al iniciar cámara de acreditación", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun tomarFoto() {
        val captura = capturaImagen ?: return
        tomandoFoto = true

        val archivo = File(
            context.cacheDir.resolve("images").also { it.mkdirs() },
            "evidencia_evento_" +
                SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
                    .format(System.currentTimeMillis()) + ".jpg"
        )

        captura.takePicture(
            ImageCapture.OutputFileOptions.Builder(archivo).build(),
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    tomandoFoto = false
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        archivo
                    )
                    onFotoTomada(uri)
                }

                override fun onError(exc: ImageCaptureException) {
                    tomandoFoto = false
                    Log.e("TechDashMp", "Error al guardar evidencia del evento", exc)
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { vistaPreviaView },
            modifier = Modifier.fillMaxSize()
        )

        // Etiqueta superior de contexto
        Surface(
            color = Color.Black.copy(alpha = 0.6f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp)
        ) {
            Text(
                text = "Captura de Credencial / Evidencia de Sala",
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onCerrar,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
                }

                IconButton(
                    onClick = { flashActivo = !flashActivo },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = if (flashActivo) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = "Flash",
                        tint = if (flashActivo) Color.Yellow else Color.White
                    )
                }
            }

            Box(contentAlignment = Alignment.Center) {
                if (tomandoFoto) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(80.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { tomarFoto() }
                    )
                }
            }

            TextButton(onClick = { usarCamaraFrontal = !usarCamaraFrontal }) {
                Icon(Icons.Default.Cameraswitch, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (usarCamaraFrontal) "Frontal" else "Trasera",
                    color = Color.White
                )
            }
        }
    }
}

package com.ute.techdash.ui.permisos

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NoPhotography
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

/**
 * Flujo de solicitud de permiso de cámara para el escáner QR de acreditaciones
 * y gafetes en puerta (versión _mp).
 */
@Composable
fun PantallaConPermiso_mp() {
    val context = LocalContext.current

    var permisoOtorgado by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var mostrarRacional by remember { mutableStateOf(false) }

    val lanzadorPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permisoOtorgado = concedido
        if (!concedido) mostrarRacional = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (permisoOtorgado) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(16.dp))
            Text("Escáner de acreditaciones habilitado")
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Listo para escanear códigos QR de asistentes en puerta",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        } else {
            Icon(
                imageVector = Icons.Default.NoPhotography,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(16.dp))
            Text("Se requiere cámara para el check-in QR")
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                lanzadorPermiso.launch(Manifest.permission.CAMERA)
            }) {
                Text("Habilitar cámara de acreditación")
            }
        }

        if (mostrarRacional) {
            AlertDialog(
                onDismissRequest = { mostrarRacional = false },
                title = { Text("Permiso necesario para Check-in") },
                text = {
                    Text(
                        "La cámara es necesaria para validar los códigos QR de los gafetes " +
                            "de asistentes. Por favor, concede el permiso en los ajustes de la app."
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        mostrarRacional = false
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                        context.startActivity(intent)
                    }) {
                        Text("Ir a ajustes")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { mostrarRacional = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

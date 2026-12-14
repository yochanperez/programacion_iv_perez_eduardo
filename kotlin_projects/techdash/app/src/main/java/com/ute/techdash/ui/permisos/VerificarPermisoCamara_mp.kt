package com.ute.techdash.ui.permisos

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.ute.techdash.utils.PermisosHelper_mp

/**
 * Wrapper Composable para condicionar el escáner QR de acreditaciones
 * al permiso de cámara (versión _mp).
 */
@Composable
fun VerificarPermisoCamara_mp(
    contenidoConPermiso: @Composable () -> Unit,
    contenidoSinPermiso: @Composable (onSolicitar: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    var permisoConcedido by remember {
        mutableStateOf(
            PermisosHelper_mp.tienePermiso(context, Manifest.permission.CAMERA)
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        permisoConcedido = concedido
    }

    if (permisoConcedido) {
        contenidoConPermiso()
    } else {
        contenidoSinPermiso {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }
}

package com.ute.techdash.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat

/**
 * Utilidad centralizada para verificación de permisos de hardware en terminales
 * de acreditación, escaneo de credenciales y monitoreo de salas (versión _mp).
 */
object PermisosHelper_mp {

    fun tienePermiso(context: Context, permiso: String): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            permiso
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun tieneTodosLosPermisos(context: Context, permisos: List<String>): Boolean {
        return permisos.all { tienePermiso(context, it) }
    }

    fun obtenerPermisosFaltantes(context: Context, permisos: List<String>): List<String> {
        return permisos.filterNot { tienePermiso(context, it) }
    }

    fun abrirConfiguracionApp(context: Context) {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

package com.ute.componentes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.ute.componentes.ui.components.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // ── Ejercicios de conferencias y salas (_mp) ──────────────
                // EjercicioTrapecio_mp()
                // CalculadoraReservaSala_mp()
                // ConteoTurnosConferencia_mp()

                // ── Guía de Conferencias y Asistentes _mp (descomenta el paso que quieras ver) ──
                // Paso01_TextFieldScreen_mp()
                // Paso02_CardScreen_mp()
                // EjercicioBasicoLazyColumn_mp()
                Paso03_LazyColumnScreen_mp()
                // EjercicioBasicoScaffold_mp()
                // Paso04_ScaffoldScreen_mp()
                // EjercicioBasicoNavigationBar_mp()
                // Paso05_NavBarScreen_mp()
                // EjercicioBasicoDialog_mp()
                // Paso06_DialogosScreen_mp()
            }
        }
    }
}
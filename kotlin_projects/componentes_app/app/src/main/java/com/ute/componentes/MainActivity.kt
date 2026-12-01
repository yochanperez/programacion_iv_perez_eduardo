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
                // ── Ejercicios anteriores ─────────────────────────────────
                // EjercicioTrapecio()
                // CalculadoraCompra()
                // ConteoConBoton()

                // ── Guía de Contactos (descomenta el paso que quieras ver) ─
                // Paso01_TextFieldScreen()
                // Paso02_CardScreen()
                // EjercicioBasicoLazyColumn()
                 Paso03_LazyColumnScreen()
                // EjercicioBasicoScaffold()
                // Paso04_ScaffoldScreen()
                // EjercicioBasicoNavigationBar()
                // Paso05_NavBarScreen()
                // EjercicioBasicoDialog()
                // Paso06_DialogosScreen()
            }
        }
    }
}
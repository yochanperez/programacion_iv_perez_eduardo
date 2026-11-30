package com.ute.componentes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.ute.componentes.ui.components.CalculadoraCompra
import com.ute.componentes.ui.components.EjercicioTrapecio
import com.ute.componentes.ui.components.Paso01_TextField
import com.ute.componentes.ui.components.ConteoConBoton
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Paso01_TextField()
                EjercicioTrapecio()
                CalculadoraCompra()
                ConteoConBoton()
            }
        }
    }
}
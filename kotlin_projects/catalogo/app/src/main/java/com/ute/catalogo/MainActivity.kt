// MainActivity.kt
package com.ute.catalogo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ute.catalogo.ui.*
import com.ute.catalogo.ui.theme.CatalogoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CatalogoTheme {
                // Pasos base (déjalos comentados mientras pruebas _mp):
                // Paso01_ViewModelScreen()
                // Paso02_UiStateScreen()
                // Paso03_NavigationScreen()
                // PantallaDetalle()        // requiere argumento "id" vía NavHost
                // Paso05_RetrofitScreen()
                // Paso06_CompletoScreen()

                // Mini proyecto Gestión de Eventos y Conferencias (_mp):
                // Paso01_ViewModelScreen_mp()
                // Paso02_UiStateScreen_mp()
                Paso03_NavigationScreen_mp()
            }
        }
    }
}
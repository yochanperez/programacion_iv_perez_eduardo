package com.ute.componentes.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding


import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button


import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType




// FUNCIÓN PARA CONTAR NÚMEROS PARES E IMPARES
fun contarParesImpares(limite: Int): Pair<Int, Int> {


    var pares = 0
    var impares = 0


    for (numero in 1..limite) {
        if (numero % 2 == 0) {
            pares++
        } else {
            impares++
        }
    }


    return Pair(pares, impares)
}




// COMPOSABLE
@Composable
fun ConteoConBoton() {


    var limiteTexto by remember { mutableStateOf("") }


    var resultado by remember { mutableStateOf("") }


    var mensajeError by remember { mutableStateOf("") }


    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {


        Text(
            "Contar pares e impares",
            style = MaterialTheme.typography.titleMedium
        )


        OutlinedTextField(
            value = limiteTexto,
            onValueChange = { limiteTexto = it },
            label = { Text("Contar desde 1 hasta...") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )


        // BOTÓN PARA EJECUTAR EL CONTEO
        Button(
            onClick = {


                val limite = limiteTexto.toIntOrNull()


                if (limite != null && limite > 0) {


                    // LLAMADA A LA FUNCIÓN
                    val (pares, impares) = contarParesImpares(limite)


                    resultado = "Entre 1 y $limite hay: $pares pares y $impares impares"


                    mensajeError = ""


                } else {


                    mensajeError = "Escribe un número entero mayor a 0"
                    resultado = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Contar números")
        }


        // MOSTRAR MENSAJE DE ERROR
        if (mensajeError.isNotEmpty()) {
            Text(
                text = mensajeError,
                color = MaterialTheme.colorScheme.error
            )
        }


        // MOSTRAR RESULTADO
        if (resultado.isNotEmpty()) {
            Text(
                text = resultado,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
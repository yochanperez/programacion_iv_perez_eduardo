package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun Paso01_TextFieldScreen_mp() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "Paso 1 · TextField y OutlinedTextField (_mp)",
            style = MaterialTheme.typography.titleMedium
        )
        HorizontalDivider()

        DemoBusquedaAsistentes_mp()
        HorizontalDivider()
        DemoFormularioAsistente_mp()
    }
}

// ── Demo 1: campo de búsqueda de asistentes o conferencias con limpiar ────────
@Composable
private fun DemoBusquedaAsistentes_mp() {
    var busqueda by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Búsqueda de asistentes / ponencias con limpiar",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it },
            placeholder = { Text("Buscar asistente, sala o ponencia...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (busqueda.isNotEmpty()) {
                    IconButton(onClick = { busqueda = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = if (busqueda.isBlank()) "Escribe para filtrar conferencias o asistentes"
            else "Buscando en evento: \"$busqueda\"",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ── Demo 2: formulario de registro de asistente con validación completa ───────
@Composable
private fun DemoFormularioAsistente_mp() {
    var nombreAsistente by remember { mutableStateOf("") }
    var emailAsistente  by remember { mutableStateOf("") }
    var codigoTicket    by remember { mutableStateOf("") }
    var claveAcceso     by remember { mutableStateOf("") }
    var verClave        by remember { mutableStateOf(false) }

    val nombreValido = nombreAsistente.trim().length >= 2
    val emailValido  = emailAsistente.contains("@") && emailAsistente.contains(".")
    val ticketValido = codigoTicket.trim().length >= 6 &&
            codigoTicket.all { it.isLetterOrDigit() || it == '-' || it == ' ' }
    val claveValida  = claveAcceso.length >= 8

    val formularioValido = nombreValido && emailValido && ticketValido && claveValida

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Formulario registro asistente a conferencia",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedTextField(
            value = nombreAsistente,
            onValueChange = { nombreAsistente = it },
            label = { Text("Nombre del asistente o ponente") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            isError = nombreAsistente.isNotEmpty() && !nombreValido,
            supportingText = {
                when {
                    nombreAsistente.isNotEmpty() && !nombreValido ->
                        Text("Mínimo 2 caracteres", color = MaterialTheme.colorScheme.error)
                    nombreValido ->
                        Text("✓ Nombre válido", color = MaterialTheme.colorScheme.primary)
                    else -> Text("Requerido para acreditación")
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = emailAsistente,
            onValueChange = { emailAsistente = it },
            label = { Text("Correo de acreditación") },
            placeholder = { Text("asistente@conferencia.ec") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
            isError = emailAsistente.isNotEmpty() && !emailValido,
            supportingText = {
                if (emailAsistente.isNotEmpty() && !emailValido)
                    Text(
                        text = "Formato inválido (requiere @ y dominio)",
                        color = MaterialTheme.colorScheme.error
                    )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = codigoTicket,
            onValueChange = { codigoTicket = it },
            label = { Text("Código de pase / credencial") },
            placeholder = { Text("CONF-2026-001") },
            leadingIcon = { Icon(Icons.Default.ConfirmationNumber, contentDescription = null) },
            isError = codigoTicket.isNotEmpty() && !ticketValido,
            supportingText = {
                if (codigoTicket.isNotEmpty() && !ticketValido)
                    Text(
                        text = "Mínimo 6 caracteres para el código de pase",
                        color = MaterialTheme.colorScheme.error
                    )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = claveAcceso,
            onValueChange = { claveAcceso = it },
            label = { Text("PIN / clave de check-in") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = { verClave = !verClave }) {
                    Icon(
                        imageVector = if (verClave) Icons.Default.VisibilityOff
                        else Icons.Default.Visibility,
                        contentDescription = if (verClave) "Ocultar clave"
                        else "Mostrar clave"
                    )
                }
            },
            visualTransformation = if (verClave) VisualTransformation.None
            else PasswordVisualTransformation(),
            isError = claveAcceso.isNotEmpty() && !claveValida,
            supportingText = {
                Text(
                    text = "${claveAcceso.length}/8 caracteres mínimos",
                    color = if (claveValida) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { /* Paso 6: mostrará un diálogo de confirmación de inscripción */ },
            enabled = formularioValido,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (formularioValido) "Registrar asistente ✓" else "Completa todos los campos")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun Paso01_Preview_mp() {
    MaterialTheme { Paso01_TextFieldScreen_mp() }
}
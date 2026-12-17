package com.shopapp.data.remote

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import okhttp3.ResponseBody

class ApiError(
    val status: Int,
    override val message: String,
    val fieldErrors: Map<String, List<String>> = emptyMap(),
) : Exception(message)

fun parseApiError(status: Int, body: ResponseBody?): ApiError {
    val rawBody = runCatching { body?.string() }.getOrNull().orEmpty()
    val fieldErrors = mutableMapOf<String, List<String>>()
    var parsedMessage: String? = null

    if (rawBody.isNotBlank()) {
        runCatching {
            val json = Gson().fromJson(rawBody, JsonElement::class.java)
            if (json != null && json.isJsonObject) {
                val obj: JsonObject = json.asJsonObject
                if (obj.has("detail") && obj.get("detail").isJsonPrimitive) {
                    parsedMessage = obj.get("detail").asString
                } else if (obj.has("error") && obj.get("error").isJsonPrimitive) {
                    parsedMessage = obj.get("error").asString
                } else {
                    for ((key, value) in obj.entrySet()) {
                        val messages = when {
                            value.isJsonArray -> value.asJsonArray.mapNotNull {
                                if (it.isJsonPrimitive) it.asString else null
                            }
                            value.isJsonPrimitive -> listOf(value.asString)
                            else -> emptyList()
                        }
                        if (messages.isNotEmpty()) {
                            fieldErrors[key] = messages
                        }
                    }
                    if (fieldErrors.isNotEmpty()) {
                        parsedMessage = fieldErrors.entries.first().let { (field, msgs) ->
                            if (field == "non_field_errors") msgs.first()
                            else "$field: ${msgs.first()}"
                        }
                    }
                }
            }
        }
    }

    val finalMessage = parsedMessage?.takeIf { it.isNotBlank() } ?: when (status) {
        400 -> "Datos inválidos. Verifica los campos ingresados."
        401 -> "Sesión expirada o credenciales inválidas."
        403 -> "No tienes permisos para realizar esta acción."
        404 -> "Recurso no encontrado."
        409 -> "Conflicto con el estado actual del recurso."
        in 500..599 -> "Error interno del servidor. Intenta más tarde."
        else -> "Error de red ($status)."
    }

    return ApiError(
        status = status,
        message = finalMessage,
        fieldErrors = fieldErrors,
    )
}

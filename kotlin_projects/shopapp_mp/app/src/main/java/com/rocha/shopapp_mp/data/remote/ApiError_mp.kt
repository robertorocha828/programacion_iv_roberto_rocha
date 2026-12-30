package com.rocha.shopapp_mp.data.remote

import com.google.gson.JsonParser
import okhttp3.ResponseBody

data class ApiError(
    val status: Int,
    override val message: String,
    val fieldErrors: Map<String, List<String>> = emptyMap(),
) : Exception(message)

/** Traduce las tres convenciones de error de la API de admisiones a un `ApiError`. */
fun parseApiError(status: Int, body: ResponseBody?): ApiError {
    val raw = try { body?.string() } catch (e: Exception) { null }
    if (raw.isNullOrBlank()) return ApiError(status, mensajeGenerico(status))

    val json = try {
        JsonParser.parseString(raw).takeIf { it.isJsonObject }?.asJsonObject
    } catch (e: Exception) { null } ?: return ApiError(status, mensajeGenerico(status))


    json.get("detail")?.takeIf { it.isJsonPrimitive }?.let {
        return ApiError(status, it.asString)
    }


    json.get("error")?.takeIf { it.isJsonPrimitive }?.let {
        return ApiError(status, it.asString)
    }


    val fieldErrors = mutableMapOf<String, List<String>>()
    for ((campo, valor) in json.entrySet()) {
        if (!valor.isJsonArray) continue
        val mensajes = valor.asJsonArray.mapNotNull { it.takeIf { e -> e.isJsonPrimitive }?.asString }
        if (mensajes.isNotEmpty()) fieldErrors[campo] = mensajes
    }
    if (fieldErrors.isNotEmpty()) {
        val primero = fieldErrors.entries.first()
        return ApiError(status, primero.value.first(), fieldErrors)
    }

    return ApiError(status, mensajeGenerico(status))
}

private fun mensajeGenerico(status: Int) = when (status) {
    401  -> "Tu sesión expiró. Inicia sesión de nuevo."
    403  -> "No tienes permiso para realizar esta acción."
    404  -> "No se encontró lo que buscabas."
    in 500..599 -> "El servidor tuvo un problema. Intenta más tarde."
    else -> "Ocurrió un error inesperado ($status)."
}
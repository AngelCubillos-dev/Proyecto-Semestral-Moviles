package com.example.proyectomastermartini.util

import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Ejecuta una llamada de red y la envuelve en un [Result], sin tragarse la cancelación
 * de la corrutina. La usan todos los repositorios remotos.
 */
suspend fun <T> resultadoDe(bloque: suspend () -> T): Result<T> =
    try {
        Result.success(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

/** Traduce un error de red a un mensaje entendible para el usuario. */
fun Throwable.toMensajeUsuario(): String = when (this) {
    is IOException -> "Sin conexión a internet. Revisa tu red e inténtalo de nuevo."
    is HttpException -> mensajeDelServidor()
        ?: "El servidor respondió con un error (${code()}). Inténtalo más tarde."
    is NoSuchElementException -> message ?: "No se encontró la receta."
    else -> "Ocurrió un error inesperado. Inténtalo de nuevo."
}

/**
 * Los microservicios responden los errores como {"mensaje": "...", "errores": {"campo": "..."}}.
 * Si hay errores por campo se muestran esos (validación 400); si no, el mensaje general (404, 409).
 */
private fun HttpException.mensajeDelServidor(): String? = try {
    val cuerpo = response()?.errorBody()?.string().orEmpty()
    val json = JsonParser.parseString(cuerpo).asJsonObject
    val errores = json.getAsJsonObject("errores")?.entrySet()?.map { it.value.asString }.orEmpty()
    errores.joinToString("\n").ifBlank { json.get("mensaje")?.asString }
} catch (e: Exception) {
    null
}

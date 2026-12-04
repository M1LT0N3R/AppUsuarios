package com.m1lt0n3r.appusuarios.data

import kotlinx.coroutines.CancellationException
import java.io.IOException

/** Como runCatching, pero deja pasar la cancelación de corrutinas. */
internal inline fun <T> resultado(bloque: () -> T): Result<T> =
    try {
        Result.success(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

/** Traduce errores técnicos a mensajes que se puedan mostrar en pantalla. */
fun Throwable.mensajeAmigable(): String {
    val texto = (message ?: "").lowercase()
    return when {
        this is IOException || "unable to resolve host" in texto || "timeout" in texto ->
            "Sin conexión. Revisa tu internet e inténtalo de nuevo"
        "invalid login credentials" in texto || "invalid_credentials" in texto ->
            "Correo o contraseña incorrectos"
        "already registered" in texto || "user_already_exists" in texto ->
            "Ese correo ya está registrado"
        "email not confirmed" in texto || "email_not_confirmed" in texto ->
            "Confirma tu correo antes de iniciar sesión"
        "password" in texto && ("weak" in texto || "at least" in texto || "should be" in texto) ->
            "La contraseña es demasiado débil (mínimo 6 caracteres)"
        "rate limit" in texto ->
            "Demasiados intentos. Espera un momento e inténtalo de nuevo"
        "no autorizado" in texto ->
            "No tienes permiso para hacer esto"
        else -> "Ocurrió un error inesperado. Inténtalo de nuevo"
    }
}
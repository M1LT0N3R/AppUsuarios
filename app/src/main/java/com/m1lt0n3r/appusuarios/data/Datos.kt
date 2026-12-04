package com.m1lt0n3r.appusuarios.data

import com.m1lt0n3r.appusuarios.model.Rol
import com.m1lt0n3r.appusuarios.model.Usuario
import kotlinx.serialization.Serializable

/** Fila de la tabla `perfiles` tal como viene de Supabase. */
@Serializable
data class PerfilDto(
    val id: String,
    val nombre: String,
    val correo: String,
    val rol: String = "USER"
) {
    fun toUsuario() = Usuario(
        id = id,
        nombre = nombre,
        correo = correo,
        rol = runCatching { Rol.valueOf(rol) }.getOrDefault(Rol.USER)
    )
}

/** Campos que un admin puede modificar. */
@Serializable
data class PerfilUpdateDto(
    val nombre: String,
    val rol: String
)

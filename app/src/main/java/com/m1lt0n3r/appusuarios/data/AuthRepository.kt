package com.m1lt0n3r.appusuarios.data

import com.m1lt0n3r.appusuarios.model.Usuario
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepository(
    private val client: SupabaseClient = SupabaseProvider.client,
    private val usuarios: UsuariosRepository = UsuariosRepository(client)
) {
    private val auth get() = client.auth
    suspend fun restaurarSesion(): Usuario? = resultado {
        auth.awaitInitialization()
        val id = auth.currentSessionOrNull()?.user?.id
        if (id == null) null else usuarios.obtenerPorId(id).getOrThrow()
    }.getOrNull()

    suspend fun login(correo: String, password: String): Result<Usuario> = resultado {
        auth.signInWith(Email) {
            this.email = correo.trim().lowercase()
            this.password = password
        }
        val id = auth.currentUserOrNull()?.id ?: error("No se pudo iniciar sesión")
        usuarios.obtenerPorId(id).getOrThrow()
    }
    suspend fun registrar(nombre: String, correo: String, password: String): Result<Usuario?> = resultado {
        auth.signUpWith(Email) {
            this.email = correo.trim().lowercase()
            this.password = password
            data = buildJsonObject { put("nombre", nombre.trim()) }
        }
        val id = auth.currentSessionOrNull()?.user?.id
        if (id == null) null else usuarios.obtenerPorId(id).getOrThrow()
    }

    suspend fun cerrarSesion() {
        resultado { auth.signOut() }
    }
}
package com.m1lt0n3r.appusuarios.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.m1lt0n3r.appusuarios.data.AuthRepository
import com.m1lt0n3r.appusuarios.data.UsuariosRepository
import com.m1lt0n3r.appusuarios.data.mensajeAmigable
import com.m1lt0n3r.appusuarios.model.Pantalla
import com.m1lt0n3r.appusuarios.model.Rol
import com.m1lt0n3r.appusuarios.model.Usuario
import kotlinx.coroutines.launch

class AppController : ViewModel() {
    private val usuariosRepo = UsuariosRepository()
    private val authRepo = AuthRepository(usuarios = usuariosRepo)

    var usuarios by mutableStateOf<List<Usuario>>(emptyList())
        private set

    var usuarioActual by mutableStateOf<Usuario?>(null)
        private set

    var pantallaActual by mutableStateOf(Pantalla.LOGIN)
        private set

    var errorAuth by mutableStateOf<String?>(null)
        private set

    var errorAdmin by mutableStateOf<String?>(null)
        private set

    var usuarioEditando by mutableStateOf<Usuario?>(null)
        private set

    /** true mientras se revisa si quedó una sesión guardada al abrir la app. */
    var iniciando by mutableStateOf(true)
        private set

    /** true mientras hay una petición en curso. */
    var ocupado by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            try {
                val usuario = authRepo.restaurarSesion()
                if (usuario != null) {
                    usuarioActual = usuario
                    pantallaActual = Pantalla.MENU
                }
            } finally {
                iniciando = false
            }
        }
    }

    /** Lanza una operación; ignora toques repetidos mientras otra sigue en curso. */
    private fun ejecutar(bloque: suspend () -> Unit) {
        if (ocupado) return
        ocupado = true
        viewModelScope.launch {
            try {
                bloque()
            } finally {
                ocupado = false
            }
        }
    }

    fun limpiarError() {
        errorAuth = null
    }

    fun irARegistro() {
        limpiarError()
        pantallaActual = Pantalla.REGISTRO
    }

    fun volverALogin() {
        limpiarError()
        pantallaActual = Pantalla.LOGIN
    }

    fun irAAdmin() {
        if (usuarioActual?.rol != Rol.ADMIN) return
        errorAdmin = null
        pantallaActual = Pantalla.ADMIN
        cargarUsuarios()
    }

    fun volverAMenu() {
        usuarioEditando = null
        errorAdmin = null
        pantallaActual = Pantalla.MENU
    }

    fun cerrarSesion() {
        ejecutar {
            authRepo.cerrarSesion()
            usuarioEditando = null
            errorAdmin = null
            usuarios = emptyList()
            usuarioActual = null
            errorAuth = null
            pantallaActual = Pantalla.LOGIN
        }
    }

    fun login(correo: String, password: String) {
        if (correo.isBlank() || password.isBlank()) {
            errorAuth = "Completa todos los campos"
            return
        }
        ejecutar {
            authRepo.login(correo, password)
                .onSuccess {
                    errorAuth = null
                    usuarioActual = it
                    pantallaActual = Pantalla.MENU
                }
                .onFailure { errorAuth = "${it::class.simpleName}: ${it.message}" }
        }
    }

    fun registrar(nombre: String, correo: String, password: String) {
        if (nombre.isBlank() || correo.isBlank() || password.isBlank()) {
            errorAuth = "Completa todos los campos"
            return
        }
        if (password.length < 6) {
            errorAuth = "La contraseña debe tener al menos 6 caracteres"
            return
        }
        ejecutar {
            authRepo.registrar(nombre, correo, password)
                .onSuccess { usuario ->
                    if (usuario != null) {
                        errorAuth = null
                        usuarioActual = usuario
                        pantallaActual = Pantalla.MENU
                    } else {
                        // Supabase pide confirmar el correo antes de abrir sesión
                        errorAuth = "Cuenta creada. Confirma tu correo y luego inicia sesión"
                        pantallaActual = Pantalla.LOGIN
                    }
                }
                .onFailure { errorAuth = it.mensajeAmigable() }
        }
    }

    private fun cargarUsuarios() {
        ejecutar {
            usuariosRepo.listar()
                .onSuccess { usuarios = it }
                .onFailure { errorAdmin = it.mensajeAmigable() }
        }
    }

    fun iniciarEdicion(usuario: Usuario) {
        errorAdmin = null
        usuarioEditando = usuario
    }

    fun cancelarEdicion() {
        errorAdmin = null
        usuarioEditando = null
    }

    fun guardarEdicion(id: String, nuevoNombre: String, nuevoRol: Rol) {
        val nombreLimpio = nuevoNombre.trim()

        if (nombreLimpio.isBlank()) {
            errorAdmin = "El nombre no puede estar vacío"
            return
        }
        if (id == usuarioActual?.id && nuevoRol != Rol.ADMIN) {
            errorAdmin = "No puedes quitarte tu propio rol de admin"
            return
        }

        ejecutar {
            usuariosRepo.actualizar(id, nombreLimpio, nuevoRol)
                .onSuccess { actualizado ->
                    usuarios = usuarios.map { if (it.id == id) actualizado else it }
                    if (usuarioActual?.id == id) usuarioActual = actualizado
                    errorAdmin = null
                    usuarioEditando = null
                }
                .onFailure { errorAdmin = it.mensajeAmigable() }
        }
    }

    fun eliminarUsuario(id: String) {
        if (id == usuarioActual?.id) return
        ejecutar {
            usuariosRepo.eliminar(id)
                .onSuccess {
                    if (usuarioEditando?.id == id) usuarioEditando = null
                    errorAdmin = null
                    usuarios = usuarios.filterNot { it.id == id }
                }
                .onFailure { errorAdmin = it.mensajeAmigable() }
        }
    }
}
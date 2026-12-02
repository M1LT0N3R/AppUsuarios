package com.m1lt0n3r.appusuarios.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.m1lt0n3r.appusuarios.model.Pantalla
import com.m1lt0n3r.appusuarios.model.Rol
import com.m1lt0n3r.appusuarios.model.Usuario

class AppController {
    private var siguienteId = 3

    val usuarios = mutableStateListOf(
        Usuario(1, "Admin", "admin@demo.com", "1234", Rol.ADMIN),
        Usuario(2, "Usuario Demo", "user@demo.com", "1234", Rol.USER)
    )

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
        if (usuarioActual?.rol == Rol.ADMIN) {
            errorAdmin = null
            pantallaActual = Pantalla.ADMIN
        }
    }

    fun volverAMenu() {
        usuarioEditando = null
        errorAdmin = null
        pantallaActual = Pantalla.MENU
    }

    fun cerrarSesion() {
        usuarioEditando = null
        errorAdmin = null
        usuarioActual = null
        limpiarError()
        pantallaActual = Pantalla.LOGIN
    }

    fun login(correo: String, password: String) {
        val encontrado = usuarios.find {
            it.correo.equals(correo.trim(), ignoreCase = true) && it.password == password
        }
        if (encontrado != null) {
            errorAuth = null
            usuarioActual = encontrado
            pantallaActual = Pantalla.MENU
        } else {
            errorAuth = "Correo o contraseña incorrectos"
        }
    }

    fun registrar(nombre: String, correo: String, password: String) {
        val correoExiste = usuarios.any {
            it.correo.equals(correo.trim(), ignoreCase = true)
        }
        when {
            nombre.isBlank() || correo.isBlank() || password.isBlank() ->
                errorAuth = "Completa todos los campos"
            correoExiste ->
                errorAuth = "Ese correo ya está registrado"
            else -> {
                errorAuth = null
                val nuevo = Usuario(
                    id = siguienteId++,
                    nombre = nombre.trim(),
                    correo = correo.trim().lowercase(),
                    password = password,
                    rol = Rol.USER
                )
                usuarios.add(nuevo)
                usuarioActual = nuevo
                pantallaActual = Pantalla.MENU
            }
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

    fun guardarEdicion(
        id: Int,
        nuevoNombre: String,
        nuevoCorreo: String,
        nuevaPassword: String,
        nuevoRol: Rol
    ) {
        val nombreLimpio = nuevoNombre.trim()
        val correoLimpio = nuevoCorreo.trim().lowercase()

        if (nombreLimpio.isBlank() || correoLimpio.isBlank() || nuevaPassword.isBlank()) {
            errorAdmin = "Nombre, correo y contraseña no pueden estar vacíos"
            return
        }

        val correoEnUsoPorOtro = usuarios.any {
            it.id != id && it.correo.equals(correoLimpio, ignoreCase = true)
        }
        if (correoEnUsoPorOtro) {
            errorAdmin = "Ese correo ya está en uso por otro usuario"
            return
        }

        val indice = usuarios.indexOfFirst { it.id == id }
        if (indice != -1) {
            val actualizado = usuarios[indice].copy(
                nombre = nombreLimpio,
                correo = correoLimpio,
                password = nuevaPassword,
                rol = nuevoRol
            )
            usuarios[indice] = actualizado
            if (usuarioActual?.id == id) {
                usuarioActual = actualizado
            }
        }
        errorAdmin = null
        usuarioEditando = null
    }

    fun eliminarUsuario(id: Int) {
        if (id == usuarioActual?.id) return
        if (usuarioEditando?.id == id) {
            usuarioEditando = null
            errorAdmin = null
        }
        usuarios.removeAll { it.id == id }
    }
}
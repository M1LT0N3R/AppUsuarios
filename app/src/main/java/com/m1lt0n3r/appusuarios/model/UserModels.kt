package com.m1lt0n3r.appusuarios.model

enum class Rol {
    USER, ADMIN
}

enum class Pantalla {
    LOGIN, REGISTRO, MENU, ADMIN
}

data class Usuario(
    val id: Int,
    var nombre: String,
    var correo: String,
    var password: String,
    var rol: Rol = Rol.USER
)
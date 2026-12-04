package com.m1lt0n3r.appusuarios.model

enum class Rol {
    USER, ADMIN
}

enum class Pantalla {
    LOGIN, REGISTRO, MENU, ADMIN
}


data class Usuario(
    val id: String,
    val nombre: String,
    val correo: String,
    val rol: Rol = Rol.USER
)

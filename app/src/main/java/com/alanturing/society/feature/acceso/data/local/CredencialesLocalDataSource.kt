package com.alanturing.society.feature.acceso.data.local

import android.content.Context

// Correo y contraseña que el usuario guardó en el gestor de contraseñas del sistema
data class CredencialGuardada(
    val email: String,
    val contrasena: String
)

// Gestor de contraseñas del sistema. Recibe la Activity porque su hoja se abre encima de ella
interface CredencialesLocalDataSource {

    // La credencial que elija el usuario, o null si no hay ninguna o cierra la hoja
    suspend fun recuperar(actividad: Context): CredencialGuardada?

    // Ofrece guardar el correo y la contraseña. Si el usuario no quiere, no pasa nada
    suspend fun guardar(actividad: Context, email: String, contrasena: String)
}

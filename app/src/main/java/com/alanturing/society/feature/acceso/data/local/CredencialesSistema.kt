package com.alanturing.society.feature.acceso.data.local

import android.content.Context
import androidx.credentials.CreatePasswordRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPasswordOption
import androidx.credentials.PasswordCredential
import androidx.credentials.exceptions.CreateCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class CredencialesSistema @Inject constructor(
    @ApplicationContext context: Context
) : CredencialesLocalDataSource {

    private val credentialManager = CredentialManager.create(context)

    // D-04: solo correo y contraseña, nada de Google ni passkeys
    private val peticion = GetCredentialRequest.Builder()
        .addCredentialOption(GetPasswordOption())
        .build()

    override suspend fun recuperar(actividad: Context): CredencialGuardada? {
        return try {
            val credencial = credentialManager.getCredential(actividad, peticion).credential
            if (credencial is PasswordCredential) {
                CredencialGuardada(email = credencial.id, contrasena = credencial.password)
            } else {
                null
            }
        } catch (e: NoCredentialException) {
            // No hay nada guardado para esta app: se usa el formulario
            null
        } catch (e: GetCredentialCancellationException) {
            // El usuario cerró la hoja. No es un error, prefiere escribir a mano
            null
        } catch (e: GetCredentialException) {
            // Fallo del proveedor: el formulario sigue disponible
            null
        }
    }

    override suspend fun guardar(actividad: Context, email: String, contrasena: String) {
        try {
            credentialManager.createCredential(
                actividad,
                CreatePasswordRequest(id = email, password = contrasena)
            )
        } catch (e: CreateCredentialException) {
            // No guardarla (o que el proveedor falle) no afecta al acceso, que ya está hecho
        }
    }
}

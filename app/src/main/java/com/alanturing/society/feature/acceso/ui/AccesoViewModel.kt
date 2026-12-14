package com.alanturing.society.feature.acceso.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alanturing.society.feature.acceso.data.local.CredencialesLocalDataSource
import com.alanturing.society.feature.acceso.data.repository.AuthRepository
import com.alanturing.society.feature.acceso.model.ErrorAcceso
import com.alanturing.society.feature.arranque.data.remote.RespuestaMio
import com.alanturing.society.feature.arranque.data.repository.RestauranteRepository
import com.alanturing.society.feature.arranque.destino
import com.alanturing.society.feature.acceso.model.ResultadoAcceso
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import kotlinx.coroutines.launch


@HiltViewModel
class AccesoViewModel @Inject constructor(
    private val repository: AuthRepository, // Dependencia a repo
    private val restauranteRepository: RestauranteRepository, // Para saber a dónde ir tras iniciar sesión
    private val credenciales: CredencialesLocalDataSource // Gestor de contraseñas del sistema
) : ViewModel() {

    //Estado de la pantalla
    private val _estado=MutableStateFlow<AccesoUiState>(AccesoUiState.Formulario)

    val estado: StateFlow<AccesoUiState> = _estado.asStateFlow()

    // Al girar el móvil la pantalla vuelve a pedir las credenciales; el ViewModel sobrevive y evita repetir la hoja
    private var guardadasOfrecidas = false

    // La Activity llega como parámetro y no se guarda: el ViewModel vive más que ella
    fun recuperarGuardadas(actividad: Context) {
        if (guardadasOfrecidas) return
        guardadasOfrecidas = true

        viewModelScope.launch {
            // Sin credencial guardada o con la hoja cerrada, la pantalla sigue en el formulario
            val guardada = credenciales.recuperar(actividad) ?: return@launch
            if (_estado.value == AccesoUiState.Enviando) return@launch
            _estado.value = AccesoUiState.Enviando

            val resultado = repository.acceso(guardada.email, guardada.contrasena)
            _estado.value = estadoTras(resultado)
        }
    }

    fun continuar(actividad: Context, creando: Boolean, email: String, password: String) {
        //si hay una peticion en curso, se ignora la pulsacion
        if (_estado.value== AccesoUiState.Enviando) return
        _estado.value= AccesoUiState.Enviando

        //Corrutina
        viewModelScope.launch {
            val resultado= if (creando) repository.registro(email, password)
            else repository.acceso(email, password)

            // Solo se ofrece guardar cuando la API ya ha aceptado el correo y la contraseña
            if (resultado == ResultadoAcceso.Correcto) {
                credenciales.guardar(actividad, email.trim(), password)
            }
            _estado.value = estadoTras(resultado)
        }
    }

    // Correcto: la pantalla navega. Fallo: muestra el error
    private suspend fun estadoTras(resultado: ResultadoAcceso): AccesoUiState {
        return when (resultado) {
            ResultadoAcceso.Correcto -> destinoTrasAcceso()
            is ResultadoAcceso.Fallo -> AccesoUiState.Error(resultado.error)
        }
    }

    // Con la sesión ya guardada, pregunta en qué punto del alta está el usuario para elegir la pantalla
    private suspend fun destinoTrasAcceso(): AccesoUiState {
        return when (val respuesta = restauranteRepository.miRestaurante()) {
            is RespuestaMio.Ok ->
                respuesta.miRestaurante.destino()?.let { AccesoUiState.Hecho(it) }
                    ?: AccesoUiState.Error(ErrorAcceso.SERVIDOR)
            else -> AccesoUiState.Error(ErrorAcceso.SERVIDOR)
        }
    }

    //Evita que se dispare la navegacion una segunda vez
    fun navegacionHecha(){
        _estado.value= AccesoUiState.Formulario

    }
}

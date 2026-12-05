package com.alanturing.society.feature.asiteveinternet.ui

import com.alanturing.society.feature.asiteveinternet.model.Ficha
import com.alanturing.society.feature.asiteveinternet.model.ResumenGoogle

// Estado de la pantalla S04: la ficha, la valoración, el modal M04 y el botón de confirmar
data class AsiTeVeInternetUiState(
    val pantalla: PantallaFicha = PantallaFicha.Cargando,
    val resumen: ResumenGoogle? = null,        // null mientras carga o si Google no tiene datos
    val edicion: BloqueFicha? = null,          // el bloque que se está editando en M04; null = cerrado
    val guardando: Boolean = false,            // esperando a PATCH /ficha desde M04
    val errorGuardar: ErrorGuardar? = null,    // por qué no se ha guardado; se ve dentro de M04
    val mensajeApi: String? = null,            // el mensaje de la API cuando no acepta un cambio (400)
    val avisoConflicto: Boolean = false,       // otro cambio llegó antes: la ficha se ha vuelto a cargar
    val confirmando: Boolean = false,          // esperando a «Todo correcto, seguir»
    val errorConfirmar: ErrorGuardar? = null   // por qué no se ha podido confirmar; se ve sobre el botón
)

// Lo que se ve en la hoja
sealed interface PantallaFicha {
    data object Cargando : PantallaFicha
    data class ConDatos(val ficha: Ficha) : PantallaFicha
    data class Error(val noEncontrado: Boolean) : PantallaFicha // true = 404; false = sin conexión
}

enum class ErrorGuardar {
    CONEXION,  // sin conexión o error del servidor
    CONFLICTO, // la ficha cambió mientras tanto, o el análisis aún no ha terminado
    INVALIDO,  // la API no acepta el cambio: se muestra su mensaje
    SIN_TONOS  // no se puede confirmar sin al menos un tono
}

// A dónde va la pantalla cuando termina
enum class SalidaFicha {
    HOME,   // ficha confirmada durante el alta → 05, vaciando la pila
    VOLVER, // ficha confirmada en modo edición (desde 13 · Perfil) → vuelve atrás
    ACCESO  // la sesión ha caducado → 01A
}

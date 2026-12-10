package com.alanturing.society.feature.crearcontenidograph.model

// CARRUSEL: de 3 a 5 imágenes 4:5. HISTORIA: de 1 a 3 pantallas 9:16 (D-16)
enum class Formato { CARRUSEL, HISTORIA }

enum class TipoPieza(val pideCondiciones: Boolean) {
    PLATO_ESTRELLA(false),
    NOVEDAD(false),
    OFERTA(true),
    EVENTO(true)
}

// La IA no puede inventar precios ni fechas: solo usa lo que escribe el dueño (D-16)
data class Condiciones(
    val precio: String = "",
    val fechas: String = "",
    val limites: String = ""
) {
    val vacias: Boolean
        get() = precio.isBlank() && fechas.isBlank() && limites.isBlank()
}

// La pieza que se monta de 06 a 08. No se guarda en la API hasta 08
data class Borrador(
    val campanaId: String? = null,     // solo si se llega desde 11
    val formato: Formato? = null,
    val idea: String = "",
    val tipo: TipoPieza? = null,
    val condiciones: Condiciones = Condiciones(),
    val referenciaId: String? = null
)

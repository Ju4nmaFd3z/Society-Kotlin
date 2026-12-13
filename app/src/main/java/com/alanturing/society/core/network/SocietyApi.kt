package com.alanturing.society.core.network

import com.alanturing.society.feature.acceso.data.remote.SocietyAuthApi
import com.alanturing.society.feature.analisis.data.remote.AnalisisResponse
import com.alanturing.society.feature.contenidocreado.data.remote.DiapositivaResponse
import com.alanturing.society.feature.contenidocreado.data.remote.PiezaResponse
import com.alanturing.society.feature.contenidocreado.data.remote.RegenerarRequest
import com.alanturing.society.feature.asiteveinternet.data.remote.CambioFichaRequest
import com.alanturing.society.feature.asiteveinternet.data.remote.FichaResponse
import com.alanturing.society.feature.asiteveinternet.data.remote.ResumenGoogleResponse
import com.alanturing.society.feature.crearcontenidograph.data.remote.ReferenciaRequest
import com.alanturing.society.feature.crearcontenidograph.data.remote.ReferenciaResponse
import com.alanturing.society.feature.crearcontenidograph.data.remote.SubidaRequest
import com.alanturing.society.feature.crearcontenidograph.data.remote.SubidaResponse
import com.alanturing.society.feature.empezamos.data.remote.PhotoResponse
import com.alanturing.society.feature.empezamos.data.remote.SearchResponse
import com.alanturing.society.feature.crearcontenidograph.data.remote.PiezaCreadaResponse
import com.alanturing.society.feature.crearcontenidograph.data.remote.PiezaRequest
import com.alanturing.society.feature.crearcontenidograph.data.remote.PaginaRecursosResponse
import com.alanturing.society.feature.crearcontenidograph.data.remote.RecursoRequest
import com.alanturing.society.feature.crearcontenidograph.data.remote.RecursoResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
/**
 * Todas las llamadas a la API de Society. Cada función devuelve un Response<T>,
 * así el DataSource decide qué hacer con un error HTTP en vez de que salte una excepción.
 * Las rutas no llevan barra inicial: así Retrofit las suma a API_BASE (/api/v1/).
 */
interface SocietyApi : SocietyAuthApi {

    // Comprueba que la API responde
    @GET("salud")
    suspend fun salud(): Response<SaludResponse>

    @GET("restaurantes/mio")
    suspend fun miRestaurante(): Response<MiRestauranteResponse>

    // Da de alta el local elegido en la búsqueda. 409 si ya es de otra cuenta o el usuario ya tiene uno
    @POST("restaurantes")
    suspend fun createRestaurant(@Body body: CreateRestaurantRequest): Response<RestauranteResumen>

    // La misma ruta, pero con los datos que escribe el usuario en S02M
    @POST("restaurantes")
    suspend fun createManualRestaurant(@Body body: CreateManualRestaurantRequest): Response<RestauranteResumen>

    // Crea un analisis en estado EN_COLA y un trabajo ANALISIS para el worker.
    @POST("restaurantes/{id}/analisis")
    suspend fun lanzarAnalisis(@Path("id") restauranteId: String): Response<AnalisisLanzadoResponse>

    // Estado, pasos y tiempo restante del análisis. S03 la llama cada pocos segundos
    @GET("analisis/{id}")
    suspend fun obtenerAnalisis(@Path("id") analisisId: String): Response<AnalisisResponse>

    // Modal M03: cancela el análisis y lo devuelve ya CANCELADO
    @POST("analisis/{id}/cancelar")
    suspend fun cancelarAnalisis(@Path("id") analisisId: String): Response<AnalisisResponse>

    // S04: la ficha del local, con el origen de cada campo y su versión
    @GET("restaurantes/{id}/ficha")
    suspend fun obtenerFicha(@Path("id") restauranteId: String): Response<FichaResponse>

    // M04 y «Todo correcto, seguir»: cambia campos o confirma. 409 si otro cambio llegó antes
    @PATCH("restaurantes/{id}/ficha")
    suspend fun cambiarFicha(
        @Path("id") restauranteId: String,
        @Body body: CambioFichaRequest
    ): Response<FichaResponse>

    // Valoración y reseñas de Google Maps en vivo. disponible = false si el alta fue a mano
    @GET("restaurantes/{id}/resumen-google")
    suspend fun resumenGoogle(@Path("id") restauranteId: String): Response<ResumenGoogleResponse>

    // S07: catálogo de referencias y las subidas por el usuario (SOCIETY-77)
    @GET("referencias-esteticas")
    suspend fun referenciasEsteticas(): Response<List<ReferenciaResponse>>

    // URL firmada para subir un archivo con el cliente "subida"
    @POST("recursos/subida")
    suspend fun pedirSubida(@Body body: SubidaRequest): Response<SubidaResponse>

    @POST("referencias-esteticas")
    suspend fun crearReferencia(@Body body: ReferenciaRequest): Response<ReferenciaResponse>

    // Busca locales por texto. Sin pageToken pide la primera página; con él, la siguiente.
    // Si pageToken es null, Retrofit no lo añade a la URL
    @GET("places/search")
    suspend fun searchPlaces(
        @Query("q") query: String,
        @Query("pageToken") pageToken: String? = null
    ): Response<SearchResponse>

    // Devuelve la URL de una foto a partir del name que trae cada foto de la búsqueda
    @GET("places/photo")
    suspend fun placePhoto(
        @Query("name") name: String,
        @Query("maxWidthPx") maxWidthPx: Int
    ): Response<PhotoResponse>

    // S08 «Ya subidas»: fotos del local, de la más reciente a la más antigua
    @GET("recursos")
    suspend fun fotosSubidas(
        @Query("naturaleza") naturaleza: String,
        @Query("pagina") pagina: Int,
        @Query("tamano") tamano: Int
    ): Response<PaginaRecursosResponse>

    // Registra la foto después del PUT.
    @POST("recursos")
    suspend fun crearRecurso(@Body body: RecursoRequest): Response<RecursoResponse>

    // Guarda la pieza en BORRADOR con sus fotos en orden
    @POST("piezas")
    suspend fun crearPieza(@Body body: PiezaRequest): Response<PiezaCreadaResponse>

    // Empieza a generar la pieza
    @POST("piezas/{id}/generar")
    suspend fun generarPieza(@Path("id") piezaId: String): Response<PiezaCreadaResponse>

    // 09: la pieza con sus diapositivas. Se pide cada 3 s mientras algo se genera
    @GET("piezas/{id}")
    suspend fun obtenerPieza(@Path("id") piezaId: String): Response<PiezaResponse>

    // 09 «¿Cambiar algo?». 429 si la diapositiva ya lleva 3 cambios (D-17) o el local 40 imágenes hoy (D-32)
    @POST("piezas/{id}/diapositivas/{n}/regenerar")
    suspend fun regenerarDiapositiva(
        @Path("id") piezaId: String,
        @Path("n") posicion: Int,
        @Body body: RegenerarRequest
    ): Response<DiapositivaResponse>
}

data class AnalisisLanzadoResponse(val analisisId: String?)

data class MiRestauranteResponse(
    val restaurante: RestauranteResumen?,
    val altaEstado: String?,
    val analisisEnCursoId: String?
)

// POST /restaurantes solo usa el id; GET /restaurantes/mio también el nombre, para S03
data class RestauranteResumen(val id: String?, val nombre: String?)

// Cuerpo de POST /restaurantes para el alta desde Google (AltaGooglePeticion del contrato).
// declaraGestor es la casilla «Soy propietario o gestor»: la API solo acepta true
data class CreateRestaurantRequest(
    val googlePlaceId: String,
    val origen: String = "GOOGLE",
    val declaraGestor: Boolean = true
)

// Cuerpo de POST /restaurantes para el alta a mano (AltaManualPeticion del contrato).
// Gson no escribe los campos null, así que web e instagram solo viajan si se han rellenado
data class CreateManualRestaurantRequest(
    val nombre: String,
    val tipo: String,
    val direccion: String,
    val municipio: String,
    val web: String?,
    val instagram: String?,
    val origen: String = "MANUAL",
    val declaraGestor: Boolean = true
)



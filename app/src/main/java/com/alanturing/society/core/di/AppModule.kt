package com.alanturing.society.core.di

import com.alanturing.society.core.network.SaludDataSource
import com.alanturing.society.core.network.SaludRemoteDataSource
import com.alanturing.society.core.network.SaludRepository
import com.alanturing.society.core.network.SaludRepositoryImpl
import com.alanturing.society.feature.acceso.data.local.CredencialesLocalDataSource
import com.alanturing.society.feature.acceso.data.local.CredencialesSistema
import com.alanturing.society.feature.acceso.data.local.SesionDataStore
import com.alanturing.society.feature.acceso.data.local.SesionLocalDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.alanturing.society.feature.acceso.data.remote.AuthDataSource
import com.alanturing.society.feature.acceso.data.remote.AuthRemoteDataSource
import com.alanturing.society.feature.acceso.data.repository.AuthRepository
import com.alanturing.society.feature.acceso.data.repository.AuthRepositoryImpl
import com.alanturing.society.feature.arranque.data.remote.RestauranteDataSource
import com.alanturing.society.feature.arranque.data.remote.RestauranteRemoteDataSource
import com.alanturing.society.feature.arranque.data.repository.RestauranteRepository
import com.alanturing.society.feature.arranque.data.repository.RestauranteRepositoryImpl
import com.alanturing.society.feature.empezamos.data.remote.PlaceDataSource
import com.alanturing.society.feature.empezamos.data.remote.PlaceRemoteDataSource
import com.alanturing.society.feature.empezamos.data.repository.PlaceRepository
import com.alanturing.society.feature.empezamos.data.repository.PlaceRepositoryImpl
import com.alanturing.society.feature.analisis.data.remote.AnalisisDataSource
import com.alanturing.society.feature.analisis.data.remote.AnalisisRemoteDataSource
import com.alanturing.society.feature.analisis.data.repository.AnalisisRepository
import com.alanturing.society.feature.analisis.data.repository.AnalisisRepositoryImpl
import com.alanturing.society.feature.asiteveinternet.data.remote.FichaDataSource
import com.alanturing.society.feature.asiteveinternet.data.remote.FichaRemoteDataSource
import com.alanturing.society.feature.asiteveinternet.data.repository.FichaRepository
import com.alanturing.society.feature.asiteveinternet.data.repository.FichaRepositoryImpl
import com.alanturing.society.feature.contenidocreado.data.remote.ContenidoDataSource
import com.alanturing.society.feature.contenidocreado.data.remote.ContenidoFakeDataSource
import com.alanturing.society.feature.contenidocreado.data.repository.ContenidoRepository
import com.alanturing.society.feature.contenidocreado.data.repository.ContenidoRepositoryImpl
import com.alanturing.society.feature.crearcontenidograph.data.remote.PiezaDataSource
import com.alanturing.society.feature.crearcontenidograph.data.remote.PiezaRemoteDataSource
import com.alanturing.society.feature.crearcontenidograph.data.remote.RecursoDataSource
import com.alanturing.society.feature.crearcontenidograph.data.remote.RecursoRemoteDataSource
import com.alanturing.society.feature.crearcontenidograph.data.repository.PiezaRepository
import com.alanturing.society.feature.crearcontenidograph.data.repository.PiezaRepositoryImpl
import com.alanturing.society.feature.crearcontenidograph.data.repository.RecursoRepository
import com.alanturing.society.feature.crearcontenidograph.data.repository.RecursoRepositoryImpl
import com.alanturing.society.feature.home.data.remote.HomeDataSource
import com.alanturing.society.feature.home.data.remote.HomeFakeDataSource
import com.alanturing.society.feature.home.data.repository.HomeRepository
import com.alanturing.society.feature.home.data.repository.HomeRepositoryImpl
import com.alanturing.society.feature.favoritos.data.local.FavoritoLocalDataSource
import com.alanturing.society.feature.favoritos.data.local.FavoritoRoom
import com.alanturing.society.feature.favoritos.data.repository.FavoritoRepository
import com.alanturing.society.feature.favoritos.data.repository.FavoritoRepositoryImpl


@Module
@InstallIn(SingletonComponent::class)
interface AppModule {

    // Une cada interfaz con la clase que la implementa
    @Binds
    @Singleton
    fun bindsSaludDataSource(ds: SaludRemoteDataSource): SaludDataSource

    @Binds
    @Singleton
    fun bindsSaludRepository(repo: SaludRepositoryImpl): SaludRepository

    @Binds
    @Singleton
    fun bindsAuthDataSource(ds: AuthRemoteDataSource): AuthDataSource

    @Binds
    @Singleton
    fun bindsAuthRepository(repo: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    fun bindsSesionLocalDataSource(ds: SesionDataStore): SesionLocalDataSource

    // Gestor de contraseñas del sistema con Credential Manager (SOCIETY-164)
    @Binds
    @Singleton
    fun bindsCredencialesLocalDataSource(ds: CredencialesSistema): CredencialesLocalDataSource

    @Binds
    @Singleton
    fun bindsRestauranteDataSource(ds: RestauranteRemoteDataSource): RestauranteDataSource

    @Binds
    @Singleton
    fun bindsRestauranteRepository(repo: RestauranteRepositoryImpl): RestauranteRepository

    @Binds
    @Singleton
    fun bindsPlaceDataSource(ds: PlaceRemoteDataSource): PlaceDataSource

    @Binds
    @Singleton
    fun bindsPlaceRepository(repo: PlaceRepositoryImpl): PlaceRepository

    // GET /analisis/{id} y POST /analisis/{id}/cancelar (SOCIETY-70)
    @Binds
    @Singleton
    fun bindsAnalisisDataSource(ds: AnalisisRemoteDataSource): AnalisisDataSource

    @Binds
    @Singleton
    fun bindsAnalisisRepository(repo: AnalisisRepositoryImpl): AnalisisRepository

    // GET y PATCH /restaurantes/{id}/ficha y /resumen-google (SOCIETY-74)
    @Binds
    @Singleton
    fun bindsFichaDataSource(ds: FichaRemoteDataSource): FichaDataSource

    @Binds
    @Singleton
    fun bindsFichaRepository(repo: FichaRepositoryImpl): FichaRepository

    // Oportunidades, piezas y estilos de la Home, simulados (SOCIETY-80)
    // TODO: HomeRemoteDataSource cuando existan las rutas (SOCIETY-77)
    @Binds
    @Singleton
    fun bindsHomeDataSource(ds: HomeFakeDataSource): HomeDataSource

    @Binds
    @Singleton
    fun bindsHomeRepository(repo: HomeRepositoryImpl): HomeRepository

    // Referencias de 07 y fotos de 08 contra la API (SOCIETY-77).
    @Binds
    @Singleton
    fun bindsRecursoDataSource(ds: RecursoRemoteDataSource): RecursoDataSource

    @Binds
    @Singleton
    fun bindsRecursoRepository(repo: RecursoRepositoryImpl): RecursoRepository

    // POST /piezas y /piezas/{id}/generar de 08 (SOCIETY-88)
    @Binds
    @Singleton
    fun bindsPiezaDataSource(ds: PiezaRemoteDataSource): PiezaDataSource

    @Binds
    @Singleton
    fun bindsPiezaRepository(repo: PiezaRepositoryImpl): PiezaRepository

    // GET /piezas/{id} y los cambios de 09, simulados (SOCIETY-89). @Singleton: las piezas viven en el fake
    // TODO: ContenidoRemoteDataSource cuando existan GET /piezas/{id} (SOCIETY-94) y la ruta de regenerar
    @Binds
    @Singleton
    fun bindsContenidoDataSource(ds: ContenidoFakeDataSource): ContenidoDataSource

    @Binds
    @Singleton
    fun bindsContenidoRepository(repo: ContenidoRepositoryImpl): ContenidoRepository

    // Piezas favoritas guardadas en Room, se ven sin red (SOCIETY-167)
    @Binds
    @Singleton
    fun bindsFavoritoLocalDataSource(ds: FavoritoRoom): FavoritoLocalDataSource

    @Binds
    @Singleton
    fun bindsFavoritoRepository(repo: FavoritoRepositoryImpl): FavoritoRepository
}

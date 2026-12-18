package com.alanturing.society.core.di

import com.alanturing.society.core.network.AuthInterceptor
import com.alanturing.society.core.network.SocietyApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // URL base de la API. Termina en barra para que Retrofit sume bien las rutas
    private const val API_BASE = "https://society-api-xi.vercel.app/api/v1/"

    // Cliente HTTP de la app: añade el Bearer y renueva la sesión ante un 401
    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .build()

    // Cliente sin AuthInterceptor para subir a las URL firmadas: el Bearer no sale de nuestra API
    @Provides
    @Singleton
    @Named("subida")
    fun provideClienteSubida(): OkHttpClient = OkHttpClient.Builder().build()

    // Pasa el JSON de la API a los DTO de ApiModels.kt
    @Provides
    @Singleton
    fun provideGsonConverter(): GsonConverterFactory = GsonConverterFactory.create()

    // Construye Retrofit una sola vez con la URL de API_BASE y el cliente que lleva el token
    @Provides
    @Singleton
    fun provideRetrofit(cliente: OkHttpClient, conversor: GsonConverterFactory):
         Retrofit = Retrofit.Builder()
            .baseUrl(API_BASE)
            .client(cliente)
            .addConverterFactory(conversor)
            .build()

    //Implementacion de SocietyApi en RemoteDataSource y AuthInterceptor
    @Provides
    @Singleton
    fun providesSocietyApi(retrofit: Retrofit): SocietyApi=retrofit.create(SocietyApi::class.java)
}
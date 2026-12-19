package com.alanturing.society.core.di

import android.content.Context
import androidx.room.Room
import com.alanturing.society.core.AppDatabase
import com.alanturing.society.feature.favoritos.data.local.FavoritoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Crea la base de datos de Room una sola vez: dos conexiones al mismo fichero se bloquean entre sí
@Module
@InstallIn(SingletonComponent::class)
class DatabaseModule {

    @Singleton
    @Provides
    fun providesDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase =
        // Fichero de la base de datos: si cambia el nombre se pierden los favoritos guardados
        Room.databaseBuilder(context, AppDatabase::class.java, "society.db").build()

    // Room devuelve siempre el mismo DAO para la misma base de datos, no hace falta @Singleton
    @Provides
    fun providesFavoritoDao(database: AppDatabase): FavoritoDao = database.favoritoDao()
}

package com.alanturing.society.core

import androidx.room.Database
import androidx.room.RoomDatabase
import com.alanturing.society.feature.favoritos.data.local.FavoritoDao
import com.alanturing.society.feature.favoritos.data.local.PiezaFavoritaEntity

// Base de datos local de la app. Si cambia una tabla hay que subir version y escribir una Migration
@Database(entities = [PiezaFavoritaEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoritoDao(): FavoritoDao
}

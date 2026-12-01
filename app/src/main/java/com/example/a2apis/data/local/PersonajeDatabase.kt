package com.example.a2apis.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FavoritoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PersonajeDatabase : RoomDatabase() {

    abstract fun favoritoDao(): FavoritoDao

    companion object {

        @Volatile
        private var instancia: PersonajeDatabase? = null

        fun obtener(context: Context): PersonajeDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    PersonajeDatabase::class.java,
                    "personajes.db"
                ).build().also {
                    instancia = it
                }
            }
    }
}
package com.example.a2apis.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FavoritoEntity::class, PersonajeCacheEntity::class],
    version = 2,
    exportSchema = false
)
abstract class PersonajeDatabase : RoomDatabase() {

    abstract fun favoritoDao(): FavoritoDao
    abstract fun personajeCacheDao(): PersonajeCacheDao

    companion object {

        @Volatile
        private var instancia: PersonajeDatabase? = null

        private val MIGRACION_1_2 =
            object : Migration(1, 2) {

                override fun migrate(db: SupportSQLiteDatabase) {

                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS personaje_cache (
                            id INTEGER NOT NULL,
                            nombre TEXT NOT NULL,
                            imagenUrl TEXT,
                            origen TEXT NOT NULL,
                            PRIMARY KEY(id, origen)
                        )
                        """.trimIndent()
                    )
                }
            }


        fun obtener(context: Context): PersonajeDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    PersonajeDatabase::class.java,
                    "personajes.db"
                )   .addMigrations(MIGRACION_1_2)
                    .build().also {
                        instancia = it
                    }
            }
    }
}
package com.example.a2apis.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonajeCacheDao {

    @Query("""
        SELECT * FROM personaje_cache
        ORDER BY origen ASC, id ASC
    """)
    fun observarTodos(): Flow<List<PersonajeCacheEntity>>

    @Query("SELECT COUNT(*) FROM personaje_cache")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(
        personajes: List<PersonajeCacheEntity>
    )

    @Query("DELETE FROM personaje_cache")
    suspend fun eliminarTodos()

    @Transaction
    suspend fun reemplazarTodos(
        personajes: List<PersonajeCacheEntity>
    ) {
        eliminarTodos()
        insertarTodos(personajes)
    }
}
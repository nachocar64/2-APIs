package com.example.a2apis.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritoDao {

    @Query("""
        SELECT * FROM favoritos
        ORDER BY agregadoEn DESC
    """)
    fun observarFavoritos(): Flow<List<FavoritoEntity>>

    @Query("""
        SELECT origen || ':' || id
        FROM favoritos
    """)
    fun observarIdsFavoritos(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(favorito: FavoritoEntity)

    @Query("""
        DELETE FROM favoritos
        WHERE id = :id AND origen = :origen
    """)
    suspend fun eliminarPorId(id: Int, origen: String)
}
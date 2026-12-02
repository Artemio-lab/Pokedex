package com.uabc.pokedex.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PokeDao {

    @Query("SELECT * FROM catalogo ORDER BY id")
    suspend fun obtenerCatalogo(): List<PokemonResumenEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarCatalogo(pokemon: List<PokemonResumenEntity>)

    @Query("SELECT * FROM detalle WHERE nombre = :nombre LIMIT 1")
    suspend fun obtenerDetalle(nombre: String): PokemonDetalleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarDetalle(detalle: PokemonDetalleEntity)
}

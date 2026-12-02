package com.uabc.pokedex.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Fila del catálogo guardada para usarse sin conexión. */
@Entity(tableName = "catalogo")
data class PokemonResumenEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    /** Tipos separados por coma, en orden de slot ("grass,poison"). */
    val tipos: String,
    val sprite: String
)

/** Ficha completa guardada como JSON (PokemonDetalle serializado). */
@Entity(tableName = "detalle")
data class PokemonDetalleEntity(
    @PrimaryKey val nombre: String,
    val id: Int,
    val json: String
)

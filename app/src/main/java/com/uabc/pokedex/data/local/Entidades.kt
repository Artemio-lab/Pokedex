package com.uabc.pokedex.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catalogo")
data class PokemonResumenEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val tipos: String,
    val sprite: String
)

@Entity(tableName = "detalle")
data class PokemonDetalleEntity(
    @PrimaryKey val nombre: String,
    val id: Int,
    val json: String
)

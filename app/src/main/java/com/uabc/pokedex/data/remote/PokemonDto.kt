package com.uabc.pokedex.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PokemonPaginaDto(
    @SerialName("count") val total: Int,
    @SerialName("results") val resultados: List<PokemonResumenDto>
)

@Serializable
data class PokemonResumenDto(
    @SerialName("name") val nombre: String,
    @SerialName("url") val url: String
)

// ---- Detalle: GET pokemon/{nombre}/ ----
@Serializable
data class PokemonDetalleDto(
    @SerialName("id") val id: Int,
    @SerialName("name") val nombre: String,
    @SerialName("height") val altura: Int,   // decímetros
    @SerialName("weight") val peso: Int,     // hectogramos
    @SerialName("types") val tipos: List<TipoSlotDto>,
    @SerialName("stats") val estadisticas: List<EstadisticaDto>,
    val sprites: PokemonSpritesDto? = null,
    @SerialName("cries") val gritos: GritosDto? = null
)

@Serializable
data class GritosDto(
    @SerialName("latest") val actual: String? = null,
    @SerialName("legacy") val clasico: String? = null
)

@Serializable
data class TipoSlotDto(
    @SerialName("slot") val slot: Int,
    @SerialName("type") val tipo: RecursoDto
)

@Serializable
data class RecursoDto(
    @SerialName("name") val nombre: String,
    @SerialName("url") val url: String = ""
)

@Serializable
data class EstadisticaDto(
    @SerialName("base_stat") val valorBase: Int,
    @SerialName("stat") val estadistica: RecursoDto
)

@Serializable
data class PokemonSpritesDto(
    @SerialName("front_default") val imagenFrontal: String? = null,
    @SerialName("front_female") val imagenHembra: String? = null,
    @SerialName("front_shiny") val imagenShiny: String? = null,
    @SerialName("front_shiny_female") val imagenHembraShiny: String? = null
)

@Serializable
data class TipoDetalleDto(
    @SerialName("damage_relations") val relaciones: RelacionesDanoDto,
    // Pokémon que tienen este tipo (sirve para colorear el catálogo sin pedir cada ficha).
    @SerialName("pokemon") val pokemon: List<TipoPokemonDto> = emptyList()
)

@Serializable
data class TipoPokemonDto(
    @SerialName("slot") val slot: Int,
    @SerialName("pokemon") val pokemon: RecursoDto
)

@Serializable
data class RelacionesDanoDto(
    @SerialName("double_damage_from") val dobleDanoDe: List<RecursoDto> = emptyList(),
    @SerialName("half_damage_from") val medioDanoDe: List<RecursoDto> = emptyList(),
    @SerialName("no_damage_from") val sinDanoDe: List<RecursoDto> = emptyList(),
    @SerialName("double_damage_to") val dobleDanoA: List<RecursoDto> = emptyList(),
    @SerialName("half_damage_to") val medioDanoA: List<RecursoDto> = emptyList(),
    @SerialName("no_damage_to") val sinDanoA: List<RecursoDto> = emptyList()
)

// ---- Especie: GET pokemon-species/{id}/ (solo nos interesa la cadena evolutiva) ----
@Serializable
data class EspecieDto(
    @SerialName("evolution_chain") val cadenaEvolutiva: EnlaceDto? = null
)

@Serializable
data class EnlaceDto(
    @SerialName("url") val url: String
)

// ---- Cadena evolutiva: GET evolution-chain/{id}/ ----
@Serializable
data class CadenaEvolutivaDto(
    @SerialName("chain") val raiz: EslabonDto
)

@Serializable
data class EslabonDto(
    @SerialName("species") val especie: RecursoDto,
    @SerialName("evolves_to") val evolucionaA: List<EslabonDto> = emptyList()
)

package com.uabc.pokedex.domain

import kotlinx.serialization.Serializable

//Rango del catálogo: segunda generación.
object Generacion {
    const val NOMBRE = "Segunda generación (Johto)"
    const val PRIMER_ID = 152
    const val ULTIMO_ID = 251
    const val TOTAL = ULTIMO_ID - PRIMER_ID + 1
    const val PRIMER_NOMBRE = "Chikorita"
    const val ULTIMO_NOMBRE = "Celebi"
}

data class PokemonResumen(
    val id: Int,
    val nombre: String,
    val tipos: List<String> = emptyList(),
    val sprite: String = ""
)

// Los modelos del detalle son @Serializable para guardarlos como JSON en Room.
@Serializable
data class Estadistica(
    val nombre: String,
    val valor: Int
)

@Serializable
data class Multiplicador(
    val tipo: String,
    val factor: Double
)

@Serializable
data class Efectividad(
    val debilidades: List<Multiplicador>,
    val resistencias: List<Multiplicador>,
    val inmunidades: List<String>,
    val fortalezas: List<String>
)

@Serializable
enum class Variante(val etiqueta: String) {
    PREDETERMINADA("Predeterminada"),
    HEMBRA("Hembra"),
    SHINY("Shiny"),
    HEMBRA_SHINY("Hembra shiny")
}

/** Un Pokémon dentro de la cadena evolutiva. */
@Serializable
data class Evolucion(
    val id: Int,
    val nombre: String,
    val sprite: String
)

@Serializable
data class PokemonDetalle(
    val id: Int,
    val nombre: String,
    val alturaMetros: Double,
    val pesoKg: Double,
    val tipos: List<String>,
    val estadisticas: List<Estadistica>,
    val efectividad: Efectividad,
    val imagenes: Map<Variante, String?>,
    /** URL del grito (.ogg); null si la API no lo trae. */
    val grito: String? = null,
    /** Etapas de la cadena: cada lista interna es una etapa (puede ramificarse, p. ej. Eevee). */
    val evoluciones: List<List<Evolucion>> = emptyList()
)

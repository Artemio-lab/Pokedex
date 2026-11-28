package com.uabc.pokedex.domain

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
    val nombre: String
)

data class Estadistica(
    val nombre: String,
    val valor: Int
)

data class Multiplicador(
    val tipo: String,
    val factor: Double
)

data class Efectividad(
    val debilidades: List<Multiplicador>,
    val resistencias: List<Multiplicador>,
    val inmunidades: List<String>,
    val fortalezas: List<String>
)

enum class Variante(val etiqueta: String) {
    PREDETERMINADA("Predeterminada"),
    HEMBRA("Hembra"),
    SHINY("Shiny"),
    HEMBRA_SHINY("Hembra shiny")
}

data class PokemonDetalle(
    val id: Int,
    val nombre: String,
    val alturaMetros: Double,
    val pesoKg: Double,
    val tipos: List<String>,
    val estadisticas: List<Estadistica>,
    val efectividad: Efectividad,
    val imagenes: Map<Variante, String?>
)

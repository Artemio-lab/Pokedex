package com.uabc.pokedex.ui

import com.uabc.pokedex.domain.Multiplicador

private val tiposEs = mapOf(
    "normal" to "Normal", "fire" to "Fuego", "water" to "Agua", "electric" to "Eléctrico",
    "grass" to "Planta", "ice" to "Hielo", "fighting" to "Lucha", "poison" to "Veneno",
    "ground" to "Tierra", "flying" to "Volador", "psychic" to "Psíquico", "bug" to "Bicho",
    "rock" to "Roca", "ghost" to "Fantasma", "dragon" to "Dragón", "dark" to "Siniestro",
    "steel" to "Acero", "fairy" to "Hada"
)

private val statsEs = mapOf(
    "hp" to "PS", "attack" to "Ataque", "defense" to "Defensa",
    "special-attack" to "Ataque especial", "special-defense" to "Defensa especial",
    "speed" to "Velocidad"
)

fun traducirTipo(tipo: String): String = tiposEs[tipo] ?: tipo
fun traducirStat(stat: String): String = statsEs[stat] ?: stat

fun capitalizar(texto: String): String =
    texto.replaceFirstChar { it.uppercase() }

fun formatearMultiplicador(m: Multiplicador): String {
    val f = if (m.factor % 1.0 == 0.0) m.factor.toInt().toString() else m.factor.toString()
    return "${traducirTipo(m.tipo)} ×$f"
}

/** "#152" */
fun formatearNumero(id: Int): String = "#%03d".format(id)

/** Texto de la etiqueta de tipo: en mayúsculas y sin acentos, como en el juego. */
fun etiquetaTipo(tipo: String): String =
    java.text.Normalizer.normalize(traducirTipo(tipo).uppercase(), java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{M}"), "")

/** "x2", "x0.5", "x0.25" */
fun formatearFactor(factor: Double): String =
    "x" + if (factor % 1.0 == 0.0) factor.toInt().toString() else factor.toString()

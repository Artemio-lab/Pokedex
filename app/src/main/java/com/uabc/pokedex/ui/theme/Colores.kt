package com.uabc.pokedex.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

// ---- Colores generales de la Pokédex ----
val RojoPokedex = Color(0xFFEE1C25)
val RojoOscuro = Color(0xFFA30F2D)
val AzulLente = Color(0xFF0A84FF)
val LedRojo = Color(0xFFB3132A)
val LedAmarillo = Color(0xFFF5C518)
val LedVerde = Color(0xFF2ECC71)
val NegroPokeball = Color(0xFF1F1F1F)
val GrisPanel = Color(0xFFD9D9D9)
val GrisTexto = Color(0xFF6B7280)
val VerdeBoton = Color(0xFF16A34A)
val TextoOscuro = Color(0xFF1F2937)
val TextoClaro = Color(0xFFFFFFFF)

// ---- Paleta por tipo: color de fondo y color de texto recomendado ----
data class ColorTipo(val fondo: Color, val texto: Color)

object PaletaTipos {

    private val paleta = mapOf(
        "normal" to ColorTipo(Color(0xFFA8A77A), TextoOscuro),
        "fire" to ColorTipo(Color(0xFFEE8130), TextoClaro),
        "water" to ColorTipo(Color(0xFF6390F0), TextoClaro),
        "electric" to ColorTipo(Color(0xFFF7D02C), TextoOscuro),
        "grass" to ColorTipo(Color(0xFF7AC74C), TextoClaro),
        "ice" to ColorTipo(Color(0xFF96D9D6), TextoOscuro),
        "fighting" to ColorTipo(Color(0xFFC22E28), TextoClaro),
        "poison" to ColorTipo(Color(0xFFA33EA1), TextoClaro),
        "ground" to ColorTipo(Color(0xFFE2BF65), TextoOscuro),
        "flying" to ColorTipo(Color(0xFFA98FF3), TextoClaro),
        "psychic" to ColorTipo(Color(0xFFF95587), TextoClaro),
        "bug" to ColorTipo(Color(0xFFA6B91A), TextoClaro),
        "rock" to ColorTipo(Color(0xFFB6A136), TextoClaro),
        "ghost" to ColorTipo(Color(0xFF735797), TextoClaro),
        "dragon" to ColorTipo(Color(0xFF6F35FC), TextoClaro),
        "dark" to ColorTipo(Color(0xFF705746), TextoClaro),
        "steel" to ColorTipo(Color(0xFFB7B7CE), TextoOscuro),
        "fairy" to ColorTipo(Color(0xFFD685AD), TextoClaro)
    )

    // Color neutro mientras no se conoce el tipo.
    val desconocido = ColorTipo(GrisPanel, TextoOscuro)

    fun de(tipo: String?): ColorTipo = paleta[tipo] ?: desconocido
}

fun Color.oscurecer(cantidad: Float): Color = lerp(this, Color.Black, cantidad)
fun Color.aclarar(cantidad: Float): Color = lerp(this, Color.White, cantidad)

package com.uabc.pokedex.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.uabc.pokedex.R

// Fuente de res/font/poke_font.ttf
val PokeFont = FontFamily(Font(R.font.poke_font))

private val base = Typography()

// Todos los estilos de Material 3 usan la fuente de la Pokédex.
val PokeTipografia = Typography(
    displayLarge = base.displayLarge.copy(fontFamily = PokeFont),
    displayMedium = base.displayMedium.copy(fontFamily = PokeFont),
    displaySmall = base.displaySmall.copy(fontFamily = PokeFont),
    headlineLarge = base.headlineLarge.copy(fontFamily = PokeFont),
    headlineMedium = base.headlineMedium.copy(fontFamily = PokeFont),
    headlineSmall = base.headlineSmall.copy(fontFamily = PokeFont),
    titleLarge = base.titleLarge.copy(fontFamily = PokeFont),
    titleMedium = base.titleMedium.copy(fontFamily = PokeFont),
    titleSmall = base.titleSmall.copy(fontFamily = PokeFont),
    bodyLarge = base.bodyLarge.copy(fontFamily = PokeFont),
    bodyMedium = base.bodyMedium.copy(fontFamily = PokeFont),
    bodySmall = base.bodySmall.copy(fontFamily = PokeFont),
    labelLarge = base.labelLarge.copy(fontFamily = PokeFont),
    labelMedium = base.labelMedium.copy(fontFamily = PokeFont),
    labelSmall = base.labelSmall.copy(fontFamily = PokeFont)
)

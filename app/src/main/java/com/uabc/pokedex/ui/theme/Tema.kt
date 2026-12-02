package com.uabc.pokedex.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val esquemaPokedex = lightColorScheme(
    primary = RojoPokedex,
    onPrimary = Color.White,
    secondary = VerdeBoton,
    onSecondary = Color.White,
    background = Color.White,
    onBackground = TextoOscuro,
    surface = Color.White,
    onSurface = TextoOscuro
)

@Composable
fun PokedexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = esquemaPokedex,
        typography = PokeTipografia,
        content = content
    )
}

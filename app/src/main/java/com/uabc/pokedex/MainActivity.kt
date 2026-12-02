package com.uabc.pokedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.uabc.pokedex.data.repository.PokeRepositorio
import com.uabc.pokedex.ui.navigation.AppNavigation
import com.uabc.pokedex.ui.theme.NegroPokeball
import com.uabc.pokedex.ui.theme.PokedexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Conecta la caché sin conexión (Room) antes de crear los ViewModels.
        PokeRepositorio.inicializar(applicationContext)
        setContent {
            PokedexTheme {
                Surface(color = NegroPokeball, modifier = Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().systemBarsPadding()) {
                        AppNavigation()
                    }
                }
            }
        }
    }
}

package com.uabc.pokedex.ui.inicio

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun InicioPantalla(onExplorar: () -> Unit, onAcercaDe: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Pokédex")
        Text("Explora los Pokémon de la segunda generación, busca por nombre y consulta su ficha.")
        Button(onClick = onExplorar) { Text("Explorar Pokédex") }
        Button(onClick = onAcercaDe) { Text("Acerca de") }
    }
}

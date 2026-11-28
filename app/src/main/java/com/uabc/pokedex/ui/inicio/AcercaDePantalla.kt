package com.uabc.pokedex.ui.inicio

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// TODO: edita estos datos con los de tu equipo
private const val CREADORES = "Artemio Hernandez Villalobos \n David de Jesus Garcia Rodriguez"
private const val GRUPO = "Grupo: nose q grupo somos 2026-2"
private const val VERSION = "1.0"

@Composable
fun AcercaDePantalla(onVolver: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onVolver) { Text("Volver") }
        Text("Pokédex")
        Text("Propósito: explorar el catálogo de la segunda generación, buscar por nombre y consultar la ficha de cada Pokémon.")
        Text("Creadores: $CREADORES")
        Text("Asignatura: Programación de dispositivos móviles")
        Text(GRUPO)
        Text("Versión: $VERSION")
        Text("Créditos: datos e imágenes (sprites) de PokéAPI - https://pokeapi.co")
    }
}

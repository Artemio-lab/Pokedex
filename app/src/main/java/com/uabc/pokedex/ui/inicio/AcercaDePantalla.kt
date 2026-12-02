package com.uabc.pokedex.ui.inicio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.uabc.pokedex.domain.Generacion
import com.uabc.pokedex.ui.componentes.BotonRegresar
import com.uabc.pokedex.ui.componentes.MarcoPokedex
import com.uabc.pokedex.ui.formatearNumero
import com.uabc.pokedex.ui.theme.GrisTexto
import com.uabc.pokedex.ui.theme.TextoOscuro

// TODO: edita estos datos con los de tu equipo
private const val CREADORES = "Artemio Hernandez Villalobos\nDavid de Jesus Garcia Rodriguez"
private const val GRUPO = "nose q grupo somos 2026-2"
private const val VERSION = "1.0"

@Composable
fun AcercaDePantalla(onVolver: () -> Unit) {
    MarcoPokedex {
        Text(
            "ACERCA DE",
            style = MaterialTheme.typography.headlineMedium,
            color = TextoOscuro,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Bloque("POKEDEX", "Explora el catalogo de la ${Generacion.NOMBRE}, busca por nombre y consulta la ficha de cada Pokemon.")
            Bloque(
                "CATALOGO",
                "${formatearNumero(Generacion.PRIMER_ID)} ${Generacion.PRIMER_NOMBRE} a " +
                    "${formatearNumero(Generacion.ULTIMO_ID)} ${Generacion.ULTIMO_NOMBRE}"
            )
            Bloque("CREADORES", CREADORES)
            Bloque("ASIGNATURA", "Programacion de dispositivos moviles")
            Bloque("GRUPO", GRUPO)
            Bloque("VERSION", VERSION)
            Bloque("CREDITOS", "Datos e imagenes (sprites) de PokeAPI\nhttps://pokeapi.co")
        }
        BotonRegresar(onClick = onVolver, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun Bloque(titulo: String, texto: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(titulo, style = MaterialTheme.typography.titleLarge, color = TextoOscuro)
        Text(
            texto,
            style = MaterialTheme.typography.bodyLarge,
            color = GrisTexto,
            textAlign = TextAlign.Center
        )
    }
}

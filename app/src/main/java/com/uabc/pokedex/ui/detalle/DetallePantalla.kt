package com.uabc.pokedex.ui.detalle

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.uabc.pokedex.domain.PokemonDetalle
import com.uabc.pokedex.domain.Variante
import com.uabc.pokedex.ui.EstadoUi
import com.uabc.pokedex.ui.capitalizar
import com.uabc.pokedex.ui.formatearMultiplicador
import com.uabc.pokedex.ui.traducirStat
import com.uabc.pokedex.ui.traducirTipo

@Composable
fun DetallePantalla(viewModel: DetalleViewModel, onVolver: () -> Unit) {
    val estado by viewModel.estado.collectAsState()
    val variante by viewModel.variante.collectAsState()
    val mostrarVariantes by viewModel.mostrarVariantes.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Button(onClick = onVolver) { Text("Volver") }

        when (val e = estado) {
            EstadoUi.Cargando -> CircularProgressIndicator()
            is EstadoUi.Error -> {
                Text(e.mensaje)
                Button(onClick = viewModel::cargarDetalle) { Text("Reintentar") }
            }
            is EstadoUi.Exito -> Ficha(
                pokemon = e.datos,
                variante = variante,
                mostrarVariantes = mostrarVariantes,
                onAlternarVariantes = viewModel::alternarVariantes,
                onVariante = viewModel::seleccionarVariante
            )
        }
    }
}

@Composable
private fun Ficha(
    pokemon: PokemonDetalle,
    variante: Variante,
    mostrarVariantes: Boolean,
    onAlternarVariantes: () -> Unit,
    onVariante: (Variante) -> Unit
) {
    // Imagen
    val url = pokemon.imagenes[variante]
    if (!url.isNullOrBlank()) {
        AsyncImage(
            model = url,
            contentDescription = "Imagen de ${pokemon.nombre}",
            modifier = Modifier.size(144.dp)
        )
    } else {
        Text("Imagen no disponible")
    }
    Text("Variante: ${variante.etiqueta}")
    Button(onClick = onAlternarVariantes) { Text("Ver variantes") }
    if (mostrarVariantes) {
        Variante.entries
            .filter { it == Variante.PREDETERMINADA || !pokemon.imagenes[it].isNullOrBlank() }
            .forEach { v ->
                Button(onClick = { onVariante(v) }) { Text(v.etiqueta) }
            }
    }

    // Datos generales
    Text("Datos generales")
    Text("Nombre: ${capitalizar(pokemon.nombre)}")
    Text("Número de Pokédex: #${pokemon.id}")
    Text("Altura: ${"%.1f".format(pokemon.alturaMetros)} m")
    Text("Peso: ${"%.1f".format(pokemon.pesoKg)} kg")
    Text("Tipos: ${pokemon.tipos.joinToString(", ") { traducirTipo(it) }}")

    // Efectividad
    val ef = pokemon.efectividad
    Text("Efectividad por tipo")
    Text("Debilidades: ${ef.debilidades.listaOVacio { formatearMultiplicador(it) }}")
    Text("Resistencias: ${ef.resistencias.listaOVacio { formatearMultiplicador(it) }}")
    Text("Inmunidades: ${ef.inmunidades.listaOVacio { traducirTipo(it) }}")
    Text("Fortalezas: ${ef.fortalezas.listaOVacio { traducirTipo(it) }}")

    // Estadísticas
    Text("Estadísticas base")
    pokemon.estadisticas.forEach { Text("${traducirStat(it.nombre)}: ${it.valor}") }
}

private fun <T> List<T>.listaOVacio(transformar: (T) -> String): String =
    if (isEmpty()) "Ninguna" else joinToString(", ", transform = transformar)

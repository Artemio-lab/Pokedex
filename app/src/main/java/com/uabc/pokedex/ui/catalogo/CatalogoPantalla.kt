package com.uabc.pokedex.ui.catalogo

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.uabc.pokedex.domain.Generacion
import com.uabc.pokedex.domain.PokemonResumen
import com.uabc.pokedex.ui.EstadoUi
import com.uabc.pokedex.ui.componentes.BarraBusqueda
import com.uabc.pokedex.ui.componentes.EtiquetaTipo
import com.uabc.pokedex.ui.componentes.MarcoPokedex
import com.uabc.pokedex.ui.formatearNumero
import com.uabc.pokedex.ui.theme.GrisTexto
import com.uabc.pokedex.ui.theme.PaletaTipos
import com.uabc.pokedex.ui.theme.RojoPokedex
import com.uabc.pokedex.ui.theme.TextoOscuro

@Composable
fun CatalogoPantalla(
    viewModel: CatalogoViewModel,
    onSeleccionar: (String) -> Unit,
    onAcercaDe: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val busqueda by viewModel.busqueda.collectAsState()
    val filtrados by viewModel.filtrados.collectAsState()

    MarcoPokedex {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BarraBusqueda(
                texto = busqueda,
                onCambio = viewModel::cambiarBusqueda,
                onLimpiar = viewModel::limpiarBusqueda,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onAcercaDe)
                    .semantics { contentDescription = "Acerca de" },
                contentAlignment = Alignment.Center
            ) {
                Text("?", style = MaterialTheme.typography.headlineMedium, color = TextoOscuro)
            }
        }
        Text(
            "${formatearNumero(Generacion.PRIMER_ID)} ${Generacion.PRIMER_NOMBRE.uppercase()}" +
                " - ${formatearNumero(Generacion.ULTIMO_ID)} ${Generacion.ULTIMO_NOMBRE.uppercase()}",
            style = MaterialTheme.typography.labelMedium,
            color = GrisTexto,
            modifier = Modifier.padding(start = 8.dp, top = 6.dp, bottom = 8.dp)
        )

        when (val e = estado) {
            EstadoUi.Cargando -> Mensaje {
                CircularProgressIndicator(color = RojoPokedex)
                Text("CARGANDO", style = MaterialTheme.typography.titleMedium, color = GrisTexto)
            }

            is EstadoUi.Error -> Mensaje {
                Text(e.mensaje, textAlign = TextAlign.Center, color = TextoOscuro)
                Button(
                    onClick = viewModel::cargarCatalogo,
                    colors = ButtonDefaults.buttonColors(containerColor = RojoPokedex)
                ) { Text("REINTENTAR") }
            }

            is EstadoUi.Exito -> {
                if (filtrados.isEmpty()) {
                    Mensaje {
                        Text(
                            "No se encontraron Pokemon",
                            style = MaterialTheme.typography.titleMedium,
                            color = GrisTexto,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 4.dp)
                    ) {
                        items(filtrados, key = { it.id }) { pokemon ->
                            FilaPokemon(pokemon, onClick = { onSeleccionar(pokemon.nombre) })
                        }
                    }
                }
            }
        }
    }
}

/** Barra de un Pokémon: color de su tipo principal, sprite, número, nombre y tipos. */
@Composable
private fun FilaPokemon(pokemon: PokemonResumen, onClick: () -> Unit) {
    val color = PaletaTipos.de(pokemon.tipos.firstOrNull())

    Row(
        Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(color.fondo)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = pokemon.sprite,
                contentDescription = "Sprite de ${pokemon.nombre}",
                filterQuality = FilterQuality.None, // pixel art nítido
                modifier = Modifier.size(60.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                formatearNumero(pokemon.id),
                style = MaterialTheme.typography.labelLarge,
                color = color.texto
            )
            Text(
                pokemon.nombre.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = color.texto,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            pokemon.tipos.forEach { EtiquetaTipo(it, compacta = true) }
        }
    }
}

@Composable
private fun ColumnScope.Mensaje(contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .weight(1f)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        content = contenido
    )
}

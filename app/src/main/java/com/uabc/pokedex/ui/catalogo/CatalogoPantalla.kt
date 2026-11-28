package com.uabc.pokedex.ui.catalogo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.uabc.pokedex.domain.Generacion
import com.uabc.pokedex.ui.EstadoUi
import com.uabc.pokedex.ui.capitalizar

@Composable
fun CatalogoPantalla(
    viewModel: CatalogoViewModel,
    onSeleccionar: (String) -> Unit,
    onVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val busqueda by viewModel.busqueda.collectAsState()
    val filtrados by viewModel.filtrados.collectAsState()

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onVolver) { Text("Volver") }
        Text(
            "${Generacion.NOMBRE}: #${Generacion.PRIMER_ID} ${Generacion.PRIMER_NOMBRE} " +
                "- #${Generacion.ULTIMO_ID} ${Generacion.ULTIMO_NOMBRE}"
        )
        OutlinedTextField(
            value = busqueda,
            onValueChange = viewModel::cambiarBusqueda,
            label = { Text("Buscar por nombre") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        when (val e = estado) {
            EstadoUi.Cargando -> CircularProgressIndicator()
            is EstadoUi.Error -> {
                Text(e.mensaje)
                Button(onClick = viewModel::cargarCatalogo) { Text("Reintentar") }
            }
            is EstadoUi.Exito -> {
                if (filtrados.isEmpty()) {
                    Text("No se encontraron Pokémon")
                } else {
                    LazyColumn {
                        items(filtrados, key = { it.id }) { pokemon ->
                            Text(
                                text = "#${pokemon.id} ${capitalizar(pokemon.nombre)}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSeleccionar(pokemon.nombre) }
                                    .padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

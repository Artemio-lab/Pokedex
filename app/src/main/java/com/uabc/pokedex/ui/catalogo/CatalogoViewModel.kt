package com.uabc.pokedex.ui.catalogo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uabc.pokedex.data.repository.PokeRepositorio
import com.uabc.pokedex.domain.PokemonResumen
import com.uabc.pokedex.ui.EstadoUi
import com.uabc.pokedex.ui.consultar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CatalogoViewModel : ViewModel() {

    private val _estado = MutableStateFlow<EstadoUi<List<PokemonResumen>>>(EstadoUi.Cargando)
    val estado: StateFlow<EstadoUi<List<PokemonResumen>>> = _estado.asStateFlow()

    // Vive mientras el catálogo siga en la pila de navegación,
    // por eso se conserva al volver desde el detalle.
    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    // Búsqueda parcial, sin distinguir mayúsculas, sobre todo_ el catálogo cargado.
    val filtrados: StateFlow<List<PokemonResumen>> =
        combine(_estado, _busqueda) { estado, texto ->
            if (estado is EstadoUi.Exito) {
                val q = texto.trim()
                if (q.isEmpty()) estado.datos
                else estado.datos.filter { it.nombre.contains(q, ignoreCase = true) }
            } else {
                emptyList()
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        cargarCatalogo()
    }

    fun cargarCatalogo() {
        viewModelScope.launch {
            _estado.value = EstadoUi.Cargando
            _estado.value = consultar { PokeRepositorio.obtenerCatalogo() }
        }
    }

    fun cambiarBusqueda(texto: String) {
        _busqueda.value = texto
    }

    fun limpiarBusqueda() {
        _busqueda.value = ""
    }
}

package com.uabc.pokedex.ui.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uabc.pokedex.data.repository.PokeRepositorio
import com.uabc.pokedex.domain.PokemonDetalle
import com.uabc.pokedex.domain.Variante
import com.uabc.pokedex.ui.EstadoUi
import com.uabc.pokedex.ui.consultar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DetalleViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val nombre: String = checkNotNull(savedStateHandle.get<String>("nombre"))

    private val _estado = MutableStateFlow<EstadoUi<PokemonDetalle>>(EstadoUi.Cargando)
    val estado: StateFlow<EstadoUi<PokemonDetalle>> = _estado.asStateFlow()

    private val _variante = MutableStateFlow(Variante.PREDETERMINADA)
    val variante: StateFlow<Variante> = _variante.asStateFlow()

    private val _mostrarVariantes = MutableStateFlow(false)
    val mostrarVariantes: StateFlow<Boolean> = _mostrarVariantes.asStateFlow()

    init {
        cargarDetalle()
    }

    fun cargarDetalle() {
        viewModelScope.launch {
            _estado.value = EstadoUi.Cargando
            _estado.value = consultar { PokeRepositorio.obtenerDetalle(nombre) }
        }
    }

    fun alternarVariantes() {
        _mostrarVariantes.value = !_mostrarVariantes.value
    }

    fun seleccionarVariante(variante: Variante) {
        _variante.value = variante
    }
}

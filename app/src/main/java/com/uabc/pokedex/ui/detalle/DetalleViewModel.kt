package com.uabc.pokedex.ui.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uabc.pokedex.data.audio.ReproductorGrito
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

    // Vecinos para deslizar: null cuando ya no hay anterior/siguiente.
    private val _anterior = MutableStateFlow<String?>(null)
    val anterior: StateFlow<String?> = _anterior.asStateFlow()

    private val _siguiente = MutableStateFlow<String?>(null)
    val siguiente: StateFlow<String?> = _siguiente.asStateFlow()

    private val reproductor = ReproductorGrito()

    init {
        cargarDetalle()
    }

    fun cargarDetalle() {
        viewModelScope.launch {
            _estado.value = EstadoUi.Cargando
            val resultado = consultar { PokeRepositorio.obtenerDetalle(nombre) }
            _estado.value = resultado
            if (resultado is EstadoUi.Exito) {
                val id = resultado.datos.id
                _anterior.value = PokeRepositorio.nombreVecino(id, -1)
                _siguiente.value = PokeRepositorio.nombreVecino(id, +1)
            }
        }
    }

    fun alternarVariantes() {
        _mostrarVariantes.value = !_mostrarVariantes.value
    }

    fun seleccionarVariante(variante: Variante) {
        _variante.value = variante
    }

    fun reproducirGrito() {
        val url = (_estado.value as? EstadoUi.Exito)?.datos?.grito ?: return
        reproductor.reproducir(url)
    }

    override fun onCleared() {
        reproductor.liberar()
    }
}

package com.uabc.pokedex.data.repository

import com.uabc.pokedex.data.remote.PokeCliente
import com.uabc.pokedex.data.remote.PokemonDetalleDto
import com.uabc.pokedex.data.remote.RelacionesDanoDto
import com.uabc.pokedex.domain.Efectividad
import com.uabc.pokedex.domain.Estadistica
import com.uabc.pokedex.domain.Generacion
import com.uabc.pokedex.domain.Multiplicador
import com.uabc.pokedex.domain.PokemonDetalle
import com.uabc.pokedex.domain.PokemonResumen
import com.uabc.pokedex.domain.Variante

object PokeRepositorio {

    private val servicio = PokeCliente.servicio
    private var catalogoCache: List<PokemonResumen>? = null
    private val detalleCache = mutableMapOf<String, PokemonDetalle>()
    private val tipoCache = mutableMapOf<String, RelacionesDanoDto>()

    suspend fun obtenerCatalogo(): List<PokemonResumen> {
        catalogoCache?.let { return it }
        val pagina = servicio.listarPokemon()
        val lista = pagina.resultados
            .map { PokemonResumen(id = extraerId(it.url), nombre = it.nombre) }
            .filter { it.id in Generacion.PRIMER_ID..Generacion.ULTIMO_ID }
            .sortedBy { it.id }
        catalogoCache = lista
        return lista
    }

    suspend fun obtenerDetalle(nombre: String): PokemonDetalle {
        val clave = nombre.lowercase()
        detalleCache[clave]?.let { return it }
        val dto = servicio.obtenerPokemon(clave)
        val detalle = construirDetalle(dto)
        detalleCache[clave] = detalle
        return detalle
    }

    private suspend fun construirDetalle(dto: PokemonDetalleDto): PokemonDetalle {
        val tipos = dto.tipos.sortedBy { it.slot }.map { it.tipo.nombre }
        val relaciones = tipos.map { obtenerRelaciones(it) }

        return PokemonDetalle(
            id = dto.id,
            nombre = dto.nombre,
            alturaMetros = dto.altura / 10.0,   // decímetros -> metros
            pesoKg = dto.peso / 10.0,           // hectogramos -> kg
            tipos = tipos,
            estadisticas = dto.estadisticas.map {
                Estadistica(nombre = it.estadistica.nombre, valor = it.valorBase)
            },
            efectividad = calcularEfectividad(relaciones),
            imagenes = mapOf(
                Variante.PREDETERMINADA to dto.sprites?.imagenFrontal,
                Variante.HEMBRA to dto.sprites?.imagenHembra,
                Variante.SHINY to dto.sprites?.imagenShiny,
                Variante.HEMBRA_SHINY to dto.sprites?.imagenHembraShiny
            )
        )
    }

    private suspend fun obtenerRelaciones(tipo: String): RelacionesDanoDto {
        tipoCache[tipo]?.let { return it }
        val relaciones = servicio.obtenerTipo(tipo).relaciones
        tipoCache[tipo] = relaciones
        return relaciones
    }

    private fun calcularEfectividad(relaciones: List<RelacionesDanoDto>): Efectividad {
        val danoRecibido = mutableMapOf<String, Double>()
        val fortalezas = linkedSetOf<String>()

        for (r in relaciones) {
            r.dobleDanoDe.forEach { danoRecibido[it.nombre] = (danoRecibido[it.nombre] ?: 1.0) * 2.0 }
            r.medioDanoDe.forEach { danoRecibido[it.nombre] = (danoRecibido[it.nombre] ?: 1.0) * 0.5 }
            r.sinDanoDe.forEach { danoRecibido[it.nombre] = (danoRecibido[it.nombre] ?: 1.0) * 0.0 }
            r.dobleDanoA.forEach { fortalezas.add(it.nombre) }
        }

        return Efectividad(
            debilidades = danoRecibido.filter { it.value > 1.0 }
                .map { Multiplicador(it.key, it.value) }.sortedByDescending { it.factor },
            resistencias = danoRecibido.filter { it.value > 0.0 && it.value < 1.0 }
                .map { Multiplicador(it.key, it.value) }.sortedBy { it.factor },
            inmunidades = danoRecibido.filter { it.value == 0.0 }.keys.toList(),
            fortalezas = fortalezas.toList()
        )
    }

    private fun extraerId(url: String): Int =
        url.trimEnd('/').substringAfterLast('/').toInt()
}

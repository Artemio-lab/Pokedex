package com.uabc.pokedex.data.repository

import android.content.Context
import com.uabc.pokedex.data.local.PokeBaseDatos
import com.uabc.pokedex.data.local.PokeDao
import com.uabc.pokedex.data.local.PokemonDetalleEntity
import com.uabc.pokedex.data.local.PokemonResumenEntity
import com.uabc.pokedex.data.remote.EslabonDto
import com.uabc.pokedex.data.remote.PokeCliente
import com.uabc.pokedex.data.remote.PokemonDetalleDto
import com.uabc.pokedex.data.remote.RelacionesDanoDto
import com.uabc.pokedex.data.remote.TipoDetalleDto
import com.uabc.pokedex.domain.Efectividad
import com.uabc.pokedex.domain.Estadistica
import com.uabc.pokedex.domain.Evolucion
import com.uabc.pokedex.domain.Generacion
import com.uabc.pokedex.domain.Multiplicador
import com.uabc.pokedex.domain.PokemonDetalle
import com.uabc.pokedex.domain.PokemonResumen
import com.uabc.pokedex.domain.Variante
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.Json

object PokeRepositorio {

    private val servicio = PokeCliente.servicio
    private var catalogoCache: List<PokemonResumen>? = null
    private val detalleCache = mutableMapOf<String, PokemonDetalle>()
    private val tipoCache = mutableMapOf<String, TipoDetalleDto>()

    // Caché persistente (Room). Se conecta desde MainActivity con inicializar().
    private var dao: PokeDao? = null
    private val json = Json { ignoreUnknownKeys = true }

    fun inicializar(context: Context) {
        if (dao == null) dao = PokeBaseDatos.obtener(context).dao()
    }

    private val TIPOS = listOf(
        "normal", "fire", "water", "electric", "grass", "ice", "fighting", "poison", "ground",
        "flying", "psychic", "bug", "rock", "ghost", "dragon", "dark", "steel", "fairy"
    )

    // Sprite frontal predeterminado; la URL sigue el mismo patrón que entrega la API.
    private fun urlSprite(id: Int) =
        "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"

    /**
     * Primero memoria, luego Room y al final la red. Si no hay conexión
     * se usa lo que ya se haya guardado.
     */
    suspend fun obtenerCatalogo(): List<PokemonResumen> {
        catalogoCache?.let { return it }

        val local = dao?.obtenerCatalogo().orEmpty().map { it.aDominio() }
        val localCompleto = local.size == Generacion.TOTAL && local.all { it.tipos.isNotEmpty() }
        if (localCompleto) {
            catalogoCache = local
            return local
        }

        val lista = try {
            descargarCatalogo()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (local.isNotEmpty()) return local.also { catalogoCache = it }
            throw e
        }
        catalogoCache = lista
        dao?.guardarCatalogo(lista.map { it.aEntidad() })
        return lista
    }

    private suspend fun descargarCatalogo(): List<PokemonResumen> {
        val pagina = servicio.listarPokemon()
        val tiposPorId = obtenerTiposPorId()
        return pagina.resultados
            .map { extraerId(it.url) to it.nombre }
            .filter { (id, _) -> id in Generacion.PRIMER_ID..Generacion.ULTIMO_ID }
            .map { (id, nombre) ->
                PokemonResumen(
                    id = id,
                    nombre = nombre,
                    tipos = tiposPorId[id].orEmpty(),
                    sprite = urlSprite(id)
                )
            }
            .sortedBy { it.id }
    }

    /** Nombre del Pokémon anterior (delta = -1) o siguiente (+1) dentro del catálogo. */
    suspend fun nombreVecino(id: Int, delta: Int): String? {
        val objetivo = id + delta
        if (objetivo !in Generacion.PRIMER_ID..Generacion.ULTIMO_ID) return null
        val catalogo = try {
            obtenerCatalogo()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
        // Si el catálogo no está disponible, la API también acepta el número.
        return catalogo.firstOrNull { it.id == objetivo }?.nombre ?: objetivo.toString()
    }

    /**
     * Pide los 18 tipos en paralelo (18 peticiones en vez de 100) y arma
     * id -> tipos en orden de slot. Si un tipo falla, el catálogo se
     * muestra igual y esas filas quedan en gris.
     */
    private suspend fun obtenerTiposPorId(): Map<Int, List<String>> = coroutineScope {
        val respuestas = TIPOS.map { tipo ->
            async {
                try {
                    tipo to obtenerTipo(tipo)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    tipo to null
                }
            }
        }.awaitAll()

        val porId = mutableMapOf<Int, MutableList<Pair<Int, String>>>()
        for ((tipo, dto) in respuestas) {
            dto?.pokemon?.forEach { entrada ->
                val id = extraerId(entrada.pokemon.url)
                if (id in Generacion.PRIMER_ID..Generacion.ULTIMO_ID) {
                    porId.getOrPut(id) { mutableListOf() }.add(entrada.slot to tipo)
                }
            }
        }
        porId.mapValues { (_, tipos) -> tipos.sortedBy { it.first }.map { it.second } }
    }

    suspend fun obtenerDetalle(nombre: String): PokemonDetalle {
        val clave = nombre.lowercase()
        detalleCache[clave]?.let { return it }

        leerDetalleLocal(clave)?.let {
            detalleCache[clave] = it
            return it
        }

        val dto = servicio.obtenerPokemon(clave)
        val detalle = construirDetalle(dto)
        detalleCache[clave] = detalle
        guardarDetalleLocal(clave, detalle)
        return detalle
    }

    private suspend fun leerDetalleLocal(clave: String): PokemonDetalle? {
        val fila = dao?.obtenerDetalle(clave) ?: return null
        return try {
            json.decodeFromString(PokemonDetalle.serializer(), fila.json)
        } catch (e: Exception) {
            null // JSON de una versión anterior: se vuelve a descargar.
        }
    }

    private suspend fun guardarDetalleLocal(clave: String, detalle: PokemonDetalle) {
        val texto = json.encodeToString(PokemonDetalle.serializer(), detalle)
        dao?.guardarDetalle(PokemonDetalleEntity(nombre = clave, id = detalle.id, json = texto))
        // También se guarda por nombre oficial, por si se abrió con el número.
        if (clave != detalle.nombre) {
            dao?.guardarDetalle(PokemonDetalleEntity(nombre = detalle.nombre, id = detalle.id, json = texto))
        }
    }

    private suspend fun construirDetalle(dto: PokemonDetalleDto): PokemonDetalle {
        val tipos = dto.tipos.sortedBy { it.slot }.map { it.tipo.nombre }
        val relaciones = tipos.map { obtenerTipo(it).relaciones }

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
            ),
            // El grito clásico suena más a 2da generación; si no hay, el actual.
            grito = dto.gritos?.clasico ?: dto.gritos?.actual,
            evoluciones = obtenerEvoluciones(dto.id)
        )
    }

    /**
     * Cadena evolutiva por etapas. Si falla, la ficha se muestra igual
     * sin esta sección.
     */
    private suspend fun obtenerEvoluciones(id: Int): List<List<Evolucion>> = try {
        val especie = servicio.obtenerEspecie(id)
        val url = especie.cadenaEvolutiva?.url
        if (url == null) emptyList()
        else aplanarCadena(servicio.obtenerCadenaEvolutiva(url).raiz)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emptyList()
    }

    private fun aplanarCadena(raiz: EslabonDto): List<List<Evolucion>> {
        val etapas = mutableListOf<MutableList<Evolucion>>()
        fun recorrer(eslabon: EslabonDto, nivel: Int) {
            if (etapas.size <= nivel) etapas.add(mutableListOf())
            val id = extraerId(eslabon.especie.url)
            etapas[nivel].add(Evolucion(id = id, nombre = eslabon.especie.nombre, sprite = urlSprite(id)))
            eslabon.evolucionaA.forEach { recorrer(it, nivel + 1) }
        }
        recorrer(raiz, 0)
        return etapas
    }

    private suspend fun obtenerTipo(tipo: String): TipoDetalleDto {
        tipoCache[tipo]?.let { return it }
        val detalle = servicio.obtenerTipo(tipo)
        tipoCache[tipo] = detalle
        return detalle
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

    private fun PokemonResumenEntity.aDominio() = PokemonResumen(
        id = id,
        nombre = nombre,
        tipos = tipos.split(",").filter { it.isNotBlank() },
        sprite = sprite
    )

    private fun PokemonResumen.aEntidad() = PokemonResumenEntity(
        id = id,
        nombre = nombre,
        tipos = tipos.joinToString(","),
        sprite = sprite
    )
}

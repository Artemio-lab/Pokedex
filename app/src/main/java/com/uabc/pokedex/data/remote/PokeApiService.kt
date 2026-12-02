package com.uabc.pokedex.data.remote

import com.uabc.pokedex.domain.Generacion
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface PokeApiService {

    @GET("pokemon/")
    suspend fun listarPokemon(
        @Query("limit") limite: Int = Generacion.TOTAL,
        @Query("offset") desplazamiento: Int = Generacion.PRIMER_ID - 1
    ): PokemonPaginaDto

    @GET("pokemon/{nombre}/")
    suspend fun obtenerPokemon(
        @Path("nombre") nombre: String
    ): PokemonDetalleDto

    @GET("type/{nombre}/")
    suspend fun obtenerTipo(
        @Path("nombre") nombre: String
    ): TipoDetalleDto

    @GET("pokemon-species/{id}/")
    suspend fun obtenerEspecie(
        @Path("id") id: Int
    ): EspecieDto

    // La especie entrega la URL completa de su cadena evolutiva.
    @GET
    suspend fun obtenerCadenaEvolutiva(
        @Url url: String
    ): CadenaEvolutivaDto
}

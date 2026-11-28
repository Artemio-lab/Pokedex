package com.uabc.pokedex.data.remote

import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit

object PokeCliente {

    private val motorHttp = OkHttpClient.Builder().build()

    private val json = Json {
        ignoreUnknownKeys = true
    }

    val servicio: PokeApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .client(motorHttp)
            .addConverterFactory(
                json.asConverterFactory("application/json".toMediaType())
            )
            .build()
            .create(PokeApiService::class.java)
    }
}

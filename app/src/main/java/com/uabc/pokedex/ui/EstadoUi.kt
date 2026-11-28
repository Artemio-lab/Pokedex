package com.uabc.pokedex.ui

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

sealed interface EstadoUi<out T> {
    data object Cargando : EstadoUi<Nothing>
    data class Exito<T>(val datos: T) : EstadoUi<T>
    data class Error(val mensaje: String) : EstadoUi<Nothing>
}

//Ejecuta una petición y convierte el resultado (o la falla) en un EstadoUi.
suspend fun <T> consultar(bloque: suspend () -> T): EstadoUi<T> =
    try {
        EstadoUi.Exito(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        if (e.code() == 404) EstadoUi.Error("El recurso solicitado no existe")
        else EstadoUi.Error("El servidor respondió con error (${e.code()})")
    } catch (e: IOException) {
        EstadoUi.Error("No hay conexión a Internet")
    } catch (e: SerializationException) {
        EstadoUi.Error("La respuesta no se pudo interpretar")
    } catch (e: Exception) {
        EstadoUi.Error("Ocurrió un error inesperado")
    }

package com.uabc.pokedex.data.audio

import android.media.AudioAttributes
import android.media.MediaPlayer

/** Reproduce el grito (.ogg) de un Pokémon desde su URL. */
class ReproductorGrito {

    private var reproductor: MediaPlayer? = null

    fun reproducir(url: String) {
        liberar()
        val nuevo = MediaPlayer()
        reproductor = nuevo
        try {
            nuevo.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            nuevo.setDataSource(url)
            nuevo.setOnPreparedListener { it.start() }
            nuevo.setOnCompletionListener { terminar(it) }
            nuevo.setOnErrorListener { mp, _, _ -> terminar(mp); true }
            nuevo.prepareAsync()
        } catch (e: Exception) {
            // Sin conexión o URL inválida: simplemente no suena.
            terminar(nuevo)
        }
    }

    private fun terminar(mp: MediaPlayer) {
        mp.release()
        if (reproductor === mp) reproductor = null
    }

    fun liberar() {
        reproductor?.release()
        reproductor = null
    }
}

package com.uabc.pokedex.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PokemonResumenEntity::class, PokemonDetalleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PokeBaseDatos : RoomDatabase() {

    abstract fun dao(): PokeDao

    companion object {
        @Volatile
        private var instancia: PokeBaseDatos? = null

        fun obtener(context: Context): PokeBaseDatos =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    PokeBaseDatos::class.java,
                    "pokedex.db"
                )
                    // Es solo caché: si cambia el esquema se borra y se vuelve a descargar.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instancia = it }
            }
    }
}

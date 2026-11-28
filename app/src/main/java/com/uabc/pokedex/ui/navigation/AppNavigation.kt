package com.uabc.pokedex.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.uabc.pokedex.ui.catalogo.CatalogoPantalla
import com.uabc.pokedex.ui.catalogo.CatalogoViewModel
import com.uabc.pokedex.ui.detalle.DetallePantalla
import com.uabc.pokedex.ui.detalle.DetalleViewModel
import com.uabc.pokedex.ui.inicio.AcercaDePantalla
import com.uabc.pokedex.ui.inicio.InicioPantalla

object Rutas {
    const val INICIO = "inicio"
    const val CATALOGO = "catalogo"
    const val DETALLE = "detalle/{nombre}"
    const val ACERCA_DE = "acerca"

    fun detalle(nombre: String) = "detalle/$nombre"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Rutas.INICIO) {

        composable(Rutas.INICIO) {
            InicioPantalla(
                onExplorar = { navController.navigate(Rutas.CATALOGO) },
                onAcercaDe = { navController.navigate(Rutas.ACERCA_DE) }
            )
        }

        composable(Rutas.CATALOGO) {
            val viewModel: CatalogoViewModel = viewModel()
            CatalogoPantalla(
                viewModel = viewModel,
                onSeleccionar = { nombre -> navController.navigate(Rutas.detalle(nombre)) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument("nombre") { type = NavType.StringType })
        ) {
            val viewModel: DetalleViewModel = viewModel()
            DetallePantalla(
                viewModel = viewModel,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.ACERCA_DE) {
            AcercaDePantalla(onVolver = { navController.popBackStack() })
        }
    }
}

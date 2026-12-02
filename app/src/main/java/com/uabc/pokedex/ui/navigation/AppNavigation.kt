package com.uabc.pokedex.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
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
    // dir: +1 viene del siguiente, -1 del anterior, 0 sin dirección (solo para la animación)
    const val DETALLE = "detalle/{nombre}?dir={dir}"
    const val ACERCA_DE = "acerca"

    fun detalle(nombre: String, dir: Int = 0) = "detalle/$nombre?dir=$dir"
}

private const val DURACION = 350

private typealias Transicion = AnimatedContentTransitionScope<NavBackStackEntry>

private fun NavBackStackEntry.direccion(): Int = arguments?.getInt("dir") ?: 0
private fun NavBackStackEntry.esDetalle(): Boolean = destination.route == Rutas.DETALLE

// Por defecto: la pantalla nueva entra desde la derecha y al regresar sale hacia la derecha.
private fun Transicion.entrar(): EnterTransition =
    slideIntoContainer(SlideDirection.Left, tween(DURACION)) + fadeIn(tween(DURACION))

private fun Transicion.salir(): ExitTransition =
    slideOutOfContainer(SlideDirection.Left, tween(DURACION)) + fadeOut(tween(DURACION))

private fun Transicion.volverEntrar(): EnterTransition =
    slideIntoContainer(SlideDirection.Right, tween(DURACION)) + fadeIn(tween(DURACION))

private fun Transicion.volverSalir(): ExitTransition =
    slideOutOfContainer(SlideDirection.Right, tween(DURACION)) + fadeOut(tween(DURACION))

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // Abre otra ficha reemplazando la actual (deslizar o cadena evolutiva),
    // así "regresar" siempre vuelve al catálogo.
    val abrirDetalleDesdeDetalle = { nombre: String, dir: Int ->
        navController.navigate(Rutas.detalle(nombre, dir)) {
            popUpTo(Rutas.DETALLE) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Rutas.INICIO,
        enterTransition = { entrar() },
        exitTransition = { salir() },
        popEnterTransition = { volverEntrar() },
        popExitTransition = { volverSalir() }
    ) {

        // Inicio -> Catálogo: la Pokébola ya hizo su animación, aquí solo un fundido.
        composable(
            Rutas.INICIO,
            exitTransition = { fadeOut(tween(DURACION)) }
        ) {
            InicioPantalla(
                onExplorar = {
                    navController.navigate(Rutas.CATALOGO) { launchSingleTop = true }
                }
            )
        }

        composable(
            Rutas.CATALOGO,
            enterTransition = {
                if (initialState.destination.route == Rutas.INICIO) fadeIn(tween(DURACION)) else entrar()
            }
        ) {
            val viewModel: CatalogoViewModel = viewModel()
            CatalogoPantalla(
                viewModel = viewModel,
                onSeleccionar = { nombre -> navController.navigate(Rutas.detalle(nombre)) },
                onAcercaDe = { navController.navigate(Rutas.ACERCA_DE) { launchSingleTop = true } }
            )
        }

        composable(
            route = Rutas.DETALLE,
            arguments = listOf(
                navArgument("nombre") { type = NavType.StringType },
                navArgument("dir") { type = NavType.IntType; defaultValue = 0 }
            ),
            // Entre fichas, la dirección depende de si se fue al anterior o al siguiente.
            enterTransition = {
                when {
                    !initialState.esDetalle() -> entrar()
                    targetState.direccion() < 0 -> volverEntrar()
                    else -> entrar()
                }
            },
            exitTransition = {
                when {
                    !targetState.esDetalle() -> salir()
                    targetState.direccion() < 0 -> volverSalir()
                    else -> salir()
                }
            }
        ) {
            val viewModel: DetalleViewModel = viewModel()
            DetallePantalla(
                viewModel = viewModel,
                onVolver = { navController.popBackStack(Rutas.CATALOGO, inclusive = false) },
                onAbrir = abrirDetalleDesdeDetalle
            )
        }

        composable(Rutas.ACERCA_DE) {
            AcercaDePantalla(onVolver = { navController.popBackStack() })
        }
    }
}

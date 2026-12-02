package com.uabc.pokedex.ui.inicio

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.uabc.pokedex.domain.Generacion
import com.uabc.pokedex.ui.formatearNumero
import com.uabc.pokedex.ui.theme.GrisPanel
import com.uabc.pokedex.ui.theme.GrisTexto
import com.uabc.pokedex.ui.theme.NegroPokeball
import com.uabc.pokedex.ui.theme.RojoPokedex
import com.uabc.pokedex.ui.theme.TextoOscuro
import kotlinx.coroutines.launch

private val MEDIA_FRANJA = 20.dp
private val TAMANO_BOTON = 88.dp
private const val DURACION_APERTURA = 650

/**
 * Pantalla de inicio con forma de Pokébola. Al tocar el botón central la
 * Pokébola se abre (las mitades se separan) y se entra al catálogo.
 */
@Composable
fun InicioPantalla(onExplorar: () -> Unit) {
    // 0 = cerrada, 1 = abierta. Se reinicia al volver a esta pantalla.
    val apertura = remember { Animatable(0f) }
    var abriendo by remember { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()

    // Pulso suave del botón para invitar a tocarlo.
    val pulso by rememberInfiniteTransition(label = "pulso").animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "escala"
    )

    val abrir = {
        if (!abriendo) {
            abriendo = true
            alcance.launch {
                apertura.animateTo(1f, tween(DURACION_APERTURA, easing = FastOutSlowInEasing))
                onExplorar()
            }
        }
    }

    // Detrás de la Pokébola está el rojo del marco del catálogo,
    // así la transición al catálogo se ve continua.
    Box(
        Modifier
            .fillMaxSize()
            .background(RojoPokedex)
    ) {
        Column(Modifier.fillMaxSize()) {
            // ---- Mitad superior (roja) ----
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer { translationY = -apertura.value * size.height }
                    .background(NegroPokeball)
                    .padding(start = 8.dp, top = 8.dp, end = 8.dp)
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(RojoPokedex),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "POKEDEX",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White
                        )
                        Text(
                            "SEGUNDA GENERACION",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }
                Spacer(Modifier.height(MEDIA_FRANJA))
            }

            // ---- Mitad inferior (blanca) ----
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer { translationY = apertura.value * size.height }
                    .background(NegroPokeball)
                    .padding(start = 8.dp, bottom = 8.dp, end = 8.dp)
            ) {
                Spacer(Modifier.height(MEDIA_FRANJA))
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(Modifier.height(TAMANO_BOTON / 2 + 12.dp))
                    Text(
                        "EXPLORAR POKEDEX",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextoOscuro
                    )
                    Text(
                        "Explora los Pokemon de Johto, buscalos por nombre y consulta su ficha",
                        style = MaterialTheme.typography.bodyLarge,
                        color = GrisTexto,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "${formatearNumero(Generacion.PRIMER_ID)} ${Generacion.PRIMER_NOMBRE.uppercase()}" +
                            "  a  ${formatearNumero(Generacion.ULTIMO_ID)} ${Generacion.ULTIMO_NOMBRE.uppercase()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = GrisTexto,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // ---- Botón central: crece y se desvanece al abrirse ----
        Box(
            Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    val escala = if (abriendo) 1f + apertura.value * 1.5f else pulso
                    scaleX = escala
                    scaleY = escala
                    alpha = 1f - apertura.value
                }
                .size(TAMANO_BOTON)
                .clip(CircleShape)
                .background(NegroPokeball)
                .padding(10.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(3.dp, GrisPanel, CircleShape)
                .clickable(role = Role.Button, onClick = abrir)
                .semantics { contentDescription = "Explorar Pokédex" }
        )
    }
}

package com.uabc.pokedex.ui.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.uabc.pokedex.ui.theme.AzulLente
import com.uabc.pokedex.ui.theme.LedAmarillo
import com.uabc.pokedex.ui.theme.LedRojo
import com.uabc.pokedex.ui.theme.LedVerde
import com.uabc.pokedex.ui.theme.RojoOscuro
import com.uabc.pokedex.ui.theme.RojoPokedex

/**
 * Carcasa roja de la Pokédex: lente azul y LEDs arriba, pantalla blanca
 * en medio (donde va el [contenido]) y la ranura inferior.
 */
@Composable
fun MarcoPokedex(
    modifier: Modifier = Modifier,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .fillMaxSize()
            .background(RojoPokedex)
    ) {
        CabeceraPokedex()
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .padding(14.dp),
            content = contenido
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .width(96.dp)
                    .height(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(RojoOscuro)
            )
        }
    }
}

@Composable
private fun CabeceraPokedex() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(84.dp)
    ) {
        // Línea decorativa con el escalón característico.
        Canvas(Modifier.fillMaxSize()) {
            val yBaja = size.height - 10.dp.toPx()
            val yAlta = size.height * 0.45f
            val trazo = Path().apply {
                moveTo(0f, yBaja)
                lineTo(size.width * 0.48f, yBaja)
                lineTo(size.width * 0.62f, yAlta)
                lineTo(size.width, yAlta)
            }
            drawPath(
                path = trazo,
                color = RojoOscuro,
                style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round)
            )
        }
        Row(
            Modifier.padding(start = 16.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Lente()
            Spacer(Modifier.width(4.dp))
            Led(LedRojo)
            Led(LedAmarillo)
            Led(LedVerde)
        }
    }
}

@Composable
private fun Lente() {
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xFFE5E7EB))
            .padding(4.dp)
            .clip(CircleShape)
            .background(AzulLente)
    ) {
        // Brillo de la lente
        Box(
            Modifier
                .offset(x = 9.dp, y = 8.dp)
                .size(10.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.55f))
        )
    }
}

@Composable
private fun Led(color: Color, tamano: Dp = 16.dp) {
    Box(
        Modifier
            .size(tamano)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, Color.Black.copy(alpha = 0.15f), CircleShape)
    )
}


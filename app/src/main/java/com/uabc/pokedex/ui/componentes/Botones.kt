package com.uabc.pokedex.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uabc.pokedex.ui.theme.VerdeBoton
import com.uabc.pokedex.ui.theme.oscurecer

private val PIXEL = 4.dp

class FormaPixel(private val pixel: Dp = PIXEL) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val p = with(density) { pixel.toPx() }
        val w = size.width
        val h = size.height
        val camino = Path().apply {
            moveTo(2 * p, 0f)
            lineTo(w - 2 * p, 0f)
            lineTo(w - 2 * p, p)
            lineTo(w - p, p)
            lineTo(w - p, 2 * p)
            lineTo(w, 2 * p)
            lineTo(w, h - 2 * p)
            lineTo(w - p, h - 2 * p)
            lineTo(w - p, h - p)
            lineTo(w - 2 * p, h - p)
            lineTo(w - 2 * p, h)
            lineTo(2 * p, h)
            lineTo(2 * p, h - p)
            lineTo(p, h - p)
            lineTo(p, h - 2 * p)
            lineTo(0f, h - 2 * p)
            lineTo(0f, 2 * p)
            lineTo(p, 2 * p)
            lineTo(p, p)
            lineTo(2 * p, p)
            close()
        }
        return Outline.Generic(camino)
    }
}

@Composable
fun BotonPixel(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colorFondo: Color = VerdeBoton,
    colorTexto: Color = Color.White,
    contenido: @Composable RowScope.() -> Unit
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val forma = remember { FormaPixel() }
    val contorno = colorFondo.oscurecer(0.55f)

    Box(modifier.padding(bottom = PIXEL)) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = PIXEL)
                .clip(forma)
                .background(contorno)
        )
        Box(
            Modifier
                .matchParentSize()
                .offset(y = if (presionado) PIXEL else 0.dp)
                .clip(forma)
                .background(colorFondo)
                .drawBehind {
                    val p = PIXEL.toPx()
                    drawRect(
                        color = Color.White.copy(alpha = 0.35f),
                        topLeft = Offset(2 * p, p),
                        size = Size(size.width - 4 * p, p)
                    )
                    drawRect(
                        color = Color.Black.copy(alpha = 0.18f),
                        topLeft = Offset(2 * p, size.height - 2 * p),
                        size = Size(size.width - 4 * p, p)
                    )
                }
                .border(PIXEL / 2, contorno, forma)
                .clickable(
                    interactionSource = interaccion,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick
                )
        )
        Row(
            Modifier
                .offset(y = if (presionado) PIXEL else 0.dp)
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .align(Alignment.Center),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(
                LocalTextStyle provides MaterialTheme.typography.titleMedium.copy(color = colorTexto)
            ) {
                contenido()
            }
        }
    }
}

@Composable
fun BotonPixelTexto(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colorFondo: Color = VerdeBoton,
    colorTexto: Color = Color.White
) {
    BotonPixel(onClick = onClick, modifier = modifier, colorFondo = colorFondo, colorTexto = colorTexto) {
        Text(texto)
    }
}

@Composable
fun BotonRegresar(onClick: () -> Unit, modifier: Modifier = Modifier) {
    BotonPixel(
        onClick = onClick,
        colorFondo = VerdeBoton,
        colorTexto = Color.Black,
        modifier = modifier
            .padding(top = 12.dp)
            .fillMaxWidth(0.7f)
            .height(52.dp)
            .semantics { contentDescription = "Regresar" }
    ) {
        Text("←", fontFamily = FontFamily.Default, fontSize = 24.sp)
    }
}

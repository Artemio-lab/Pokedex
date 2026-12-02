package com.uabc.pokedex.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uabc.pokedex.ui.etiquetaTipo
import com.uabc.pokedex.ui.theme.PaletaTipos
import com.uabc.pokedex.ui.theme.PokeFont
import com.uabc.pokedex.ui.theme.TextoClaro
import com.uabc.pokedex.ui.theme.aclarar
import com.uabc.pokedex.ui.theme.oscurecer

/**
 * Etiqueta de tipo al estilo de los juegos: placa con borde claro,
 * sombra inferior más oscura y texto con sombra dura.
 */
@Composable
fun EtiquetaTipo(
    tipo: String,
    modifier: Modifier = Modifier,
    compacta: Boolean = false
) {
    val color = PaletaTipos.de(tipo)
    val sombraTexto = if (color.texto == TextoClaro) color.fondo.oscurecer(0.45f)
    else color.fondo.aclarar(0.6f)
    val tamano = if (compacta) 12.sp else 15.sp

    // Capa exterior (más oscura) = relieve inferior/derecho.
    Box(
        modifier
            .clip(RoundedCornerShape(7.dp))
            .background(color.fondo.oscurecer(0.3f))
            .padding(start = 1.dp, top = 1.dp, end = 2.dp, bottom = 3.dp)
    ) {
        Box(
            Modifier
                .widthIn(min = if (compacta) 64.dp else 84.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(color.fondo)
                .border(1.5.dp, color.fondo.aclarar(0.4f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = if (compacta) 1.dp else 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = etiquetaTipo(tipo),
                textAlign = TextAlign.Center,
                maxLines = 1,
                style = TextStyle(
                    fontFamily = PokeFont,
                    fontSize = tamano,
                    color = color.texto,
                    shadow = Shadow(
                        color = sombraTexto,
                        offset = Offset(3f, 3f),
                        blurRadius = 0f
                    )
                )
            )
        }
    }
}

package com.uabc.pokedex.ui.componentes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uabc.pokedex.ui.theme.VerdeBoton

/** Botón verde con flecha que aparece al pie de Acerca de y Detalle. */
@Composable
fun BotonRegresar(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = VerdeBoton,
            contentColor = Color.Black
        ),
        modifier = modifier
            .padding(top = 12.dp)
            .fillMaxWidth(0.7f)
            .height(48.dp)
            .semantics { contentDescription = "Regresar" }
    ) {
        // La fuente de la Pokédex no tiene flechas: se usa la del sistema.
        Text("←", fontFamily = FontFamily.Default, fontSize = 24.sp)
    }
}

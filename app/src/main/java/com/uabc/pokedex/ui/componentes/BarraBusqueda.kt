package com.uabc.pokedex.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.uabc.pokedex.ui.theme.GrisPanel
import com.uabc.pokedex.ui.theme.GrisTexto
import com.uabc.pokedex.ui.theme.TextoOscuro

/** Campo de búsqueda en forma de píldora gris, con botón para limpiar. */
@Composable
fun BarraBusqueda(
    texto: String,
    onCambio: (String) -> Unit,
    onLimpiar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .height(44.dp)
            .clip(RoundedCornerShape(50))
            .background(GrisPanel)
            .padding(start = 16.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (texto.isEmpty()) {
                Text("BUSCAR", style = MaterialTheme.typography.titleMedium, color = GrisTexto)
            }
            BasicTextField(
                value = texto,
                onValueChange = onCambio,
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(color = TextoOscuro),
                cursorBrush = SolidColor(TextoOscuro),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Buscar Pokémon por nombre" }
            )
        }
        if (texto.isNotEmpty()) {
            Box(
                Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onLimpiar)
                    .padding(8.dp)
                    .semantics { contentDescription = "Limpiar búsqueda" }
            ) {
                Text("X", style = MaterialTheme.typography.titleMedium, color = GrisTexto)
            }
        }
    }
}

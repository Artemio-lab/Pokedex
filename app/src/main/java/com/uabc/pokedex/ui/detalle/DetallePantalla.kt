package com.uabc.pokedex.ui.detalle

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.uabc.pokedex.domain.Evolucion
import com.uabc.pokedex.domain.PokemonDetalle
import com.uabc.pokedex.domain.Variante
import com.uabc.pokedex.ui.EstadoUi
import com.uabc.pokedex.ui.componentes.BotonRegresar
import com.uabc.pokedex.ui.componentes.BotonPixelTexto
import com.uabc.pokedex.ui.componentes.EtiquetaTipo
import com.uabc.pokedex.ui.componentes.MarcoPokedex
import com.uabc.pokedex.ui.formatearFactor
import com.uabc.pokedex.ui.formatearNumero
import com.uabc.pokedex.ui.theme.GrisPanel
import com.uabc.pokedex.ui.theme.GrisTexto
import com.uabc.pokedex.ui.theme.NegroPokeball
import com.uabc.pokedex.ui.theme.PaletaTipos
import com.uabc.pokedex.ui.theme.RojoPokedex
import com.uabc.pokedex.ui.theme.TextoOscuro
import com.uabc.pokedex.ui.traducirStat
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sign

private const val STAT_MAXIMA = 255f

@Composable
fun DetallePantalla(
    viewModel: DetalleViewModel,
    onVolver: () -> Unit,
    onAbrir: (nombre: String, direccion: Int) -> Unit
) {
    val estado by viewModel.estado.collectAsState()
    val variante by viewModel.variante.collectAsState()
    val mostrarVariantes by viewModel.mostrarVariantes.collectAsState()
    val anterior by viewModel.anterior.collectAsState()
    val siguiente by viewModel.siguiente.collectAsState()

    MarcoPokedex {
        when (val e = estado) {
            EstadoUi.Cargando -> Centro {
                CircularProgressIndicator(color = RojoPokedex)
            }

            is EstadoUi.Error -> Centro {
                Text(e.mensaje, textAlign = TextAlign.Center, color = TextoOscuro)
                BotonPixelTexto("REINTENTAR", onClick = viewModel::cargarDetalle, colorFondo = RojoPokedex)
            }

            is EstadoUi.Exito -> Ficha(
                pokemon = e.datos,
                variante = variante,
                mostrarVariantes = mostrarVariantes,
                onAlternarVariantes = viewModel::alternarVariantes,
                onVariante = viewModel::seleccionarVariante,
                anterior = anterior,
                siguiente = siguiente,
                onGrito = viewModel::reproducirGrito,
                onAbrir = onAbrir
            )
        }
        BotonRegresar(onClick = onVolver, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun ColumnScope.Ficha(
    pokemon: PokemonDetalle,
    variante: Variante,
    mostrarVariantes: Boolean,
    onAlternarVariantes: () -> Unit,
    onVariante: (Variante) -> Unit,
    anterior: String?,
    siguiente: String?,
    onGrito: () -> Unit,
    onAbrir: (String, Int) -> Unit
) {
    val colorPrincipal = PaletaTipos.de(pokemon.tipos.firstOrNull())
    val alcance = rememberCoroutineScope()

    val desplazamiento = remember { Animatable(0f) }
    val umbral = with(LocalDensity.current) { 96.dp.toPx() }
    val gestoDeslizar = Modifier.pointerInput(anterior, siguiente) {
        detectHorizontalDragGestures(
            onDragEnd = {
                val x = desplazamiento.value
                when {
                    x < -umbral && siguiente != null -> onAbrir(siguiente, +1)
                    x > umbral && anterior != null -> onAbrir(anterior, -1)
                }
                alcance.launch { desplazamiento.animateTo(0f, tween(200)) }
            },
            onDragCancel = { alcance.launch { desplazamiento.animateTo(0f, tween(200)) } }
        ) { cambio, arrastre ->
            cambio.consume()
            val hayVecino = if (arrastre < 0) siguiente != null else anterior != null
            val factor = if (hayVecino) 1f else 0.25f
            alcance.launch { desplazamiento.snapTo(desplazamiento.value + arrastre * factor) }
        }
    }

    val caida = remember(pokemon.id) { Animatable(0f) }
    val sacudida = remember(pokemon.id) { Animatable(0f) }
    val apertura = remember(pokemon.id) { Animatable(0f) }
    val aparicion = remember(pokemon.id) { Animatable(0f) }
    LaunchedEffect(pokemon.id) {
        caida.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        sacudida.animateTo(1f, tween(650, easing = LinearEasing))
        launch { apertura.animateTo(1f, tween(380, easing = FastOutSlowInEasing)) }
        aparicion.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow))
    }

    val escalaSprite = remember { Animatable(1f) }
    val tocarSprite = {
        onGrito()
        alcance.launch {
            escalaSprite.snapTo(0.85f)
            escalaSprite.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        Unit
    }

    Column(
        Modifier
            .weight(1f)
            .fillMaxWidth()
            .then(gestoDeslizar)
            .graphicsLayer {
                translationX = desplazamiento.value
                alpha = 1f - (abs(desplazamiento.value) / (size.width * 1.5f)).coerceIn(0f, 0.6f)
            }
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                pokemon.nombre.uppercase(),
                style = MaterialTheme.typography.headlineSmall,
                color = TextoOscuro,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                formatearNumero(pokemon.id),
                style = MaterialTheme.typography.titleLarge,
                color = GrisTexto,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                pokemon.tipos.forEach { EtiquetaTipo(it) }
            }
        }

        Vecinos(anterior, siguiente, onAbrir)

        Box(
            Modifier
                .align(Alignment.CenterHorizontally)
                .size(210.dp),
            contentAlignment = Alignment.Center
        ) {
            FondoPokeball(colorPrincipal.fondo, Modifier.fillMaxSize())
            Canvas(Modifier.fillMaxSize()) {
                val brillo = sin(PI.toFloat() * apertura.value)
                if (brillo > 0f) {
                    drawCircle(
                        color = Color.White,
                        radius = size.minDimension * (0.15f + 0.3f * apertura.value),
                        alpha = brillo * 0.9f
                    )
                }
            }
            val url = pokemon.imagenes[variante]
            val tocable = if (pokemon.grito != null) {
                Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    role = Role.Button,
                    onClickLabel = "Escuchar grito",
                    onClick = tocarSprite
                )
            } else Modifier
            if (!url.isNullOrBlank()) {
                AsyncImage(
                    model = url,
                    contentDescription = "Imagen de ${pokemon.nombre} (${variante.etiqueta})",
                    filterQuality = FilterQuality.None,
                    modifier = Modifier
                        .size(180.dp)
                        .graphicsLayer {
                            val escala = escalaSprite.value * aparicion.value
                            scaleX = escala
                            scaleY = escala
                            alpha = aparicion.value.coerceIn(0f, 1f)
                        }
                        .then(tocable)
                )
            } else {
                Text("SIN IMAGEN", color = GrisTexto)
            }
            if (apertura.value < 1f) {
                val distanciaCaida = with(LocalDensity.current) { 90.dp.toPx() }
                PokebolaMini(
                    apertura = apertura.value,
                    modifier = Modifier
                        .size(64.dp)
                        .graphicsLayer {
                            translationY = -(1f - caida.value) * distanciaCaida
                            val t = sacudida.value
                            rotationZ = if (t in 0.001f..0.999f) {
                                sin(t * 3f * 2f * PI.toFloat()) * 22f * (1f - t)
                            } else 0f
                            transformOrigin = TransformOrigin(0.5f, 1f)
                        }
                )
            }
        }
        if (pokemon.grito != null) {
            Text(
                "TOCA PARA ESCUCHAR SU GRITO",
                style = MaterialTheme.typography.labelSmall,
                color = GrisTexto,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                variante.etiqueta.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = GrisTexto
            )
            BotonPixelTexto(
                if (mostrarVariantes) "OCULTAR VARIANTES" else "VER VARIANTES",
                onClick = onAlternarVariantes,
                colorFondo = Color.White,
                colorTexto = TextoOscuro
            )
            if (mostrarVariantes) {
                SelectorVariantes(pokemon, variante, onVariante)
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(GrisPanel)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DatosGenerales(pokemon)
            Efectividad(pokemon)
            Estadisticas(pokemon, colorPrincipal.fondo)
            if (pokemon.evoluciones.isNotEmpty()) {
                CadenaEvolutiva(pokemon, onAbrir)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectorVariantes(
    pokemon: PokemonDetalle,
    actual: Variante,
    onVariante: (Variante) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Variante.entries
            .filter { it == Variante.PREDETERMINADA || !pokemon.imagenes[it].isNullOrBlank() }
            .forEach { v ->
                val elegida = v == actual
                BotonPixelTexto(
                    v.etiqueta.uppercase(),
                    onClick = { onVariante(v) },
                    colorFondo = if (elegida) RojoPokedex else Color.White,
                    colorTexto = if (elegida) Color.White else TextoOscuro
                )
            }
    }
}

@Composable
private fun DatosGenerales(pokemon: PokemonDetalle) {
    Seccion("DATOS GENERALES") {
        FilaDato("NOMBRE", pokemon.nombre.uppercase())
        FilaDato("NUMERO", formatearNumero(pokemon.id))
        FilaDato("ALTURA", "%.1f m".format(pokemon.alturaMetros))
        FilaDato("PESO", "%.1f kg".format(pokemon.pesoKg))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "TIPOS",
                style = MaterialTheme.typography.titleSmall,
                color = GrisTexto,
                modifier = Modifier.width(96.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                pokemon.tipos.forEach { EtiquetaTipo(it, compacta = true) }
            }
        }
    }
}

@Composable
private fun Efectividad(pokemon: PokemonDetalle) {
    val ef = pokemon.efectividad
    Seccion("EFECTIVIDAD POR TIPO") {
        GrupoTipos("DEBILIDADES", ef.debilidades.map { it.tipo to formatearFactor(it.factor) })
        GrupoTipos("RESISTENCIAS", ef.resistencias.map { it.tipo to formatearFactor(it.factor) })
        GrupoTipos("INMUNIDADES", ef.inmunidades.map { it to "x0" })
        GrupoTipos("FORTALEZAS", ef.fortalezas.map { it to null })
    }
}

@Composable
private fun Estadisticas(pokemon: PokemonDetalle, colorBarra: Color) {
    Seccion("ESTADISTICAS BASE") {
        pokemon.estadisticas.forEach { stat ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    traducirStat(stat.nombre).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = GrisTexto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(118.dp)
                )
                Text(
                    stat.valor.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextoOscuro,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(36.dp)
                )
                Box(
                    Modifier
                        .padding(start = 8.dp)
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth((stat.valor / STAT_MAXIMA).coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(50))
                            .background(colorBarra)
                    )
                }
            }
        }
    }
}

@Composable
private fun Vecinos(anterior: String?, siguiente: String?, onAbrir: (String, Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        EnlaceVecino(
            texto = anterior?.let { "‹ ${it.uppercase()}" },
            alineacion = TextAlign.Start,
            modifier = Modifier.weight(1f),
            onClick = { anterior?.let { onAbrir(it, -1) } }
        )
        EnlaceVecino(
            texto = siguiente?.let { "${it.uppercase()} ›" },
            alineacion = TextAlign.End,
            modifier = Modifier.weight(1f),
            onClick = { siguiente?.let { onAbrir(it, +1) } }
        )
    }
}

@Composable
private fun EnlaceVecino(
    texto: String?,
    alineacion: TextAlign,
    modifier: Modifier,
    onClick: () -> Unit
) {
    if (texto == null) {
        Box(modifier)
        return
    }
    Text(
        texto,
        style = MaterialTheme.typography.labelLarge,
        color = GrisTexto,
        textAlign = alineacion,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 4.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CadenaEvolutiva(pokemon: PokemonDetalle, onAbrir: (String, Int) -> Unit) {
    val etapas = pokemon.evoluciones
    val lineal = etapas.all { it.size == 1 }

    Seccion("CADENA EVOLUTIVA") {
        if (etapas.size == 1 && etapas[0].size == 1) {
            Text("NO EVOLUCIONA", style = MaterialTheme.typography.labelMedium, color = TextoOscuro)
            return@Seccion
        }
        val alAbrir = { evo: Evolucion ->
            if (evo.id != pokemon.id) onAbrir(evo.nombre, (evo.id - pokemon.id).sign)
        }
        if (lineal) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                etapas.forEachIndexed { i, etapa ->
                    if (i > 0) Flecha("→")
                    TarjetaEvolucion(etapa[0], etapa[0].id == pokemon.id) { alAbrir(etapa[0]) }
                }
            }
        } else {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                etapas.forEachIndexed { i, etapa ->
                    if (i > 0) Flecha("↓")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        etapa.forEach { evo ->
                            TarjetaEvolucion(evo, evo.id == pokemon.id) { alAbrir(evo) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Flecha(simbolo: String) {
    Text(simbolo, fontFamily = FontFamily.Default, color = GrisTexto, modifier = Modifier.padding(2.dp))
}

@Composable
private fun TarjetaEvolucion(evo: Evolucion, actual: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .width(84.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .then(
                if (actual) Modifier.border(2.dp, RojoPokedex, RoundedCornerShape(12.dp))
                else Modifier
            )
            .clickable(enabled = !actual, onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = evo.sprite,
            contentDescription = "Ver ${evo.nombre}",
            filterQuality = FilterQuality.None,
            modifier = Modifier.size(64.dp)
        )
        Text(
            evo.nombre.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = TextoOscuro,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(titulo, style = MaterialTheme.typography.titleMedium, color = TextoOscuro)
        contenido()
    }
}

@Composable
private fun FilaDato(etiqueta: String, valor: String) {
    Row {
        Text(
            etiqueta,
            style = MaterialTheme.typography.titleSmall,
            color = GrisTexto,
            modifier = Modifier.width(96.dp)
        )
        Text(valor, style = MaterialTheme.typography.titleSmall, color = TextoOscuro)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrupoTipos(titulo: String, tipos: List<Pair<String, String?>>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(titulo, style = MaterialTheme.typography.labelLarge, color = GrisTexto)
        if (tipos.isEmpty()) {
            Text("NINGUNA", style = MaterialTheme.typography.labelMedium, color = TextoOscuro)
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tipos.forEach { (tipo, factor) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EtiquetaTipo(tipo, compacta = true)
                        if (factor != null) {
                            Text(
                                factor,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextoOscuro,
                                modifier = Modifier.padding(start = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PokebolaMini(apertura: Float, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val r = size.minDimension / 2
        val c = center
        val grosor = r * 0.14f
        val separacion = apertura * r * 1.3f
        val opacidad = (1f - apertura).coerceIn(0f, 1f)
        val esquina = Offset(c.x - r, c.y - r)
        val diametro = Size(r * 2, r * 2)

        translate(top = separacion) {
            drawArc(Color.White, 0f, 180f, true, esquina, diametro, alpha = opacidad)
            drawArc(NegroPokeball, 0f, 180f, false, esquina, diametro, alpha = opacidad, style = Stroke(grosor))
        }
        translate(top = -separacion) {
            drawArc(RojoPokedex, 180f, 180f, true, esquina, diametro, alpha = opacidad)
            drawArc(NegroPokeball, 180f, 180f, false, esquina, diametro, alpha = opacidad, style = Stroke(grosor))
            drawRect(
                NegroPokeball,
                topLeft = Offset(c.x - r, c.y - grosor / 2),
                size = Size(r * 2, grosor),
                alpha = opacidad
            )
            drawCircle(NegroPokeball, radius = r * 0.32f, center = c, alpha = opacidad)
            drawCircle(Color.White, radius = r * 0.2f, center = c, alpha = opacidad)
        }
    }
}

@Composable
private fun FondoPokeball(colorSuperior: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val grosor = 10.dp.toPx()
        val radio = size.minDimension / 2 - grosor / 2
        val centro = center
        val tamanoArco = Size(radio * 2, radio * 2)
        val esquina = Offset(centro.x - radio, centro.y - radio)

        drawCircle(Color.White, radius = radio, center = centro)
        drawArc(
            color = colorSuperior.copy(alpha = 0.45f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = esquina,
            size = tamanoArco
        )
        drawLine(
            color = Color(0xFFBDBDBD),
            start = Offset(centro.x - radio, centro.y),
            end = Offset(centro.x + radio, centro.y),
            strokeWidth = grosor * 0.6f
        )
        drawCircle(Color.White, radius = radio * 0.22f, center = centro)
        drawCircle(Color(0xFFBDBDBD), radius = radio * 0.22f, center = centro, style = Stroke(grosor * 0.6f))
        drawCircle(Color(0xFF9E9E9E), radius = radio, center = centro, style = Stroke(grosor))
    }
}

@Composable
private fun ColumnScope.Centro(contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .weight(1f)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        content = contenido
    )
}

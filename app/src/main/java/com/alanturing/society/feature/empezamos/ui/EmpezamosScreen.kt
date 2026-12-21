package com.alanturing.society.feature.empezamos.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.alanturing.society.R
import com.alanturing.society.feature.empezamos.model.Local
import com.alanturing.society.feature.empezamos.ui.component.BuscadorLocales
import com.alanturing.society.feature.empezamos.ui.component.ConfirmPlaceDialog
import com.alanturing.society.feature.empezamos.ui.component.LocalCard
import com.alanturing.society.ui.component.Aviso
import com.alanturing.society.ui.component.BotonRedondo
import com.alanturing.society.ui.component.EstadoOcupado
import com.alanturing.society.ui.component.PreguntaConEnlace
import com.alanturing.society.ui.theme.Capa
import com.alanturing.society.ui.theme.CelesteMapa
import com.alanturing.society.ui.theme.DynaPuff
import com.alanturing.society.ui.theme.Fondo
import com.alanturing.society.ui.theme.Nunito
import com.alanturing.society.ui.theme.Superficie
import com.alanturing.society.ui.theme.TextoClaro
import com.alanturing.society.ui.theme.TextoParrafo
import com.alanturing.society.ui.theme.TextoTenue
import com.alanturing.society.ui.theme.Tinta
import com.alanturing.society.ui.theme.TituloSeccion

/**
 * Pantalla 02 · Empezamos («Busca tu local»): portada con el mapa, buscador montado
 * sobre su borde y, debajo, según el estado, el mensaje inicial, la carga, el error,
 * «sin resultados» o la lista de locales. «Es mi local» abre el modal M02, que da de
 * alta el local y lleva a 03 · Análisis. «Añádelo a mano» lleva a S02M · Alta manual.
 */
@Composable
fun EmpezamosScreen(
    estado: EmpezamosUiState,
    confirm: ConfirmPlaceState?,
    onBuscar: (String) -> Unit,
    onReintentar: () -> Unit,
    onVerMas: () -> Unit,
    onEsMiLocal: (Local) -> Unit,
    onConfirmarLocal: () -> Unit,
    onCerrarModal: () -> Unit,
    onAltaManual: () -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    var texto by rememberSaveable { mutableStateOf("") }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        val cw = maxWidth / 100
        val alturaTarjeta = (maxHeight * 0.34f).coerceIn(258.dp, 330.dp)
        val abajo = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(bottom = 28.dp + abajo)
        ) {
            item(key = "cabecera") {
                Cabecera(
                    cw = cw,
                    texto = texto,
                    cambioTexto = { texto = it },
                    onBuscar = onBuscar,
                    onVolver = onVolver
                )
                PreguntaConEnlace(
                    pregunta = stringResource(R.string.empezamos_no_aparece),
                    enlace = stringResource(R.string.empezamos_alta_manual),
                    onEnlace = onAltaManual,
                    tamano = 14.sp,
                    modifier = Modifier.padding(top = 6.dp, start = 20.dp, end = 20.dp)
                )
            }

            val margen = Modifier.padding(horizontal = 20.dp)
            when (estado) {
                EmpezamosUiState.Inicial -> item(key = "inicial") {
                    Mensaje(
                        titulo = stringResource(R.string.empezamos_inicial_titulo),
                        texto = stringResource(R.string.empezamos_inicial_texto),
                        conPin = true,
                        modifier = margen.padding(top = 38.dp)
                    )
                }

                EmpezamosUiState.Cargando -> item(key = "cargando") {
                    Cargando(modifier = margen)
                }

                EmpezamosUiState.Error -> item(key = "error") {
                    Aviso(
                        texto = stringResource(R.string.empezamos_error),
                        accion = stringResource(R.string.empezamos_reintentar),
                        onAccion = onReintentar,
                        modifier = margen.padding(top = 14.dp)
                    )
                }

                EmpezamosUiState.Vacio -> item(key = "vacio") {
                    Mensaje(
                        titulo = stringResource(R.string.empezamos_vacio_titulo),
                        texto = stringResource(R.string.empezamos_vacio_texto),
                        conPin = false,
                        modifier = margen.padding(top = 6.dp)
                    )
                }

                is EmpezamosUiState.ConDatos -> {
                    item(key = "resultados") {
                        CabeceraResultados(estado = estado, modifier = margen.padding(top = 22.dp, bottom = 6.dp))
                    }
                    items(estado.locales, key = { it.id }) { local ->
                        LocalCard(
                            local = local,
                            photoUrl = estado.photoUrls[local.id],
                            esMiLocalClick = onEsMiLocal,
                            altura = alturaTarjeta,
                            modifier = margen.padding(bottom = 14.dp)
                        )
                    }
                    item(key = "pie") {
                        PieResultados(estado = estado, onVerMas = onVerMas, modifier = margen)
                    }
                }
            }
        }
    }

    // El modal va por encima de la pantalla, solo mientras haya un local elegido
    confirm?.let {
        ConfirmPlaceDialog(
            estado = it,
            photoUrl = (estado as? EmpezamosUiState.ConDatos)?.photoUrls?.get(it.local.id),
            onConfirmar = onConfirmarLocal,
            onCerrar = onCerrarModal
        )
    }
}

// Portada celeste con el mapa y el buscador apoyado sobre su borde inferior
@Composable
private fun Cabecera(
    cw: Dp,
    texto: String,
    cambioTexto: (String) -> Unit,
    onBuscar: (String) -> Unit,
    onVolver: () -> Unit
) {
    val arriba = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val inicioTitulo = maxOf(cw * 20.3f, arriba + 60.dp)
    val alturaPortada = maxOf(cw * 56.25f, inicioTitulo + cw * 22 + 28.dp)
    // Limita el título al hueco libre del mapa, sin invadir la ilustración.
    val tamanoTitulo = with(LocalDensity.current) {
        minOf((cw * 8.1f).value, (cw * 10).toSp().value).sp
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(alturaPortada)
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(CelesteMapa)
        ) {
            Image(
                painter = painterResource(R.drawable.escena_mapa),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
                modifier = Modifier.fillMaxSize()
            )
            BotonRedondo(
                icono = R.drawable.ic_atras,
                descripcion = stringResource(R.string.empezamos_volver),
                onClick = onVolver,
                fondo = Tinta,
                tamano = 44.dp,
                modifier = Modifier.padding(start = 20.dp, top = arriba + 4.dp)
            )
            Text(
                text = stringResource(R.string.empezamos_titulo),
                modifier = Modifier
                    .padding(start = 20.dp, top = inicioTitulo)
                    .fillMaxWidth(0.49f)
                    .semantics { heading() },
                style = TextStyle(
                    fontFamily = DynaPuff,
                    fontWeight = FontWeight(550),
                    fontSize = tamanoTitulo,
                    lineHeight = 1.02.em,
                    letterSpacing = (-0.02).em,
                    color = Tinta
                )
            )
        }

        BuscadorLocales(
            texto = texto,
            cambioTexto = cambioTexto,
            buscar = onBuscar,
            modifier = Modifier
                .padding(top = alturaPortada - 23.dp, start = 20.dp, end = 20.dp)
                .fillMaxWidth()
        )
    }
}

// Estado inicial (con la chincheta) y «sin resultados»
@Composable
private fun Mensaje(titulo: String, texto: String, conPin: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (conPin) {
            Image(
                painter = painterResource(R.drawable.objeto_pin),
                contentDescription = null,
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .fillMaxWidth(0.61f)
            )
        }
        Text(
            text = titulo,
            style = TituloSeccion,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = texto,
            style = TextoParrafo,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 316.dp).padding(top = 6.dp)
        )
    }
}

// Mientras busca: el texto y tres huecos con brillo donde irán las tarjetas
@Composable
private fun Cargando(modifier: Modifier = Modifier) {
    val brillo = rememberInfiniteTransition(label = "brillo")
    val avance by brillo.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "avance"
    )

    Column(
        modifier = modifier.padding(top = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.empezamos_cargando),
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(600), fontSize = 16.sp, color = TextoClaro)
        )
        listOf(230.dp, 128.dp, 128.dp).forEach { alto ->
            BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(alto)) {
                val ancho = constraints.maxWidth.toFloat()
                val x = (avance * 3f - 1f) * ancho
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Superficie, Capa, Superficie),
                                start = Offset(x - ancho, 0f),
                                end = Offset(x + ancho, constraints.maxHeight.toFloat())
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun CabeceraResultados(estado: EmpezamosUiState.ConDatos, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.empezamos_resultados),
            style = TituloSeccion,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = when {
                estado.loadingMore -> stringResource(R.string.empezamos_fuente_cargando)
                estado.loadMoreFailed -> stringResource(R.string.empezamos_fuente_error)
                else -> stringResource(R.string.empezamos_fuente, estado.locales.size)
            },
            style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(700), fontSize = 13.sp, color = TextoTenue)
        )
    }
}

// Al final de la lista: cargando la página siguiente, el error o el botón para pedirla
@Composable
private fun PieResultados(estado: EmpezamosUiState.ConDatos, onVerMas: () -> Unit, modifier: Modifier = Modifier) {
    when {
        estado.loadingMore -> EstadoOcupado(
            texto = stringResource(R.string.empezamos_cargando_mas),
            modifier = modifier
        )

        estado.hayMasPaginas && estado.loadMoreFailed -> Aviso(
            texto = stringResource(R.string.empezamos_ver_mas_error),
            accion = stringResource(R.string.empezamos_reintentar),
            onAccion = onVerMas,
            modifier = modifier
        )

        estado.hayMasPaginas -> Box(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(CircleShape)
                .background(Capa)
                .clickable(role = Role.Button, onClick = onVerMas),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.empezamos_ver_mas),
                style = TextStyle(fontFamily = Nunito, fontWeight = FontWeight(800), fontSize = 16.sp, color = TextoClaro)
            )
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun EmpezamosInicialPreview() {
    EmpezamosScreen(
        estado = EmpezamosUiState.Inicial,
        confirm = null,
        onBuscar = {},
        onReintentar = {},
        onVerMas = {},
        onEsMiLocal = {},
        onConfirmarLocal = {},
        onCerrarModal = {},
        onAltaManual = {},
        onVolver = {}
    )
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun EmpezamosCargandoPreview() {
    EmpezamosScreen(
        estado = EmpezamosUiState.Cargando,
        confirm = null,
        onBuscar = {},
        onReintentar = {},
        onVerMas = {},
        onEsMiLocal = {},
        onConfirmarLocal = {},
        onCerrarModal = {},
        onAltaManual = {},
        onVolver = {}
    )
}

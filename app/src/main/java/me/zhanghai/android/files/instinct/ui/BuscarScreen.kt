package me.zhanghai.android.files.instinct.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun BuscarScreen(
    estado: EstadoBuscarUi,
    onCambiarConsulta: (String) -> Unit,
    onCambiarFoco: (Boolean) -> Unit,
    onSeleccionarChip: (ChipAmbitoBusqueda) -> Unit,
    onBuscar: (String) -> Unit,
    onLimpiarNuevaBusqueda: () -> Unit,
    onSeleccionarBusquedaReciente: (String) -> Unit,
    onAbrirResultado: (ResultadoBusquedaUi) -> Unit,
    modifier: Modifier = Modifier,
    colores: ColoresAppleFiles = if (isSystemInDarkTheme()) EstilosExplorar.Oscuro else EstilosExplorar.Claro
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val chipActivo = remember(estado.chipsAmbito, estado.chipActivoId) {
        estado.chipsAmbito.firstOrNull { it.id == estado.chipActivoId }
    }

    val resultadosFiltrados = remember(
        estado.resultados,
        estado.consulta,
        chipActivo,
        estado.verMasResultados
    ) {
        PuenteMaterialFilesBuscar.filtrarResultados(
            origen = estado.resultados,
            consulta = estado.consulta,
            chipActivo = chipActivo,
            limiteInicial = 12,
            expandido = estado.verMasResultados
        )
    }

    val ejecutarBuscar: () -> Unit = {
        keyboardController?.hide()
        focusManager.clearFocus()
        onBuscar(estado.consulta)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colores.fondo)
    ) {
        // Campo de búsqueda arriba + botón Buscar para ocultar teclado y ver más resultados
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = EstilosExplorar.Geometria.espacioHorizontal,
                    end = EstilosExplorar.Geometria.espacioHorizontal,
                    top = 12.dp,
                    bottom = 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(EstilosExplorar.FormaCampo)
                    .background(colores.superficie)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextoBuscar("⌕", colores.textoSecundario, EstilosExplorar.Tipografia.filaTitulo)
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (estado.consulta.isEmpty()) {
                            TextoBuscar(
                                text = "Buscar",
                                color = colores.textoSecundario,
                                style = EstilosExplorar.Tipografia.filaTitulo
                            )
                        }
                        BasicTextField(
                            value = estado.consulta,
                            onValueChange = onCambiarConsulta,
                            singleLine = true,
                            textStyle = EstilosExplorar.Tipografia.filaTitulo.copy(color = colores.textoPrincipal),
                            cursorBrush = SolidColor(colores.acento),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { ejecutarBuscar() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .onFocusChanged { state ->
                                    onCambiarFoco(state.isFocused)
                                    if (state.isFocused) {
                                        keyboardController?.show()
                                    }
                                }
                        )
                    }
                    if (estado.consulta.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .semantics { contentDescription = "Borrar búsqueda" }
                                .clickable {
                                    onLimpiarNuevaBusqueda()
                                    focusRequester.requestFocus()
                                    keyboardController?.show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            TextoBuscar("✕", colores.textoSecundario, EstilosExplorar.Tipografia.filaDetalle)
                        }
                    }
                }
            }

            if (estado.campoEnfocado || estado.consulta.isNotEmpty() || estado.tecladoVisible) {
                Spacer(modifier = Modifier.width(10.dp))
                TextoBuscar(
                    text = "Buscar",
                    color = colores.acento,
                    style = EstilosExplorar.Tipografia.accion,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = ejecutarBuscar)
                        .padding(horizontal = 6.dp, vertical = 8.dp)
                )
            }
        }

        // Chips de ámbito debajo al tocar/enfocar el campo (Recientes, ubicación actual, etiquetas)
        if (estado.campoEnfocado || estado.tecladoVisible || estado.consulta.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = EstilosExplorar.Geometria.espacioHorizontal),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(estado.chipsAmbito, key = { it.id }) { chip ->
                    val seleccionado = chip.id == estado.chipActivoId
                    ChipAmbitoItem(
                        chip = chip,
                        seleccionado = seleccionado,
                        colores = colores,
                        onClick = { onSeleccionarChip(chip) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        DivisorBuscar(colores.separador)

        if (estado.consulta.isBlank()) {
            EstadoVacioBuscar(
                recientes = estado.busquedasRecientes,
                colores = colores,
                onSeleccionarReciente = { termino ->
                    onSeleccionarBusquedaReciente(termino)
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                items(resultadosFiltrados, key = { it.id }) { resultado ->
                    FilaResultadoBusqueda(
                        resultado = resultado,
                        colores = colores,
                        onClick = { onAbrirResultado(resultado) }
                    )
                    DivisorBuscar(colores.separador, inicio = 72.dp)
                }

                if (!estado.verMasResultados && estado.resultados.size > resultadosFiltrados.size) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onBuscar(estado.consulta) }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            TextoBuscar(
                                text = "Ver más resultados",
                                color = colores.acento,
                                style = EstilosExplorar.Tipografia.accion
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChipAmbitoItem(
    chip: ChipAmbitoBusqueda,
    seleccionado: Boolean,
    colores: ColoresAppleFiles,
    onClick: () -> Unit
) {
    val colorEtiqueta = chip.colorHex?.let {
        runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull()
    }
    val fondo = if (seleccionado) colores.acento else colores.superficie
    val textoColor = if (seleccionado) Color.White else colores.textoPrincipal

    Row(
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(fondo)
            .border(
                width = 0.5.dp,
                color = if (seleccionado) colores.acento else colores.separador,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (colorEtiqueta != null) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (seleccionado) Color.White else colorEtiqueta)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        TextoBuscar(
            text = chip.titulo,
            color = textoColor,
            style = EstilosExplorar.Tipografia.filaDetalle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EstadoVacioBuscar(
    recientes: List<String>,
    colores: ColoresAppleFiles,
    onSeleccionarReciente: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = EstilosExplorar.Geometria.espacioHorizontal, vertical = 20.dp)
    ) {
        TextoBuscar(
            text = "Buscar en Archivos",
            color = colores.textoPrincipal,
            style = EstilosExplorar.Tipografia.tituloPantalla
        )
        Spacer(modifier = Modifier.height(4.dp))
        TextoBuscar(
            text = "Busca por nombre, ubicación o etiqueta.",
            color = colores.textoSecundario,
            style = EstilosExplorar.Tipografia.filaDetalle
        )

        if (recientes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            TextoBuscar(
                text = "Búsquedas recientes",
                color = colores.textoSecundario,
                style = EstilosExplorar.Tipografia.cabeceraSeccion
            )
            Spacer(modifier = Modifier.height(8.dp))
            recientes.forEach { termino ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(EstilosExplorar.FormaFila)
                        .clickable { onSeleccionarReciente(termino) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextoBuscar("↺", colores.textoSecundario, EstilosExplorar.Tipografia.filaTitulo)
                    Spacer(modifier = Modifier.width(12.dp))
                    TextoBuscar(
                        text = termino,
                        color = colores.textoPrincipal,
                        style = EstilosExplorar.Tipografia.filaTitulo,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                DivisorBuscar(colores.separador, inicio = 28.dp)
            }
        }
    }
}

@Composable
private fun FilaResultadoBusqueda(
    resultado: ResultadoBusquedaUi,
    colores: ColoresAppleFiles,
    onClick: () -> Unit
) {
    val tinte = resultado.colorHex?.let {
        runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull()
    } ?: colores.acento

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = EstilosExplorar.Geometria.espacioHorizontal, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colores.superficie),
            contentAlignment = Alignment.Center
        ) {
            val simbolo = when {
                resultado.esCarpeta -> "📁"
                resultado.esVideo -> "🎬"
                resultado.esComprimido -> "🗜"
                resultado.extension.equals("pdf", true) -> "📄"
                else -> "📎"
            }
            TextoBuscar(simbolo, tinte, EstilosExplorar.Tipografia.tituloPantalla)
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            TextoBuscar(
                text = resultado.nombre,
                color = colores.textoPrincipal,
                style = EstilosExplorar.Tipografia.filaTitulo,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            TextoBuscar(
                text = resultado.rutaVisible,
                color = colores.textoSecundario,
                style = EstilosExplorar.Tipografia.filaDetalle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (resultado.detalle.isNotBlank()) {
                TextoBuscar(
                    text = resultado.detalle,
                    color = colores.textoSecundario,
                    style = EstilosExplorar.Tipografia.filaDetalle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DivisorBuscar(color: Color, inicio: Dp = 0.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = inicio)
            .height(0.5.dp)
            .background(color)
    )
}

@Composable
private fun TextoBuscar(
    text: String,
    color: Color,
    style: TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    BasicText(
        text = text,
        color = { color },
        style = style,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun BuscarScreenPreview() {
    var estado by remember { mutableStateOf(datosPruebaBuscarPreview()) }
    BuscarScreen(
        estado = estado,
        onCambiarConsulta = { estado = estado.copy(consulta = it, verMasResultados = false) },
        onCambiarFoco = { estado = estado.copy(campoEnfocado = it, tecladoVisible = it) },
        onSeleccionarChip = { chip -> estado = estado.copy(chipActivoId = chip.id) },
        onBuscar = { estado = estado.copy(tecladoVisible = false, verMasResultados = true) },
        onLimpiarNuevaBusqueda = {
            estado = estado.copy(
                consulta = "",
                verMasResultados = false,
                campoEnfocado = true,
                tecladoVisible = true
            )
        },
        onSeleccionarBusquedaReciente = { termino ->
            estado = estado.copy(consulta = termino, verMasResultados = false)
        },
        onAbrirResultado = {}
    )
}

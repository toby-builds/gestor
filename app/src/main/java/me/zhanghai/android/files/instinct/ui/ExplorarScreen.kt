package me.zhanghai.android.files.instinct.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun ExplorarScreen(
    estado: EstadoExplorarUi,
    onAbrirBarraLateral: () -> Unit,
    onCerrarBarraLateral: () -> Unit,
    onCambiarModoEdicionBarra: (Boolean) -> Unit,
    onSeleccionarElementoBarra: (ElementoBarraLateral) -> Unit,
    onMoverFavorito: (desde: Int, hasta: Int) -> Unit,
    onOcultarUbicacion: (String) -> Unit,
    onCambiarBusqueda: (String) -> Unit,
    onAbrirMenuMas: (Boolean) -> Unit,
    onCambiarModoVista: (ModoVistaExplorar) -> Unit,
    onAbrirElemento: (ElementoExplorar) -> Unit,
    onMantenerElemento: (ElementoExplorar) -> Unit,
    modifier: Modifier = Modifier,
    colores: ColoresAppleFiles = if (isSystemInDarkTheme()) EstilosExplorar.Oscuro else EstilosExplorar.Claro
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colores.fondo)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CabeceraExplorar(
                titulo = estado.tituloPantalla,
                consulta = estado.consultaBusqueda,
                menuMasAbierto = estado.menuMasAbierto,
                modoVista = estado.modoVista,
                colores = colores,
                onAbrirBarraLateral = onAbrirBarraLateral,
                onCambiarBusqueda = onCambiarBusqueda,
                onAbrirMenuMas = onAbrirMenuMas,
                onEditarBarraLateral = {
                    onAbrirMenuMas(false)
                    onCambiarModoEdicionBarra(true)
                    onAbrirBarraLateral()
                },
                onCambiarModoVista = { modo ->
                    onCambiarModoVista(modo)
                    onAbrirMenuMas(false)
                }
            )

            HorizontalDivisor(colores.separador)

            when (estado.modoVista) {
                ModoVistaExplorar.LISTA -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(estado.elementos, key = { it.id }) { item ->
                            FilaListaExplorar(
                                item = item,
                                colores = colores,
                                onClick = { onAbrirElemento(item) },
                                onLongClick = { onMantenerElemento(item) }
                            )
                            HorizontalDivisor(colores.separador, startIndent = 72.dp)
                        }
                    }
                }

                ModoVistaExplorar.ICONOS -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 104.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(estado.elementos, key = { it.id }) { item ->
                            CeldaIconoExplorar(
                                item = item,
                                colores = colores,
                                onClick = { onAbrirElemento(item) },
                                onLongClick = { onMantenerElemento(item) }
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = estado.barraLateralAbierta,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .clickable(onClick = onCerrarBarraLateral)
            )
        }

        AnimatedVisibility(
            visible = estado.barraLateralAbierta,
            enter = slideInHorizontally(initialOffsetX = { -it }),
            exit = slideOutHorizontally(targetOffsetX = { -it }),
            modifier = Modifier.fillMaxHeight()
        ) {
            BarraLateralExplorar(
                estado = estado,
                colores = colores,
                onCerrar = onCerrarBarraLateral,
                onToggleEditar = { onCambiarModoEdicionBarra(!estado.editandoBarraLateral) },
                onSeleccionar = { elemento ->
                    onSeleccionarElementoBarra(elemento)
                    if (!estado.editandoBarraLateral) onCerrarBarraLateral()
                },
                onMoverFavorito = onMoverFavorito,
                onOcultarUbicacion = onOcultarUbicacion
            )
        }
    }
}

@Composable
private fun CabeceraExplorar(
    titulo: String,
    consulta: String,
    menuMasAbierto: Boolean,
    modoVista: ModoVistaExplorar,
    colores: ColoresAppleFiles,
    onAbrirBarraLateral: () -> Unit,
    onCambiarBusqueda: (String) -> Unit,
    onAbrirMenuMas: (Boolean) -> Unit,
    onEditarBarraLateral: () -> Unit,
    onCambiarModoVista: (ModoVistaExplorar) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colores.fondo)
            .padding(horizontal = EstilosExplorar.Geometria.espacioHorizontal, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .semantics { contentDescription = "Abrir barra lateral" }
                    .clickable(onClick = onAbrirBarraLateral),
                contentAlignment = Alignment.Center
            ) {
                TextSimple("☰", colores.acento, EstilosExplorar.Tipografia.tituloPantalla)
            }

            Spacer(modifier = Modifier.width(8.dp))

            TextSimple(
                text = titulo,
                color = colores.textoPrincipal,
                style = EstilosExplorar.Tipografia.tituloPantalla,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Box {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .semantics { contentDescription = "Más opciones" }
                        .clickable { onAbrirMenuMas(!menuMasAbierto) },
                    contentAlignment = Alignment.Center
                ) {
                    TextSimple("⋯", colores.acento, EstilosExplorar.Tipografia.tituloPantalla)
                }

                if (menuMasAbierto) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 40.dp)
                            .width(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colores.superficie)
                            .border(0.5.dp, colores.separador, RoundedCornerShape(12.dp))
                            .padding(vertical = 6.dp)
                    ) {
                        FilaMenuExplorar(
                            texto = "Editar barra lateral",
                            colores = colores,
                            onClick = onEditarBarraLateral
                        )
                        HorizontalDivisor(colores.separador)
                        FilaMenuExplorar(
                            texto = if (modoVista == ModoVistaExplorar.LISTA) "✓ Lista" else "Lista",
                            colores = colores,
                            onClick = { onCambiarModoVista(ModoVistaExplorar.LISTA) }
                        )
                        FilaMenuExplorar(
                            texto = if (modoVista == ModoVistaExplorar.ICONOS) "✓ Iconos" else "Iconos",
                            colores = colores,
                            onClick = { onCambiarModoVista(ModoVistaExplorar.ICONOS) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(EstilosExplorar.FormaCampo)
                .background(colores.superficie)
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextSimple("⌕", colores.textoSecundario, EstilosExplorar.Tipografia.filaTitulo)
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (consulta.isEmpty()) {
                        TextSimple("Buscar", colores.textoSecundario, EstilosExplorar.Tipografia.filaTitulo)
                    }
                    BasicTextField(
                        value = consulta,
                        onValueChange = onCambiarBusqueda,
                        singleLine = true,
                        textStyle = EstilosExplorar.Tipografia.filaTitulo.copy(color = colores.textoPrincipal),
                        cursorBrush = SolidColor(colores.acento),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (consulta.isNotEmpty()) {
                    TextSimple(
                        text = "✕",
                        color = colores.textoSecundario,
                        style = EstilosExplorar.Tipografia.accion,
                        modifier = Modifier
                            .semantics { contentDescription = "Borrar búsqueda" }
                            .clickable { onCambiarBusqueda("") }
                    )
                }
            }
        }
    }
}

@Composable
private fun BarraLateralExplorar(
    estado: EstadoExplorarUi,
    colores: ColoresAppleFiles,
    onCerrar: () -> Unit,
    onToggleEditar: () -> Unit,
    onSeleccionar: (ElementoBarraLateral) -> Unit,
    onMoverFavorito: (desde: Int, hasta: Int) -> Unit,
    onOcultarUbicacion: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .width(304.dp)
            .fillMaxHeight()
            .background(colores.barraLateral)
            .clickable(enabled = false, onClick = {}),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextSimple(
                    text = "Explorar",
                    color = colores.textoPrincipal,
                    style = EstilosExplorar.Tipografia.tituloPantalla,
                    modifier = Modifier.weight(1f)
                )
                TextSimple(
                    text = if (estado.editandoBarraLateral) "Listo" else "Editar",
                    color = colores.acento,
                    style = EstilosExplorar.Tipografia.accion,
                    modifier = Modifier.clickable(onClick = onToggleEditar)
                )
                Spacer(modifier = Modifier.width(12.dp))
                TextSimple(
                    text = "✕",
                    color = colores.textoSecundario,
                    style = EstilosExplorar.Tipografia.accion,
                    modifier = Modifier.clickable(onClick = onCerrar)
                )
            }
        }

        // 1. Favoritos
        item { CabeceraSeccionLateral("Favoritos", colores) }
        items(estado.favoritos.size, key = { "fav_${estado.favoritos[it].id}" }) { idx ->
            val fav = estado.favoritos[idx]
            FilaLateral(
                elemento = fav,
                activo = estado.ubicacionActivaId == fav.id,
                editando = estado.editandoBarraLateral,
                colores = colores,
                onClick = { onSeleccionar(fav) },
                onSubir = if (idx > 0) { { onMoverFavorito(idx, idx - 1) } } else null,
                onOcultar = null
            )
        }

        // 2. Ubicaciones
        item { CabeceraSeccionLateral("Ubicaciones", colores) }
        items(estado.ubicaciones, key = { "ub_${it.id}" }) { ub ->
            FilaLateral(
                elemento = ub,
                activo = estado.ubicacionActivaId == ub.id,
                editando = estado.editandoBarraLateral,
                colores = colores,
                onClick = { onSeleccionar(ub) },
                onSubir = null,
                onOcultar = { onOcultarUbicacion(ub.id) }
            )
        }

        // 3. Etiquetas
        item { CabeceraSeccionLateral("Etiquetas", colores) }
        items(estado.etiquetas, key = { "tag_${it.id}" }) { tag ->
            FilaLateral(
                elemento = tag,
                activo = estado.ubicacionActivaId == tag.id,
                editando = false,
                colores = colores,
                onClick = { onSeleccionar(tag) },
                onSubir = null,
                onOcultar = null
            )
        }

        // 4. Entrada propia: Instinct (debajo de Etiquetas)
        item {
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivisor(colores.separador, startIndent = 16.dp)
            FilaLateral(
                elemento = estado.instinct,
                activo = estado.ubicacionActivaId == estado.instinct.id,
                editando = false,
                colores = colores,
                onClick = { onSeleccionar(estado.instinct) },
                onSubir = null,
                onOcultar = null
            )
        }

        // 5. Recientemente eliminados
        item {
            HorizontalDivisor(colores.separador, startIndent = 16.dp)
            FilaLateral(
                elemento = estado.recientementeEliminados,
                activo = estado.ubicacionActivaId == estado.recientementeEliminados.id,
                editando = false,
                colores = colores,
                onClick = { onSeleccionar(estado.recientementeEliminados) },
                onSubir = null,
                onOcultar = null
            )
        }
    }
}

@Composable
private fun CabeceraSeccionLateral(titulo: String, colores: ColoresAppleFiles) {
    TextSimple(
        text = titulo,
        color = colores.textoSecundario,
        style = EstilosExplorar.Tipografia.cabeceraSeccion,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp)
    )
}

@Composable
private fun FilaLateral(
    elemento: ElementoBarraLateral,
    activo: Boolean,
    editando: Boolean,
    colores: ColoresAppleFiles,
    onClick: () -> Unit,
    onSubir: (() -> Unit)?,
    onOcultar: (() -> Unit)?
) {
    val fondo = if (activo) colores.seleccion else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(EstilosExplorar.FormaFila)
            .background(fondo)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IndicadorLateral(elemento = elemento, colores = colores)
        Spacer(modifier = Modifier.width(12.dp))
        TextSimple(
            text = elemento.titulo,
            color = if (activo) colores.acento else colores.textoPrincipal,
            style = EstilosExplorar.Tipografia.filaTitulo,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (editando && onSubir != null) {
            TextSimple(
                text = "↑",
                color = colores.acento,
                style = EstilosExplorar.Tipografia.accion,
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .clickable(onClick = onSubir)
            )
        }
        if (editando && onOcultar != null) {
            TextSimple(
                text = "−",
                color = colores.peligro,
                style = EstilosExplorar.Tipografia.accion,
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .clickable(onClick = onOcultar)
            )
        }
    }
}

@Composable
private fun IndicadorLateral(elemento: ElementoBarraLateral, colores: ColoresAppleFiles) {
    val colorParseado = elemento.colorHex?.let { hex ->
        runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull()
    }
    when {
        elemento.esEtiqueta -> {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(colorParseado ?: colores.acento)
            )
        }
        elemento.esInstinct -> {
            TextSimple("⚡", colores.acento, EstilosExplorar.Tipografia.filaTitulo)
        }
        elemento.esEliminados -> {
            TextSimple("🗑", colores.peligro, EstilosExplorar.Tipografia.filaTitulo)
        }
        elemento.tipoUbicacion == TipoUbicacionExplorar.KOOFR -> {
            TextSimple("☁", colores.acento, EstilosExplorar.Tipografia.filaTitulo)
        }
        elemento.tipoUbicacion in setOf(
            TipoUbicacionExplorar.SERVIDOR_SMB,
            TipoUbicacionExplorar.SERVIDOR_SFTP,
            TipoUbicacionExplorar.SERVIDOR_WEBDAV
        ) -> {
            TextSimple("🖧", colores.acento, EstilosExplorar.Tipografia.filaTitulo)
        }
        else -> {
            TextSimple("📁", colorParseado ?: colores.acento, EstilosExplorar.Tipografia.filaTitulo)
        }
    }
}

@Composable
private fun FilaListaExplorar(
    item: ElementoExplorar,
    colores: ColoresAppleFiles,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(EstilosExplorar.Geometria.altoFilaLista)
            .clickable(onClick = onClick)
            .padding(horizontal = EstilosExplorar.Geometria.espacioHorizontal),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MiniaturaExplorar(item = item, tamano = 40, colores = colores)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            TextSimple(
                text = item.nombre,
                color = colores.textoPrincipal,
                style = EstilosExplorar.Tipografia.filaTitulo,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            TextSimple(
                text = item.detalle,
                color = colores.textoSecundario,
                style = EstilosExplorar.Tipografia.filaDetalle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clickable(onClick = onLongClick),
            contentAlignment = Alignment.Center
        ) {
            TextSimple("⋯", colores.textoSecundario, EstilosExplorar.Tipografia.filaTitulo)
        }
    }
}

@Composable
private fun CeldaIconoExplorar(
    item: ElementoExplorar,
    colores: ColoresAppleFiles,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(EstilosExplorar.FormaFila)
            .clickable(onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.clickable(onClick = onLongClick),
            contentAlignment = Alignment.Center
        ) {
            MiniaturaExplorar(item = item, tamano = 64, colores = colores)
        }
        Spacer(modifier = Modifier.height(6.dp))
        TextSimple(
            text = item.nombre,
            color = colores.textoPrincipal,
            style = EstilosExplorar.Tipografia.filaDetalle,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MiniaturaExplorar(item: ElementoExplorar, tamano: Int, colores: ColoresAppleFiles) {
    val tinte = item.colorHex?.let { runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull() }
        ?: colores.acento
    Box(
        modifier = Modifier
            .size(tamano.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colores.superficie),
        contentAlignment = Alignment.Center
    ) {
        val simbolo = when {
            item.esCarpeta -> item.emoji ?: "📁"
            item.nombre.endsWith(".pdf", true) -> "📄"
            item.nombre.endsWith(".mp4", true) || item.nombre.endsWith(".mkv", true) -> "🎬"
            else -> "📎"
        }
        TextSimple(simbolo, tinte, EstilosExplorar.Tipografia.tituloPantalla)
    }
}

@Composable
private fun FilaMenuExplorar(texto: String, colores: ColoresAppleFiles, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextSimple(texto, colores.textoPrincipal, EstilosExplorar.Tipografia.filaTitulo)
    }
}

@Composable
private fun HorizontalDivisor(color: Color, startIndent: androidx.compose.ui.unit.Dp = 0.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = startIndent)
            .height(0.5.dp)
            .background(color)
    )
}

@Composable
private fun TextSimple(
    text: String,
    color: Color,
    style: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null
) {
    androidx.compose.foundation.text.BasicText(
        text = text,
        color = { color },
        style = style.copy(textAlign = textAlign ?: TextAlign.Start),
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun ExplorarScreenPreview() {
    var estado by remember { mutableStateOf(datosPruebaExplorarPreview().copy(barraLateralAbierta = true)) }
    ExplorarScreen(
        estado = estado,
        onAbrirBarraLateral = { estado = estado.copy(barraLateralAbierta = true) },
        onCerrarBarraLateral = { estado = estado.copy(barraLateralAbierta = false, editandoBarraLateral = false) },
        onCambiarModoEdicionBarra = { estado = estado.copy(editandoBarraLateral = it) },
        onSeleccionarElementoBarra = { el -> estado = estado.copy(tituloPantalla = el.titulo, ubicacionActivaId = el.id) },
        onMoverFavorito = { desde, hasta ->
            val lista = estado.favoritos.toMutableList()
            val item = lista.removeAt(desde)
            lista.add(hasta, item)
            estado = estado.copy(favoritos = lista)
        },
        onOcultarUbicacion = { id ->
            estado = estado.copy(ubicaciones = estado.ubicaciones.filterNot { it.id == id })
        },
        onCambiarBusqueda = { estado = estado.copy(consultaBusqueda = it) },
        onAbrirMenuMas = { estado = estado.copy(menuMasAbierto = it) },
        onCambiarModoVista = { estado = estado.copy(modoVista = it) },
        onAbrirElemento = {},
        onMantenerElemento = {}
    )
}

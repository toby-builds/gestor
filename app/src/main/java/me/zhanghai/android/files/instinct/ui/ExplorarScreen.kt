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
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ExplorarScreen(
    estado: EstadoExplorarUi,
    onVolver: () -> Unit,
    onAbrirSelectorCarpeta: () -> Unit,
    onAbrirBarraLateral: () -> Unit,
    onCerrarBarraLateral: () -> Unit,
    onCambiarModoEdicionBarra: (Boolean) -> Unit,
    onSeleccionarElementoBarra: (ElementoBarraLateral) -> Unit,
    onMoverFavorito: (desde: Int, hasta: Int) -> Unit,
    onOcultarUbicacion: (String) -> Unit,
    onTogglePlegarUbicaciones: () -> Unit,
    onAbrirEtiquetas: () -> Unit,
    onCambiarBusqueda: (String) -> Unit,
    onVozBusqueda: () -> Unit,
    onAbrirMenuMas: (Boolean) -> Unit,
    onCambiarModoVista: (ModoVistaExplorar) -> Unit,
    onSeleccionarPestana: (PestanaRaiz) -> Unit,
    onAbrirElemento: (ElementoExplorar) -> Unit,
    onMantenerElemento: (ElementoExplorar) -> Unit,
    modifier: Modifier = Modifier,
    colores: ColoresAppleFiles = if (isSystemInDarkTheme()) EstilosExplorar.Oscuro else EstilosExplorar.Claro
) {
    val ubicacionesTarjeta = remember(estado.ubicaciones, estado.recientementeEliminados) {
        val base = estado.ubicaciones.filterNot { it.esEliminados }
        base + estado.recientementeEliminados
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colores.fondo)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 104.dp)
        ) {
            // Cabecera: volver izquierda, selector carpeta centro, botón circular "⋯" derecha
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colores.superficie)
                            .semantics { contentDescription = "Volver" }
                            .clickable(onClick = onVolver),
                        contentAlignment = Alignment.Center
                    ) {
                        TextoExplorar("‹", colores.textoPrincipal, EstilosExplorar.Tipografia.tituloPantalla)
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onAbrirSelectorCarpeta)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextoExplorar(
                            text = estado.carpetaActualTitulo,
                            color = colores.textoPrincipal,
                            style = EstilosExplorar.Tipografia.filaTitulo.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        TextoExplorar("⌄", colores.textoSecundario, EstilosExplorar.Tipografia.filaDetalle)
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colores.superficie)
                            .semantics { contentDescription = "Más opciones" }
                            .clickable { onAbrirMenuMas(!estado.menuMasAbierto) },
                        contentAlignment = Alignment.Center
                    ) {
                        TextoExplorar("⋯", colores.textoPrincipal, EstilosExplorar.Tipografia.accion)
                    }
                }
            }

            // Título grande "Explorar" (~34 pt)
            item {
                TextoExplorar(
                    text = estado.tituloPantalla,
                    color = colores.textoPrincipal,
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        lineHeight = 40.sp
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // Buscador suelto bajo el título, con lupa a la izquierda y micrófono a la derecha
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colores.superficie)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextoExplorar("⌕", colores.textoSecundario, EstilosExplorar.Tipografia.filaTitulo)
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (estado.consultaBusqueda.isEmpty()) {
                                TextoExplorar("Buscar", colores.textoSecundario, EstilosExplorar.Tipografia.filaTitulo)
                            }
                            BasicTextField(
                                value = estado.consultaBusqueda,
                                onValueChange = onCambiarBusqueda,
                                singleLine = true,
                                textStyle = EstilosExplorar.Tipografia.filaTitulo.copy(color = colores.textoPrincipal),
                                cursorBrush = SolidColor(colores.acento),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .semantics { contentDescription = "Dictado" }
                                .clickable(onClick = onVozBusqueda),
                            contentAlignment = Alignment.Center
                        ) {
                            TextoExplorar("🎤", colores.textoSecundario, EstilosExplorar.Tipografia.filaDetalle)
                        }
                    }
                }
            }

            // Sección Ubicaciones (plegable + tarjeta blanca redondeada con ">" a la derecha)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onTogglePlegarUbicaciones)
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextoExplorar(
                        text = "Ubicaciones",
                        color = colores.textoSecundario,
                        style = EstilosExplorar.Tipografia.cabeceraSeccion,
                        modifier = Modifier.weight(1f)
                    )
                    TextoExplorar(
                        text = if (estado.ubicacionesPlegadas) "›" else "⌄",
                        color = colores.textoSecundario,
                        style = EstilosExplorar.Tipografia.filaDetalle
                    )
                }

                if (!estado.ubicacionesPlegadas) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colores.fondo)
                            .border(0.5.dp, colores.separador, RoundedCornerShape(14.dp))
                    ) {
                        ubicacionesTarjeta.forEachIndexed { idx, ub ->
                            FilaTarjetaUbicacion(
                                elemento = ub,
                                colores = colores,
                                onClick = { onSeleccionarElementoBarra(ub) }
                            )
                            if (idx < ubicacionesTarjeta.lastIndex) {
                                DivisorExplorar(colores.separador, inicio = 52.dp)
                            }
                        }
                    }
                }
            }

            // Sección Etiquetas con flecha ">" a la derecha
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onAbrirEtiquetas)
                        .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextoExplorar(
                        text = "Etiquetas",
                        color = colores.textoSecundario,
                        style = EstilosExplorar.Tipografia.cabeceraSeccion,
                        modifier = Modifier.weight(1f)
                    )
                    TextoExplorar("›", colores.textoSecundario, EstilosExplorar.Tipografia.filaTitulo)
                }
            }

            // Cuadrícula de 3 columnas (o lista) de elementos de la ubicación activa
            if (estado.elementos.isNotEmpty()) {
                item {
                    when (estado.modoVista) {
                        ModoVistaExplorar.ICONOS -> {
                            val filas = estado.elementos.chunked(3)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                filas.forEach { fila ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        fila.forEach { item ->
                                            CeldaTresColumnas(
                                                item = item,
                                                colores = colores,
                                                modifier = Modifier.weight(1f),
                                                onClick = { onAbrirElemento(item) },
                                                onLongClick = { onMantenerElemento(item) }
                                            )
                                        }
                                        repeat(3 - fila.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        ModoVistaExplorar.LISTA -> {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                estado.elementos.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(56.dp)
                                            .clickable { onAbrirElemento(item) }
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        MiniaturaExplorar(item, 38, colores)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            TextoExplorar(item.nombre, colores.textoPrincipal, EstilosExplorar.Tipografia.filaTitulo)
                                            TextoExplorar(item.detalle, colores.textoSecundario, EstilosExplorar.Tipografia.filaDetalle)
                                        }
                                        TextoExplorar("›", colores.textoSecundario, EstilosExplorar.Tipografia.filaTitulo)
                                    }
                                    DivisorExplorar(colores.separador, inicio = 66.dp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Menú ⋯ con Editar barra lateral y vista
        if (estado.menuMasAbierto) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 56.dp, end = 16.dp)
                    .width(232.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colores.superficie)
                    .border(0.5.dp, colores.separador, RoundedCornerShape(14.dp))
                    .padding(vertical = 6.dp)
            ) {
                FilaMenu("Editar barra lateral", colores) {
                    onAbrirMenuMas(false)
                    onCambiarModoEdicionBarra(true)
                    onAbrirBarraLateral()
                }
                DivisorExplorar(colores.separador)
                FilaMenu(
                    text = if (estado.modoVista == ModoVistaExplorar.ICONOS) "✓ Iconos" else "Iconos",
                    colores = colores
                ) {
                    onCambiarModoVista(ModoVistaExplorar.ICONOS)
                    onAbrirMenuMas(false)
                }
                FilaMenu(
                    text = if (estado.modoVista == ModoVistaExplorar.LISTA) "✓ Lista" else "Lista",
                    colores = colores
                ) {
                    onCambiarModoVista(ModoVistaExplorar.LISTA)
                    onAbrirMenuMas(false)
                }
            }
        }

        // Barra de pestañas flotante (píldora abajo: Recientes, Compartidos, Explorar)
        BarraPestanasFlotante(
            activa = estado.pestanaActiva,
            colores = colores,
            onSeleccionar = onSeleccionarPestana,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 14.dp)
        )

        // Cajón lateral de edición/acceso (incluye Instinct debajo de Etiquetas según el mapa)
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
            BarraLateralGestor(
                estado = estado,
                colores = colores,
                onCerrar = onCerrarBarraLateral,
                onToggleEditar = { onCambiarModoEdicionBarra(!estado.editandoBarraLateral) },
                onSeleccionar = {
                    onSeleccionarElementoBarra(it)
                    if (!estado.editandoBarraLateral) onCerrarBarraLateral()
                },
                onMoverFavorito = onMoverFavorito,
                onOcultarUbicacion = onOcultarUbicacion
            )
        }
    }
}

@Composable
private fun FilaTarjetaUbicacion(
    elemento: ElementoBarraLateral,
    colores: ColoresAppleFiles,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val icono = when (elemento.tipoUbicacion) {
            TipoUbicacionExplorar.EN_MI_IPHONE -> "📱"
            TipoUbicacionExplorar.ALMACENAMIENTO_GESTOR -> "☁"
            TipoUbicacionExplorar.RECIENTEMENTE_ELIMINADOS -> "🗑"
            TipoUbicacionExplorar.KOOFR -> "☁"
            TipoUbicacionExplorar.SERVIDOR_SMB,
            TipoUbicacionExplorar.SERVIDOR_SFTP,
            TipoUbicacionExplorar.SERVIDOR_WEBDAV -> "🖥"
            else -> "📁"
        }
        TextoExplorar(icono, colores.acento, EstilosExplorar.Tipografia.filaTitulo)
        Spacer(modifier = Modifier.width(12.dp))
        TextoExplorar(
            text = elemento.titulo,
            color = colores.textoPrincipal,
            style = EstilosExplorar.Tipografia.filaTitulo,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        TextoExplorar("›", colores.textoSecundario, EstilosExplorar.Tipografia.filaTitulo)
    }
}

@Composable
private fun CeldaTresColumnas(
    item: ElementoExplorar,
    colores: ColoresAppleFiles,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MiniaturaExplorar(item = item, tamano = 64, colores = colores)
        Spacer(modifier = Modifier.height(6.dp))
        TextoExplorar(
            text = item.nombre,
            color = colores.textoPrincipal,
            style = EstilosExplorar.Tipografia.filaDetalle.copy(fontWeight = FontWeight.Medium),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        val sub = if (item.esCarpeta) {
            "${item.conteoElementos ?: 0} elementos"
        } else {
            listOfNotNull(
                item.fechaCorta.ifBlank { null },
                item.pesoCorto.ifBlank { null }
            ).joinToString("\n").ifBlank { item.detalle }
        }
        TextoExplorar(
            text = sub,
            color = colores.textoSecundario,
            style = EstilosExplorar.Tipografia.filaDetalle,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MiniaturaExplorar(item: ElementoExplorar, tamano: Int, colores: ColoresAppleFiles) {
    if (item.esCarpeta) {
        Box(
            modifier = Modifier
                .width(tamano.dp)
                .height((tamano * 0.81f).dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colores.acento),
            contentAlignment = Alignment.Center
        ) {
            TextoExplorar(item.emoji ?: "📁", Color.White, EstilosExplorar.Tipografia.tituloPantalla)
        }
    } else {
        Box(
            modifier = Modifier
                .size(tamano.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colores.superficie)
                .border(0.5.dp, colores.separador, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            val simbolo = when {
                item.nombre.endsWith(".pdf", true) -> "📄"
                item.nombre.endsWith(".mp4", true) || item.nombre.endsWith(".mkv", true) -> "🎬"
                else -> "📎"
            }
            TextoExplorar(simbolo, colores.textoPrincipal, EstilosExplorar.Tipografia.tituloPantalla)
        }
    }
}

@Composable
private fun BarraPestanasFlotante(
    activa: PestanaRaiz,
    colores: ColoresAppleFiles,
    onSeleccionar: (PestanaRaiz) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(colores.fondo)
            .border(0.5.dp, colores.separador, RoundedCornerShape(28.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PestanaRaiz.entries.forEach { pestana ->
            val esActiva = pestana == activa
            val icono = when (pestana) {
                PestanaRaiz.RECIENTES -> "🕒"
                PestanaRaiz.COMPARTIDOS -> "👥"
                PestanaRaiz.EXPLORAR -> "📁"
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (esActiva) colores.seleccion else Color.Transparent)
                    .clickable { onSeleccionar(pestana) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TextoExplorar(
                    text = icono,
                    color = if (esActiva) colores.acento else colores.textoSecundario,
                    style = EstilosExplorar.Tipografia.filaTitulo
                )
                Spacer(modifier = Modifier.height(2.dp))
                TextoExplorar(
                    text = pestana.etiqueta,
                    color = if (esActiva) colores.acento else colores.textoSecundario,
                    style = EstilosExplorar.Tipografia.filaDetalle.copy(
                        fontWeight = if (esActiva) FontWeight.SemiBold else FontWeight.Normal
                    )
                )
            }
        }
    }
}

@Composable
private fun BarraLateralGestor(
    estado: EstadoExplorarUi,
    colores: ColoresAppleFiles,
    onCerrar: () -> Unit,
    onToggleEditar: () -> Unit,
    onSeleccionar: (ElementoBarraLateral) -> Unit,
    onMoverFavorito: (Int, Int) -> Unit,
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
                TextoExplorar("Explorar", colores.textoPrincipal, EstilosExplorar.Tipografia.tituloPantalla, Modifier.weight(1f))
                TextoExplorar(
                    text = if (estado.editandoBarraLateral) "Listo" else "Editar",
                    color = colores.acento,
                    style = EstilosExplorar.Tipografia.accion,
                    modifier = Modifier.clickable(onClick = onToggleEditar)
                )
                Spacer(modifier = Modifier.width(12.dp))
                TextoExplorar("✕", colores.textoSecundario, EstilosExplorar.Tipografia.accion, Modifier.clickable(onClick = onCerrar))
            }
        }
        item { TextoExplorar("Favoritos", colores.textoSecundario, EstilosExplorar.Tipografia.cabeceraSeccion, Modifier.padding(16.dp, 12.dp, 16.dp, 4.dp)) }
        items(estado.favoritos.size, key = { "f_${estado.favoritos[it].id}" }) { idx ->
            val fav = estado.favoritos[idx]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSeleccionar(fav) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextoExplorar(fav.titulo, colores.textoPrincipal, EstilosExplorar.Tipografia.filaTitulo, Modifier.weight(1f))
                if (estado.editandoBarraLateral && idx > 0) {
                    TextoExplorar("↑", colores.acento, EstilosExplorar.Tipografia.accion, Modifier.clickable { onMoverFavorito(idx, idx - 1) })
                }
            }
        }
        item { TextoExplorar("Ubicaciones", colores.textoSecundario, EstilosExplorar.Tipografia.cabeceraSeccion, Modifier.padding(16.dp, 12.dp, 16.dp, 4.dp)) }
        items(estado.ubicaciones, key = { "u_${it.id}" }) { ub ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSeleccionar(ub) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextoExplorar(ub.titulo, colores.textoPrincipal, EstilosExplorar.Tipografia.filaTitulo, Modifier.weight(1f))
                if (estado.editandoBarraLateral && !ub.esEliminados) {
                    TextoExplorar("−", colores.peligro, EstilosExplorar.Tipografia.accion, Modifier.clickable { onOcultarUbicacion(ub.id) })
                }
            }
        }
        item { TextoExplorar("Etiquetas", colores.textoSecundario, EstilosExplorar.Tipografia.cabeceraSeccion, Modifier.padding(16.dp, 12.dp, 16.dp, 4.dp)) }
        items(estado.etiquetas, key = { "t_${it.id}" }) { tag ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSeleccionar(tag) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextoExplorar(tag.titulo, colores.textoPrincipal, EstilosExplorar.Tipografia.filaTitulo)
            }
        }
        item {
            DivisorExplorar(colores.separador, inicio = 16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSeleccionar(estado.instinct) }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                TextoExplorar("⚡  Instinct", colores.acento, EstilosExplorar.Tipografia.filaTitulo)
            }
        }
    }
}

@Composable
private fun FilaMenu(text: String, colores: ColoresAppleFiles, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        TextoExplorar(text, colores.textoPrincipal, EstilosExplorar.Tipografia.filaTitulo)
    }
}

@Composable
private fun DivisorExplorar(color: Color, inicio: Dp = 0.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = inicio)
            .height(0.5.dp)
            .background(color)
    )
}

@Composable
private fun TextoExplorar(
    text: String,
    color: Color,
    style: TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null
) {
    BasicText(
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
    var estado by remember { mutableStateOf(datosPruebaExplorarPreview()) }
    ExplorarScreen(
        estado = estado,
        onVolver = {},
        onAbrirSelectorCarpeta = {},
        onAbrirBarraLateral = { estado = estado.copy(barraLateralAbierta = true) },
        onCerrarBarraLateral = { estado = estado.copy(barraLateralAbierta = false, editandoBarraLateral = false) },
        onCambiarModoEdicionBarra = { estado = estado.copy(editandoBarraLateral = it) },
        onSeleccionarElementoBarra = { estado = estado.copy(carpetaActualTitulo = it.titulo, ubicacionActivaId = it.id) },
        onMoverFavorito = { d, h ->
            val l = estado.favoritos.toMutableList()
            l.add(h, l.removeAt(d))
            estado = estado.copy(favoritos = l)
        },
        onOcultarUbicacion = { id -> estado = estado.copy(ubicaciones = estado.ubicaciones.filterNot { it.id == id }) },
        onTogglePlegarUbicaciones = { estado = estado.copy(ubicacionesPlegadas = !estado.ubicacionesPlegadas) },
        onAbrirEtiquetas = {},
        onCambiarBusqueda = { estado = estado.copy(consultaBusqueda = it) },
        onVozBusqueda = {},
        onAbrirMenuMas = { estado = estado.copy(menuMasAbierto = it) },
        onCambiarModoVista = { estado = estado.copy(modoVista = it) },
        onSeleccionarPestana = { estado = estado.copy(pestanaActiva = it) },
        onAbrirElemento = {},
        onMantenerElemento = {}
    )
}

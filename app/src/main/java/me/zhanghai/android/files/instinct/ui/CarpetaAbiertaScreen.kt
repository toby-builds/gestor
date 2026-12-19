package me.zhanghai.android.files.instinct.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CarpetaAbiertaScreen(
    estado: EstadoCarpetaAbiertaUi,
    onVolver: () -> Unit,
    onAbrirBuscar: () -> Unit,
    onCambiarBusqueda: (String) -> Unit,
    onAbrirMenuMas: (Boolean) -> Unit,
    onEntrarSeleccion: () -> Unit,
    onSalirSeleccion: () -> Unit,
    onToggleSeleccionElemento: (String) -> Unit,
    onNuevaCarpeta: () -> Unit,
    onEscanearDocumentos: () -> Unit,
    onConectarServidor: () -> Unit,
    onCambiarModoVista: (ModoVistaExplorar) -> Unit,
    onOrdenarPor: (CriterioOrdenCarpeta) -> Unit,
    onAbrirOpcionesVisualizacion: () -> Unit,
    onAbrirElemento: (ElementoCarpetaUi) -> Unit,
    onMantenerElemento: (ElementoCarpetaUi) -> Unit,
    onCerrarHoja: () -> Unit,
    onAccionHoja: (ElementoCarpetaUi, AccionHojaArchivo) -> Unit,
    onAccionLoteCompartir: (List<ElementoCarpetaUi>) -> Unit,
    onAccionLoteMover: (List<ElementoCarpetaUi>) -> Unit,
    onAccionLoteKoofr: (List<ElementoCarpetaUi>) -> Unit,
    onSolicitarEliminarLote: (List<ElementoCarpetaUi>) -> Unit,
    onConfirmarEliminar: (List<ElementoCarpetaUi>) -> Unit,
    onCancelarEliminar: () -> Unit,
    modifier: Modifier = Modifier,
    colores: ColoresAppleFiles = if (isSystemInDarkTheme()) EstilosExplorar.Oscuro else EstilosExplorar.Claro
) {
    val elementosOrdenados = remember(
        estado.elementos,
        estado.criterioOrden,
        estado.ordenAscendente,
        estado.mostrarOcultos,
        estado.consultaBusqueda
    ) {
        val base = PuenteMaterialFilesCarpeta.ordenarElementos(
            origen = estado.elementos,
            criterio = estado.criterioOrden,
            ascendente = estado.ordenAscendente,
            mostrarOcultos = estado.mostrarOcultos
        )
        if (estado.consultaBusqueda.isBlank()) {
            base
        } else {
            base.filter { it.nombre.contains(estado.consultaBusqueda, ignoreCase = true) }
        }
    }

    val seleccionados = remember(estado.elementos, estado.seleccionadosIds) {
        estado.elementos.filter { it.id in estado.seleccionadosIds }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colores.fondo)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CabeceraCarpeta(
                estado = estado,
                colores = colores,
                onVolver = onVolver,
                onAbrirBuscar = onAbrirBuscar,
                onCambiarBusqueda = onCambiarBusqueda,
                onAbrirMenuMas = onAbrirMenuMas,
                onEntrarSeleccion = {
                    onAbrirMenuMas(false)
                    onEntrarSeleccion()
                },
                onSalirSeleccion = onSalirSeleccion,
                onNuevaCarpeta = {
                    onAbrirMenuMas(false)
                    onNuevaCarpeta()
                },
                onEscanearDocumentos = {
                    onAbrirMenuMas(false)
                    onEscanearDocumentos()
                },
                onConectarServidor = {
                    onAbrirMenuMas(false)
                    onConectarServidor()
                },
                onCambiarModoVista = { modo ->
                    onAbrirMenuMas(false)
                    onCambiarModoVista(modo)
                },
                onOrdenarPor = { criterio ->
                    onAbrirMenuMas(false)
                    onOrdenarPor(criterio)
                },
                onAbrirOpcionesVisualizacion = {
                    onAbrirMenuMas(false)
                    onAbrirOpcionesVisualizacion()
                }
            )

            DivisorCarpeta(colores.separador)

            Box(modifier = Modifier.weight(1f)) {
                when (estado.modoVista) {
                    ModoVistaExplorar.LISTA -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            items(elementosOrdenados, key = { it.id }) { item ->
                                FilaListaCarpeta(
                                    item = item,
                                    mostrarExtensiones = estado.mostrarExtensiones,
                                    modoSeleccion = estado.modoSeleccion,
                                    seleccionado = item.id in estado.seleccionadosIds,
                                    colores = colores,
                                    onClick = {
                                        if (estado.modoSeleccion) {
                                            onToggleSeleccionElemento(item.id)
                                        } else {
                                            onAbrirElemento(item)
                                        }
                                    },
                                    onLongClick = { onMantenerElemento(item) }
                                )
                                DivisorCarpeta(colores.separador, inicio = 72.dp)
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
                            items(elementosOrdenados, key = { it.id }) { item ->
                                CeldaIconoCarpeta(
                                    item = item,
                                    mostrarExtensiones = estado.mostrarExtensiones,
                                    modoSeleccion = estado.modoSeleccion,
                                    seleccionado = item.id in estado.seleccionadosIds,
                                    colores = colores,
                                    onClick = {
                                        if (estado.modoSeleccion) {
                                            onToggleSeleccionElemento(item.id)
                                        } else {
                                            onAbrirElemento(item)
                                        }
                                    },
                                    onLongClick = { onMantenerElemento(item) }
                                )
                            }
                        }
                    }
                }
            }

            if (estado.modoSeleccion) {
                BarraSeleccionInferior(
                    cantidad = seleccionados.size,
                    colores = colores,
                    onCompartir = { onAccionLoteCompartir(seleccionados) },
                    onMover = { onAccionLoteMover(seleccionados) },
                    onMandarKoofr = { onAccionLoteKoofr(seleccionados) },
                    onEliminar = { onSolicitarEliminarLote(seleccionados) }
                )
            }
        }

        val elementoHoja = estado.elementoHoja
        if (elementoHoja != null) {
            HojaAccionesElemento(
                elemento = elementoHoja,
                colores = colores,
                onCerrar = onCerrarHoja,
                onSeleccionarAccion = { accion -> onAccionHoja(elementoHoja, accion) }
            )
        }

        if (estado.confirmarEliminar.isNotEmpty()) {
            DialogoConfirmarEliminar(
                elementos = estado.confirmarEliminar,
                colores = colores,
                onCancelar = onCancelarEliminar,
                onConfirmar = { onConfirmarEliminar(estado.confirmarEliminar) }
            )
        }
    }
}

@Composable
private fun CabeceraCarpeta(
    estado: EstadoCarpetaAbiertaUi,
    colores: ColoresAppleFiles,
    onVolver: () -> Unit,
    onAbrirBuscar: () -> Unit,
    onCambiarBusqueda: (String) -> Unit,
    onAbrirMenuMas: (Boolean) -> Unit,
    onEntrarSeleccion: () -> Unit,
    onSalirSeleccion: () -> Unit,
    onNuevaCarpeta: () -> Unit,
    onEscanearDocumentos: () -> Unit,
    onConectarServidor: () -> Unit,
    onCambiarModoVista: (ModoVistaExplorar) -> Unit,
    onOrdenarPor: (CriterioOrdenCarpeta) -> Unit,
    onAbrirOpcionesVisualizacion: () -> Unit
) {
    var mostrarSubOrden by remember { mutableStateOf(false) }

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
                    .semantics { contentDescription = "Volver" }
                    .clickable(onClick = onVolver),
                contentAlignment = Alignment.Center
            ) {
                TextoBase("‹", colores.acento, EstilosExplorar.Tipografia.tituloPantalla)
            }

            Spacer(modifier = Modifier.width(6.dp))

            TextoBase(
                text = if (estado.modoSeleccion) "${estado.seleccionadosIds.size} seleccionados" else estado.tituloCarpeta,
                color = colores.textoPrincipal,
                style = EstilosExplorar.Tipografia.tituloPantalla,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (estado.modoSeleccion) {
                TextoBase(
                    text = "Listo",
                    color = colores.acento,
                    style = EstilosExplorar.Tipografia.accion,
                    modifier = Modifier.clickable(onClick = onSalirSeleccion)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .semantics { contentDescription = "Buscar" }
                        .clickable(onClick = onAbrirBuscar),
                    contentAlignment = Alignment.Center
                ) {
                    TextoBase("⌕", colores.acento, EstilosExplorar.Tipografia.tituloPantalla)
                }

                Box {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .semantics { contentDescription = "Más opciones" }
                            .clickable {
                                mostrarSubOrden = false
                                onAbrirMenuMas(!estado.menuMasAbierto)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        TextoBase("⋯", colores.acento, EstilosExplorar.Tipografia.tituloPantalla)
                    }

                    if (estado.menuMasAbierto) {
                        MenuMasCarpeta(
                            estado = estado,
                            mostrarSubOrden = mostrarSubOrden,
                            onToggleSubOrden = { mostrarSubOrden = !mostrarSubOrden },
                            colores = colores,
                            onEntrarSeleccion = onEntrarSeleccion,
                            onNuevaCarpeta = onNuevaCarpeta,
                            onEscanearDocumentos = onEscanearDocumentos,
                            onConectarServidor = onConectarServidor,
                            onCambiarModoVista = onCambiarModoVista,
                            onOrdenarPor = onOrdenarPor,
                            onAbrirOpcionesVisualizacion = onAbrirOpcionesVisualizacion
                        )
                    }
                }
            }
        }

        if (estado.busquedaActiva) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .clip(EstilosExplorar.FormaCampo)
                    .background(colores.superficie)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (estado.consultaBusqueda.isEmpty()) {
                    TextoBase("Filtrar carpeta", colores.textoSecundario, EstilosExplorar.Tipografia.filaTitulo)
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
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.MenuMasCarpeta(
    estado: EstadoCarpetaAbiertaUi,
    mostrarSubOrden: Boolean,
    onToggleSubOrden: () -> Unit,
    colores: ColoresAppleFiles,
    onEntrarSeleccion: () -> Unit,
    onNuevaCarpeta: () -> Unit,
    onEscanearDocumentos: () -> Unit,
    onConectarServidor: () -> Unit,
    onCambiarModoVista: (ModoVistaExplorar) -> Unit,
    onOrdenarPor: (CriterioOrdenCarpeta) -> Unit,
    onAbrirOpcionesVisualizacion: () -> Unit
) {
    Column(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(top = 40.dp)
            .width(268.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colores.superficie)
            .border(0.5.dp, colores.separador, RoundedCornerShape(12.dp))
            .padding(vertical = 6.dp)
    ) {
        // 1. Seleccionar
        ItemMenuCarpeta("Seleccionar", colores, onClick = onEntrarSeleccion)
        // 2. Nueva carpeta
        ItemMenuCarpeta("Nueva carpeta", colores, onClick = onNuevaCarpeta)
        // 3. Escanear documentos
        ItemMenuCarpeta("Escanear documentos", colores, onClick = onEscanearDocumentos)
        // 4. Conectar al servidor
        ItemMenuCarpeta("Conectar al servidor", colores, onClick = onConectarServidor)
        DivisorCarpeta(colores.separador)
        // 5. Iconos / Lista
        val marcaIconos = if (estado.modoVista == ModoVistaExplorar.ICONOS) "✓ " else ""
        val marcaLista = if (estado.modoVista == ModoVistaExplorar.LISTA) "✓ " else ""
        ItemMenuCarpeta("${marcaIconos}Iconos", colores) { onCambiarModoVista(ModoVistaExplorar.ICONOS) }
        ItemMenuCarpeta("${marcaLista}Lista", colores) { onCambiarModoVista(ModoVistaExplorar.LISTA) }
        DivisorCarpeta(colores.separador)
        // 6. Ordenar por
        val flecha = if (mostrarSubOrden) "▴" else "▾"
        ItemMenuCarpeta("Ordenar por  $flecha", colores, onClick = onToggleSubOrden)
        if (mostrarSubOrden) {
            CriterioOrdenCarpeta.entries.forEach { criterio ->
                val activo = estado.criterioOrden == criterio
                val dir = if (activo) {
                    if (criterio == CriterioOrdenCarpeta.TAMANO && !estado.ordenAscendente) {
                        " (Más pesados)"
                    } else if (estado.ordenAscendente) " ↑" else " ↓"
                } else ""
                ItemMenuCarpeta(
                    texto = "   ${if (activo) "✓ " else ""}${criterio.etiqueta}$dir",
                    colores = colores,
                    onClick = { onOrdenarPor(criterio) }
                )
            }
        }
        DivisorCarpeta(colores.separador)
        // 7. Opciones de visualización
        ItemMenuCarpeta("Opciones de visualización", colores, onClick = onAbrirOpcionesVisualizacion)
    }
}

@Composable
private fun ItemMenuCarpeta(texto: String, colores: ColoresAppleFiles, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextoBase(texto, colores.textoPrincipal, EstilosExplorar.Tipografia.filaTitulo)
    }
}

@Composable
private fun FilaListaCarpeta(
    item: ElementoCarpetaUi,
    mostrarExtensiones: Boolean,
    modoSeleccion: Boolean,
    seleccionado: Boolean,
    colores: ColoresAppleFiles,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val nombreVisible = nombreFormateado(item, mostrarExtensiones)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(EstilosExplorar.Geometria.altoFilaLista)
            .background(if (seleccionado) colores.seleccion else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = EstilosExplorar.Geometria.espacioHorizontal),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (modoSeleccion) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (seleccionado) colores.acento else Color.Transparent)
                    .border(1.5.dp, if (seleccionado) colores.acento else colores.textoSecundario, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (seleccionado) {
                    TextoBase("✓", Color.White, EstilosExplorar.Tipografia.filaDetalle)
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
        }

        MiniaturaCarpeta(item = item, tamano = 40, colores = colores)
        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            TextoBase(
                text = nombreVisible,
                color = colores.textoPrincipal,
                style = EstilosExplorar.Tipografia.filaTitulo,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            TextoBase(
                text = item.detalle,
                color = colores.textoSecundario,
                style = EstilosExplorar.Tipografia.filaDetalle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (item.metadatoDerecha.isNotBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            TextoBase(
                text = item.metadatoDerecha,
                color = colores.textoSecundario,
                style = EstilosExplorar.Tipografia.filaDetalle,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CeldaIconoCarpeta(
    item: ElementoCarpetaUi,
    mostrarExtensiones: Boolean,
    modoSeleccion: Boolean,
    seleccionado: Boolean,
    colores: ColoresAppleFiles,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val nombreVisible = nombreFormateado(item, mostrarExtensiones)
    Column(
        modifier = Modifier
            .clip(EstilosExplorar.FormaFila)
            .background(if (seleccionado) colores.seleccion else Color.Transparent)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            MiniaturaCarpeta(item = item, tamano = 64, colores = colores)
            if (modoSeleccion) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (seleccionado) colores.acento else colores.superficie)
                        .border(1.dp, colores.acento, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (seleccionado) TextoBase("✓", Color.White, EstilosExplorar.Tipografia.filaDetalle)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        TextoBase(
            text = nombreVisible,
            color = colores.textoPrincipal,
            style = EstilosExplorar.Tipografia.filaDetalle,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MiniaturaCarpeta(item: ElementoCarpetaUi, tamano: Int, colores: ColoresAppleFiles) {
    val tinte = item.etiquetaColorHex?.let {
        runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull()
    } ?: colores.acento

    Box(
        modifier = Modifier
            .size(tamano.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colores.superficie),
        contentAlignment = Alignment.Center
    ) {
        val icono = when {
            item.bloqueadaConClave -> "🔒"
            item.esCarpeta -> item.emojiCarpeta ?: "📁"
            item.esVideo -> "🎬"
            item.esComprimido -> "🗜"
            item.extension.equals("pdf", true) -> "📄"
            else -> "📎"
        }
        TextoBase(icono, tinte, EstilosExplorar.Tipografia.tituloPantalla)
    }
}

@Composable
private fun BarraSeleccionInferior(
    cantidad: Int,
    colores: ColoresAppleFiles,
    onCompartir: () -> Unit,
    onMover: () -> Unit,
    onMandarKoofr: () -> Unit,
    onEliminar: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(colores.barraLateral)) {
        DivisorCarpeta(colores.separador)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val habilitado = cantidad > 0
            AccionBarraInferior("Compartir", colores.acento, habilitado, onCompartir)
            AccionBarraInferior("Mover", colores.acento, habilitado, onMover)
            AccionBarraInferior("Koofr", colores.acento, habilitado, onMandarKoofr)
            AccionBarraInferior("Eliminar", colores.peligro, habilitado, onEliminar)
        }
    }
}

@Composable
private fun AccionBarraInferior(
    texto: String,
    color: Color,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    TextoBase(
        text = texto,
        color = if (habilitado) color else color.copy(alpha = 0.35f),
        style = EstilosExplorar.Tipografia.accion,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = habilitado, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    )
}

@Composable
private fun HojaAccionesElemento(
    elemento: ElementoCarpetaUi,
    colores: ColoresAppleFiles,
    onCerrar: () -> Unit,
    onSeleccionarAccion: (AccionHojaArchivo) -> Unit
) {
    val acciones = remember(elemento) { PuenteMaterialFilesCarpeta.accionesParaElemento(elemento) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable(onClick = onCerrar),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(EstilosExplorar.FormaHoja)
                .background(colores.barraLateral)
                .clickable(enabled = false, onClick = {})
                .padding(vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniaturaCarpeta(elemento, tamano = 36, colores = colores)
                Spacer(modifier = Modifier.width(10.dp))
                TextoBase(
                    text = elemento.nombre,
                    color = colores.textoPrincipal,
                    style = EstilosExplorar.Tipografia.filaTitulo,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextoBase(
                    text = "Listo",
                    color = colores.acento,
                    style = EstilosExplorar.Tipografia.accion,
                    modifier = Modifier.clickable(onClick = onCerrar)
                )
            }
            DivisorCarpeta(colores.separador)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
            ) {
                items(acciones, key = { it.name }) { accion ->
                    val colorTexto = if (accion.destructiva) colores.peligro else colores.textoPrincipal
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSeleccionarAccion(accion) }
                            .padding(horizontal = 20.dp, vertical = 13.dp)
                    ) {
                        TextoBase(accion.etiqueta, colorTexto, EstilosExplorar.Tipografia.filaTitulo)
                    }
                    DivisorCarpeta(colores.separador, inicio = 20.dp)
                }
            }
        }
    }
}

@Composable
private fun DialogoConfirmarEliminar(
    elementos: List<ElementoCarpetaUi>,
    colores: ColoresAppleFiles,
    onCancelar: () -> Unit,
    onConfirmar: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(colores.superficie)
                .padding(18.dp)
        ) {
            TextoBase(
                text = if (elementos.size == 1) "Eliminar «${elementos.first().nombre}»" else "Eliminar ${elementos.size} elementos",
                color = colores.textoPrincipal,
                style = EstilosExplorar.Tipografia.filaTitulo
            )
            Spacer(modifier = Modifier.height(6.dp))
            TextoBase(
                text = "Pasarán a Recientemente eliminados (se borra en 7 días).",
                color = colores.textoSecundario,
                style = EstilosExplorar.Tipografia.filaDetalle
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextoBase(
                    text = "Cancelar",
                    color = colores.acento,
                    style = EstilosExplorar.Tipografia.accion,
                    modifier = Modifier.clickable(onClick = onCancelar).padding(horizontal = 12.dp, vertical = 6.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                TextoBase(
                    text = "Eliminar",
                    color = colores.peligro,
                    style = EstilosExplorar.Tipografia.accion,
                    modifier = Modifier.clickable(onClick = onConfirmar).padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private fun nombreFormateado(item: ElementoCarpetaUi, mostrarExtensiones: Boolean): String {
    if (item.esCarpeta || mostrarExtensiones || item.extension.isBlank()) return item.nombre
    val sufijo = ".${item.extension}"
    return if (item.nombre.endsWith(sufijo, ignoreCase = true)) {
        item.nombre.dropLast(sufijo.length)
    } else {
        item.nombre
    }
}

@Composable
private fun DivisorCarpeta(color: Color, inicio: Dp = 0.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = inicio)
            .height(0.5.dp)
            .background(color)
    )
}

@Composable
private fun TextoBase(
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
private fun CarpetaAbiertaScreenPreview() {
    var estado by remember { mutableStateOf(datosPruebaCarpetaAbiertaPreview()) }
    CarpetaAbiertaScreen(
        estado = estado,
        onVolver = {},
        onAbrirBuscar = { estado = estado.copy(busquedaActiva = !estado.busquedaActiva) },
        onCambiarBusqueda = { estado = estado.copy(consultaBusqueda = it) },
        onAbrirMenuMas = { estado = estado.copy(menuMasAbierto = it) },
        onEntrarSeleccion = { estado = estado.copy(modoSeleccion = true) },
        onSalirSeleccion = { estado = estado.copy(modoSeleccion = false, seleccionadosIds = emptySet()) },
        onToggleSeleccionElemento = { id ->
            val set = estado.seleccionadosIds.toMutableSet()
            if (!set.add(id)) set.remove(id)
            estado = estado.copy(seleccionadosIds = set)
        },
        onNuevaCarpeta = {},
        onEscanearDocumentos = {},
        onConectarServidor = {},
        onCambiarModoVista = { estado = estado.copy(modoVista = it) },
        onOrdenarPor = { criterio ->
            val asc = if (estado.criterioOrden == criterio) !estado.ordenAscendente else criterio != CriterioOrdenCarpeta.TAMANO
            estado = estado.copy(criterioOrden = criterio, ordenAscendente = asc)
        },
        onAbrirOpcionesVisualizacion = {},
        onAbrirElemento = {},
        onMantenerElemento = { estado = estado.copy(elementoHoja = it) },
        onCerrarHoja = { estado = estado.copy(elementoHoja = null) },
        onAccionHoja = { el, accion ->
            if (accion == AccionHojaArchivo.ELIMINAR) {
                estado = estado.copy(elementoHoja = null, confirmarEliminar = listOf(el))
            } else {
                estado = estado.copy(elementoHoja = null)
            }
        },
        onAccionLoteCompartir = {},
        onAccionLoteMover = {},
        onAccionLoteKoofr = {},
        onSolicitarEliminarLote = { estado = estado.copy(confirmarEliminar = it) },
        onConfirmarEliminar = { lista ->
            val ids = lista.map { it.id }.toSet()
            estado = estado.copy(
                elementos = estado.elementos.filterNot { it.id in ids },
                confirmarEliminar = emptyList(),
                modoSeleccion = false,
                seleccionadosIds = emptySet()
            )
        },
        onCancelarEliminar = { estado = estado.copy(confirmarEliminar = emptyList()) }
    )
}

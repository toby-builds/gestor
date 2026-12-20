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

@Composable
fun CarpetaAbiertaScreen(
    estado: EstadoCarpetaAbiertaUi,
    onVolver: () -> Unit,
    onCambiarBusqueda: (String) -> Unit,
    onVozBusqueda: () -> Unit,
    onAbrirMenuMas: (Boolean) -> Unit,
    onEntrarSeleccion: () -> Unit,
    onSeleccionarTodo: () -> Unit,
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
    onAccionLoteNuevaCarpeta: (List<ElementoCarpetaUi>) -> Unit,
    onAccionLoteMover: (List<ElementoCarpetaUi>) -> Unit,
    onSolicitarEliminarLote: (List<ElementoCarpetaUi>) -> Unit,
    onAccionLoteMas: (List<ElementoCarpetaUi>) -> Unit,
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
        if (estado.consultaBusqueda.isBlank()) base
        else base.filter { it.nombre.contains(estado.consultaBusqueda, ignoreCase = true) }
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
            // Cabecera: normal ("< Explorar", título, "...", "Mover" si hay selección) o selección ("Seleccionar todo", "N elementos", vista, "Listo")
            if (estado.modoSeleccion) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextoCarpeta(
                        text = "Seleccionar todo",
                        color = colores.acento,
                        style = EstilosExplorar.Tipografia.accion,
                        modifier = Modifier.clickable(onClick = onSeleccionarTodo)
                    )
                    TextoCarpeta(
                        text = "${estado.seleccionadosIds.size} elementos",
                        color = colores.textoPrincipal,
                        style = EstilosExplorar.Tipografia.filaTitulo.copy(fontWeight = FontWeight.SemiBold),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable {
                                val next = if (estado.modoVista == ModoVistaExplorar.ICONOS) ModoVistaExplorar.LISTA else ModoVistaExplorar.ICONOS
                                onCambiarModoVista(next)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        TextoCarpeta(
                            text = if (estado.modoVista == ModoVistaExplorar.ICONOS) "☰" else "⊞",
                            color = colores.acento,
                            style = EstilosExplorar.Tipografia.filaTitulo
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextoCarpeta(
                        text = "Listo",
                        color = colores.acento,
                        style = EstilosExplorar.Tipografia.accion.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.clickable(onClick = onSalirSeleccion)
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.clickable(onClick = onVolver),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextoCarpeta("‹ Explorar", colores.acento, EstilosExplorar.Tipografia.accion)
                    }
                    TextoCarpeta(
                        text = estado.tituloCarpeta,
                        color = colores.textoPrincipal,
                        style = EstilosExplorar.Tipografia.filaTitulo.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colores.superficie)
                            .semantics { contentDescription = "Más opciones" }
                            .clickable { onAbrirMenuMas(!estado.menuMasAbierto) },
                        contentAlignment = Alignment.Center
                    ) {
                        TextoCarpeta("⋯", colores.textoPrincipal, EstilosExplorar.Tipografia.accion)
                    }
                    if (estado.seleccionadosIds.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(colores.acento)
                                .clickable { onAccionLoteMover(seleccionados) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            TextoCarpeta("Mover", Color.White, EstilosExplorar.Tipografia.filaDetalle.copy(fontWeight = FontWeight.SemiBold))
                        }
                    }
                }
            }

            // Buscador siempre visible debajo de la barra
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .height(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colores.superficie)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextoCarpeta("⌕", colores.textoSecundario, EstilosExplorar.Tipografia.filaTitulo)
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (estado.consultaBusqueda.isEmpty()) {
                            TextoCarpeta("Buscar", colores.textoSecundario, EstilosExplorar.Tipografia.filaTitulo)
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
                    TextoCarpeta(
                        text = "🎤",
                        color = colores.textoSecundario,
                        style = EstilosExplorar.Tipografia.filaDetalle,
                        modifier = Modifier.clickable(onClick = onVozBusqueda)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Contenido: cuadrícula de 3 columnas o lista
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = if (estado.modoSeleccion) 84.dp else 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (estado.modoVista == ModoVistaExplorar.ICONOS) {
                    val filas = elementosOrdenados.chunked(3)
                    items(filas.size) { rowIdx ->
                        val fila = filas[rowIdx]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            fila.forEach { item ->
                                CeldaCarpetaTresColumnas(
                                    item = item,
                                    modoSeleccion = estado.modoSeleccion,
                                    seleccionado = item.id in estado.seleccionadosIds,
                                    colores = colores,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (estado.modoSeleccion) onToggleSeleccionElemento(item.id)
                                        else onAbrirElemento(item)
                                    },
                                    onLongClick = { onMantenerElemento(item) }
                                )
                            }
                            repeat(3 - fila.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                } else {
                    items(elementosOrdenados, key = { it.id }) { item ->
                        val sel = item.id in estado.seleccionadosIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = {
                                        if (estado.modoSeleccion) onToggleSeleccionElemento(item.id)
                                        else onAbrirElemento(item)
                                    },
                                    onLongClick = { onMantenerElemento(item) }
                                )
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniaturaCarpetaCaptura(item, 48, colores)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                TextoCarpeta(item.nombre, colores.textoPrincipal, EstilosExplorar.Tipografia.filaTitulo)
                                TextoCarpeta(
                                    text = listOfNotNull(item.fechaCorta.ifBlank { null }, item.pesoCorto.ifBlank { null }).joinToString(" · ").ifBlank { item.detalle },
                                    color = colores.textoSecundario,
                                    style = EstilosExplorar.Tipografia.filaDetalle
                                )
                            }
                            if (estado.modoSeleccion && sel) {
                                CheckAzul()
                            }
                        }
                        DivisorCarpetaCaptura(colores.separador)
                    }
                }
            }
        }

        // Menú ⋯ con iconos a la derecha, separadores y checks en orden exacto de la captura
        if (estado.menuMasAbierto) {
            MenuTresPuntosCaptura(
                estado = estado,
                colores = colores,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 56.dp, end = 16.dp),
                onSeleccionar = { onAbrirMenuMas(false); onEntrarSeleccion() },
                onNuevaCarpeta = { onAbrirMenuMas(false); onNuevaCarpeta() },
                onEscanear = { onAbrirMenuMas(false); onEscanearDocumentos() },
                onConectarServidor = { onAbrirMenuMas(false); onConectarServidor() },
                onVistaIconos = { onAbrirMenuMas(false); onCambiarModoVista(ModoVistaExplorar.ICONOS) },
                onVistaLista = { onAbrirMenuMas(false); onCambiarModoVista(ModoVistaExplorar.LISTA) },
                onOrdenar = { onAbrirMenuMas(false); onOrdenarPor(it) },
                onOpcionesVisualizacion = { onAbrirMenuMas(false); onAbrirOpcionesVisualizacion() }
            )
        }

        // Barra inferior de selección múltiple: 5 iconos sin texto
        if (estado.modoSeleccion) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .shadow(8.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(colores.fondo)
                    .border(0.5.dp, colores.separador, RoundedCornerShape(24.dp))
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconoAccionSeleccion("⬆", "Compartir", colores.acento) { onAccionLoteCompartir(seleccionados) }
                IconoAccionSeleccion("📁+", "Nueva carpeta", colores.acento) { onAccionLoteNuevaCarpeta(seleccionados) }
                IconoAccionSeleccion("📁", "Mover", colores.acento) { onAccionLoteMover(seleccionados) }
                IconoAccionSeleccion("🗑", "Eliminar", colores.peligro) { onSolicitarEliminarLote(seleccionados) }
                IconoAccionSeleccion("⋯", "Más", colores.acento) { onAccionLoteMas(seleccionados) }
            }
        }

        // Hoja de mantener pulsado con las acciones del mapa en orden
        val elementoHoja = estado.elementoHoja
        if (elementoHoja != null) {
            HojaAccionesCaptura(
                elemento = elementoHoja,
                colores = colores,
                onCerrar = onCerrarHoja,
                onSeleccionar = { onAccionHoja(elementoHoja, it) }
            )
        }

        if (estado.confirmarEliminar.isNotEmpty()) {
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
                    TextoCarpeta(
                        text = if (estado.confirmarEliminar.size == 1)
                            "Eliminar «${estado.confirmarEliminar.first().nombre}»"
                        else
                            "Eliminar ${estado.confirmarEliminar.size} elementos",
                        color = colores.textoPrincipal,
                        style = EstilosExplorar.Tipografia.filaTitulo
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    TextoCarpeta(
                        text = "Pasarán a Recientemente eliminados (se borra en 7 días).",
                        color = colores.textoSecundario,
                        style = EstilosExplorar.Tipografia.filaDetalle
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextoCarpeta("Cancelar", colores.acento, EstilosExplorar.Tipografia.accion, Modifier.clickable(onClick = onCancelarEliminar).padding(8.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        TextoCarpeta("Eliminar", colores.peligro, EstilosExplorar.Tipografia.accion, Modifier.clickable { onConfirmarEliminar(estado.confirmarEliminar) }.padding(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuTresPuntosCaptura(
    estado: EstadoCarpetaAbiertaUi,
    colores: ColoresAppleFiles,
    modifier: Modifier = Modifier,
    onSeleccionar: () -> Unit,
    onNuevaCarpeta: () -> Unit,
    onEscanear: () -> Unit,
    onConectarServidor: () -> Unit,
    onVistaIconos: () -> Unit,
    onVistaLista: () -> Unit,
    onOrdenar: (CriterioOrdenCarpeta) -> Unit,
    onOpcionesVisualizacion: () -> Unit
) {
    Column(
        modifier = modifier
            .width(280.dp)
            .shadow(12.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(colores.fondo)
            .border(0.5.dp, colores.separador, RoundedCornerShape(14.dp))
            .padding(vertical = 4.dp)
    ) {
        FilaMenuDerecha("Seleccionar", "◎", null, colores, onSeleccionar)
        FilaMenuDerecha("Nueva carpeta", "📁+", null, colores, onNuevaCarpeta)
        FilaMenuDerecha("Escanear documentos", "⛶", null, colores, onEscanear)
        FilaMenuDerecha("Conectar con el servidor", "🖥", null, colores, onConectarServidor)
        DivisorCarpetaCaptura(colores.separador)
        FilaMenuDerecha("Iconos", "⊞", if (estado.modoVista == ModoVistaExplorar.ICONOS) "✓" else null, colores, onVistaIconos)
        FilaMenuDerecha("Lista", "☰", if (estado.modoVista == ModoVistaExplorar.LISTA) "✓" else null, colores, onVistaLista)
        DivisorCarpetaCaptura(colores.separador)

        val criterios = listOf(
            "Nombre" to CriterioOrdenCarpeta.NOMBRE,
            "Clase" to CriterioOrdenCarpeta.TIPO,
            "Fecha" to CriterioOrdenCarpeta.FECHA,
            "Tamaño" to CriterioOrdenCarpeta.TAMANO,
            "Etiquetas" to CriterioOrdenCarpeta.ETIQUETAS
        )
        criterios.forEach { (etiqueta, criterio) ->
            val activo = estado.criterioOrden == criterio
            val check = if (activo) "✓" else null
            val iconoDer = if (activo) (if (estado.ordenAscendente) "⌃" else "⌄") else null
            FilaMenuDerecha(etiqueta, iconoDer, check, colores) { onOrdenar(criterio) }
        }
        DivisorCarpetaCaptura(colores.separador)
        FilaMenuDerecha("Opciones de visualización", null, null, colores, onOpcionesVisualizacion)
    }
}

@Composable
private fun FilaMenuDerecha(
    titulo: String,
    iconoDerecha: String?,
    checkIzquierda: String?,
    colores: ColoresAppleFiles,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextoCarpeta(
            text = checkIzquierda ?: "",
            color = colores.textoPrincipal,
            style = EstilosExplorar.Tipografia.accion,
            modifier = Modifier.width(20.dp)
        )
        TextoCarpeta(
            text = titulo,
            color = colores.textoPrincipal,
            style = EstilosExplorar.Tipografia.filaTitulo,
            modifier = Modifier.weight(1f)
        )
        if (iconoDerecha != null) {
            TextoCarpeta(iconoDerecha, colores.textoPrincipal, EstilosExplorar.Tipografia.filaTitulo)
        }
    }
}

@Composable
private fun CeldaCarpetaTresColumnas(
    item: ElementoCarpetaUi,
    modoSeleccion: Boolean,
    seleccionado: Boolean,
    colores: ColoresAppleFiles,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            MiniaturaCarpetaCaptura(item, 68, colores)
            if (modoSeleccion && seleccionado) {
                Box(modifier = Modifier.align(Alignment.BottomEnd).padding(2.dp)) {
                    CheckAzul()
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        TextoCarpeta(
            text = item.nombre,
            color = colores.textoPrincipal,
            style = EstilosExplorar.Tipografia.filaDetalle.copy(fontWeight = FontWeight.Medium),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        val sub = if (item.esCarpeta) {
            item.detalle.ifBlank { "0 elementos" }
        } else {
            listOfNotNull(item.fechaCorta.ifBlank { null }, item.pesoCorto.ifBlank { null })
                .joinToString("\n").ifBlank { item.detalle }
        }
        TextoCarpeta(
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
private fun MiniaturaCarpetaCaptura(item: ElementoCarpetaUi, tamano: Int, colores: ColoresAppleFiles) {
    if (item.esCarpeta) {
        Box(
            modifier = Modifier
                .width(tamano.dp)
                .height((tamano * 0.81f).dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colores.acento),
            contentAlignment = Alignment.Center
        ) {
            TextoCarpeta(if (item.bloqueadaConClave) "🔒" else (item.emojiCarpeta ?: "📁"), Color.White, EstilosExplorar.Tipografia.tituloPantalla)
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
                item.esVideo -> "🎬"
                item.esComprimido -> "🗜"
                item.extension.equals("pdf", true) -> "📄"
                else -> "📎"
            }
            TextoCarpeta(simbolo, colores.textoPrincipal, EstilosExplorar.Tipografia.tituloPantalla)
        }
    }
}

@Composable
private fun CheckAzul() {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(EstilosExplorar.Claro.acento),
        contentAlignment = Alignment.Center
    ) {
        TextoCarpeta("✓", Color.White, EstilosExplorar.Tipografia.filaDetalle)
    }
}

@Composable
private fun IconoAccionSeleccion(simbolo: String, desc: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .semantics { contentDescription = desc }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        TextoCarpeta(simbolo, color, EstilosExplorar.Tipografia.tituloPantalla)
    }
}

@Composable
private fun HojaAccionesCaptura(
    elemento: ElementoCarpetaUi,
    colores: ColoresAppleFiles,
    onCerrar: () -> Unit,
    onSeleccionar: (AccionHojaArchivo) -> Unit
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
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextoCarpeta(elemento.nombre, colores.textoPrincipal, EstilosExplorar.Tipografia.filaTitulo, Modifier.weight(1f))
                TextoCarpeta("Listo", colores.acento, EstilosExplorar.Tipografia.accion, Modifier.clickable(onClick = onCerrar))
            }
            DivisorCarpetaCaptura(colores.separador)
            LazyColumn(modifier = Modifier.fillMaxWidth().height(380.dp)) {
                items(acciones, key = { it.name }) { accion ->
                    val color = if (accion.destructiva) colores.peligro else colores.textoPrincipal
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSeleccionar(accion) }
                            .padding(horizontal = 20.dp, vertical = 13.dp)
                    ) {
                        TextoCarpeta(accion.etiqueta, color, EstilosExplorar.Tipografia.filaTitulo)
                    }
                    DivisorCarpetaCaptura(colores.separador, inicio = 20.dp)
                }
            }
        }
    }
}

@Composable
private fun DivisorCarpetaCaptura(color: Color, inicio: Dp = 0.dp) {
    Box(modifier = Modifier.fillMaxWidth().padding(start = inicio).height(0.5.dp).background(color))
}

@Composable
private fun TextoCarpeta(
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
        onCambiarBusqueda = { estado = estado.copy(consultaBusqueda = it) },
        onVozBusqueda = {},
        onAbrirMenuMas = { estado = estado.copy(menuMasAbierto = it) },
        onEntrarSeleccion = { estado = estado.copy(modoSeleccion = true) },
        onSeleccionarTodo = { estado = estado.copy(seleccionadosIds = estado.elementos.map { it.id }.toSet()) },
        onSalirSeleccion = { estado = estado.copy(modoSeleccion = false, seleccionadosIds = emptySet()) },
        onToggleSeleccionElemento = { id ->
            val s = estado.seleccionadosIds.toMutableSet()
            if (!s.add(id)) s.remove(id)
            estado = estado.copy(seleccionadosIds = s)
        },
        onNuevaCarpeta = {},
        onEscanearDocumentos = {},
        onConectarServidor = {},
        onCambiarModoVista = { estado = estado.copy(modoVista = it) },
        onOrdenarPor = { c ->
            val asc = if (estado.criterioOrden == c) !estado.ordenAscendente else c != CriterioOrdenCarpeta.TAMANO
            estado = estado.copy(criterioOrden = c, ordenAscendente = asc)
        },
        onAbrirOpcionesVisualizacion = {},
        onAbrirElemento = {},
        onMantenerElemento = { estado = estado.copy(elementoHoja = it) },
        onCerrarHoja = { estado = estado.copy(elementoHoja = null) },
        onAccionHoja = { el, acc ->
            estado = if (acc == AccionHojaArchivo.ELIMINAR) estado.copy(elementoHoja = null, confirmarEliminar = listOf(el))
            else estado.copy(elementoHoja = null)
        },
        onAccionLoteCompartir = {},
        onAccionLoteNuevaCarpeta = {},
        onAccionLoteMover = {},
        onSolicitarEliminarLote = { estado = estado.copy(confirmarEliminar = it) },
        onAccionLoteMas = {},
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

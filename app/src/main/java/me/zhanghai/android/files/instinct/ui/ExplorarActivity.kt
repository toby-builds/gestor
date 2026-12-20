package me.zhanghai.android.files.instinct.ui

import android.app.AlertDialog
import android.os.Bundle
import android.widget.EditText
import android.text.format.Formatter
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import me.zhanghai.android.files.instinct.CarpetaEstiloLocal
import me.zhanghai.android.files.instinct.Papelera
import me.zhanghai.android.files.instinct.PapeleraDatos

/**
 * La replica: Explorar, Carpeta abierta y Buscar, con la barra de pestanas abajo como en el
 * Archivos de Apple. Los datos salen del almacenamiento real; el motor del cascaron no se toca.
 */
class ExplorarActivity : me.zhanghai.android.files.app.AppActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val colores = EstilosExplorar.Claro
            var pestana by remember { mutableStateOf(PestanaRaiz.EXPLORAR) }
            var enCarpeta by remember { mutableStateOf(false) }
            var enBuscar by remember { mutableStateOf(false) }
            var enPapelera by remember { mutableStateOf(false) }
            var papelera by remember { mutableStateOf(listOf<PapeleraDatos.Elemento>()) }
            var estadoExplorar by remember { mutableStateOf(estadoInicial()) }
            var estadoCarpeta by remember { mutableStateOf(estadoCarpeta("/storage/emulated/0")) }
            var estadoBuscar by remember { mutableStateOf(estadoBuscar("", "/storage/emulated/0", "En mi telefono")) }

            Box(modifier = Modifier.fillMaxSize().background(colores.fondo)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        when {
                            enPapelera -> PapeleraScreen(
                                elementos = papelera,
                                onVolver = { enPapelera = false },
                                onRecuperar = { elemento ->
                                    PapeleraDatos.recuperar(elemento.ruta)
                                    papelera = PapeleraDatos.listar()
                                },
                                onRecuperarTodo = {
                                    for (elemento in papelera) PapeleraDatos.recuperar(elemento.ruta)
                                    papelera = PapeleraDatos.listar()
                                },
                                onVaciar = {
                                    PapeleraDatos.vaciarTodo()
                                    papelera = PapeleraDatos.listar()
                                }
                            )
                            enBuscar -> BuscarScreen(
                                estado = estadoBuscar,
                                onCambiarConsulta = { texto ->
                                    estadoBuscar = estadoBuscar.copy(
                                        consulta = texto,
                                        campoEnfocado = true,
                                        tecladoVisible = true,
                                        resultados = buscar(texto, estadoBuscar.ubicacionActualRuta)
                                    )
                                },
                                onCambiarFoco = { enfocado ->
                                    estadoBuscar = estadoBuscar.copy(
                                        campoEnfocado = enfocado,
                                        tecladoVisible = enfocado
                                    )
                                },
                                onSeleccionarChip = { chip ->
                                    estadoBuscar = estadoBuscar.copy(
                                        chipActivoId = chip.id,
                                        resultados = buscar(estadoBuscar.consulta, chip.rutaScope ?: estadoBuscar.ubicacionActualRuta)
                                    )
                                },
                                onBuscar = { texto ->
                                    estadoBuscar = estadoBuscar.copy(
                                        consulta = texto,
                                        campoEnfocado = false,
                                        tecladoVisible = false,
                                        verMasResultados = true,
                                        resultados = buscar(texto, estadoBuscar.ubicacionActualRuta)
                                    )
                                },
                                onLimpiarNuevaBusqueda = {
                                    estadoBuscar = estadoBuscar.copy(
                                        consulta = "",
                                        resultados = emptyList(),
                                        verMasResultados = false,
                                        campoEnfocado = true,
                                        tecladoVisible = true
                                    )
                                },
                                onSeleccionarBusquedaReciente = { texto ->
                                    estadoBuscar = estadoBuscar.copy(
                                        consulta = texto,
                                        resultados = buscar(texto, estadoBuscar.ubicacionActualRuta)
                                    )
                                },
                                onAbrirResultado = { resultado ->
                                    val padre = File(resultado.ruta).parent ?: "/storage/emulated/0"
                                    estadoCarpeta = estadoCarpeta(padre)
                                    enBuscar = false
                                    enCarpeta = true
                                }
                            )
                            enCarpeta -> CarpetaAbiertaScreen(
                                estado = estadoCarpeta,
                                onVolver = { enCarpeta = false },
                                onCambiarBusqueda = { texto ->
                                    estadoCarpeta = estadoCarpeta.copy(consultaBusqueda = texto)
                                },
                                onVozBusqueda = { },
                                onSeleccionarTodo = {
                                    estadoCarpeta = estadoCarpeta.copy(
                                        modoSeleccion = true,
                                        seleccionadosIds = estadoCarpeta.elementos.map { it.id }.toSet()
                                    )
                                },
                                onAbrirMenuMas = { abierto ->
                                    estadoCarpeta = estadoCarpeta.copy(menuMasAbierto = abierto)
                                },
                                onEntrarSeleccion = { estadoCarpeta = estadoCarpeta.copy(modoSeleccion = true) },
                                onSalirSeleccion = {
                                    estadoCarpeta = estadoCarpeta.copy(modoSeleccion = false, seleccionadosIds = emptySet())
                                },
                                onToggleSeleccionElemento = { id ->
                                    val actuales = estadoCarpeta.seleccionadosIds
                                    estadoCarpeta = estadoCarpeta.copy(
                                        seleccionadosIds = if (actuales.contains(id)) actuales - id else actuales + id
                                    )
                                },
                                onNuevaCarpeta = {
                                    val nueva = File(estadoCarpeta.rutaCarpeta, "Sin titulo")
                                    if (!nueva.exists()) nueva.mkdirs()
                                    estadoCarpeta = estadoCarpeta(estadoCarpeta.rutaCarpeta)
                                },
                                onEscanearDocumentos = {},
                                onConectarServidor = {},
                                onCambiarModoVista = { modo ->
                                    estadoCarpeta = estadoCarpeta.copy(modoVista = modo)
                                },
                                onOrdenarPor = { criterio ->
                                    estadoCarpeta = estadoCarpeta.copy(
                                        criterioOrden = criterio,
                                        elementos = ordenar(estadoCarpeta.elementos, criterio, estadoCarpeta.ordenAscendente)
                                    )
                                },
                                onAbrirOpcionesVisualizacion = {},
                                onAbrirElemento = { elemento ->
                                    if (elemento.esCarpeta) {
                                        estadoCarpeta = estadoCarpeta(elemento.ruta)
                                    }
                                },
                                onMantenerElemento = { elemento ->
                                    estadoCarpeta = estadoCarpeta.copy(elementoHoja = elemento)
                                },
                                onCerrarHoja = { estadoCarpeta = estadoCarpeta.copy(elementoHoja = null) },
                                onAccionHoja = { elemento, accion ->
                                    estadoCarpeta = estadoCarpeta.copy(elementoHoja = null)
                                    when (accion) {
                                        AccionHojaArchivo.INFORMACION -> mostrarInformacion(elemento)
                                        AccionHojaArchivo.RENOMBRAR -> pedirNombre(elemento) { nuevo ->
                                            estadoCarpeta = estadoCarpeta(estadoCarpeta.rutaCarpeta)
                                        }
                                        AccionHojaArchivo.ELIMINAR -> {
                                            Papelera.mover(File(elemento.ruta))
                                            estadoCarpeta = estadoCarpeta(estadoCarpeta.rutaCarpeta)
                                        }
                                        else -> Unit
                                    }
                                },
                                onAccionLoteCompartir = {},
                                onAccionLoteNuevaCarpeta = {},
                                onAccionLoteMover = {},
                                onAccionLoteMas = {},
                                onSolicitarEliminarLote = { lote ->
                                    estadoCarpeta = estadoCarpeta.copy(confirmarEliminar = lote)
                                },
                                onConfirmarEliminar = { lote ->
                                    for (elemento in lote) {
                                        val archivo = File(elemento.ruta)
                                        if (archivo.isDirectory) archivo.deleteRecursively() else archivo.delete()
                                    }
                                    estadoCarpeta = estadoCarpeta(estadoCarpeta.rutaCarpeta)
                                },
                                onCancelarEliminar = {
                                    estadoCarpeta = estadoCarpeta.copy(confirmarEliminar = emptyList())
                                }
                            )
                            else -> ExplorarScreen(
                                estado = estadoExplorar,
                                onVolver = {
                                    estadoExplorar = if (estadoExplorar.barraLateralAbierta) {
                                        estadoExplorar.copy(barraLateralAbierta = false)
                                    } else {
                                        estadoExplorar.copy(consultaBusqueda = "", elementos = leerCarpeta(rutaDeUbicacion(estadoExplorar.ubicacionActivaId)))
                                    }
                                },
                                onAbrirSelectorCarpeta = { estadoExplorar = estadoExplorar.copy(barraLateralAbierta = true) },
                                onTogglePlegarUbicaciones = {
                                    estadoExplorar = estadoExplorar.copy(ubicacionesPlegadas = !estadoExplorar.ubicacionesPlegadas)
                                },
                                onAbrirEtiquetas = { },
                                onVozBusqueda = { },
                                onSeleccionarPestana = { pestana = it; estadoExplorar = estadoExplorar.copy(pestanaActiva = it) },
                                onAbrirBarraLateral = { estadoExplorar = estadoExplorar.copy(barraLateralAbierta = true) },
                                onCerrarBarraLateral = {
                                    estadoExplorar = estadoExplorar.copy(
                                        barraLateralAbierta = false,
                                        editandoBarraLateral = false
                                    )
                                },
                                onCambiarModoEdicionBarra = {
                                    estadoExplorar = estadoExplorar.copy(editandoBarraLateral = it)
                                },
                                onSeleccionarElementoBarra = { el ->
                                    val ruta = el.ruta
                                    if (el.esEliminados) {
                                        papelera = PapeleraDatos.listar()
                                        enPapelera = true
                                        estadoExplorar = estadoExplorar.copy(barraLateralAbierta = false)
                                    } else estadoExplorar = if (ruta != null) {
                                        estadoExplorar.copy(
                                            tituloPantalla = el.titulo,
                                            ubicacionActivaId = el.id,
                                            elementos = leerCarpeta(ruta),
                                            barraLateralAbierta = false,
                                            editandoBarraLateral = false
                                        )
                                    } else {
                                        estadoExplorar.copy(barraLateralAbierta = false, editandoBarraLateral = false)
                                    }
                                },
                                onMoverFavorito = { desde, hasta ->
                                    val lista = estadoExplorar.favoritos.toMutableList()
                                    if (desde in lista.indices && hasta in lista.indices) {
                                        val item = lista.removeAt(desde)
                                        lista.add(hasta, item)
                                        estadoExplorar = estadoExplorar.copy(favoritos = lista)
                                    }
                                },
                                onOcultarUbicacion = { id ->
                                    estadoExplorar = estadoExplorar.copy(
                                        ubicaciones = estadoExplorar.ubicaciones.filterNot { it.id == id }
                                    )
                                },
                                onCambiarBusqueda = { texto ->
                                    val todos = leerCarpeta(rutaDeUbicacion(estadoExplorar.ubicacionActivaId))
                                    val filtrados = if (texto.isBlank()) todos else todos.filter {
                                        it.nombre.contains(texto, ignoreCase = true)
                                    }
                                    estadoExplorar = estadoExplorar.copy(
                                        consultaBusqueda = texto,
                                        elementos = filtrados
                                    )
                                },
                                onAbrirMenuMas = { estadoExplorar = estadoExplorar.copy(menuMasAbierto = it) },
                                onCambiarModoVista = { estadoExplorar = estadoExplorar.copy(modoVista = it) },
                                onAbrirElemento = { elemento ->
                                    if (elemento.esCarpeta) {
                                        estadoCarpeta = estadoCarpeta(elemento.ruta)
                                        enCarpeta = true
                                    }
                                },
                                onMantenerElemento = {}
                            )
                        }
                    }
                    // Explorar ya dibuja su propia barra flotante; esta es para cuando se entra a una carpeta.
                    if (enCarpeta && !enBuscar && !enPapelera) {
                        BarraPestanasApple(
                            actual = pestana,
                            colores = colores,
                            onElegir = { elegida ->
                                pestana = elegida
                                estadoExplorar = estadoExplorar.copy(pestanaActiva = elegida)
                                enCarpeta = false
                                if (elegida == PestanaRaiz.RECIENTES) {
                                    estadoExplorar = estadoExplorar.copy(
                                        tituloPantalla = "Recientes",
                                        elementos = recientes()
                                    )
                                }
                                if (elegida == PestanaRaiz.EXPLORAR) {
                                    estadoExplorar = estadoInicial()
                                }
                                if (elegida == PestanaRaiz.COMPARTIDOS) {
                                    estadoExplorar = estadoExplorar.copy(
                                        tituloPantalla = "Compartidos",
                                        elementos = emptyList()
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    private fun mostrarInformacion(elemento: ElementoCarpetaUi) {
        val archivo = File(elemento.ruta)
        val formato = SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault())
        val texto = buildString {
            append("Nombre: ").append(elemento.nombre).append("\n\n")
            append("Tipo: ").append(if (elemento.esCarpeta) "Carpeta" else elemento.extension.ifBlank { "Archivo" })
            append("\n\n")
            if (!elemento.esCarpeta) {
                append("Tamano: ").append(Formatter.formatShortFileSize(this@ExplorarActivity, archivo.length()))
                append("\n\n")
            }
            append("Modificado: ").append(formato.format(Date(archivo.lastModified()))).append("\n\n")
            append("Ruta: ").append(archivo.parent ?: "")
        }
        AlertDialog.Builder(this)
            .setTitle("Informacion")
            .setMessage(texto)
            .setPositiveButton("Listo", null)
            .show()
    }

    private fun pedirNombre(elemento: ElementoCarpetaUi, alTerminar: (String) -> Unit) {
        val campo = EditText(this)
        campo.setText(elemento.nombre)
        AlertDialog.Builder(this)
            .setTitle("Renombrar")
            .setView(campo)
            .setPositiveButton("Renombrar") { _, _ ->
                val nuevo = campo.text.toString().trim()
                if (nuevo.isNotEmpty() && nuevo != elemento.nombre) {
                    val origen = File(elemento.ruta)
                    val destino = File(origen.parentFile, nuevo)
                    if (!destino.exists()) origen.renameTo(destino)
                    alTerminar(nuevo)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    /** Apple muestra las carpetas del sistema en el idioma del telefono; hacemos lo mismo. */
    private fun nombreEnEspanol(nombre: String): String = when (nombre) {
        "Download", "Downloads" -> "Descargas"
        "DCIM" -> "Camara"
        "Documents" -> "Documentos"
        "Pictures" -> "Imagenes"
        "Movies" -> "Peliculas"
        "Music" -> "Musica"
        "Alarms" -> "Alarmas"
        "Audiobooks" -> "Audiolibros"
        "Ringtones" -> "Tonos"
        "Notifications" -> "Notificaciones"
        "Podcasts" -> "Podcasts"
        "Android" -> "Android"
        else -> nombre
    }

    private fun rutaDeUbicacion(id: String): String = when (id) {
        "descargas" -> "/storage/emulated/0/Download"
        else -> "/storage/emulated/0"
    }

    private fun estadoInicial(): EstadoExplorarUi = EstadoExplorarUi(
        tituloPantalla = "En mi telefono",
        ubicacionActivaId = "en_mi_telefono",
        modoVista = ModoVistaExplorar.LISTA,
        favoritos = listOf(
            ElementoBarraLateral("fav_desc", "Descargas", "/storage/emulated/0/Download", esFavorito = true),
            ElementoBarraLateral("fav_dcim", "Camara", "/storage/emulated/0/DCIM", esFavorito = true)
        ),
        ubicaciones = listOf(
            ElementoBarraLateral(
                "en_mi_telefono", "En mi telefono", "/storage/emulated/0",
                TipoUbicacionExplorar.EN_MI_IPHONE
            ),
            ElementoBarraLateral(
                "descargas", "Descargas", "/storage/emulated/0/Download",
                TipoUbicacionExplorar.DESCARGAS
            ),
            ElementoBarraLateral(
                "koofr", "Koofr", "https://app.koofr.net/dav/Koofr",
                TipoUbicacionExplorar.KOOFR
            )
        ),
        etiquetas = CarpetaEstiloLocal.coloresEtiqueta.mapIndexed { i, (nombre, hex) ->
            ElementoBarraLateral("tag_$i", nombre, null, colorHex = hex, esEtiqueta = true)
        },
        elementos = leerCarpeta("/storage/emulated/0")
    )

    private fun leerCarpeta(ruta: String): List<ElementoExplorar> {
        val carpeta = File(ruta)
        val hijos = carpeta.listFiles() ?: return emptyList()
        return hijos
            .filterNot { it.isHidden }
            .sortedWith(compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase() })
            .take(500)
            .map { archivo ->
                ElementoExplorar(
                    id = archivo.absolutePath,
                    nombre = nombreEnEspanol(archivo.name),
                    ruta = archivo.absolutePath,
                    esCarpeta = archivo.isDirectory,
                    detalle = detalle(archivo)
                )
            }
    }

    private fun estadoCarpeta(ruta: String): EstadoCarpetaAbiertaUi {
        val carpeta = File(ruta)
        val hijos = carpeta.listFiles() ?: emptyArray()
        val elementos = hijos
            .filterNot { it.isHidden }
            .map { archivo ->
                val extension = archivo.name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                ElementoCarpetaUi(
                    id = archivo.absolutePath,
                    nombre = nombreEnEspanol(archivo.name),
                    ruta = archivo.absolutePath,
                    esCarpeta = archivo.isDirectory,
                    esComprimido = extension in setOf("zip", "rar", "7z", "tar", "gz", "xz"),
                    esVideo = extension in setOf("mp4", "mkv", "mov", "webm", "3gp"),
                    detalle = detalle(archivo),
                    fechaCorta = SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(archivo.lastModified())),
                    pesoCorto = if (archivo.isDirectory) "" else Formatter.formatShortFileSize(this, archivo.length()),
                    metadatoDerecha = if (archivo.isDirectory) "" else Formatter.formatShortFileSize(
                        this, archivo.length()
                    ),
                    tamanoBytes = if (archivo.isDirectory) 0L else archivo.length(),
                    ultimaModificacionMs = archivo.lastModified(),
                    extension = extension
                )
            }
        return EstadoCarpetaAbiertaUi(
            rutaCarpeta = carpeta.absolutePath,
            tituloCarpeta = if (carpeta.absolutePath == "/storage/emulated/0") "En mi telefono" else carpeta.name,
            elementos = ordenar(elementos, CriterioOrdenCarpeta.NOMBRE, true)
        )
    }

    private fun ordenar(
        elementos: List<ElementoCarpetaUi>,
        criterio: CriterioOrdenCarpeta,
        ascendente: Boolean
    ): List<ElementoCarpetaUi> {
        val comparador: Comparator<ElementoCarpetaUi> = when (criterio) {
            CriterioOrdenCarpeta.NOMBRE -> compareBy<ElementoCarpetaUi> { it.nombre.lowercase(Locale.ROOT) }
            CriterioOrdenCarpeta.TIPO -> compareBy<ElementoCarpetaUi> { it.extension }.thenBy { it.nombre.lowercase(Locale.ROOT) }
            CriterioOrdenCarpeta.FECHA -> compareBy<ElementoCarpetaUi> { it.ultimaModificacionMs }
            CriterioOrdenCarpeta.TAMANO -> compareBy<ElementoCarpetaUi> { it.tamanoBytes }
            CriterioOrdenCarpeta.ETIQUETAS -> compareBy<ElementoCarpetaUi> { it.etiquetaNombre ?: "" }
        }
        val ordenados = elementos.sortedWith(comparador)
        return if (ascendente) ordenados else ordenados.reversed()
    }

    private fun estadoBuscar(consulta: String, ruta: String, titulo: String): EstadoBuscarUi = EstadoBuscarUi(
        consulta = consulta,
        ubicacionActualTitulo = titulo,
        ubicacionActualRuta = ruta,
        chipsAmbito = listOf(
            ChipAmbitoBusqueda("ambito_recientes", "Recientes", AmbitoBusqueda.RECIENTES, rutaScope = ruta),
            ChipAmbitoBusqueda("ambito_ubicacion", titulo, AmbitoBusqueda.UBICACION_ACTUAL, rutaScope = ruta)
        ) + CarpetaEstiloLocal.coloresEtiqueta.mapIndexed { i, (nombre, hex) ->
            ChipAmbitoBusqueda("ambito_etiqueta_$i", nombre, AmbitoBusqueda.ETIQUETA, colorHex = hex, rutaScope = ruta)
        },
        busquedasRecientes = emptyList()
    )

    private fun buscar(consulta: String, ruta: String): List<ResultadoBusquedaUi> {
        if (consulta.isBlank()) return emptyList()
        val texto = consulta.lowercase(Locale.ROOT)
        val salida = mutableListOf<ResultadoBusquedaUi>()
        recorrerBusqueda(File(ruta), texto, salida, 0)
        return salida.take(300)
    }

    private fun recorrerBusqueda(
        carpeta: File,
        texto: String,
        salida: MutableList<ResultadoBusquedaUi>,
        profundidad: Int
    ) {
        if (profundidad > 6 || salida.size >= 300) return
        val hijos = carpeta.listFiles() ?: return
        for (hijo in hijos) {
            if (hijo.isHidden) continue
            val nombre = nombreEnEspanol(hijo.name)
            if (nombre.lowercase(Locale.ROOT).contains(texto)) {
                val extension = nombre.substringAfterLast('.', "").lowercase(Locale.ROOT)
                salida.add(
                    ResultadoBusquedaUi(
                        id = hijo.absolutePath,
                        nombre = nombre,
                        ruta = hijo.absolutePath,
                        rutaVisible = carpeta.absolutePath.replace("/storage/emulated/0", "En mi telefono"),
                        esCarpeta = hijo.isDirectory,
                        esVideo = extension in setOf("mp4", "mkv", "mov", "webm"),
                        esComprimido = extension in setOf("zip", "rar", "7z", "tar"),
                        extension = extension,
                        detalle = detalle(hijo),
                        ultimaModificacionMs = hijo.lastModified()
                    )
                )
            }
            if (hijo.isDirectory && !hijo.absolutePath.contains("/Android/")) {
                recorrerBusqueda(hijo, texto, salida, profundidad + 1)
            }
        }
    }

    private fun recientes(): List<ElementoExplorar> {
        val raiz = File("/storage/emulated/0")
        val encontrados = mutableListOf<File>()
        for (sub in listOf("DCIM", "Download", "Pictures", "Movies", "Documents")) {
            val carpeta = File(raiz, sub)
            carpeta.listFiles()?.let { encontrados.addAll(it.filterNot { f -> f.isHidden }) }
        }
        return encontrados
            .sortedByDescending { it.lastModified() }
            .take(200)
            .map { archivo ->
                ElementoExplorar(
                    id = archivo.absolutePath,
                    nombre = nombreEnEspanol(archivo.name),
                    ruta = archivo.absolutePath,
                    esCarpeta = archivo.isDirectory,
                    detalle = detalle(archivo)
                )
            }
    }

    private fun detalle(archivo: File): String {
        val formato = SimpleDateFormat("d MMM", Locale.getDefault())
        return if (archivo.isDirectory) {
            "Carpeta · " + (archivo.listFiles()?.size ?: 0) + " elementos"
        } else {
            Formatter.formatShortFileSize(this, archivo.length()) + " · " +
                formato.format(Date(archivo.lastModified()))
        }
    }
}

@Composable
private fun BarraPestanasApple(
    actual: PestanaRaiz,
    colores: ColoresAppleFiles,
    onElegir: (PestanaRaiz) -> Unit
) {
    val items = listOf(
        Triple(PestanaRaiz.RECIENTES, "Recientes", "🕘"),
        Triple(PestanaRaiz.COMPARTIDOS, "Compartidos", "👥"),
        Triple(PestanaRaiz.EXPLORAR, "Explorar", "📁")
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colores.superficie)
            .height(56.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for ((valor, etiqueta, icono) in items) {
            val activo = valor == actual
            Column(
                modifier = Modifier
                    .clickable { onElegir(valor) }
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BasicText(text = icono, style = TextStyle(fontSize = 18.sp))
                BasicText(
                    text = etiqueta,
                    style = TextStyle(
                        fontSize = 11.sp,
                        fontWeight = if (activo) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (activo) colores.acento else colores.textoSecundario
                    )
                )
            }
        }
    }
}

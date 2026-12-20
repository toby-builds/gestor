package me.zhanghai.android.files.instinct.ui

import androidx.compose.runtime.Immutable
import me.zhanghai.android.files.instinct.CarpetaEstiloLocal
import me.zhanghai.android.files.instinct.EstiloCarpeta

enum class CriterioOrdenCarpeta(val etiqueta: String) {
    NOMBRE("Nombre"),
    TIPO("Tipo"),
    FECHA("Fecha"),
    TAMANO("Tamaño"),
    ETIQUETAS("Etiquetas")
}

enum class AccionHojaArchivo(val etiqueta: String, val destructiva: Boolean = false) {
    ABRIR_CON("Abrir con"),
    VISTA_RAPIDA("Vista rápida"),
    COPIAR("Copiar"),
    MOVER("Mover"),
    MANDAR_A_KOOFR("Mandar a Koofr"),
    COMPRIMIR("Comprimir"),
    COMPRIMIR_VIDEO("Comprimir vídeo…"),
    DESCOMPRIMIR("Descomprimir"),
    DUPLICAR("Duplicar"),
    RENOMBRAR("Renombrar"),
    ETIQUETAS("Etiquetas"),
    FAVORITO("Favorito"),
    COMPARTIR("Compartir"),
    INFORMACION("Información"),
    PERSONALIZAR_CARPETA("Personalizar carpeta y etiquetas"),
    CARPETA_CON_CONTRASENA("Carpeta con contraseña"),
    ELIMINAR("Eliminar", destructiva = true)
}

@Immutable
data class ElementoCarpetaUi(
    val id: String,
    val nombre: String,
    val ruta: String,
    val esCarpeta: Boolean,
    val esComprimido: Boolean = false,
    val esVideo: Boolean = false,
    val esFavorito: Boolean = false,
    val bloqueadaConClave: Boolean = false,
    val detalle: String,
    val metadatoDerecha: String,
    val tamanoBytes: Long,
    val ultimaModificacionMs: Long,
    val extension: String,
    val fechaCorta: String = "",
    val pesoCorto: String = "",
    val etiquetaColorHex: String? = null,
    val etiquetaNombre: String? = null,
    val emojiCarpeta: String? = null
)

@Immutable
data class EstadoCarpetaAbiertaUi(
    val rutaCarpeta: String,
    val tituloCarpeta: String,
    val elementos: List<ElementoCarpetaUi> = emptyList(),
    val modoVista: ModoVistaExplorar = ModoVistaExplorar.LISTA,
    val criterioOrden: CriterioOrdenCarpeta = CriterioOrdenCarpeta.NOMBRE,
    val ordenAscendente: Boolean = true,
    val mostrarExtensiones: Boolean = true,
    val mostrarOcultos: Boolean = false,
    val modoSeleccion: Boolean = false,
    val seleccionadosIds: Set<String> = emptySet(),
    val consultaBusqueda: String = "",
    val busquedaActiva: Boolean = false,
    val menuMasAbierto: Boolean = false,
    val subMenuOrdenAbierto: Boolean = false,
    val elementoHoja: ElementoCarpetaUi? = null,
    val confirmarEliminar: List<ElementoCarpetaUi> = emptyList()
)

/**
 * Puente sin datos falsos sobre los elementos ya resueltos por el motor de Material Files.
 */
object PuenteMaterialFilesCarpeta {

    fun ordenarElementos(
        origen: List<ElementoCarpetaUi>,
        criterio: CriterioOrdenCarpeta,
        ascendente: Boolean,
        mostrarOcultos: Boolean
    ): List<ElementoCarpetaUi> {
        val filtrados = if (mostrarOcultos) origen else origen.filterNot { it.nombre.startsWith(".") }
        val comparador = Comparator<ElementoCarpetaUi> { a, b ->
            // Carpetas primero, igual que en Archivos de Apple
            if (a.esCarpeta != b.esCarpeta) {
                return@Comparator if (a.esCarpeta) -1 else 1
            }
            val cmp = when (criterio) {
                CriterioOrdenCarpeta.NOMBRE -> a.nombre.compareTo(b.nombre, ignoreCase = true)
                CriterioOrdenCarpeta.TIPO -> a.extension.compareTo(b.extension, ignoreCase = true)
                CriterioOrdenCarpeta.FECHA -> a.ultimaModificacionMs.compareTo(b.ultimaModificacionMs)
                CriterioOrdenCarpeta.TAMANO -> a.tamanoBytes.compareTo(b.tamanoBytes)
                CriterioOrdenCarpeta.ETIQUETAS -> (a.etiquetaNombre ?: "").compareTo(
                    b.etiquetaNombre ?: "",
                    ignoreCase = true
                )
            }
            if (ascendente) cmp else -cmp
        }
        return filtrados.sortedWith(comparador)
    }

    fun accionesParaElemento(elemento: ElementoCarpetaUi): List<AccionHojaArchivo> = buildList {
        add(AccionHojaArchivo.ABRIR_CON)
        add(AccionHojaArchivo.VISTA_RAPIDA)
        add(AccionHojaArchivo.COPIAR)
        add(AccionHojaArchivo.MOVER)
        add(AccionHojaArchivo.MANDAR_A_KOOFR)
        add(AccionHojaArchivo.COMPRIMIR)
        if (elemento.esVideo) {
            add(AccionHojaArchivo.COMPRIMIR_VIDEO)
        }
        if (elemento.esComprimido) {
            add(AccionHojaArchivo.DESCOMPRIMIR)
        }
        add(AccionHojaArchivo.DUPLICAR)
        add(AccionHojaArchivo.RENOMBRAR)
        add(AccionHojaArchivo.ETIQUETAS)
        add(AccionHojaArchivo.FAVORITO)
        add(AccionHojaArchivo.COMPARTIR)
        add(AccionHojaArchivo.INFORMACION)
        if (elemento.esCarpeta) {
            add(AccionHojaArchivo.PERSONALIZAR_CARPETA)
            add(AccionHojaArchivo.CARPETA_CON_CONTRASENA)
        }
        add(AccionHojaArchivo.ELIMINAR)
    }

    fun aplicarEstiloLocal(
        elemento: ElementoCarpetaUi,
        estilo: EstiloCarpeta?
    ): ElementoCarpetaUi {
        if (estilo == null) return elemento
        return elemento.copy(
            etiquetaColorHex = estilo.colorHex,
            etiquetaNombre = estilo.etiquetaNombre.ifBlank { null },
            emojiCarpeta = estilo.emojiOIcono.ifBlank { null }
        )
    }
}

/** Exclusivo para @Preview en Android Studio; no se usa en producción. */
fun datosPruebaCarpetaAbiertaPreview(): EstadoCarpetaAbiertaUi {
    val tags = CarpetaEstiloLocal.coloresEtiqueta
    return EstadoCarpetaAbiertaUi(
        rutaCarpeta = "/storage/emulated/0/Download",
        tituloCarpeta = "Descargas",
        modoVista = ModoVistaExplorar.LISTA,
        criterioOrden = CriterioOrdenCarpeta.TAMANO,
        ordenAscendente = false,
        elementos = listOf(
            ElementoCarpetaUi(
                id = "c1",
                nombre = "Actas_2026",
                ruta = "/storage/emulated/0/Download/Actas_2026",
                esCarpeta = true,
                detalle = "Carpeta · 12 elementos",
                metadatoDerecha = "",
                tamanoBytes = 0L,
                ultimaModificacionMs = 1765000000000L,
                extension = "",
                etiquetaColorHex = tags[4].second,
                etiquetaNombre = tags[4].first,
                emojiCarpeta = "📁"
            ),
            ElementoCarpetaUi(
                id = "v1",
                nombre = "Pantalla_Partido.mp4",
                ruta = "/storage/emulated/0/Download/Pantalla_Partido.mp4",
                esCarpeta = false,
                esVideo = true,
                detalle = "Vídeo MPEG-4",
                metadatoDerecha = "42,8 MB",
                tamanoBytes = 44_879_052L,
                ultimaModificacionMs = 1765500000000L,
                extension = "mp4"
            ),
            ElementoCarpetaUi(
                id = "z1",
                nombre = "Respaldo_Arbitros.7z",
                ruta = "/storage/emulated/0/Download/Respaldo_Arbitros.7z",
                esCarpeta = false,
                esComprimido = true,
                detalle = "Archivo 7z",
                metadatoDerecha = "9,1 MB",
                tamanoBytes = 9_542_041L,
                ultimaModificacionMs = 1765100000000L,
                extension = "7z"
            )
        )
    )
}

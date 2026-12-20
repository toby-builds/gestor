package me.zhanghai.android.files.instinct.ui

import androidx.compose.runtime.Immutable
import me.zhanghai.android.files.instinct.CarpetaEstiloLocal

enum class PestanaRaiz(val etiqueta: String) {
    RECIENTES("Recientes"),
    COMPARTIDOS("Compartidos"),
    EXPLORAR("Explorar")
}

enum class ModoVistaExplorar {
    ICONOS,
    LISTA
}

enum class TipoUbicacionExplorar {
    EN_MI_IPHONE,
    ALMACENAMIENTO_GESTOR,
    DESCARGAS,
    KOOFR,
    SERVIDOR_SMB,
    SERVIDOR_SFTP,
    SERVIDOR_WEBDAV,
    RECIENTEMENTE_ELIMINADOS
}

@Immutable
data class ElementoBarraLateral(
    val id: String,
    val titulo: String,
    val ruta: String?,
    val tipoUbicacion: TipoUbicacionExplorar? = null,
    val colorHex: String? = null,
    val visible: Boolean = true,
    val esFavorito: Boolean = false,
    val esEtiqueta: Boolean = false,
    val esEliminados: Boolean = false,
    val esInstinct: Boolean = false
)

@Immutable
data class ElementoExplorar(
    val id: String,
    val nombre: String,
    val ruta: String,
    val esCarpeta: Boolean,
    val conteoElementos: Int? = null,
    val fechaCorta: String = "",
    val pesoCorto: String = "",
    val detalle: String,
    val colorHex: String? = null,
    val emoji: String? = null,
    val marcaEliminado7Dias: Boolean = false
)

@Immutable
data class EstadoExplorarUi(
    val pestanaActiva: PestanaRaiz = PestanaRaiz.EXPLORAR,
    val tituloPantalla: String = "Explorar",
    val carpetaActualTitulo: String = "Explorar",
    val puedeVolver: Boolean = false,
    val ubicacionesPlegadas: Boolean = false,
    val ubicacionActivaId: String = "en_mi_telefono",
    val modoVista: ModoVistaExplorar = ModoVistaExplorar.ICONOS,
    val favoritos: List<ElementoBarraLateral> = emptyList(),
    val ubicaciones: List<ElementoBarraLateral> = emptyList(),
    val etiquetas: List<ElementoBarraLateral> = emptyList(),
    val instinct: ElementoBarraLateral = ElementoBarraLateral(
        id = "instinct",
        titulo = "Instinct",
        ruta = null,
        esInstinct = true
    ),
    val recientementeEliminados: ElementoBarraLateral = ElementoBarraLateral(
        id = "recientemente_eliminados",
        titulo = "Recientemente eliminados",
        ruta = "Gestor/Papelera",
        tipoUbicacion = TipoUbicacionExplorar.RECIENTEMENTE_ELIMINADOS,
        esEliminados = true
    ),
    val elementos: List<ElementoExplorar> = emptyList(),
    val barraLateralAbierta: Boolean = false,
    val editandoBarraLateral: Boolean = false,
    val menuMasAbierto: Boolean = false,
    val consultaBusqueda: String = ""
)

object PuenteMaterialFilesExplorar {

    fun mapearRutaAElemento(
        ruta: String,
        nombre: String,
        esCarpeta: Boolean,
        conteoElementos: Int? = null,
        fechaCorta: String = "",
        pesoCorto: String = "",
        detalle: String,
        estiloLocal: me.zhanghai.android.files.instinct.EstiloCarpeta? = null,
        enPapelera: Boolean = false
    ): ElementoExplorar {
        val detalleFinal = if (enPapelera) {
            if (detalle.isBlank()) "se borra en 7 días" else "$detalle · se borra en 7 días"
        } else {
            detalle
        }
        return ElementoExplorar(
            id = ruta,
            nombre = nombre,
            ruta = ruta,
            esCarpeta = esCarpeta,
            conteoElementos = conteoElementos,
            fechaCorta = fechaCorta,
            pesoCorto = pesoCorto,
            detalle = detalleFinal,
            colorHex = estiloLocal?.colorHex,
            emoji = estiloLocal?.emojiOIcono,
            marcaEliminado7Dias = enPapelera
        )
    }

    fun construirEstadoDesdeMotor(
        ubicacionActivaId: String,
        modoVista: ModoVistaExplorar,
        favoritos: List<ElementoBarraLateral>,
        ubicaciones: List<ElementoBarraLateral>,
        elementosMotor: List<ElementoExplorar>,
        estilosGuardados: List<me.zhanghai.android.files.instinct.EstiloCarpeta>
    ): EstadoExplorarUi {
        val etiquetas = CarpetaEstiloLocal.coloresEtiqueta.mapIndexed { idx, (nombre, hex) ->
            val coinciden = estilosGuardados.count { it.etiquetaNombre.equals(nombre, ignoreCase = true) }
            ElementoBarraLateral(
                id = "etiqueta_$idx",
                titulo = if (coinciden > 0) "$nombre ($coinciden)" else nombre,
                ruta = null,
                colorHex = hex,
                esEtiqueta = true
            )
        }
        val ubicacionActual = ubicaciones.firstOrNull { it.id == ubicacionActivaId }
            ?: favoritos.firstOrNull { it.id == ubicacionActivaId }

        return EstadoExplorarUi(
            tituloPantalla = "Explorar",
            carpetaActualTitulo = ubicacionActual?.titulo ?: "Explorar",
            ubicacionActivaId = ubicacionActivaId,
            modoVista = modoVista,
            favoritos = favoritos.filter { it.visible },
            ubicaciones = ubicaciones.filter { it.visible },
            etiquetas = etiquetas,
            elementos = elementosMotor
        )
    }
}

/** Exclusivo para @Preview en Android Studio; no se usa en producción. */
fun datosPruebaExplorarPreview(): EstadoExplorarUi = EstadoExplorarUi(
    pestanaActiva = PestanaRaiz.EXPLORAR,
    tituloPantalla = "Explorar",
    carpetaActualTitulo = "Explorar",
    ubicacionActivaId = "en_mi_telefono",
    modoVista = ModoVistaExplorar.ICONOS,
    favoritos = listOf(
        ElementoBarraLateral("fav_docs", "Documentos", "/storage/emulated/0/Documents", esFavorito = true),
        ElementoBarraLateral("fav_desc", "Descargas", "/storage/emulated/0/Download", esFavorito = true)
    ),
    ubicaciones = listOf(
        ElementoBarraLateral("en_mi_telefono", "En mi teléfono", "/storage/emulated/0", TipoUbicacionExplorar.EN_MI_IPHONE),
        ElementoBarraLateral("gestor_storage", "Almacenamiento del Gestor", "/storage/emulated/0/Gestor", TipoUbicacionExplorar.ALMACENAMIENTO_GESTOR),
        ElementoBarraLateral("recientemente_eliminados", "Recientemente eliminados", "/storage/emulated/0/Gestor/Papelera", TipoUbicacionExplorar.RECIENTEMENTE_ELIMINADOS, esEliminados = true),
        ElementoBarraLateral("koofr", "Koofr", "https://app.koofr.net/dav/Koofr", TipoUbicacionExplorar.KOOFR),
        ElementoBarraLateral("smb_nas", "NAS SMB", "smb://nas.local/archivos", TipoUbicacionExplorar.SERVIDOR_SMB)
    ),
    etiquetas = CarpetaEstiloLocal.coloresEtiqueta.mapIndexed { i, (nombre, hex) ->
        ElementoBarraLateral("tag_$i", nombre, null, colorHex = hex, esEtiqueta = true)
    },
    elementos = listOf(
        ElementoExplorar("1", "Capturas", "/storage/emulated/0/DCIM/Screenshots", true, conteoElementos = 5, detalle = "5 elementos", colorHex = "#007AFF"),
        ElementoExplorar("2", "Acta_Liga.pdf", "/storage/emulated/0/Download/Acta_Liga.pdf", false, fechaCorta = "19/12/26", pesoCorto = "1,8 MB", detalle = "PDF"),
        ElementoExplorar("3", "Grabacion_01.mp4", "/storage/emulated/0/Movies/Grabacion_01.mp4", false, fechaCorta = "18/12/26", pesoCorto = "18,4 MB", detalle = "MP4")
    )
)

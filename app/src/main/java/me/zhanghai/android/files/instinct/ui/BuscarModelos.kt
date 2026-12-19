package me.zhanghai.android.files.instinct.ui

import androidx.compose.runtime.Immutable
import me.zhanghai.android.files.instinct.CarpetaEstiloLocal

enum class AmbitoBusqueda {
    RECIENTES,
    UBICACION_ACTUAL,
    ETIQUETA
}

@Immutable
data class ChipAmbitoBusqueda(
    val id: String,
    val titulo: String,
    val ambito: AmbitoBusqueda,
    val colorHex: String? = null,
    val rutaScope: String? = null,
    val etiquetaNombre: String? = null
)

@Immutable
data class ResultadoBusquedaUi(
    val id: String,
    val nombre: String,
    val ruta: String,
    val rutaVisible: String,
    val esCarpeta: Boolean,
    val esVideo: Boolean = false,
    val esComprimido: Boolean = false,
    val extension: String = "",
    val detalle: String = "",
    val colorHex: String? = null,
    val ultimaModificacionMs: Long = 0L
)

@Immutable
data class EstadoBuscarUi(
    val consulta: String = "",
    val campoEnfocado: Boolean = false,
    val tecladoVisible: Boolean = false,
    val verMasResultados: Boolean = false,
    val ubicacionActualTitulo: String = "En mi teléfono",
    val ubicacionActualRuta: String = "/storage/emulated/0",
    val chipActivoId: String = "ambito_ubicacion",
    val chipsAmbito: List<ChipAmbitoBusqueda> = emptyList(),
    val busquedasRecientes: List<String> = emptyList(),
    val resultados: List<ResultadoBusquedaUi> = emptyList(),
    val cargando: Boolean = false
)

/**
 * Puente sin datos falsos sobre los resultados ya resueltos por el motor de Material Files.
 */
object PuenteMaterialFilesBuscar {

    fun construirChipsAmbito(
        ubicacionTitulo: String,
        ubicacionRuta: String
    ): List<ChipAmbitoBusqueda> = buildList {
        add(
            ChipAmbitoBusqueda(
                id = "ambito_recientes",
                titulo = "Recientes",
                ambito = AmbitoBusqueda.RECIENTES
            )
        )
        add(
            ChipAmbitoBusqueda(
                id = "ambito_ubicacion",
                titulo = ubicacionTitulo,
                ambito = AmbitoBusqueda.UBICACION_ACTUAL,
                rutaScope = ubicacionRuta
            )
        )
        CarpetaEstiloLocal.coloresEtiqueta.forEachIndexed { idx, (nombre, hex) ->
            add(
                ChipAmbitoBusqueda(
                    id = "ambito_tag_$idx",
                    titulo = nombre,
                    ambito = AmbitoBusqueda.ETIQUETA,
                    colorHex = hex,
                    etiquetaNombre = nombre
                )
            )
        }
    }

    fun filtrarResultados(
        origen: List<ResultadoBusquedaUi>,
        consulta: String,
        chipActivo: ChipAmbitoBusqueda?,
        limiteInicial: Int = 12,
        expandido: Boolean = false
    ): List<ResultadoBusquedaUi> {
        val limpia = consulta.trim()
        val filtrados = origen.filter { item ->
            val coincideChip = when (chipActivo?.ambito) {
                AmbitoBusqueda.RECIENTES -> item.ultimaModificacionMs > 0L
                AmbitoBusqueda.UBICACION_ACTUAL -> {
                    val scope = chipActivo.rutaScope
                    scope.isNullOrBlank() || item.ruta.startsWith(scope)
                }
                AmbitoBusqueda.ETIQUETA -> {
                    val hex = chipActivo.colorHex
                    hex != null && item.colorHex.equals(hex, ignoreCase = true)
                }
                null -> true
            }
            val coincideTexto = limpia.isEmpty() ||
                item.nombre.contains(limpia, ignoreCase = true) ||
                item.rutaVisible.contains(limpia, ignoreCase = true)
            coincideChip && coincideTexto
        }
        return if (expandido) filtrados else filtrados.take(limiteInicial)
    }
}

/** Exclusivo para @Preview en Android Studio; no se usa en producción. */
fun datosPruebaBuscarPreview(): EstadoBuscarUi {
    val chips = PuenteMaterialFilesBuscar.construirChipsAmbito(
        ubicacionTitulo = "En mi teléfono",
        ubicacionRuta = "/storage/emulated/0"
    )
    return EstadoBuscarUi(
        consulta = "acta",
        campoEnfocado = true,
        tecladoVisible = true,
        chipActivoId = "ambito_ubicacion",
        chipsAmbito = chips,
        busquedasRecientes = listOf("acta", "capturas", "arbitros.7z", "grabacion"),
        resultados = listOf(
            ResultadoBusquedaUi(
                id = "r1",
                nombre = "Acta_Jornada_04.pdf",
                ruta = "/storage/emulated/0/Documents/Liga/Acta_Jornada_04.pdf",
                rutaVisible = "En mi teléfono · Documents/Liga",
                esCarpeta = false,
                extension = "pdf",
                detalle = "1,4 MB · Hoy",
                colorHex = "#E53935",
                ultimaModificacionMs = 1765600000000L
            ),
            ResultadoBusquedaUi(
                id = "r2",
                nombre = "Actas_Cabimas",
                ruta = "/storage/emulated/0/Gestor/Actas_Cabimas",
                rutaVisible = "En mi teléfono · Gestor",
                esCarpeta = true,
                detalle = "Carpeta · 8 elementos",
                colorHex = "#1E88E5",
                ultimaModificacionMs = 1765500000000L
            ),
            ResultadoBusquedaUi(
                id = "r3",
                nombre = "Acta_Final_Lifustar.pdf",
                ruta = "/storage/emulated/0/Download/Acta_Final_Lifustar.pdf",
                rutaVisible = "En mi teléfono · Download",
                esCarpeta = false,
                extension = "pdf",
                detalle = "920 KB · Ayer",
                ultimaModificacionMs = 1765400000000L
            )
        )
    )
}

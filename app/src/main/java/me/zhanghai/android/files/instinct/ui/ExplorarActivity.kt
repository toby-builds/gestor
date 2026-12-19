package me.zhanghai.android.files.instinct.ui

import android.os.Bundle
import android.text.format.Formatter
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import me.zhanghai.android.files.instinct.CarpetaEstiloLocal

/**
 * Pantalla 1 de la replica: Explorar, tal como la tiene el Archivos de Apple.
 * Los datos salen del almacenamiento real del telefono; el motor del cascaron no se toca.
 */
class ExplorarActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var estado by remember { mutableStateOf(estadoInicial()) }
            ExplorarScreen(
                estado = estado,
                onAbrirBarraLateral = { estado = estado.copy(barraLateralAbierta = true) },
                onCerrarBarraLateral = {
                    estado = estado.copy(barraLateralAbierta = false, editandoBarraLateral = false)
                },
                onCambiarModoEdicionBarra = { estado = estado.copy(editandoBarraLateral = it) },
                onSeleccionarElementoBarra = { el ->
                    val ruta = el.ruta
                    estado = if (ruta != null) {
                        estado.copy(
                            tituloPantalla = el.titulo,
                            ubicacionActivaId = el.id,
                            elementos = leerCarpeta(ruta),
                            barraLateralAbierta = false,
                            editandoBarraLateral = false
                        )
                    } else {
                        estado.copy(barraLateralAbierta = false, editandoBarraLateral = false)
                    }
                },
                onMoverFavorito = { desde, hasta ->
                    val lista = estado.favoritos.toMutableList()
                    if (desde in lista.indices && hasta in lista.indices) {
                        val item = lista.removeAt(desde)
                        lista.add(hasta, item)
                        estado = estado.copy(favoritos = lista)
                    }
                },
                onOcultarUbicacion = { id ->
                    estado = estado.copy(ubicaciones = estado.ubicaciones.filterNot { it.id == id })
                },
                onCambiarBusqueda = { estado = estado.copy(consultaBusqueda = it) },
                onAbrirMenuMas = { estado = estado.copy(menuMasAbierto = it) },
                onCambiarModoVista = { estado = estado.copy(modoVista = it) },
                onAbrirElemento = { elemento ->
                    if (elemento.esCarpeta) {
                        estado = estado.copy(
                            tituloPantalla = elemento.nombre,
                            elementos = leerCarpeta(elemento.ruta)
                        )
                    }
                },
                onMantenerElemento = {}
            )
        }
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
        val formatoFecha = SimpleDateFormat("d MMM", Locale.getDefault())
        return hijos
            .sortedWith(compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase() })
            .take(400)
            .map { archivo ->
                val detalle = if (archivo.isDirectory) {
                    val cuantos = archivo.listFiles()?.size ?: 0
                    "Carpeta · " + cuantos + " elementos"
                } else {
                    Formatter.formatShortFileSize(this, archivo.length()) + " · " +
                        formatoFecha.format(Date(archivo.lastModified()))
                }
                ElementoExplorar(
                    id = archivo.absolutePath,
                    nombre = archivo.name,
                    ruta = archivo.absolutePath,
                    esCarpeta = archivo.isDirectory,
                    detalle = detalle
                )
            }
    }
}

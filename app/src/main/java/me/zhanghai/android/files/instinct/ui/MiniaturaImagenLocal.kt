package me.zhanghai.android.files.instinct.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object CacheMiniaturasGestor {

    private val extensionesImagen = setOf("jpg", "jpeg", "png", "webp", "bmp", "gif", "heic", "heif")

    private val cache = object : LruCache<String, Bitmap>(calcularMemoriaCacheKb()) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    private fun calcularMemoriaCacheKb(): Int {
        val maxKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
        return (maxKb / 8).coerceIn(4 * 1024, 32 * 1024)
    }

    fun esImagenSoportada(nombre: String, extension: String): Boolean {
        val ext = extension.ifBlank { nombre.substringAfterLast('.', "") }.lowercase()
        return ext in extensionesImagen
    }

    suspend fun cargarMiniatura(
        ruta: String,
        nombre: String,
        extension: String,
        tamanoPx: Int
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (!esImagenSoportada(nombre, extension)) return@withContext null
        val archivo = File(ruta)
        if (!archivo.exists() || !archivo.isFile || archivo.length() <= 0L) return@withContext null

        val clave = "$ruta|${tamanoPx}|${archivo.lastModified()}"
        cache.get(clave)?.let { existente ->
            if (!existente.isRecycled) return@withContext existente
        }

        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        runCatching {
            BitmapFactory.decodeFile(archivo.absolutePath, bounds)
        }.onFailure { return@withContext null }

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

        val destino = tamanoPx.coerceAtLeast(48)
        val opciones = BitmapFactory.Options().apply {
            inSampleSize = calcularInSampleSize(bounds.outWidth, bounds.outHeight, destino, destino)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val decodificado = runCatching {
            BitmapFactory.decodeFile(archivo.absolutePath, opciones)
        }.getOrNull() ?: return@withContext null

        val recortado = recorteCuadradoCentrado(decodificado, destino)
        if (recortado !== decodificado && !decodificado.isRecycled) {
            decodificado.recycle()
        }

        cache.put(clave, recortado)
        recortado
    }

    private fun calcularInSampleSize(ancho: Int, alto: Int, reqAncho: Int, reqAlto: Int): Int {
        var inSampleSize = 1
        if (alto > reqAlto || ancho > reqAncho) {
            val mitadAlto = alto / 2
            val mitadAncho = ancho / 2
            while ((mitadAlto / inSampleSize) >= reqAlto && (mitadAncho / inSampleSize) >= reqAncho) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun recorteCuadradoCentrado(origen: Bitmap, lado: Int): Bitmap {
        val w = origen.width
        val h = origen.height
        if (w <= 0 || h <= 0) return origen
        val tam = minOf(w, h)
        val x = (w - tam) / 2
        val y = (h - tam) / 2
        val cuadrado = Bitmap.createBitmap(origen, x, y, tam, tam)
        if (tam == lado) return cuadrado
        val escalado = Bitmap.createScaledBitmap(cuadrado, lado, lado, true)
        if (escalado !== cuadrado && !cuadrado.isRecycled) {
            cuadrado.recycle()
        }
        return escalado
    }
}

@Composable
fun MiniaturaRealORespaldo(
    ruta: String,
    nombre: String,
    extension: String,
    esCarpeta: Boolean,
    esVideo: Boolean,
    esComprimido: Boolean,
    bloqueadaConClave: Boolean,
    emojiCarpeta: String?,
    colorTinte: Color,
    tamano: Dp,
    colores: ColoresAppleFiles,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val tamanoPx = with(density) { tamano.roundToPx().coerceAtLeast(48) }

    if (esCarpeta) {
        Box(
            modifier = modifier
                .size(width = tamano, height = tamano * 0.81f)
                .clip(RoundedCornerShape(10.dp))
                .background(colorTinte),
            contentAlignment = Alignment.Center
        ) {
            BasicText(
                text = if (bloqueadaConClave) "🔒" else (emojiCarpeta ?: "📁"),
                color = { Color.White },
                style = TextStyle(fontSize = MetricasAppleFiles.tamanoIconoMiniatura)
            )
        }
        return
    }

    val bitmapState = produceState<Bitmap?>(initialValue = null, key1 = ruta, key2 = tamanoPx) {
        value = CacheMiniaturasGestor.cargarMiniatura(
            ruta = ruta,
            nombre = nombre,
            extension = extension,
            tamanoPx = tamanoPx
        )
    }

    val bitmap = bitmapState.value
    Box(
        modifier = modifier
            .size(tamano)
            .clip(RoundedCornerShape(8.dp))
            .background(colores.fondo)
            .border(0.5.dp, colores.separador, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null && !bitmap.isRecycled) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(tamano)
            )
        } else {
            val respaldo = when {
                esVideo -> "🎬"
                esComprimido -> "🗜"
                extension.equals("pdf", true) -> "📄"
                else -> "📎"
            }
            BasicText(
                text = respaldo,
                color = { colores.textoSecundario },
                style = TextStyle(fontSize = MetricasAppleFiles.tamanoIconoMiniatura)
            )
        }
    }
}

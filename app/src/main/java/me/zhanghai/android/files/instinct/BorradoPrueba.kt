package me.zhanghai.android.files.instinct

import android.os.Environment
import java.io.File

/**
 * Prueba de borrado pedida por Toby: una carpeta llamada exactamente "toby de prueba" en el
 * almacenamiento interno compartido, con dos archivos de prueba dentro. El borrado solo puede
 * tocar lo que esta dentro de esa carpeta; nunca la carpeta, nunca nada fuera de ella.
 */
object BorradoPrueba {
    const val NOMBRE_CARPETA = "toby de prueba"

    data class Resultado(
        val ok: Boolean,
        val motivo: String,
        val archivos: Int,
        val bytes: Long,
        val detalle: List<String>
    )

    private fun carpeta(): File = File(Environment.getExternalStorageDirectory(), NOMBRE_CARPETA)

    fun preparar(): Resultado {
        val base = carpeta()
        if (!base.exists() && !base.mkdirs()) {
            return Resultado(false, "no se pudo crear la carpeta", 0, 0L, emptyList())
        }
        val detalle = mutableListOf<String>()
        var bytes = 0L
        for (nombre in listOf("prueba-1.txt", "prueba-2.txt")) {
            val archivo = File(base, nombre)
            if (!archivo.exists()) {
                archivo.writeText("Archivo de prueba del Gestor. Se puede borrar.\n")
            }
            detalle.add(nombre + " (" + archivo.length() + " bytes)")
            bytes += archivo.length()
        }
        return Resultado(true, "carpeta de prueba lista", 2, bytes, detalle)
    }

    fun borrar(): Resultado {
        val base = carpeta()
        if (!base.exists() || !base.isDirectory) {
            return Resultado(false, "no existe la carpeta de prueba", 0, 0L, emptyList())
        }
        val baseCanonica = base.canonicalFile
        val hijos = base.listFiles() ?: emptyArray()
        val detalle = mutableListOf<String>()
        var borrados = 0
        var bytes = 0L
        for (hijo in hijos) {
            val canonico = try {
                hijo.canonicalFile
            } catch (e: Exception) {
                continue
            }
            // Cinturon y tirantes: solo lo que este de verdad dentro de la carpeta de prueba.
            if (canonico.parentFile != baseCanonica) continue
            if (!hijo.name.startsWith("prueba-")) continue
            val tamano = hijo.length()
            if (hijo.delete()) {
                borrados++
                bytes += tamano
                detalle.add(hijo.name)
            } else {
                detalle.add("no se pudo borrar " + hijo.name)
            }
        }
        return Resultado(true, "borrado de prueba hecho", borrados, bytes, detalle)
    }
}

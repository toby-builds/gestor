package me.zhanghai.android.files.instinct

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject

object Trabajo {

    fun ejecutar(context: Context) {
        val ordenes = try {
            Cola.obtenerOrdenes()
        } catch (e: Exception) {
            return
        }
        for (orden in ordenes) {
            when (orden.tipo) {
                "contar" -> contar(context, orden)
                "borrar" -> rechazar(orden, "el borrado se enciende en el paso 3; esta version solo cuenta")
                else -> rechazar(orden, "tipo de orden desconocido: " + orden.tipo)
            }
        }
    }

    private fun contar(context: Context, orden: Orden) {
        if (!tieneAcceso(context)) {
            val detalle = JSONObject().put("motivo", "falta el acceso a todos los archivos")
            Cola.enviarRecibo(orden.id, "necesita_permiso", 0, 0L, detalle)
            Avisos.mostrar(
                context,
                "Instinct necesita permiso",
                "Toca aqui y dale \"Acceso a todos los archivos\" para poder contar y limpiar.",
                abrirPermiso = true
            )
            return
        }
        val conteo = Contador.contarApksDeHoy()
        val detalle = JSONObject().apply {
            put("modelo", Build.MODEL)
            put("android", Build.VERSION.RELEASE)
            put("reglas", JSONArray().apply {
                for (regla in orden.reglas) put(JSONObject().put("que", regla.que))
            })
            put("dentro_de_permitidas", conteo.permitidos)
            put("bytes_en_permitidas", conteo.permitidosBytes)
            put("carpetas", JSONArray().apply {
                for (carpeta in conteo.carpetas.take(15)) {
                    put(
                        JSONObject()
                            .put("ruta", carpeta.ruta)
                            .put("archivos", carpeta.archivos)
                            .put("bytes", carpeta.bytes)
                    )
                }
            })
        }
        Cola.enviarRecibo(orden.id, "hecha", conteo.archivos, conteo.bytes, detalle)
        Avisos.mostrar(
            context,
            "Instinct: " + conteo.archivos + " APK de hoy",
            Contador.formatearBytes(conteo.bytes) + " en total; " + conteo.permitidos +
                " dentro de carpetas permitidas. No se borro nada."
        )
    }

    private fun rechazar(orden: Orden, motivo: String) {
        val detalle = JSONObject().put("motivo", motivo)
        Cola.enviarRecibo(orden.id, "rechazada", 0, 0L, detalle)
    }

    private fun tieneAcceso(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager()
        }
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
    }
}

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
                "preparar_prueba" -> prepararPrueba(context, orden)
                "borrar_prueba" -> borrarPrueba(context, orden)
                "borrar" -> borrarGeneral(context, orden)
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
        // Regla de Toby: el trabajo interno (conteo, guardian, duplicados) se reporta a la cola
        // en silencio. En el telefono solo aparece lo que pida una decision o una accion suya.
        Cola.enviarRecibo(orden.id, "hecha", conteo.archivos, conteo.bytes, detalle)
    }


    private fun prepararPrueba(context: Context, orden: Orden) {
        if (!tieneAcceso(context)) {
            Cola.enviarRecibo(
                orden.id, "necesita_permiso", 0, 0L,
                JSONObject().put("motivo", "falta el acceso a todos los archivos")
            )
            Avisos.mostrar(
                context,
                "Instinct necesita permiso",
                "Toca aqui y dale \"Acceso a todos los archivos\" para poder preparar y borrar la prueba.",
                abrirPermiso = true
            )
            return
        }
        val resultado = BorradoPrueba.preparar()
        val detalle = JSONObject().apply {
            put("carpeta", BorradoPrueba.NOMBRE_CARPETA)
            put("motivo", resultado.motivo)
            put("archivos", JSONArray().apply { for (d in resultado.detalle) put(d) })
        }
        Cola.enviarRecibo(
            orden.id,
            if (resultado.ok) "hecha" else "rechazada",
            resultado.archivos, resultado.bytes, detalle
        )
    }

    private fun borrarPrueba(context: Context, orden: Orden) {
        if (!tieneAcceso(context)) {
            Cola.enviarRecibo(
                orden.id, "necesita_permiso", 0, 0L,
                JSONObject().put("motivo", "falta el acceso a todos los archivos")
            )
            Avisos.mostrar(
                context,
                "Instinct necesita permiso",
                "Toca aqui y dale \"Acceso a todos los archivos\" para poder borrar la prueba.",
                abrirPermiso = true
            )
            return
        }
        if (!orden.confirmado) {
            rechazar(orden, "la orden de borrado no viene confirmada; no se toco nada")
            return
        }
        val resultado = BorradoPrueba.borrar()
        val detalle = JSONObject().apply {
            put("carpeta", BorradoPrueba.NOMBRE_CARPETA)
            put("motivo", resultado.motivo)
            put("confirmada", true)
            put("archivos", JSONArray().apply { for (d in resultado.detalle) put(d) })
        }
        Cola.enviarRecibo(
            orden.id,
            if (resultado.ok) "hecha" else "rechazada",
            resultado.archivos, resultado.bytes, detalle
        )
    }


    private fun borrarGeneral(context: Context, orden: Orden) {
        if (!tieneAcceso(context)) {
            Cola.enviarRecibo(
                orden.id, "necesita_permiso", 0, 0L,
                JSONObject().put("motivo", "falta el acceso a todos los archivos")
            )
            Avisos.mostrar(
                context,
                "Instinct necesita permiso",
                "Toca aqui y dale \"Acceso a todos los archivos\" para poder borrar.",
                abrirPermiso = true
            )
            return
        }
        if (!Claves.PERMITIR_BORRADO) {
            rechazar(orden, "el borrado esta apagado en esta compilacion")
            return
        }
        if (!orden.confirmado) {
            rechazar(orden, "la orden de borrado no viene confirmada; no se toco nada")
            return
        }
        if (orden.reglas.isEmpty()) {
            rechazar(orden, "la orden de borrado no dice que borrar; no se toco nada")
            return
        }
        val resultado = Borrado.ejecutar(orden.reglas, Claves.PERMITIR_PAPELERA)
        val detalle = JSONObject().apply {
            put("confirmada", true)
            put("papelera", Claves.PERMITIR_PAPELERA)
            put("total_archivos", resultado.archivos)
            put("total_bytes", resultado.bytes)
            put("recortado", resultado.recortado)
            put("archivos", JSONArray().apply { for (ruta in resultado.borrados) put(ruta) })
            put("errores", JSONArray().apply { for (ruta in resultado.errores) put(ruta) })
        }
        Cola.enviarRecibo(orden.id, "hecha", resultado.archivos, resultado.bytes, detalle)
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

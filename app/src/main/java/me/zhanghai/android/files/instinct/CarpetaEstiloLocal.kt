package me.zhanghai.android.files.instinct

import android.content.Context
import org.json.JSONObject

data class EstiloCarpeta(
    val rutaNormalizada: String,
    val colorHex: String,
    val emojiOIcono: String,
    val etiquetaNombre: String
)

object CarpetaEstiloLocal {

    private const val PREFS_NAME = "gestor_instinct_estilos_carpeta"
    private const val KEY_MAPA_JSON = "mapa_estilos_json"

    val coloresEtiqueta: List<Pair<String, String>> = listOf(
        // Tonos suaves, como los puntos de etiqueta del Archivos de Apple.
        "Rojo" to "#FF7B72",
        "Naranja" to "#FFB55E",
        "Amarillo" to "#FFD86B",
        "Verde" to "#7ED08A",
        "Azul" to "#6FB3F2",
        "Morado" to "#C08BE0",
        "Gris" to "#B0B0B5"
    )

    fun guardarEstilo(context: Context, estilo: EstiloCarpeta) {
        val clave = GuardianConfig.normalizarRuta(estilo.rutaNormalizada)
        val raiz = leerRaiz(context)
        raiz.put(
            clave,
            JSONObject().apply {
                put("colorHex", estilo.colorHex)
                put("emojiOIcono", estilo.emojiOIcono)
                put("etiquetaNombre", estilo.etiquetaNombre)
            }
        )
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MAPA_JSON, raiz.toString())
            .apply()
    }

    fun obtenerEstilo(context: Context, ruta: String): EstiloCarpeta? {
        val clave = GuardianConfig.normalizarRuta(ruta)
        val raiz = leerRaiz(context)
        val obj = raiz.optJSONObject(clave) ?: return null
        return EstiloCarpeta(
            rutaNormalizada = clave,
            colorHex = obj.optString("colorHex", "#1E88E5"),
            emojiOIcono = obj.optString("emojiOIcono", "📁"),
            etiquetaNombre = obj.optString("etiquetaNombre", "")
        )
    }

    fun listarTodos(context: Context): List<EstiloCarpeta> {
        val raiz = leerRaiz(context)
        val keys = raiz.keys()
        val salida = mutableListOf<EstiloCarpeta>()
        while (keys.hasNext()) {
            val clave = keys.next()
            obtenerEstilo(context, clave)?.let { salida.add(it) }
        }
        return salida.sortedBy { it.rutaNormalizada }
    }

    fun eliminarEstilo(context: Context, ruta: String) {
        val clave = GuardianConfig.normalizarRuta(ruta)
        val raiz = leerRaiz(context)
        if (raiz.has(clave)) {
            raiz.remove(clave)
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_MAPA_JSON, raiz.toString())
                .apply()
        }
    }

    private fun leerRaiz(context: Context): JSONObject {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_MAPA_JSON, null)
            ?: return JSONObject()
        return runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
    }
}

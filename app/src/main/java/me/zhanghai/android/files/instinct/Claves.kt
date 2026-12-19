package me.zhanghai.android.files.instinct

/**
 * Datos de conexion con la cola de ordenes.
 * El valor de CLAVE_APARATO se sustituye en la compilacion por la clave real del
 * aparato (secreto COLA_DEVICE_KEY del repositorio).
 */
object Claves {
    const val URL_BASE = "https://archivos-cola.cesarronier.workers.dev"
    const val CLAVE_APARATO = "SIN_CLAVE"
    const val DISPOSITIVO = "tecno-pova-4"
    // El borrado real se enciende en el paso 3 del plan. Hasta entonces, toda orden de borrar
    // se devuelve rechazada con su motivo y no se toca ningun archivo.
    const val PERMITIR_BORRADO = false
}

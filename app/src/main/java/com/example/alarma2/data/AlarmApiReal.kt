package com.example.alarma2

import java.net.HttpURLConnection
import java.net.URL

class AlarmApiReal(private val base: String) : AlarmApi {

    private fun norm(): String {
        var b = base.trim()
        if (!b.startsWith("http://") && !b.startsWith("https://")) b = "http://$b"
        return b.trimEnd('/')
    }

    private fun get(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = "GET"
        c.connectTimeout = 3000
        c.readTimeout = 3000
        return c.inputStream.bufferedReader().use { it.readText() }
    }

    private fun hit(path: String): Boolean = try {
        get(norm() + path + "?t=" + System.currentTimeMillis())
        true
    } catch (_: Exception) { false }

    override fun on(): Boolean  = hit("/activar")
    override fun off(): Boolean = hit("/detener")

    override fun status(): AlarmStatus? {
        // 1) JSON en /status
        try {
            val txt = get(norm() + "/status?t=" + System.currentTimeMillis())
            val a = """"alarma"\s*:\s*(true|false)""".toRegex().find(txt)?.groupValues?.get(1)?.toBoolean()
            val m = """"mov"\s*:\s*(true|false)""".toRegex().find(txt)?.groupValues?.get(1)?.toBoolean()
            if (a != null && m != null) return AlarmStatus(a, m)
        } catch (_: Exception) { /* fallback */ }

        // 2) Fallback: parsear raíz (HTML) con palabras clave
        return try {
            val txt = get(norm() + "/?t=" + System.currentTimeMillis()).uppercase()
            val alarmaActiva = txt.contains("ACTIVA")
            val movimiento   = txt.contains("DETECTADO")
            if (!txt.contains("ACTIVA") && !txt.contains("DESACTIVADA") && !txt.contains("DETENIDA")) null
            else AlarmStatus(alarmaActiva, movimiento)
        } catch (_: Exception) {
            null
        }
    }
}



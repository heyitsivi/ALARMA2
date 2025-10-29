package com.example.alarma2

class AlarmRepository(private val api: AlarmApi) {
    fun on(): Boolean = api.on()
    fun off(): Boolean = api.off()
    fun status(): AlarmStatus? = api.status()
}


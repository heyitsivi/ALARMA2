package com.example.alarma2

data class AlarmStatus(val alarma: Boolean, val mov: Boolean)

interface AlarmApi {
    fun on(): Boolean
    fun off(): Boolean
    fun status(): AlarmStatus?
}

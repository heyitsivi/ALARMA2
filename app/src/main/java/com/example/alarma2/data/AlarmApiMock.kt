package com.example.alarma2

class AlarmApiMock : AlarmApi {
    private var activa = false
    private var mov = false

    private val pulseMs = 1200L
    private val idleMinMs = 1500L
    private val idleMaxMs = 4000L
    private var inPulse = false
    private var pulseEndsAt = 0L
    private var nextChangeAt = System.currentTimeMillis() + 2000L

    override fun on(): Boolean {
        activa = true
        scheduleNextPulse()
        return true
    }

    override fun off(): Boolean {
        activa = false
        mov = false
        inPulse = false
        return true
    }

    override fun status(): AlarmStatus {
        val now = System.currentTimeMillis()
        if (!activa) {
            mov = false
            inPulse = false
        } else {
            if (inPulse) {
                mov = now < pulseEndsAt
                if (!mov) { inPulse = false; scheduleNextPulse() }
            } else {
                mov = false
                if (now >= nextChangeAt) {
                    inPulse = true
                    mov = true
                    pulseEndsAt = now + pulseMs
                }
            }
        }
        return AlarmStatus(activa, mov)
    }

    private fun scheduleNextPulse() {
        val idle = (idleMinMs..idleMaxMs).random()
        nextChangeAt = System.currentTimeMillis() + idle
    }
}


package com.example.alarma2

import android.content.Context

class AuthRepository(ctx: Context) {
    private val db = UserDbHelper(ctx)
    fun login(email: String, pass: String) = db.validate(email, pass)
    fun register(email: String, pass: String) = db.register(email, pass)
}



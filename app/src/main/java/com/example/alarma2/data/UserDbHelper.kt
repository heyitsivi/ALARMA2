package com.example.alarma2

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

private const val DB_NAME = "auth.db"
private const val DB_VERSION = 2
private const val T_USERS = "users"
private const val C_EMAIL = "email"
private const val C_PASS_HASH = "password_hash"

class UserDbHelper(ctx: Context) : SQLiteOpenHelper(ctx, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) = createTable(db)
    override fun onOpen(db: SQLiteDatabase) { super.onOpen(db); createTable(db) }
    override fun onUpgrade(db: SQLiteDatabase, oldV: Int, newV: Int) {
        db.execSQL("DROP TABLE IF EXISTS $T_USERS"); onCreate(db)
    }

    private fun createTable(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS $T_USERS ($C_EMAIL TEXT PRIMARY KEY, $C_PASS_HASH TEXT NOT NULL)"
        )
    }

    fun register(email: String, plainPass: String): Boolean = try {
        val cv = ContentValues().apply {
            put(C_EMAIL, email.trim())
            put(C_PASS_HASH, sha256(plainPass))
        }
        writableDatabase.insertOrThrow(T_USERS, null, cv) > 0
    } catch (_: Exception) { false }

    fun validate(email: String, plainPass: String): Boolean = try {
        val ph = sha256(plainPass)
        readableDatabase.rawQuery(
            "SELECT 1 FROM $T_USERS WHERE $C_EMAIL=? AND $C_PASS_HASH=? LIMIT 1",
            arrayOf(email.trim(), ph)
        ).use { it.moveToFirst() }
    } catch (_: Exception) { false }
}


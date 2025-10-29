package com.example.alarma2

import android.content.Context
import android.preference.PreferenceManager

object Prefs {
    private const val KEY_IP = "ip"
    private const val KEY_USE_REAL = "useReal"

    fun getIp(ctx: Context): String =
        PreferenceManager.getDefaultSharedPreferences(ctx).getString(KEY_IP, "http://192.168.1.50") ?: ""

    fun setIp(ctx: Context, value: String) =
        PreferenceManager.getDefaultSharedPreferences(ctx).edit().putString(KEY_IP, value).apply()

    fun getUseReal(ctx: Context): Boolean =
        PreferenceManager.getDefaultSharedPreferences(ctx).getBoolean(KEY_USE_REAL, false)

    fun setUseReal(ctx: Context, value: Boolean) =
        PreferenceManager.getDefaultSharedPreferences(ctx).edit().putBoolean(KEY_USE_REAL, value).apply()
}

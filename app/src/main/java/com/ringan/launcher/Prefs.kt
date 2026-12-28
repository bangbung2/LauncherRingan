package com.ringan.launcher

import android.content.Context
import android.content.SharedPreferences

object Prefs {
    private const val FILE = "launcher_prefs"
    fun get(ctx: Context): SharedPreferences =
        ctx.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}

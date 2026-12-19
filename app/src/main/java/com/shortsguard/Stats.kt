package com.shortsguard

import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate

/** Contador local de intercepciones (nada sale del dispositivo). */
object Stats {
    fun record(ctx: Context) {
        val p = ctx.getSharedPreferences("prefs", Context.MODE_PRIVATE)
        val key = "day_${LocalDate.now()}"
        p.edit()
            .putInt(key, p.getInt(key, 0) + 1)
            .putInt("total", p.getInt("total", 0) + 1)
            .apply()
    }

    fun today(p: SharedPreferences) = p.getInt("day_${LocalDate.now()}", 0)
    fun total(p: SharedPreferences) = p.getInt("total", 0)
}

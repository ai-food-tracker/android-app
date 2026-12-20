package com.aifoodtracker.android.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Dishes the user has marked as favourites, saved on the device. */
object FavouriteStore {
    private var prefs: SharedPreferences? = null

    var keys by mutableStateOf<Set<String>>(emptySet())
        private set

    /** Safe to call many times; only the first call does anything. */
    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences("favourites", Context.MODE_PRIVATE)
        prefs = p
        keys = p.getStringSet("dish_keys", emptySet())?.toSet() ?: emptySet()
    }

    fun toggle(dishKey: String) {
        keys = if (dishKey in keys) keys - dishKey else keys + dishKey
        prefs?.edit()?.putStringSet("dish_keys", keys)?.apply()
    }
}
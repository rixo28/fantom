package com.noshorts.app.data

import android.content.Context

/** Réglages persistés localement (clé API, filtre anti-Shorts, pays). */
class Prefs(context: Context) {

    private val sp = context.getSharedPreferences("noshorts_prefs", Context.MODE_PRIVATE)

    var apiKey: String
        get() = sp.getString(KEY_API, "") ?: ""
        set(value) = sp.edit().putString(KEY_API, value.trim()).apply()

    /** true = les vidéos de 60 s ou moins (formats courts type Shorts) sont masquées. */
    var filterShorts: Boolean
        get() = sp.getBoolean(KEY_FILTER, true)
        set(value) = sp.edit().putBoolean(KEY_FILTER, value).apply()

    var region: String
        get() = sp.getString(KEY_REGION, "FR") ?: "FR"
        set(value) = sp.edit().putString(KEY_REGION, value).apply()

    private companion object {
        const val KEY_API = "api_key"
        const val KEY_FILTER = "filter_shorts"
        const val KEY_REGION = "region"
    }
}

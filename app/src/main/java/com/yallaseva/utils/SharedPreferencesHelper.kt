package com.yallaseva.utils

import android.content.Context
import android.content.SharedPreferences

class SharedPreferencesHelper private constructor(context: Context) {

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences("YallaSevaAppPreferences", Context.MODE_PRIVATE)

    companion object {
        private var instance: SharedPreferencesHelper? = null

        fun getInstance(context: Context): SharedPreferencesHelper {
            if (instance == null) {
                synchronized(SharedPreferencesHelper::class) {
                    instance = SharedPreferencesHelper(context)
                }
            }
            return instance!!
        }
    }

    // Helper methods to save and retrieve data
    fun putString(key: String, value: String) {
        sharedPreferences.edit().putString(key, value).apply()
    }

    fun getString(key: String, defaultValue: String): String {
        return sharedPreferences.getString(key, defaultValue) ?: defaultValue
    }

    fun putBoolean(key: String, value: Boolean) {
        sharedPreferences.edit().putBoolean(key, value).apply()
    }

    fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return sharedPreferences.getBoolean(key, defaultValue) ?: defaultValue
    }
    fun clearAll() {
        val editor: SharedPreferences.Editor = sharedPreferences.edit()
        editor.clear()
        editor.apply()
    }
}
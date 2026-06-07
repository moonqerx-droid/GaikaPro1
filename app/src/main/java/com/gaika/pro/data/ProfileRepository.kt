package com.gaika.pro.data

import android.content.Context

class ProfileRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getUserName(): String = prefs.getString(KEY_NAME, "") ?: ""

    fun setUserName(name: String) {
        prefs.edit().putString(KEY_NAME, name.trim()).apply()
    }

    companion object {
        private const val PREFS_NAME = "user_profile"
        private const val KEY_NAME = "user_name"
    }
}

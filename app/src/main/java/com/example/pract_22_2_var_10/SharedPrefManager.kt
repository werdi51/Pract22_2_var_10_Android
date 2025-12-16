package com.example.pract_22_2_var_10

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException

object SharedPrefManager {
    private const val PREFS_NAME = "music_app_prefs"
    private const val KEY_USER = "user_data"

    data class UserData(
        val username: String,
        val email: String,
        val loginTime: Long
    )

    fun saveUserData(context: Context, username: String, email: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val userData = UserData(username, email, System.currentTimeMillis())
        val json = Gson().toJson(userData)
        prefs.edit().putString(KEY_USER, json).apply()
    }

    fun getUserData(context: Context): UserData? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_USER, null)
        return try {
            Gson().fromJson(json, UserData::class.java)
        } catch (e: JsonSyntaxException) {
            null
        }
    }

    fun isUserLoggedIn(context: Context): Boolean {
        return getUserData(context) != null
    }

    fun clearUserData(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_USER).apply()
    }
}
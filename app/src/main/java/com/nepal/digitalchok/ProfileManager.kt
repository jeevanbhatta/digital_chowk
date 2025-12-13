package com.nepal.digitalchok

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson

/**
 * Manages worker profile storage using SharedPreferences
 */
object ProfileManager {
    private const val PREFS_NAME = "worker_profile"
    private const val KEY_PROFILE = "profile_data"
    private const val KEY_HAS_PROFILE = "has_profile"
    
    private val gson = Gson()

    fun saveProfile(context: Context, profile: WorkerProfile) {
        val prefs = getPrefs(context)
        val json = gson.toJson(profile)
        prefs.edit()
            .putString(KEY_PROFILE, json)
            .putBoolean(KEY_HAS_PROFILE, true)
            // Also save individual fields for backward compatibility
            .putString("name", profile.name)
            .putString("skill", profile.skill)
            .putString("location", profile.location)
            .putString("phone", profile.phone)
            .putString("id", profile.id)
            .apply()
        
        // Also save to WorkerRepository so profile appears in search
        WorkerRepository.saveWorker(context, profile)
    }

    fun getProfile(context: Context): WorkerProfile? {
        val prefs = getPrefs(context)
        val json = prefs.getString(KEY_PROFILE, null) ?: return null
        
        return try {
            gson.fromJson(json, WorkerProfile::class.java)
        } catch (e: Exception) {
            // Fallback to individual fields
            val name = prefs.getString("name", null)
            val skill = prefs.getString("skill", null)
            if (name != null && skill != null) {
                WorkerProfile(
                    name = name,
                    skill = skill,
                    location = prefs.getString("location", "") ?: "",
                    phone = prefs.getString("phone", null)
                )
            } else {
                null
            }
        }
    }

    fun hasProfile(context: Context): Boolean {
        val prefs = getPrefs(context)
        return prefs.getBoolean(KEY_HAS_PROFILE, false) || 
               (prefs.getString("name", null) != null && prefs.getString("skill", null) != null)
    }

    fun clearProfile(context: Context) {
        getPrefs(context).edit().clear().apply()
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
}


package com.nepal.digitalchok

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    
    private val prefs: SharedPreferences = 
        context.getSharedPreferences("favorites_prefs", Context.MODE_PRIVATE)
    
    companion object {
        private const val KEY_FAVORITES = "favorite_workers"
    }
    
    fun addFavorite(workerId: String) {
        val favorites = getFavorites().toMutableSet()
        favorites.add(workerId)
        saveFavorites(favorites)
    }
    
    fun removeFavorite(workerId: String) {
        val favorites = getFavorites().toMutableSet()
        favorites.remove(workerId)
        saveFavorites(favorites)
    }
    
    fun isFavorite(workerId: String): Boolean {
        return getFavorites().contains(workerId)
    }
    
    fun getFavorites(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
    }
    
    private fun saveFavorites(favorites: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITES, favorites).apply()
    }
}

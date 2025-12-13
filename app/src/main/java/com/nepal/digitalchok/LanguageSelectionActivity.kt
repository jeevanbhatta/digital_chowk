package com.nepal.digitalchok

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class LanguageSelectionActivity : AppCompatActivity() {

    private var selectedLanguage = SettingsActivity.LANG_NEPALI // Default to Nepali
    
    private lateinit var cardNepali: MaterialCardView
    private lateinit var cardEnglish: MaterialCardView

    companion object {
        private const val KEY_LANGUAGE_SELECTED = "language_selected_once"

        fun hasSelectedLanguage(context: Context): Boolean {
            val prefs = context.getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getBoolean(KEY_LANGUAGE_SELECTED, false)
        }

        fun markLanguageSelected(context: Context) {
            val prefs = context.getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_LANGUAGE_SELECTED, true).apply()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_language_selection)

        cardNepali = findViewById(R.id.cardNepali)
        cardEnglish = findViewById(R.id.cardEnglish)

        // Default selection is Nepali
        updateSelection()

        cardNepali.setOnClickListener {
            selectedLanguage = SettingsActivity.LANG_NEPALI
            updateSelection()
        }

        cardEnglish.setOnClickListener {
            selectedLanguage = SettingsActivity.LANG_ENGLISH
            updateSelection()
        }

        findViewById<MaterialButton>(R.id.btnContinue).setOnClickListener {
            // Save language preference
            val prefs = getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(SettingsActivity.KEY_LANGUAGE, selectedLanguage).apply()
            
            // Mark that language has been selected
            markLanguageSelected(this)
            
            // Apply locale
            SettingsActivity.setLocale(this, selectedLanguage)
            
            // Navigate to role selection
            startActivity(Intent(this, RoleSelectionActivity::class.java))
            finish()
        }
    }

    private fun updateSelection() {
        val primaryColor = getColor(R.color.primary)
        val grayColor = getColor(android.R.color.darker_gray)
        
        if (selectedLanguage == SettingsActivity.LANG_NEPALI) {
            cardNepali.strokeWidth = 8
            cardNepali.strokeColor = primaryColor
            
            cardEnglish.strokeWidth = 2
            cardEnglish.strokeColor = grayColor
        } else {
            cardEnglish.strokeWidth = 8
            cardEnglish.strokeColor = primaryColor
            
            cardNepali.strokeWidth = 2
            cardNepali.strokeColor = grayColor
        }
    }
}

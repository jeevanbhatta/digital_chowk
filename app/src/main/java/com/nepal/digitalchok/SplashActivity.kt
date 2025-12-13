package com.nepal.digitalchok

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        val lang = SettingsActivity.getSavedLanguage(newBase)
        SettingsActivity.setLocale(newBase, lang)
        super.attachBaseContext(newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Initialize translation models in background
        TranslationHelper.initialize(this)

        Handler(Looper.getMainLooper()).postDelayed({
            navigateNext()
        }, 1500)
    }

    private fun navigateNext() {
        val intent = if (!LanguageSelectionActivity.hasSelectedLanguage(this)) {
            // First time - show language selection
            Intent(this, LanguageSelectionActivity::class.java)
        } else {
            // Language already selected - go to role selection (which handles existing role)
            Intent(this, RoleSelectionActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}

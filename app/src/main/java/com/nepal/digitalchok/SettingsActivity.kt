package com.nepal.digitalchok

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.switchmaterial.SwitchMaterial
import java.util.Locale

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var rbEnglish: RadioButton
    private lateinit var rbNepali: RadioButton

    override fun attachBaseContext(newBase: Context) {
        val lang = getSavedLanguage(newBase)
        setLocale(newBase, lang)
        super.attachBaseContext(newBase)
    }

    companion object {
        const val PREFS_NAME = "digital_chok_prefs"
        const val KEY_LANGUAGE = "language"
        const val KEY_NOTIFICATIONS = "notifications"
        const val LANG_ENGLISH = "en"
        const val LANG_NEPALI = "ne"

        fun setLocale(context: Context, languageCode: String) {
            val locale = Locale(languageCode)
            Locale.setDefault(locale)
            val config = context.resources.configuration
            config.setLocale(locale)
            context.createConfigurationContext(config)
            context.resources.updateConfiguration(config, context.resources.displayMetrics)
        }

        fun getSavedLanguage(context: Context): String {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            // Default to Nepali
            return prefs.getString(KEY_LANGUAGE, LANG_NEPALI) ?: LANG_NEPALI
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        setupToolbar()
        setupLanguageSelection()
        setupNotifications()
        setupAboutSection()
        setupVersion()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupLanguageSelection() {
        rbEnglish = findViewById(R.id.rbEnglish)
        rbNepali = findViewById(R.id.rbNepali)

        val currentLang = prefs.getString(KEY_LANGUAGE, LANG_NEPALI)
        updateLanguageSelection(currentLang == LANG_ENGLISH)

        findViewById<LinearLayout>(R.id.layoutEnglish).setOnClickListener {
            selectLanguage(LANG_ENGLISH)
        }

        findViewById<LinearLayout>(R.id.layoutNepali).setOnClickListener {
            selectLanguage(LANG_NEPALI)
        }
    }

    private fun updateLanguageSelection(isEnglish: Boolean) {
        rbEnglish.isChecked = isEnglish
        rbNepali.isChecked = !isEnglish
    }

    private fun selectLanguage(languageCode: String) {
        val currentLang = prefs.getString(KEY_LANGUAGE, LANG_NEPALI)
        if (currentLang == languageCode) return

        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply()
        updateLanguageSelection(languageCode == LANG_ENGLISH)
        
        // Apply locale change
        setLocale(this, languageCode)
        
        // Just recreate this activity to apply changes - stay on Settings page
        recreate()
    }

    private fun setupNotifications() {
        val switchNotifications = findViewById<SwitchMaterial>(R.id.switchNotifications)
        switchNotifications.isChecked = prefs.getBoolean(KEY_NOTIFICATIONS, true)
        
        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean(KEY_NOTIFICATIONS, isChecked).apply()
        }
    }

    private fun setupAboutSection() {
        findViewById<LinearLayout>(R.id.layoutRateApp).setOnClickListener {
            // Open Play Store (placeholder)
            android.widget.Toast.makeText(this, "Coming soon!", android.widget.Toast.LENGTH_SHORT).show()
        }

        findViewById<LinearLayout>(R.id.layoutShareApp).setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
                putExtra(Intent.EXTRA_TEXT, "Check out Digital Chok - Connect with skilled workers in your community! https://play.google.com/store/apps/details?id=$packageName")
            }
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_app)))
        }

        findViewById<LinearLayout>(R.id.layoutPrivacy).setOnClickListener {
            // Open privacy policy (placeholder)
            android.widget.Toast.makeText(this, "Coming soon!", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupVersion() {
        try {
            val versionName = packageManager.getPackageInfo(packageName, 0).versionName
            findViewById<TextView>(R.id.tvVersion).text = versionName
        } catch (e: Exception) {
            // Ignore
        }
    }
}

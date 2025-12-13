package com.nepal.digitalchok

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class RoleSelectionActivity : AppCompatActivity() {

    companion object {
        const val PREFS_NAME = "digital_chok_prefs"
        const val KEY_USER_ROLE = "user_role"
        const val ROLE_CUSTOMER = "customer"
        const val ROLE_WORKER = "worker"

        fun getUserRole(context: Context): String? {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getString(KEY_USER_ROLE, null)
        }

        fun setUserRole(context: Context, role: String) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_USER_ROLE, role).apply()
        }

        fun clearUserRole(context: Context) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().remove(KEY_USER_ROLE).apply()
        }
    }

    override fun attachBaseContext(newBase: Context) {
        val lang = SettingsActivity.getSavedLanguage(newBase)
        SettingsActivity.setLocale(newBase, lang)
        super.attachBaseContext(newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if user already selected a role
        val existingRole = getUserRole(this)
        if (existingRole != null) {
            navigateToHome(existingRole)
            return
        }

        setContentView(R.layout.activity_role_selection)

        findViewById<MaterialCardView>(R.id.cardCustomer).setOnClickListener {
            setUserRole(this, ROLE_CUSTOMER)
            navigateToHome(ROLE_CUSTOMER)
        }

        findViewById<MaterialCardView>(R.id.cardWorker).setOnClickListener {
            setUserRole(this, ROLE_WORKER)
            navigateToHome(ROLE_WORKER)
        }

        findViewById<android.widget.TextView>(R.id.tvSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun navigateToHome(role: String) {
        val intent = when (role) {
            ROLE_CUSTOMER -> Intent(this, CustomerHomeActivity::class.java)
            ROLE_WORKER -> Intent(this, WorkerDashboardActivity::class.java)
            else -> Intent(this, CustomerHomeActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}


package com.nepal.digitalchok

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: android.content.Context) {
        // Apply saved language
        val lang = SettingsActivity.getSavedLanguage(newBase)
        SettingsActivity.setLocale(newBase, lang)
        super.attachBaseContext(newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Apply language setting
        val lang = SettingsActivity.getSavedLanguage(this)
        SettingsActivity.setLocale(this, lang)
        
        setContentView(R.layout.activity_main)

        setupToolbar()
        setupNavigation()
        setupQuickCategories()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun setupNavigation() {
        // Create Profile Card
        findViewById<MaterialCardView>(R.id.cardCreateProfile).setOnClickListener {
            startActivity(Intent(this, VoiceOnboardingActivity::class.java))
        }

        // Browse Workers Card
        findViewById<MaterialCardView>(R.id.cardBrowseWorkers).setOnClickListener {
            startActivity(Intent(this, WorkerListActivity::class.java))
        }

        // Browse Categories Card
        findViewById<MaterialCardView>(R.id.cardCategories).setOnClickListener {
            startActivity(Intent(this, CategoriesActivity::class.java))
        }
    }

    private fun setupQuickCategories() {
        val layoutCategories = findViewById<LinearLayout>(R.id.layoutCategories)
        layoutCategories.removeAllViews()

        // Show first 6 categories
        val categories = Category.getDefaultCategories().take(6)
        
        categories.forEach { category ->
            val categoryView = createCategoryChip(category)
            layoutCategories.addView(categoryView)
        }
    }

    private fun createCategoryChip(category: Category): View {
        val inflater = LayoutInflater.from(this)
        val view = inflater.inflate(R.layout.item_category_chip, null)

        view.findViewById<ImageView>(R.id.ivIcon).setImageResource(category.iconResId)
        view.findViewById<TextView>(R.id.tvName).text = getString(category.nameResId)

        view.setOnClickListener {
            val intent = Intent(this, WorkerListActivity::class.java)
            intent.putExtra(WorkerListActivity.EXTRA_CATEGORY_ID, category.id)
            intent.putExtra(WorkerListActivity.EXTRA_CATEGORY_NAME, getString(category.nameResId))
            startActivity(intent)
        }

        return view
    }
}

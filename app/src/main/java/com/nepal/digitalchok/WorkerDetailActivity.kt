package com.nepal.digitalchok

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

class WorkerDetailActivity : AppCompatActivity() {

    private lateinit var preferencesManager: PreferencesManager
    private var currentWorker: WorkerProfile? = null

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_detail)

        preferencesManager = PreferencesManager(this)

        setupToolbar()
        loadWorkerData()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun loadWorkerData() {
        val workerId = intent.getStringExtra("worker_id") ?: return

        // Load from WorkerRepository
        currentWorker = WorkerRepository.getWorkerById(this, workerId)
        
        // If not found in repository, try to construct from intent extras
        if (currentWorker == null) {
            val name = intent.getStringExtra("worker_name")
            val skill = intent.getStringExtra("worker_skill")
            if (name != null && skill != null) {
                currentWorker = WorkerProfile(
                    id = workerId,
                    name = name,
                    skill = skill,
                    location = intent.getStringExtra("worker_location") ?: "",
                    phone = intent.getStringExtra("worker_phone"),
                    rating = intent.getFloatExtra("worker_rating", 0f)
                )
            }
        }
        
        currentWorker?.let { worker ->
            displayWorkerInfo(worker)
            setupActions(worker)
        }
    }

    private fun displayWorkerInfo(worker: WorkerProfile) {
        findViewById<TextView>(R.id.tvName).text = worker.name
        findViewById<TextView>(R.id.tvSkill).text = worker.skill
        findViewById<TextView>(R.id.tvRating).text = String.format("%.1f", worker.rating)
        findViewById<TextView>(R.id.tvPhone).text = worker.phoneNumber
        findViewById<TextView>(R.id.tvLocation).text = worker.location
        findViewById<TextView>(R.id.tvExperience).text = worker.experience.toString()
        findViewById<TextView>(R.id.tvRate).text = "Rs. ${worker.hourlyRate}"
        
        // Verified badge
        findViewById<ImageView>(R.id.ivVerified).visibility = 
            if (worker.isVerified || worker.rating >= 4.5f) View.VISIBLE else View.GONE
        
        // Availability
        val tvAvailability = findViewById<TextView>(R.id.tvAvailability)
        if (worker.isAvailable) {
            tvAvailability.text = getString(R.string.available)
            tvAvailability.setTextColor(getColor(R.color.secondary))
        } else {
            tvAvailability.text = getString(R.string.not_available)
            tvAvailability.setTextColor(getColor(R.color.error))
        }
        
        // Favorite button state
        updateFavoriteButton(worker)
    }

    private fun setupActions(worker: WorkerProfile) {
        // Call button
        findViewById<MaterialButton>(R.id.btnCall).setOnClickListener {
            val intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:${worker.phoneNumber}")
            startActivity(intent)
        }
        
        // Favorite button
        val btnFavorite = findViewById<MaterialButton>(R.id.btnFavorite)
        btnFavorite.setOnClickListener {
            if (preferencesManager.isFavorite(worker.id)) {
                preferencesManager.removeFavorite(worker.id)
                Toast.makeText(this, R.string.success_favorite_removed, Toast.LENGTH_SHORT).show()
            } else {
                preferencesManager.addFavorite(worker.id)
                Toast.makeText(this, R.string.success_favorite_added, Toast.LENGTH_SHORT).show()
            }
            updateFavoriteButton(worker)
        }
        
        // Write review button
        findViewById<MaterialButton>(R.id.btnWriteReview).setOnClickListener {
            showReviewDialog(worker)
        }
    }
    
    private fun showReviewDialog(worker: WorkerProfile) {
        val dialog = ReviewDialogFragment.newInstance(worker.id, worker.name)
        dialog.setOnReviewSubmittedListener {
            // Refresh the review count/rating if needed
            Toast.makeText(this, R.string.review_submitted, Toast.LENGTH_SHORT).show()
        }
        dialog.show(supportFragmentManager, "review_dialog")
    }

    private fun updateFavoriteButton(worker: WorkerProfile) {
        val btnFavorite = findViewById<MaterialButton>(R.id.btnFavorite)
        val isFavorite = preferencesManager.isFavorite(worker.id)
        btnFavorite.setIconResource(
            if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
        )
    }
}


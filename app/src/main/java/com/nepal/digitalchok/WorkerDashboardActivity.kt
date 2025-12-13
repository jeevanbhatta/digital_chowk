package com.nepal.digitalchok

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView

class WorkerDashboardActivity : AppCompatActivity() {

    private lateinit var tvInitials: TextView
    private lateinit var tvWorkerName: TextView
    private lateinit var tvWorkerSkill: TextView
    private lateinit var layoutRating: LinearLayout
    private lateinit var tvRating: TextView
    private lateinit var tvReviewCount: TextView
    private lateinit var tvTotalJobs: TextView
    private lateinit var tvTotalReviews: TextView
    private lateinit var rvReviews: RecyclerView
    private lateinit var layoutEmptyReviews: LinearLayout

    override fun attachBaseContext(newBase: Context) {
        val lang = SettingsActivity.getSavedLanguage(newBase)
        SettingsActivity.setLocale(newBase, lang)
        super.attachBaseContext(newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_dashboard)

        initViews()
        setupToolbar()
        loadWorkerProfile()
        loadReviews()
    }

    override fun onResume() {
        super.onResume()
        loadWorkerProfile()
        loadReviews()
    }

    private fun initViews() {
        tvInitials = findViewById(R.id.tvInitials)
        tvWorkerName = findViewById(R.id.tvWorkerName)
        tvWorkerSkill = findViewById(R.id.tvWorkerSkill)
        layoutRating = findViewById(R.id.layoutRating)
        tvRating = findViewById(R.id.tvRating)
        tvReviewCount = findViewById(R.id.tvReviewCount)
        tvTotalJobs = findViewById(R.id.tvTotalJobs)
        tvTotalReviews = findViewById(R.id.tvTotalReviews)
        rvReviews = findViewById(R.id.rvReviews)
        layoutEmptyReviews = findViewById(R.id.layoutEmptyReviews)

        rvReviews.layoutManager = LinearLayoutManager(this)
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                R.id.action_switch_role -> {
                    RoleSelectionActivity.clearUserRole(this)
                    startActivity(Intent(this, RoleSelectionActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }

        findViewById<MaterialCardView>(R.id.cardProfile).setOnClickListener {
            startActivity(Intent(this, WorkerProfileEditActivity::class.java))
        }
    }

    private fun loadWorkerProfile() {
        // Load from ProfileManager
        val profile = ProfileManager.getProfile(this)

        if (profile != null) {
            tvWorkerName.text = profile.name
            tvWorkerSkill.text = profile.skill

            val initials = profile.name.split(" ")
                .take(2)
                .mapNotNull { it.firstOrNull()?.uppercase() }
                .joinToString("")
            tvInitials.text = if (initials.isNotEmpty()) initials else "?"

            // Show rating if we have reviews
            val reviews = ReviewManager.getReviewsForWorker(this, profile.id)
            if (reviews.isNotEmpty()) {
                layoutRating.visibility = View.VISIBLE
                val avgRating = reviews.map { it.rating }.average().toFloat()
                tvRating.text = String.format("%.1f", avgRating)
                tvReviewCount.text = "(${reviews.size} ${getString(R.string.reviews).lowercase()})"
            } else {
                layoutRating.visibility = View.GONE
            }
        } else {
            tvWorkerName.text = getString(R.string.setup_profile)
            tvWorkerSkill.text = getString(R.string.tap_to_setup)
            tvInitials.text = "?"
            layoutRating.visibility = View.GONE
        }
    }

    private fun loadReviews() {
        val profile = ProfileManager.getProfile(this)
        val workerId = profile?.id ?: "current_worker"
        val reviews = ReviewManager.getReviewsForWorker(this, workerId)
        
        tvTotalJobs.text = reviews.size.toString()
        tvTotalReviews.text = reviews.size.toString()

        if (reviews.isEmpty()) {
            layoutEmptyReviews.visibility = View.VISIBLE
            rvReviews.visibility = View.GONE
        } else {
            layoutEmptyReviews.visibility = View.GONE
            rvReviews.visibility = View.VISIBLE
            rvReviews.adapter = ReviewAdapter(reviews)
        }
    }

    class ReviewAdapter(private val reviews: List<Review>) : RecyclerView.Adapter<ReviewAdapter.ViewHolder>() {

        // Track original and translated comments
        private val originalComments = mutableMapOf<Int, String>()
        private val translatedComments = mutableMapOf<Int, String>()
        private val isShowingTranslation = mutableMapOf<Int, Boolean>()

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvCustomerName: TextView = view.findViewById(R.id.tvCustomerName)
            val tvDate: TextView = view.findViewById(R.id.tvDate)
            val tvComment: TextView = view.findViewById(R.id.tvComment)
            val layoutStars: LinearLayout = view.findViewById(R.id.layoutStars)
            val btnTranslate: TextView = view.findViewById(R.id.btnTranslate)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_review, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val review = reviews[position]
            val context = holder.itemView.context
            
            holder.tvCustomerName.text = review.customerName
            holder.tvDate.text = review.date
            
            // Store original comment
            originalComments[position] = review.comment
            
            // Show original or translated based on state
            val showingTranslation = isShowingTranslation[position] == true
            if (showingTranslation && translatedComments.containsKey(position)) {
                holder.tvComment.text = translatedComments[position]
                holder.btnTranslate.text = context.getString(R.string.show_original)
            } else {
                holder.tvComment.text = review.comment
                holder.btnTranslate.text = context.getString(R.string.translate)
            }

            // Set stars
            holder.layoutStars.removeAllViews()
            for (i in 1..5) {
                val star = ImageView(context)
                star.layoutParams = LinearLayout.LayoutParams(40, 40)
                star.setImageResource(if (i <= review.rating) R.drawable.ic_star else R.drawable.ic_star_outline)
                holder.layoutStars.addView(star)
            }
            
            // Translate button
            holder.btnTranslate.setOnClickListener {
                val currentlyShowingTranslation = isShowingTranslation[position] == true
                
                if (currentlyShowingTranslation) {
                    // Show original
                    isShowingTranslation[position] = false
                    holder.tvComment.text = originalComments[position]
                    holder.btnTranslate.text = context.getString(R.string.translate)
                } else {
                    // Translate
                    if (translatedComments.containsKey(position)) {
                        // Already translated, just show it
                        isShowingTranslation[position] = true
                        holder.tvComment.text = translatedComments[position]
                        holder.btnTranslate.text = context.getString(R.string.show_original)
                    } else {
                        // Need to translate
                        holder.btnTranslate.text = context.getString(R.string.translating)
                        holder.btnTranslate.isEnabled = false
                        
                        TranslationHelper.translateToCurrentLanguage(
                            context,
                            review.comment,
                            onSuccess = { translated ->
                                translatedComments[position] = translated
                                isShowingTranslation[position] = true
                                holder.tvComment.text = translated
                                holder.btnTranslate.text = context.getString(R.string.show_original)
                                holder.btnTranslate.isEnabled = true
                            },
                            onFailure = {
                                holder.btnTranslate.text = context.getString(R.string.translate)
                                holder.btnTranslate.isEnabled = true
                                android.widget.Toast.makeText(
                                    context,
                                    R.string.translation_failed,
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }
            }
        }

        override fun getItemCount() = reviews.size
    }
}


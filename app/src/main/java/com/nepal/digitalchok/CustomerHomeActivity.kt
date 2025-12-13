package com.nepal.digitalchok

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView

class CustomerHomeActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        val lang = SettingsActivity.getSavedLanguage(newBase)
        SettingsActivity.setLocale(newBase, lang)
        super.attachBaseContext(newBase)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_home)

        setupToolbar()
        setupSearch()
        setupCategories()
        setupWorkersList()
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
    }

    private fun setupSearch() {
        findViewById<MaterialCardView>(R.id.cardSearch).setOnClickListener {
            startActivity(Intent(this, WorkerListActivity::class.java))
        }
    }

    private fun setupCategories() {
        val rvCategories = findViewById<RecyclerView>(R.id.rvCategories)
        rvCategories.layoutManager = GridLayoutManager(this, 4)
        rvCategories.adapter = CategoryGridAdapter(Category.getDefaultCategories().take(8)) { category ->
            val intent = Intent(this, WorkerListActivity::class.java)
            intent.putExtra(WorkerListActivity.EXTRA_CATEGORY_ID, category.id)
            intent.putExtra(WorkerListActivity.EXTRA_CATEGORY_NAME, getString(category.nameResId))
            startActivity(intent)
        }

        findViewById<TextView>(R.id.tvSeeAll).setOnClickListener {
            startActivity(Intent(this, CategoriesActivity::class.java))
        }
    }

    private fun setupWorkersList() {
        val rvWorkers = findViewById<RecyclerView>(R.id.rvWorkers)
        rvWorkers.layoutManager = LinearLayoutManager(this)
        
        // Load workers from repository (includes saved profiles + sample data)
        val workers = WorkerRepository.getAllWorkers(this).take(5) // Show first 5

        rvWorkers.adapter = WorkerPreviewAdapter(workers) { worker ->
            val intent = Intent(this, WorkerDetailActivity::class.java)
            intent.putExtra("worker_id", worker.id)
            intent.putExtra("worker_name", worker.name)
            intent.putExtra("worker_skill", worker.skill)
            intent.putExtra("worker_location", worker.location)
            intent.putExtra("worker_phone", worker.phoneNumber)
            intent.putExtra("worker_rating", worker.rating)
            startActivity(intent)
        }
    }

    // Compact category grid adapter
    class CategoryGridAdapter(
        private val categories: List<Category>,
        private val onClick: (Category) -> Unit
    ) : RecyclerView.Adapter<CategoryGridAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val icon: ImageView = view.findViewById(R.id.ivIcon)
            val name: TextView = view.findViewById(R.id.tvName)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_category_grid, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val category = categories[position]
            holder.icon.setImageResource(category.iconResId)
            holder.name.text = holder.itemView.context.getString(category.nameResId)
            holder.itemView.setOnClickListener { onClick(category) }
        }

        override fun getItemCount() = categories.size
    }

    // Worker preview adapter
    class WorkerPreviewAdapter(
        private val workers: List<WorkerProfile>,
        private val onClick: (WorkerProfile) -> Unit
    ) : RecyclerView.Adapter<WorkerPreviewAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val card: MaterialCardView = view as MaterialCardView
            val initials: TextView = view.findViewById(R.id.tvInitials)
            val name: TextView = view.findViewById(R.id.tvName)
            val skill: TextView = view.findViewById(R.id.tvSkill)
            val rating: TextView = view.findViewById(R.id.tvRating)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_worker_preview, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val worker = workers[position]
            val initials = worker.name.split(" ")
                .take(2)
                .mapNotNull { it.firstOrNull()?.uppercase() }
                .joinToString("")
            holder.initials.text = if (initials.isNotEmpty()) initials else "?"
            holder.name.text = worker.name
            holder.skill.text = worker.skill
            holder.rating.text = String.format("%.1f", worker.rating)
            holder.card.setOnClickListener { onClick(worker) }
        }

        override fun getItemCount() = workers.size
    }
}


package com.nepal.digitalchok

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView

class CategoriesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_categories)

        setupToolbar()
        setupCategoriesGrid()
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupCategoriesGrid() {
        val rvCategories = findViewById<RecyclerView>(R.id.rvCategories)
        rvCategories.layoutManager = GridLayoutManager(this, 2)
        rvCategories.adapter = CategoryAdapter(Category.getDefaultCategories()) { category ->
            // Open worker list filtered by category
            val intent = Intent(this, WorkerListActivity::class.java)
            intent.putExtra(WorkerListActivity.EXTRA_CATEGORY_ID, category.id)
            intent.putExtra(WorkerListActivity.EXTRA_CATEGORY_NAME, getString(category.nameResId))
            startActivity(intent)
        }
    }

    class CategoryAdapter(
        private val categories: List<Category>,
        private val onClick: (Category) -> Unit
    ) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

        class CategoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val card: MaterialCardView = view as MaterialCardView
            val icon: ImageView = view.findViewById(R.id.ivCategoryIcon)
            val name: TextView = view.findViewById(R.id.tvCategoryName)
            val count: TextView = view.findViewById(R.id.tvWorkerCount)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_category, parent, false)
            return CategoryViewHolder(view)
        }

        override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
            val category = categories[position]
            val context = holder.itemView.context

            holder.icon.setImageResource(category.iconResId)
            holder.name.text = context.getString(category.nameResId)
            holder.count.text = "${category.workerCount} workers"

            holder.card.setOnClickListener {
                onClick(category)
            }
        }

        override fun getItemCount() = categories.size
    }
}


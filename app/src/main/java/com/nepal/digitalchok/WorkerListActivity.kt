package com.nepal.digitalchok

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class WorkerListActivity : AppCompatActivity() {

    private lateinit var rvWorkers: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var btnClearSearch: ImageButton
    private lateinit var chipGroupFilter: ChipGroup
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var adapter: WorkerAdapter

    private var allWorkers: List<WorkerProfile> = emptyList()
    private var filteredWorkers: List<WorkerProfile> = emptyList()
    private var currentFilter: String? = null

    companion object {
        const val EXTRA_CATEGORY_ID = "category_id"
        const val EXTRA_CATEGORY_NAME = "category_name"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_worker_list)

        initViews()
        setupToolbar()
        setupSearch()
        setupFilters()
        loadWorkers()

        // Check if opened from category
        intent.getStringExtra(EXTRA_CATEGORY_ID)?.let { categoryId ->
            filterByCategory(categoryId)
            findViewById<MaterialToolbar>(R.id.toolbar).title = intent.getStringExtra(EXTRA_CATEGORY_NAME)
        }
    }

    private fun initViews() {
        rvWorkers = findViewById(R.id.rvWorkers)
        etSearch = findViewById(R.id.etSearch)
        btnClearSearch = findViewById(R.id.btnClearSearch)
        chipGroupFilter = findViewById(R.id.chipGroupFilter)
        layoutEmpty = findViewById(R.id.layoutEmpty)

        rvWorkers.layoutManager = LinearLayoutManager(this)
        adapter = WorkerAdapter(emptyList(),
            onItemClick = { worker -> openWorkerDetail(worker) },
            onCallClick = { worker -> dialPhone(worker.phoneNumber) },
            onWhatsAppClick = { worker -> openWhatsApp(worker.phoneNumber) }
        )
        rvWorkers.adapter = adapter
    }

    private fun openWorkerDetail(worker: WorkerProfile) {
        val intent = Intent(this, WorkerDetailActivity::class.java)
        intent.putExtra("worker_id", worker.id)
        intent.putExtra("worker_name", worker.name)
        intent.putExtra("worker_skill", worker.skill)
        intent.putExtra("worker_location", worker.location)
        intent.putExtra("worker_phone", worker.phoneNumber)
        intent.putExtra("worker_rating", worker.rating)
        startActivity(intent)
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                btnClearSearch.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
                filterWorkers()
            }
        })

        btnClearSearch.setOnClickListener {
            etSearch.text.clear()
        }
    }

    private fun setupFilters() {
        chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            currentFilter = when {
                checkedIds.isEmpty() || checkedIds.contains(R.id.chipAll) -> null
                checkedIds.contains(R.id.chipPlumber) -> "Plumber"
                checkedIds.contains(R.id.chipElectrician) -> "Electrician"
                checkedIds.contains(R.id.chipCarpenter) -> "Carpenter"
                checkedIds.contains(R.id.chipPainter) -> "Painter"
                else -> null
            }
            filterWorkers()
        }
    }

    private fun loadWorkers() {
        // Load from WorkerRepository (includes saved profiles + sample data)
        allWorkers = WorkerRepository.getAllWorkers(this)
        filterWorkers()
    }

    private fun filterByCategory(categoryId: String) {
        val skillMap = mapOf(
            "plumber" to "Plumber",
            "electrician" to "Electrician",
            "carpenter" to "Carpenter",
            "painter" to "Painter",
            "mason" to "Mason",
            "cleaner" to "Cleaner",
            "gardener" to "Gardener",
            "driver" to "Driver",
            "cook" to "Cook",
            "helper" to "Helper",
            "tailor" to "Tailor",
            "mechanic" to "Mechanic"
        )
        currentFilter = skillMap[categoryId]
        filterWorkers()
    }

    private fun filterWorkers() {
        val searchQuery = etSearch.text.toString().lowercase().trim()

        filteredWorkers = allWorkers.filter { worker ->
            val matchesSearch = searchQuery.isEmpty() ||
                    worker.name.lowercase().contains(searchQuery) ||
                    worker.skill.lowercase().contains(searchQuery) ||
                    worker.location.lowercase().contains(searchQuery)

            val matchesFilter = currentFilter == null ||
                    worker.skill.equals(currentFilter, ignoreCase = true)

            matchesSearch && matchesFilter
        }

        adapter.updateWorkers(filteredWorkers)
        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (filteredWorkers.isEmpty()) {
            rvWorkers.visibility = View.GONE
            layoutEmpty.visibility = View.VISIBLE
        } else {
            rvWorkers.visibility = View.VISIBLE
            layoutEmpty.visibility = View.GONE
        }
    }

    private fun dialPhone(phone: String) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phone")
        }
        startActivity(intent)
    }

    private fun openWhatsApp(phone: String) {
        try {
            // Format phone number for WhatsApp (add country code if needed)
            val formattedPhone = if (phone.startsWith("+")) phone else "+977$phone"
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://wa.me/${formattedPhone.replace("+", "")}")
            }
            startActivity(intent)
        } catch (e: Exception) {
            android.widget.Toast.makeText(this, "WhatsApp not installed", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    class WorkerAdapter(
        private var workers: List<WorkerProfile>,
        private val onItemClick: (WorkerProfile) -> Unit,
        private val onCallClick: (WorkerProfile) -> Unit,
        private val onWhatsAppClick: (WorkerProfile) -> Unit
    ) : RecyclerView.Adapter<WorkerAdapter.WorkerViewHolder>() {

        fun updateWorkers(newWorkers: List<WorkerProfile>) {
            workers = newWorkers
            notifyDataSetChanged()
        }

        class WorkerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val card: MaterialCardView = view as MaterialCardView
            val initials: TextView = view.findViewById(R.id.tvInitials)
            val name: TextView = view.findViewById(R.id.tvWorkerName)
            val skill: TextView = view.findViewById(R.id.tvWorkerSkill)
            val location: TextView = view.findViewById(R.id.tvWorkerLocation)
            val rating: TextView = view.findViewById(R.id.tvRating)
            val btnCall: ImageButton = view.findViewById(R.id.btnCall)
            val btnWhatsApp: ImageButton = view.findViewById(R.id.btnWhatsApp)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkerViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_worker, parent, false)
            return WorkerViewHolder(view)
        }

        override fun onBindViewHolder(holder: WorkerViewHolder, position: Int) {
            val worker = workers[position]

            // Get initials from name
            val initials = worker.name.split(" ")
                .take(2)
                .mapNotNull { it.firstOrNull()?.uppercase() }
                .joinToString("")
            holder.initials.text = if (initials.isNotEmpty()) initials else "?"

            holder.name.text = worker.name
            holder.skill.text = worker.skill
            holder.location.text = "📍 ${worker.location}"
            holder.rating.text = String.format("%.1f", worker.rating)

            holder.card.setOnClickListener { onItemClick(worker) }
            holder.btnCall.setOnClickListener { onCallClick(worker) }
            holder.btnWhatsApp.setOnClickListener { onWhatsAppClick(worker) }
        }

        override fun getItemCount() = workers.size
    }
}

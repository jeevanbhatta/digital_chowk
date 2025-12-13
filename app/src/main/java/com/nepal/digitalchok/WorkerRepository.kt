package com.nepal.digitalchok

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Central repository for all workers - both sample data and user-created profiles
 */
object WorkerRepository {
    private const val PREFS_NAME = "workers_database"
    private const val KEY_WORKERS = "all_workers"
    private val gson = Gson()

    /**
     * Get all workers including sample data and user-created profiles
     */
    fun getAllWorkers(context: Context): List<WorkerProfile> {
        val savedWorkers = getSavedWorkers(context)
        val sampleWorkers = getSampleWorkers()
        
        // Combine saved workers with sample data, saved workers first
        val allWorkers = mutableListOf<WorkerProfile>()
        allWorkers.addAll(savedWorkers)
        
        // Add sample workers that don't conflict with saved ones
        val savedIds = savedWorkers.map { it.id }.toSet()
        sampleWorkers.filter { it.id !in savedIds }.forEach { allWorkers.add(it) }
        
        return allWorkers
    }

    /**
     * Search workers by name, skill, or location
     */
    fun searchWorkers(context: Context, query: String): List<WorkerProfile> {
        if (query.isBlank()) return getAllWorkers(context)
        
        val lowerQuery = query.lowercase()
        return getAllWorkers(context).filter { worker ->
            worker.name.lowercase().contains(lowerQuery) ||
            worker.skill.lowercase().contains(lowerQuery) ||
            worker.location.lowercase().contains(lowerQuery)
        }
    }

    /**
     * Filter workers by skill/category
     */
    fun getWorkersBySkill(context: Context, skill: String?): List<WorkerProfile> {
        if (skill.isNullOrBlank()) return getAllWorkers(context)
        
        return getAllWorkers(context).filter { worker ->
            worker.skill.equals(skill, ignoreCase = true)
        }
    }

    /**
     * Get a specific worker by ID
     */
    fun getWorkerById(context: Context, id: String): WorkerProfile? {
        return getAllWorkers(context).find { it.id == id }
    }

    /**
     * Save a new worker profile (when worker creates their profile)
     */
    fun saveWorker(context: Context, worker: WorkerProfile) {
        val workers = getSavedWorkers(context).toMutableList()
        
        // Remove existing worker with same ID if updating
        workers.removeAll { it.id == worker.id }
        
        // Add new/updated worker at the beginning
        workers.add(0, worker)
        
        saveToPersistence(context, workers)
    }

    /**
     * Update an existing worker
     */
    fun updateWorker(context: Context, worker: WorkerProfile) {
        saveWorker(context, worker)
    }

    /**
     * Delete a worker
     */
    fun deleteWorker(context: Context, workerId: String) {
        val workers = getSavedWorkers(context).toMutableList()
        workers.removeAll { it.id == workerId }
        saveToPersistence(context, workers)
    }

    /**
     * Get workers saved by users
     */
    private fun getSavedWorkers(context: Context): List<WorkerProfile> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_WORKERS, null) ?: return emptyList()
        
        return try {
            val type = object : TypeToken<List<WorkerProfile>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveToPersistence(context: Context, workers: List<WorkerProfile>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = gson.toJson(workers)
        prefs.edit().putString(KEY_WORKERS, json).apply()
    }

    /**
     * Sample workers for demo purposes
     */
    private fun getSampleWorkers(): List<WorkerProfile> {
        return listOf(
            WorkerProfile(
                id = "sample_1",
                name = "राम बहादुर श्रेष्ठ",
                skill = "Plumber",
                location = "Kalanki, Kathmandu",
                phone = "9801234567",
                rating = 4.8f,
                experience = 8,
                hourlyRate = 600,
                isVerified = true
            ),
            WorkerProfile(
                id = "sample_2",
                name = "सीता शर्मा",
                skill = "Painter",
                location = "Baneshwor, Kathmandu",
                phone = "9807654321",
                rating = 4.5f,
                experience = 5,
                hourlyRate = 500,
                isVerified = true
            ),
            WorkerProfile(
                id = "sample_3",
                name = "हरि कृष्ण तामाङ",
                skill = "Electrician",
                location = "Lalitpur",
                phone = "9812345678",
                rating = 4.9f,
                experience = 12,
                hourlyRate = 700,
                isVerified = true
            ),
            WorkerProfile(
                id = "sample_4",
                name = "गोपाल महर्जन",
                skill = "Mason",
                location = "Bhaktapur",
                phone = "9823456789",
                rating = 4.3f,
                experience = 6,
                hourlyRate = 550
            ),
            WorkerProfile(
                id = "sample_5",
                name = "सुमन राई",
                skill = "Carpenter",
                location = "Kirtipur",
                phone = "9834567890",
                rating = 4.7f,
                experience = 10,
                hourlyRate = 650,
                isVerified = true
            ),
            WorkerProfile(
                id = "sample_6",
                name = "माया गुरुङ",
                skill = "Cleaner",
                location = "Thamel, Kathmandu",
                phone = "9845678901",
                rating = 4.9f,
                experience = 4,
                hourlyRate = 400
            ),
            WorkerProfile(
                id = "sample_7",
                name = "बिष्णु थापा",
                skill = "Plumber",
                location = "Chabahil, Kathmandu",
                phone = "9856789012",
                rating = 4.3f,
                experience = 7,
                hourlyRate = 550
            ),
            WorkerProfile(
                id = "sample_8",
                name = "कमला देवी",
                skill = "Cook",
                location = "Lazimpat, Kathmandu",
                phone = "9867890123",
                rating = 4.6f,
                experience = 8,
                hourlyRate = 450
            ),
            WorkerProfile(
                id = "sample_9",
                name = "दिपक श्रेष्ठ",
                skill = "Electrician",
                location = "Patan, Lalitpur",
                phone = "9878901234",
                rating = 4.4f,
                experience = 9,
                hourlyRate = 650
            ),
            WorkerProfile(
                id = "sample_10",
                name = "अनिता महर्जन",
                skill = "Tailor",
                location = "Balaju, Kathmandu",
                phone = "9889012345",
                rating = 4.1f,
                experience = 3,
                hourlyRate = 350
            )
        )
    }
}


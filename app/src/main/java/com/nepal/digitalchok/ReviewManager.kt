package com.nepal.digitalchok

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReviewManager {
    private const val PREFS_NAME = "reviews_prefs"
    private const val KEY_REVIEWS = "reviews"
    private val gson = Gson()

    fun addReview(context: Context, workerId: String, customerName: String, rating: Int, comment: String) {
        val reviews = getAllReviews(context).toMutableList()
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        
        val newReview = Review(
            workerId = workerId,
            customerName = customerName,
            rating = rating,
            comment = comment,
            date = dateFormat.format(Date())
        )
        
        reviews.add(newReview)
        saveReviews(context, reviews)
    }

    fun getReviewsForWorker(context: Context, workerId: String): List<Review> {
        return getAllReviews(context).filter { it.workerId == workerId }
    }

    fun getAverageRating(context: Context, workerId: String): Float {
        val reviews = getReviewsForWorker(context, workerId)
        return if (reviews.isEmpty()) 0f else reviews.map { it.rating }.average().toFloat()
    }

    private fun getAllReviews(context: Context): List<Review> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_REVIEWS, null) ?: return emptyList()
        
        return try {
            val type = object : TypeToken<List<Review>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveReviews(context: Context, reviews: List<Review>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = gson.toJson(reviews)
        prefs.edit().putString(KEY_REVIEWS, json).apply()
    }
}


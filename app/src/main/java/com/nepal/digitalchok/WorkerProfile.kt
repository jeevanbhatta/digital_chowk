package com.nepal.digitalchok

import com.google.gson.annotations.SerializedName
import java.util.UUID

data class WorkerProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val skill: String,  // Primary skill (for backward compatibility)
    @SerializedName("skills")
    private val _skills: List<String>? = null, // Multiple skills (nullable for Gson compatibility)
    val location: String = "",
    val phone: String? = null,
    val isAvailable: Boolean = true,
    val rating: Float = 0.0f,
    val experience: Int = 0,
    val hourlyRate: Int = 0,
    val isVerified: Boolean = false,
    val about: String = "",
    val profilePicturePath: String? = null
) {
    // Safe accessor for skills that handles null from Gson deserialization
    val skills: List<String>
        get() = _skills ?: listOf(skill)
    
    // Alias for backward compatibility
    val phoneNumber: String
        get() = phone ?: ""
    
    // Get all skills as comma-separated string
    val skillsDisplay: String
        get() = if (skills.isNotEmpty()) skills.joinToString(", ") else skill
    
    companion object {
        // Factory method to create WorkerProfile with skills
        fun create(
            id: String = UUID.randomUUID().toString(),
            name: String,
            skill: String,
            skills: List<String>,
            location: String = "",
            phone: String? = null,
            isAvailable: Boolean = true,
            rating: Float = 0.0f,
            experience: Int = 0,
            hourlyRate: Int = 0,
            isVerified: Boolean = false,
            about: String = "",
            profilePicturePath: String? = null
        ) = WorkerProfile(
            id = id,
            name = name,
            skill = skill,
            _skills = skills,
            location = location,
            phone = phone,
            isAvailable = isAvailable,
            rating = rating,
            experience = experience,
            hourlyRate = hourlyRate,
            isVerified = isVerified,
            about = about,
            profilePicturePath = profilePicturePath
        )
    }
}

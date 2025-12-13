package com.nepal.digitalchok

import java.util.UUID

data class WorkerProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val skill: String,  // Primary skill (for backward compatibility)
    val skills: List<String> = listOf(skill), // Multiple skills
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
    // Alias for backward compatibility
    val phoneNumber: String
        get() = phone ?: ""
    
    // Get all skills as comma-separated string
    val skillsDisplay: String
        get() = if (skills.isNotEmpty()) skills.joinToString(", ") else skill
}

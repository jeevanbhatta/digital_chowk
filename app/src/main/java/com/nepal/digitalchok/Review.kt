package com.nepal.digitalchok

import java.util.UUID

data class Review(
    val id: String = UUID.randomUUID().toString(),
    val workerId: String,
    val customerName: String,
    val rating: Int,
    val comment: String,
    val date: String
)


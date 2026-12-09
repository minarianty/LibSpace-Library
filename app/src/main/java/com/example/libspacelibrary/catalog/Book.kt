package com.example.libspacelibrary.catalog

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val isbn: String,
    val category: String,
    val formats: List<String>,
    val availableFormats: List<String>,
    val coverResId: Int,
    val addedAt: Long,
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val borrowCount: Int = 0
)

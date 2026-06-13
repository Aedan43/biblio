package com.espa.mybiblio.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val coverUrl: String,
    val availability: String, // AVAILABLE, BORROWED, OVERDUE
    val genre: String,
    val summary: String,
    val isWishlisted: Boolean = false
)

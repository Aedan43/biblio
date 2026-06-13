package com.espa.mybiblio.data.model

data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val coverUrl: String,
    val availability: Boolean,
    val genre: String? = null,
    val year: Int? = null,
    val description: String? = null
)

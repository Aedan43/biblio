package com.espa.mybiblio.data.model

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: String // "reader" or "librarian"
)

data class AuthResponse(
    val token: String,
    val user: User
)

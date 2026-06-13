package com.espa.mybiblio.data.remote

data class LoginRequest(
    val email: String,
    val password: String,
    val role: String // "Lecteur" ou "Bibliothécaire"
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String = "membre"
)

data class LoginResponse(
    val user: UserData?,
    val token: String?,
    val message: String? = null
)

data class UserData(
    val id: Int,
    val name: String,
    val email: String,
    val role: String
)

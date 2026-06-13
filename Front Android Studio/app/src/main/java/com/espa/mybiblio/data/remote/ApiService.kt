package com.espa.mybiblio.data.remote

import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // AUTH
    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<LoginResponse>

    @POST("logout")
    suspend fun logout(): Response<Unit>

    @POST("forgot-password")
    suspend fun forgotPassword(@Body request: Map<String, String>): Response<Unit>

    // LIVRES (CRUD)
    @GET("books")
    suspend fun getBooks(
        @Query("q") query: String? = null,
        @Query("genre") genre: String? = null,
        @Query("per_page") perPage: Int? = null
    ): PaginatedBooksResponse

    @GET("books/{id}")
    suspend fun getBook(@Path("id") id: Int): BookRemoteModel

    @retrofit2.http.Multipart
    @POST("books")
    suspend fun addBook(
        @retrofit2.http.Part("title") title: okhttp3.RequestBody,
        @retrofit2.http.Part("author") author: okhttp3.RequestBody,
        @retrofit2.http.Part("year") year: okhttp3.RequestBody,
        @retrofit2.http.Part("category") category: okhttp3.RequestBody,
        @retrofit2.http.Part("summary") summary: okhttp3.RequestBody,
        @retrofit2.http.Part cover: okhttp3.MultipartBody.Part?
    ): Response<BookRemoteModel>

    @PUT("books/{id}")
    suspend fun updateBook(@Path("id") id: Int, @Body book: Map<String, Any>): Response<BookRemoteModel>

    @DELETE("books/{id}")
    suspend fun deleteBook(@Path("id") id: Int): Response<Unit>

    // PRÊTS (LOANS)
    @GET("loans")
    suspend fun getLoans(): List<LoanRemoteModel>

    @POST("loans")
    suspend fun borrowBook(@Body request: Map<String, Int>): Response<LoanRemoteModel>

    @PATCH("loans/{id}/return")
    suspend fun returnBook(@Path("id") id: Int): Response<ReturnResponse>

    @POST("books/{id}/reviews")
    suspend fun addReview(
        @Path("id") bookId: Int,
        @Body review: Map<String, Any>
    ): Response<Unit>

    // STATS & DASHBOARD
    @GET("stats/librarian")
    suspend fun getLibrarianStats(): Map<String, String>

    @GET("stats/popular-books")
    suspend fun getPopularBooks(): List<BookRemoteModel>

    // RESERVATIONS
    @GET("reservations")
    suspend fun getReservations(): List<ReservationRemoteModel>

    @POST("reservations")
    suspend fun reserveBook(@Body request: Map<String, Int>): Response<ReservationRemoteModel>

    // PROFIL
    @retrofit2.http.Multipart
    @POST("profile/photo")
    suspend fun updateProfilePhoto(@retrofit2.http.Part photo: okhttp3.MultipartBody.Part): Response<UserData>

    @POST("profile/password")
    suspend fun changePassword(@Body passwords: Map<String, String>): Response<Unit>

    @POST("books/import")
    @retrofit2.http.Multipart
    suspend fun importBooks(@retrofit2.http.Part file: okhttp3.MultipartBody.Part): Response<Map<String, Any>>

    @POST("profile/fcm-token")
    suspend fun updateFcmToken(@Body request: Map<String, String>): Response<Unit>
}

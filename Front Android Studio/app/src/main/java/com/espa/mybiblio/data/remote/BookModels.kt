package com.espa.mybiblio.data.remote

data class PaginatedBooksResponse(
    val data: List<BookRemoteModel>,
    val current_page: Int,
    val last_page: Int,
    val total: Int? = null
)

data class BookRemoteModel(
    val id: Int,
    val title: String,
    val cover: String?,
    val isbn: String? = null,
    val year: Int? = null,
    val pages: Int? = null,
    val summary: String? = null,
    val available: Boolean,
    val author: AuthorModel? = null,
    val category: CategoryModel? = null,
    val reviews: List<ReviewRemoteModel>? = null
)

data class AuthorModel(val id: Int, val name: String)
data class CategoryModel(val id: Int, val name: String)

data class ReviewRemoteModel(
    val id: Int,
    val rating: Int,
    val comment: String?,
    val user: UserData?
)

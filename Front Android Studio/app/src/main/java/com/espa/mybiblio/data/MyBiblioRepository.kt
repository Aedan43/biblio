package com.espa.mybiblio.data

import com.espa.mybiblio.Availability
import com.espa.mybiblio.Book
import com.espa.mybiblio.data.local.BookDao
import com.espa.mybiblio.data.local.BookEntity
import com.espa.mybiblio.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MyBiblioRepository(private val bookDao: BookDao) {

    val allBooks: Flow<List<Book>> = bookDao.getAllBooks().map { entities ->
        entities.map { it.toDomainModel() }
    }

    val wishlist: Flow<List<Book>> = bookDao.getWishlist().map { entities ->
        entities.map { it.toDomainModel() }
    }

    suspend fun refreshCatalog() {
        try {
            val response = RetrofitClient.api.getBooks(perPage = 100)
            val entities = response.data.map { remote ->
                BookEntity(
                    id = remote.id.toString(),
                    title = remote.title,
                    author = remote.author?.name ?: "Inconnu",
                    coverUrl = remote.cover ?: "",
                    availability = if (remote.available) "AVAILABLE" else "BORROWED",
                    genre = remote.category?.name ?: "Général",
                    summary = remote.summary ?: ""
                )
            }
            bookDao.insertBooks(entities)
        } catch (e: Exception) {
            // Handle error (offline mode will use existing DB data)
        }
    }

    suspend fun toggleWishlist(bookId: String, isWishlisted: Boolean) {
        bookDao.updateWishlistStatus(bookId, isWishlisted)
    }

    private fun BookEntity.toDomainModel(): Book {
        return Book(
            id = id,
            title = title,
            author = author,
            coverUrl = coverUrl,
            availability = Availability.valueOf(availability),
            genre = genre,
            summary = summary
        )
    }
}

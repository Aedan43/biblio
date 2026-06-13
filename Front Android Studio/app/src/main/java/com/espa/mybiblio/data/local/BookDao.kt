package com.espa.mybiblio.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books")
    fun getAllBooks(): Flow<List<BookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<BookEntity>)

    @Query("SELECT * FROM books WHERE isWishlisted = 1")
    fun getWishlist(): Flow<List<BookEntity>>

    @Query("UPDATE books SET isWishlisted = :isWishlisted WHERE id = :bookId")
    suspend fun updateWishlistStatus(bookId: String, isWishlisted: Boolean)

    @Query("SELECT * FROM books WHERE genre = :genre LIMIT 5")
    suspend fun getSuggestionsByGenre(genre: String): List<BookEntity>
}

package com.espa.mybiblio.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.espa.mybiblio.Book
import com.espa.mybiblio.data.MyBiblioRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CatalogViewModel(private val repository: MyBiblioRepository) : ViewModel() {

    // On observe les livres de la DB locale (Room)
    val books: StateFlow<List<Book>> = repository.allBooks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Au démarrage, on tente de rafraîchir depuis l'API Laravel
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            repository.refreshCatalog()
        }
    }

    fun toggleWishlist(bookId: String, isWishlisted: Boolean) {
        viewModelScope.launch {
            repository.toggleWishlist(bookId, isWishlisted)
        }
    }
}

class CatalogViewModelFactory(private val repository: MyBiblioRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CatalogViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CatalogViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

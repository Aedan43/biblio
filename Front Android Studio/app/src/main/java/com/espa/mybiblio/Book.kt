package com.espa.mybiblio

enum class Availability {
    AVAILABLE, BORROWED, OVERDUE
}

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val coverUrl: String,
    val availability: Availability,
    val genre: String = "Fiction",
    val isbn: String = "978-2290004449",
    val year: String = "1988",
    val pages: String = "192",
    val summary: String = "",
    val progress: Float = 0f
)

val mockBooks = listOf(
    Book("1", "L'Art de la Guerre", "Sun Tzu", "https://covers.openlibrary.org/b/id/8231856-L.jpg", Availability.AVAILABLE, genre = "Stratégie"),
    Book("2", "Mémoires d'Hadrien", "Marguerite Yourcenar", "https://covers.openlibrary.org/b/id/12838028-L.jpg", Availability.BORROWED, progress = 0.45f),
    Book("3", "Le Petit Prince", "Antoine de Saint-Exupéry", "https://covers.openlibrary.org/b/id/12711664-L.jpg", Availability.AVAILABLE, genre = "Conte"),
    Book("4", "1984", "George Orwell", "https://covers.openlibrary.org/b/id/12643501-L.jpg", Availability.OVERDUE, progress = 0.82f),
    Book("5", "Sapiens", "Yuval Noah Harari", "https://covers.openlibrary.org/b/id/12648431-L.jpg", Availability.AVAILABLE, genre = "Science"),
    Book("6", "L'Étranger", "Albert Camus", "https://covers.openlibrary.org/b/id/12818862-L.jpg", Availability.BORROWED, progress = 0.20f),
    Book("7", "Dune", "Frank Herbert", "https://covers.openlibrary.org/b/id/11153401-L.jpg", Availability.AVAILABLE, genre = "Science-Fiction"),
    Book("8", "Fondation", "Isaac Asimov", "https://covers.openlibrary.org/b/id/12816990-L.jpg", Availability.AVAILABLE, genre = "Science-Fiction")
)

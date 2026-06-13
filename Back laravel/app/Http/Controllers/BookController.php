<?php

namespace App\Http\Controllers;

use App\Models\Book;
use App\Models\Author;
use App\Models\Category;
use App\Models\Review;
use Illuminate\Http\Request;

class BookController extends Controller
{
    /**
     * GET /api/books
     * Supports query params: q (search title), author_id, category_id, available, per_page
     */
    public function index(Request $request)
    {
        $query = Book::with(['author', 'category']);

        // Recherche par titre
        if ($q = $request->query('q')) {
            $query->where('title', 'like', "%{$q}%");
        }

        // Filtre par auteur
        if ($author = $request->query('author')) {
            $query->whereHas('author', function($query) use ($author) {
                $query->where('name', 'like', "%{$author}%");
            })->orWhere('author_id', $author);
        }

        // Filtre par genre (catégorie)
        if ($genre = $request->query('genre')) {
            $query->whereHas('category', function($query) use ($genre) {
                $query->where('name', 'like', "%{$genre}%");
            })->orWhere('category_id', $genre);
        }

        // Filtre par année
        if ($year = $request->query('year')) {
            $query->where('year', $year);
        }

        if (!is_null($available = $request->query('available'))) {
            if ($available === '1' || $available === 'true' || $available === 1) {
                $query->where('available', true);
            } else {
                $query->where('available', false);
            }
        }

        $perPage = (int) $request->query('per_page', 15);

        return $query->paginate($perPage);
    }

    public function store(Request $request)
    {
        $request->validate([
            'title' => 'required|string|max:255',
            'author' => 'required|string',
            'category' => 'required|string',
            'year' => 'nullable|integer',
            'summary' => 'nullable|string',
            'cover' => 'nullable|image|max:2048',
        ]);

        $author = Author::firstOrCreate(['name' => $request->author]);
        $category = Category::firstOrCreate(['name' => $request->category]);

        $coverPath = null;
        if ($request->hasFile('cover')) {
            $coverPath = $request->file('cover')->store('covers', 'public');
            $coverPath = asset('storage/' . $coverPath);
        }

        $book = Book::create([
            'title' => $request->title,
            'author_id' => $author->id,
            'category_id' => $category->id,
            'year' => $request->year,
            'summary' => $request->summary,
            'cover' => $coverPath,
            'available' => true,
        ]);

        return response()->json($book->load(['author', 'category']), 201);
    }

    public function show(Book $book)
    {
        return $book->load(['author', 'category', 'reviews.user']);
    }

    public function storeReview(Request $request, int $id)
    {
        $request->validate([
            'rating' => 'required|integer|min:1|max:5',
            'comment' => 'nullable|string',
        ]);

        $book = Book::findOrFail($id);

        $review = Review::updateOrCreate(
            ['book_id' => $book->id, 'user_id' => $request->user()->id],
            ['rating' => $request->rating, 'comment' => $request->comment]
        );

        return response()->json($review, 201);
    }

    public function update(Request $request, Book $book)
    {
        $data = $request->validate([
            'title' => 'sometimes|string|max:255',
            'cover' => 'nullable|string|max:255',
            'year' => 'nullable|integer',
            'available' => 'sometimes|boolean',
            'author_id' => 'sometimes|exists:authors,id',
            'category_id' => 'sometimes|exists:categories,id',
        ]);

        $book->update($data);

        return response()->json($book);
    }

    public function destroy(Book $book)
    {
        $book->delete();

        return response()->json(['message' => 'Livre supprimé.']);
    }
}

<?php

namespace App\Http\Controllers;

use App\Models\Book;
use Illuminate\Http\Request;
use Illuminate\Http\JsonResponse;

class BookController extends Controller
{
    /**
     * GET /api/books
     * Paramètres : search, category_id, author_id, available, year, per_page
     */
    public function index(Request $request): JsonResponse
    {
        $query = Book::with(['author', 'category']);

        // Recherche full-text sur titre, auteur, ISBN
        if ($search = $request->get('search')) {
            $query->where(function ($q) use ($search) {
                $q->where('title', 'like', "%{$search}%")
                  ->orWhere('isbn', 'like', "%{$search}%")
                  ->orWhereHas('author', fn ($a) => $a->where('name', 'like', "%{$search}%"));
            });
        }

        // Filtre par catégorie
        if ($categoryId = $request->get('category_id')) {
            $query->where('category_id', $categoryId);
        }

        // Filtre par auteur
        if ($authorId = $request->get('author_id')) {
            $query->where('author_id', $authorId);
        }

        // Filtre disponibilité
        if ($request->boolean('available')) {
            $query->where('available_copies', '>', 0);
        }

        // Filtre par année
        if ($year = $request->get('year')) {
            $query->where('published_year', $year);
        }

        // Tri
        $sortBy  = $request->get('sort_by', 'title');
        $sortDir = $request->get('sort_dir', 'asc');
        $allowed = ['title', 'published_year', 'created_at'];
        if (in_array($sortBy, $allowed)) {
            $query->orderBy($sortBy, $sortDir === 'desc' ? 'desc' : 'asc');
        }

        $perPage = min((int) $request->get('per_page', 15), 100);
        $books   = $query->paginate($perPage);

        return response()->json($books);
    }

    public function show(Book $book): JsonResponse
    {
        return response()->json($book->load(['author', 'category']));
    }

    public function store(Request $request): JsonResponse
    {
        $data = $request->validate([
            'title'          => 'required|string|max:255',
            'author_id'      => 'required|exists:authors,id',
            'category_id'    => 'nullable|exists:categories,id',
            'isbn'           => 'nullable|string|unique:books',
            'description'    => 'nullable|string',
            'published_year' => 'nullable|integer|min:1|max:2100',
            'total_copies'   => 'integer|min:1',
        ]);

        $data['available_copies'] = $data['total_copies'] ?? 1;
        $book = Book::create($data);

        return response()->json($book->load(['author', 'category']), 201);
    }

    public function update(Request $request, Book $book): JsonResponse
    {
        $data = $request->validate([
            'title'          => 'sometimes|string|max:255',
            'author_id'      => 'sometimes|exists:authors,id',
            'category_id'    => 'nullable|exists:categories,id',
            'isbn'           => 'nullable|string|unique:books,isbn,' . $book->id,
            'description'    => 'nullable|string',
            'published_year' => 'nullable|integer|min:1|max:2100',
            'total_copies'   => 'sometimes|integer|min:1',
        ]);

        $book->update($data);

        return response()->json($book->load(['author', 'category']));
    }

    public function destroy(Book $book): JsonResponse
    {
        $book->delete();
        return response()->json(['message' => 'Livre supprimé.']);
    }
}

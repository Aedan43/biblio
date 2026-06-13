<?php

namespace App\Http\Controllers;

use App\Models\Author;
use App\Models\Book;
use App\Models\Category;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;

class ImportController extends Controller
{
    /**
     * Import books from a CSV file (Excel saved as CSV).
     * Expected header names (case-insensitive): title, author, category, year, cover, available
     */
    public function books(Request $request)
    {
        $request->validate([
            'file' => 'required|file|mimes:csv,txt',
        ]);

        $file = $request->file('file');

        $handle = fopen($file->getRealPath(), 'r');
        if ($handle === false) {
            return response()->json(['message' => 'Impossible d ouvrir le fichier.'], 422);
        }

        $header = null;
        $created = 0;
        $skipped = 0;
        $errors = [];

        // Détection automatique du délimiteur (, ou ;)
        $firstLine = fgets($handle);
        $delimiter = (str_contains($firstLine, ';')) ? ';' : ',';
        rewind($handle);

        DB::beginTransaction();
        try {
            while (($row = fgetcsv($handle, 0, $delimiter)) !== false) {
                if (! $header) {
                    // normalize header
                    $header = array_map(function ($h) { return Str::of($h)->lower()->trim()->__toString(); }, $row);
                    continue;
                }

                $data = array_combine($header, $row);
                if (! $data) {
                    $skipped++;
                    continue;
                }

                $title = trim($data['title'] ?? '');
                if ($title === '') {
                    $skipped++;
                    continue;
                }

                // find or create author
                $authorName = trim($data['author'] ?? '');
                $authorId = null;
                if ($authorName !== '') {
                    $author = Author::firstOrCreate(['name' => $authorName]);
                    $authorId = $author->id;
                }

                // find or create category
                $categoryName = trim($data['category'] ?? '');
                $categoryId = null;
                if ($categoryName !== '') {
                    $category = Category::firstOrCreate(['name' => $categoryName]);
                    $categoryId = $category->id;
                }

                // check duplicate by title + author
                $existsQuery = Book::where('title', $title);
                if ($authorId) {
                    $existsQuery->where('author_id', $authorId);
                }
                if ($existsQuery->exists()) {
                    $skipped++;
                    continue;
                }

                $bookData = [
                    'title' => $title,
                    'cover' => $data['cover'] ?? null,
                    'year' => isset($data['year']) && is_numeric($data['year']) ? (int) $data['year'] : null,
                    'available' => isset($data['available']) && in_array(strtolower($data['available']), ['1','true','yes','y'], true),
                    'author_id' => $authorId,
                    'category_id' => $categoryId,
                ];

                try {
                    Book::create($bookData);
                    $created++;
                } catch (\Exception $e) {
                    $errors[] = $e->getMessage();
                    $skipped++;
                }
            }

            fclose($handle);
            DB::commit();
        } catch (\Exception $e) {
            DB::rollBack();
            if (is_resource($handle)) {
                fclose($handle);
            }
            return response()->json(['message' => 'Erreur durant l import: '.$e->getMessage()], 500);
        }

        return response()->json([
            'created' => $created,
            'skipped' => $skipped,
            'errors' => $errors,
        ]);
    }
}

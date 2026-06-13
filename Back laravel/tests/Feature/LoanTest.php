<?php

namespace Tests\Feature;

use App\Models\Book;
use App\Models\User;
use App\Models\Member;
use App\Models\Author;
use App\Models\Category;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class LoanTest extends TestCase
{
    use RefreshDatabase;

    public function test_member_can_borrow_an_available_book()
    {
        $author = Author::create(['name' => 'Test Author']);
        $category = Category::create(['name' => 'Test Category']);

        $user = User::factory()->create(['role' => 'membre']);
        $member = Member::create(['user_id' => $user->id]);

        $book = Book::create([
            'title' => 'Test Book',
            'author_id' => $author->id,
            'category_id' => $category->id,
            'available' => true
        ]);

        $response = $this->actingAs($user)
            ->postJson('/api/loans', [
                'book_id' => $book->id
            ]);

        $response->assertStatus(201);
        $this->assertDatabaseHas('loans', [
            'book_id' => $book->id,
            'member_id' => $member->id,
            'status' => 'active'
        ]);

        $this->assertFalse($book->fresh()->available);
    }

    public function test_member_cannot_borrow_unavailable_book()
    {
        $author = Author::create(['name' => 'Test Author']);
        $category = Category::create(['name' => 'Test Category']);

        $user = User::factory()->create(['role' => 'membre']);
        Member::create(['user_id' => $user->id]);

        $book = Book::create([
            'title' => 'Borrowed Book',
            'author_id' => $author->id,
            'category_id' => $category->id,
            'available' => false
        ]);

        $response = $this->actingAs($user)
            ->postJson('/api/loans', [
                'book_id' => $book->id
            ]);

        $response->assertStatus(422);
    }
}
